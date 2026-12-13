/**
 * @file PersistenzaBinaria.java
 * @brief Contiene la persistenza binaria dell'archivio operativo.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package persistence.archiviooperativo;

import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import model.domain.prenotazioni.SeriePrenotazioni;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.ByteBuffer;
import java.util.logging.Logger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;


/**
 * @brief Gestisce l'archivio operativo tramite serializzazione Java.
 *
 * @invariant I tre file utilizzati per il recupero appartengono allo
 * stesso salvataggio completo.
 *
 * @note La cartella dedicata ospita al massimo due copie, A e B.
 * Ogni indicatore completo contiene l'impronta SHA-256 della copia.
 */
public class PersistenzaBinaria implements PersistenzaArchivio {

    private final Path directory;
    private final Path[] primaCopia;
    private final Path[] secondaCopia;
    private final Path registro;

    /**
     * @brief Crea il componente per la cartella dell'archivio operativo.
     * @param[in] directory Percorso della cartella utilizzata per i file.
     * @pre Il percorso è valorizzato.
     * @post Il componente conserva il percorso ricevuto.
     */
    public PersistenzaBinaria(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory");
        primaCopia = percorsi(directory.resolve("A"));
        secondaCopia = percorsi(directory.resolve("B"));
        registro = directory.resolve("salvataggio.in-corso");
    }

    private static Path accanto(Path file, String suffisso) {
        return file.resolveSibling(file.getFileName().toString() + suffisso);
    }

    private static byte[] impronta(byte[][] dati) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (byte[] parte : dati) {
                digest.update(java.nio.ByteBuffer.allocate(4).putInt(parte.length).array());
                digest.update(parte);
            }
            return digest.digest();
        } catch (NoSuchAlgorithmException causa) {
            throw new IllegalStateException(causa);
        }
    }

    private static void sostituisci(Path file, byte[] dati) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporaneo = accanto(file, ".tmp");
        try (FileOutputStream stream = new FileOutputStream(temporaneo.toFile())) {
            stream.write(dati);
            stream.getFD().sync();
        }
        Files.move(temporaneo, file, StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);
    }

    /** @brief Ripristina i file precedenti se una pubblicazione si è interrotta. */
    private void recupera() throws IOException {
        if (Files.notExists(registro)) {
            return;
        }
        byte[] presenti = Files.readAllBytes(registro);
        int numero = primaCopia.length * 2;
        if (presenti.length != numero + 32 || !MessageDigest.isEqual(
                Arrays.copyOfRange(presenti, numero, presenti.length),
                impronta(new byte[][] {Arrays.copyOf(presenti, numero)}))) {
            throw new IOException("Registro di recupero danneggiato.");
        }
        int i = 0;
        for (Path[] copia : new Path[][] {primaCopia, secondaCopia}) {
            for (Path file : copia) {
                if (presenti[i++] == 1) {
                    sostituisci(file, Files.readAllBytes(accanto(file, ".precedente")));
                } else {
                    Files.deleteIfExists(file);
                }
            }
        }
        Files.delete(registro);
        pulisci();
    }

    private void pulisci() {
        for (Path[] copia : new Path[][] {primaCopia, secondaCopia}) {
            for (Path file : copia) {
                try {
                    Files.deleteIfExists(accanto(file, ".precedente"));
                } catch (IOException errore) {
                    Logger.getLogger(getClass().getName()).warning(errore.toString());
                }
            }
        }
    }

    /** @brief Verifica una copia completa prima di restituirne i dati. */
    private static byte[][] leggi(Path[] percorsi) throws IOException {
        byte[][] dati = new byte[percorsi.length - 1][];
        for (int i = 0; i < dati.length; i++) {
            dati[i] = Files.readAllBytes(percorsi[i]);
        }
        if (!MessageDigest.isEqual(impronta(dati), Files.readAllBytes(percorsi[dati.length]))) {
            throw new IOException("Impronta errata per " + percorsi[0]);
        }
        return dati;
    }

    private static void scrivi(Path[] percorsi, byte[][] dati) throws IOException {
        for (int i = 0; i < dati.length; i++) {
            sostituisci(percorsi[i], dati[i]);
        }
        sostituisci(percorsi[dati.length], impronta(dati));
        if (!Arrays.deepEquals(dati, leggi(percorsi))) {
            throw new IOException("Verifica dopo la scrittura fallita.");
        }
    }

    /**
     * @brief Recupera i dati e ripara la replica mancante o corrotta.
     * @return Dati verificati in ordine di configurazione.
     * @throws IOException Se nessuna copia è valida o le copie valide divergono.
     */
    private byte[][] leggiRepliche() throws IOException {
        byte[][] dati;
        try {
            dati = leggi(primaCopia);
        } catch (IOException errore) {
            try {
                dati = leggi(secondaCopia);
            } catch (IOException altro) {
                errore.addSuppressed(altro);
                throw errore;
            }
            ripara(primaCopia, dati);
            return dati;
        }
        byte[][] replica;
        try {
            replica = leggi(secondaCopia);
        } catch (IOException errore) {
            ripara(secondaCopia, dati);
            return dati;
        }
        if (!Arrays.deepEquals(dati, replica)) {
            throw new IOException("Copie valide ma discordanti.");
        }
        return dati;
    }

    private static void ripara(Path[] destinazione, byte[][] dati) throws IOException {
        Logger log = Logger.getLogger(PersistenzaBinaria.class.getName());
        log.warning("Recupero da replica per " + destinazione[0]);
        scrivi(destinazione, dati);
    }

    /**
     * @brief Pubblica i dati solo dopo aver verificato entrambe le copie.
     * @param[in] dati Contenuti nello stesso ordine dei percorsi, escluso l'indicatore.
     * @throws IOException Se la pubblicazione o il recupero fallisce.
     */
    private void pubblica(byte[][] dati) throws IOException {
        if (dati.length != primaCopia.length - 1) {
            throw new IllegalArgumentException("Numero di file errato.");
        }
        byte[] presenti = new byte[primaCopia.length * 2];
        int i = 0;
        for (Path[] copia : new Path[][] {primaCopia, secondaCopia}) {
            for (Path file : copia) {
                if (!Files.notExists(file)) {
                    sostituisci(accanto(file, ".precedente"), Files.readAllBytes(file));
                    presenti[i] = 1;
                }
                i++;
            }
        }
        byte[] registroDati = Arrays.copyOf(presenti, presenti.length + 32);
        System.arraycopy(impronta(new byte[][] {presenti}), 0, registroDati, presenti.length, 32);
        sostituisci(registro, registroDati);
        try {
            scrivi(primaCopia, dati);
            scrivi(secondaCopia, dati);
            Files.delete(registro);
        } catch (IOException errore) {
            try {
                recupera();
            } catch (IOException erroreRecupero) {
                errore.addSuppressed(erroreRecupero);
            }
            throw errore;
        }
        pulisci();
    }
    private static Path[] percorsi(Path cartella) {
        return new Path[] {cartella.resolve("aule.bin"), cartella.resolve("docenti.bin"),
                cartella.resolve("prenotazioni.bin"), cartella.resolve("completo")};
    }

    /**
     * @brief Carica le copie identiche o recupera il precedente formato a generazioni.
     * @return Archivio validato, vuoto al primo avvio.
     * @throws UncheckedIOException Se manca una copia recuperabile.
     */
    @Override
    public Archivio carica() {
        return caricaSePresente().orElseGet(Archivio::new);
    }

    /**
     * @brief Recupera lo stato senza creare un archivio al primo avvio.
     * @return Stato salvato, anche vuoto, oppure Optional vuoto se assente.
     * @throws UncheckedIOException Se i dati presenti non sono recuperabili.
     */
    @Override
    public Optional<Archivio> caricaSePresente() {
        try {
            recupera();
            if (Files.notExists(directory)) {
                return Optional.empty();
            }
            boolean precedente = false;
            boolean attuale = false;
            for (String nome : new String[] {"A", "B"}) {
                Path indicatore = directory.resolve(nome).resolve("completo");
                try {
                    long dimensione = Files.size(indicatore);
                    precedente |= dimensione == 40;
                    attuale |= dimensione == 32;
                } catch (IOException errore) {
                    // L'altra posizione può contenere l'unica copia leggibile.
                }
            }
            if (attuale) {
                try {
                    return Optional.of(ricostruisci(leggiRepliche(), "PrenotazioneAule/2/"));
                } catch (IOException errore) {
                    if (!precedente) {
                        throw errore;
                    }
                }
            }
            if (precedente) {
                return Optional.of(caricaPrecedente());
            }
            try (java.nio.file.DirectoryStream<Path> voci = Files.newDirectoryStream(directory)) {
                for (Path voce : voci) {
                    if (!voce.equals(directory.resolve("A")) && !voce.equals(directory.resolve("B"))
                            && !voce.equals(directory.resolve("salvataggio.in-corso.tmp"))) {
                        throw new IOException("Contenuto dell'archivio sconosciuto.");
                    }
                }
            }
            for (String nome : new String[] {"A", "B"}) {
                for (Path file : percorsi(directory.resolve(nome))) {
                    if (!Files.notExists(file)) {
                        throw new IOException("Archivio senza indicatore valido.");
                    }
                }
            }
            return Optional.empty();
        } catch (IOException | ClassNotFoundException | RuntimeException causa) {
            throw new UncheckedIOException("Caricamento fallito.", new IOException(causa));
        }
    }

    /**
     * @brief Serializza una volta l'archivio e pubblica due copie identiche.
     * @param[in] archivio Stato operativo già coordinato dal servizio.
     * @pre Accesso esclusivo durante il salvataggio.
     * @throws UncheckedIOException Se scrittura o verifica falliscono.
     */
    @Override
    public void salva(Archivio archivio) {
        archivio.verificaIntegrita();
        carica();
        try {
            Contatori c = archivio.getContatori();
            byte[][] dati = {
                serializza("aule.bin", archivio.getAule()),
                serializza("docenti.bin", archivio.getDocenti()),
                serializza("prenotazioni.bin", archivio.getSerie(), archivio.getPrenotazioni(),
                        c.getProssimoCodiceAula(), c.getProssimoIdPrenotazione(), c.getProssimoIdSerie())
            };
            ricostruisci(dati, "PrenotazioneAule/2/");
            pubblica(dati);
        } catch (IOException | ClassNotFoundException causa) {
            throw new UncheckedIOException("Salvataggio fallito.", new IOException(causa));
        }
    }

    private static byte[] serializza(String nome, Object... valori) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeUTF("PrenotazioneAule/2/" + nome);
            for (Object valore : valori) {
                output.writeObject(valore);
            }
        }
        return bytes.toByteArray();
    }

    /** @brief Recupera la vecchia generazione valida con progressivo maggiore. */
    private Archivio caricaPrecedente() throws IOException {
        Archivio ultima = null;
        long massimo = 0;
        IOException errore = new IOException("Nessuna generazione precedente valida.");
        for (String nome : new String[] {"A", "B"}) {
            Path[] file = percorsi(directory.resolve(nome));
            try {
                ByteBuffer indicatore = ByteBuffer.wrap(Files.readAllBytes(file[3]));
                long numero = indicatore.getLong();
                if (numero <= massimo || indicatore.remaining() != 32) {
                    continue;
                }
                byte[] attesa = new byte[32];
                indicatore.get(attesa);
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                digest.update(ByteBuffer.allocate(Long.BYTES).putLong(numero).array());
                byte[][] dati = new byte[3][];
                for (int i = 0; i < dati.length; i++) {
                    dati[i] = Files.readAllBytes(file[i]);
                    digest.update(dati[i]);
                }
                if (MessageDigest.isEqual(attesa, digest.digest())) {
                    ultima = ricostruisci(dati, "PrenotazioneAule/1/" + nome + "/" + numero + "/");
                    massimo = numero;
                }
            } catch (IOException | ClassNotFoundException | NoSuchAlgorithmException | RuntimeException causa) {
                errore.addSuppressed(causa);
            }
        }
        if (ultima == null) {
            throw errore;
        }
        return ultima;
    }

    private static Object[] leggi(byte[] datiFile, String intestazione, int quanti)
            throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(datiFile))) {
            if (!intestazione.equals(input.readUTF())) {
                throw new IOException("Intestazione errata: " + intestazione);
            }
            Object[] valori = new Object[quanti];
            for (int i = 0; i < quanti; i++) {
                valori[i] = input.readObject();
            }
            return valori;
        }
    }

    /** @brief Ricostruisce le associazioni usando le istanze delle mappe appena lette. */
    private static Archivio ricostruisci(byte[][] file, String prefisso)
            throws IOException, ClassNotFoundException {
        Map<Integer, Aula> aule = new HashMap<>();
        for (Object valore : (List<?>) leggi(file[0], prefisso + "aule.bin", 1)[0]) {
            Aula a = (Aula) valore;
            inserisci(aule, a.getCodice(), new Aula(a.getCodice(), a.getNome(),
                    a.getEdificio(), a.getPiano(), a.getCapienza()));
        }
        Map<String, Docente> docenti = new HashMap<>();
        for (Object valore : (List<?>) leggi(file[1], prefisso + "docenti.bin", 1)[0]) {
            Docente d = (Docente) valore;
            inserisci(docenti, d.getEmail(), new Docente(d.getNome(), d.getCognome(), d.getEmail()));
        }
        Object[] dati = leggi(file[2], prefisso + "prenotazioni.bin", 5);
        Map<Integer, SeriePrenotazioni> serie = new HashMap<>();
        for (Object valore : (List<?>) dati[0]) {
            SeriePrenotazioni s = (SeriePrenotazioni) valore;
            inserisci(serie, s.getIdSerie(), new SeriePrenotazioni(s.getIdSerie(),
                    s.getGiornoSettimana(), s.getDataInizio(), s.getDataFine(),
                    s.getOraInizio(), s.getOraFine()));
        }
        Map<Long, Prenotazione> prenotazioni = new HashMap<>();
        for (Object valore : (List<?>) dati[1]) {
            Prenotazione p = (Prenotazione) valore;
            Aula aula = aule.get(p.getAula().getCodice());
            Docente docente = docenti.get(p.getDocente().getEmail());
            SeriePrenotazioni riferimento = p.getSerie().orElse(null);
            SeriePrenotazioni associata = null;
            if (riferimento != null) {
                associata = serie.get(riferimento.getIdSerie());
                if (associata == null) {
                    throw new IOException("Serie della prenotazione assente.");
                }
            }
            inserisci(prenotazioni, p.getIdPrenotazione(), new Prenotazione(
                    p.getIdPrenotazione(), aula, docente, p.getTipoAttivita(),
                    p.getDenominazioneAttivita(), p.getData(), p.getOraInizio(),
                    p.getOraFine(), associata));
        }
        Contatori contatori = new Contatori((Integer) dati[2], (Long) dati[3], (Integer) dati[4]);
        return new Archivio(aule, docenti, prenotazioni, serie, contatori);
    }

    /** @brief Rifiuta chiavi duplicate prima che possano sovrascrivere un'entità. */
    private static <K, T> void inserisci(Map<K, T> mappa, K chiave, T valore) throws IOException {
        if (mappa.putIfAbsent(chiave, valore) != null) {
            throw new IOException("Identificativo duplicato: " + chiave);
        }
    }
}
