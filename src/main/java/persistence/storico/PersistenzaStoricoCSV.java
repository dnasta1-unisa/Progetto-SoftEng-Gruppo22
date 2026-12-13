/**
 * @file PersistenzaStoricoCSV.java
 * @brief Contiene il componente di persistenza dello storico in formato CSV.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package persistence.storico;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;
import java.io.FileOutputStream;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * @brief Conserva un CSV UTF-8, con una riga per prenotazione.
 * @invariant Ogni identificativo di prenotazione compare al massimo una volta.
 * @pre Il servizio coordina le operazioni in accesso esclusivo.
 */
public class PersistenzaStoricoCSV {
    private static final String INTESTAZIONE =
            "idPrenotazione;istanteRegistrazione;codiceAula;nomeAula;edificio;piano;capienza;"
            + "email;nome;cognome;tipoAttivita;denominazione;data;oraInizio;oraFine;"
            + "idSerie;giornoSettimana;dataInizio;dataFine;inizioSerie;fineSerie";
    private final Path fileStorico;
 
    /**
     * @brief Configura il percorso dello storico senza creare file.
     * @param[in] fileStorico Percorso del CSV da consultare e aggiornare.
     */
    public PersistenzaStoricoCSV(Path fileStorico) {
        this.fileStorico = fileStorico.toAbsolutePath();
    }

    /**
     * @brief Crea uno storico vuoto solo al primo avvio accertato.
     * @pre Il servizio ha accertato il primo avvio e garantisce accesso esclusivo.
     * @throws UncheckedIOException Se esistono già dati o la scrittura fallisce.
     */
    public void inizializza() {
        try {
            if (!Files.notExists(fileStorico)) {
                throw new IOException("Impossibile inizializzare uno storico già presente o inaccessibile.");
            }
            pubblica((INTESTAZIONE + "\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException errore) {
            throw new UncheckedIOException(errore);
        }
    }

    /**
     * @brief Cerca l'identificativo dopo aver verificato l'intero CSV.
     * @param[in] idPrenotazione Identificativo cercato.
     * @return true se presente, false se assente in uno storico valido.
     * @throws UncheckedIOException Se il CSV manca o risulta illeggibile o incoerente.
     */
    public boolean contieneVoce(long idPrenotazione) {
        try {
            return analizza(Files.readAllBytes(fileStorico)).contains(idPrenotazione);
        } catch (IOException errore) {
            throw new UncheckedIOException(errore);
        }
    }

    /**
     * @brief Aggiunge una voce preservando la prima registrazione di ciascun ID.
     * @param[in] voce Copia immutabile dei dati da registrare.
     * @pre Il service coordina l'accesso esclusivo allo storico.
     * @throws UncheckedIOException Se la lettura o la pubblicazione fallisce.
     */
    public void salvaVoce(VoceStorico voce) {
        try {
            byte[] originale = Files.readAllBytes(fileStorico);
            if (analizza(originale).contains(voce.getIdPrenotazione())) {
                return;
            }
            byte[] nuova = (riga(voce) + "\r\n").getBytes(StandardCharsets.UTF_8);
            byte[] dati = Arrays.copyOf(originale, Math.addExact(originale.length, nuova.length));
            System.arraycopy(nuova, 0, dati, originale.length, nuova.length);
            pubblica(dati);
        } catch (IOException errore) {
            throw new UncheckedIOException(errore);
        }
    }

    /** @brief Verifica il file temporaneo prima della sostituzione atomica. */
    private void pubblica(byte[] dati) throws IOException {
        Path cartella = Files.createDirectories(fileStorico.getParent());
        Path temporaneo = Files.createTempFile(cartella, "storico-", ".tmp");
        try {
            try (FileOutputStream stream = new FileOutputStream(temporaneo.toFile())) {
                stream.write(dati);
                stream.getFD().sync();
            }
            byte[] riletti = Files.readAllBytes(temporaneo);
            if (!Arrays.equals(dati, riletti)) {
                throw new IOException("Scrittura incompleta dello storico.");
            }
            analizza(riletti);
            Files.move(temporaneo, fileStorico, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaneo);
        }
    }

    /**
     * @brief Controlla struttura e unicità delle registrazioni.
     * @throws UncheckedIOException Se il CSV è assente, illeggibile o incoerente.
     */
    public void verificaIntegrita() {
        try {
            analizza(Files.readAllBytes(fileStorico));
        } catch (IOException errore) {
            throw new UncheckedIOException(errore);
        }
    }

    /** @brief Scrive campi delimitati da virgolette, raddoppiando quelle interne. */
    private static String riga(VoceStorico voce) {
        VoceStorico.DatiAulaStorico aula = voce.getDatiAula();
        VoceStorico.DatiDocenteStorico docente = voce.getDatiDocente();
        VoceStorico.DatiAttivitaStorico attivita = voce.getDatiAttivita();
        VoceStorico.DatiSerieStorico serie = voce.getDatiSerie().orElse(null);
        Object[] campi = {voce.getIdPrenotazione(), voce.getIstanteRegistrazione(),
                aula.getCodice(), aula.getNome(), aula.getEdificio(), aula.getPiano(),
                aula.getCapienza(), docente.getEmail(), docente.getNome(), docente.getCognome(),
                attivita.getTipoAttivita(), attivita.getDenominazioneAttivita(), attivita.getData(),
                attivita.getOraInizio(), attivita.getOraFine(),
                serie == null ? "" : serie.getIdSerie(),
                serie == null ? "" : serie.getGiornoSettimana(),
                serie == null ? "" : serie.getDataInizio(),
                serie == null ? "" : serie.getDataFine(),
                serie == null ? "" : serie.getOraInizio(),
                serie == null ? "" : serie.getOraFine()};
        StringJoiner risultato = new StringJoiner(";");
        for (Object campo : campi) {
            risultato.add("\"" + campo.toString().replace("\"", "\"\"") + "\"");
        }
        return risultato.toString();
    }

    /** @brief Legge il formato CSV prodotto da riga, anche con separatori nei campi. */
    private static Set<Long> analizza(byte[] dati) throws IOException {
        String testo = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(dati)).toString();
        String prefisso = INTESTAZIONE + "\r\n";
        if (!testo.startsWith(prefisso)) {
            throw new IOException("Intestazione dello storico errata.");
        }
        Set<Long> identificativi = new HashSet<>();
        int pos = prefisso.length();
        while (pos < testo.length()) {
            String[] campi = new String[21];
            for (int i = 0; i < campi.length; i++) {
                if (!testo.startsWith("\"", pos)) {
                    throw new IOException("Campo CSV non delimitato.");
                }
                pos++;
                StringBuilder valore = new StringBuilder();
                while (true) {
                    int fine = testo.indexOf('"', pos);
                    if (fine < 0) {
                        throw new IOException("Campo CSV incompleto.");
                    }
                    valore.append(testo, pos, fine);
                    pos = fine + 1;
                    if (!testo.startsWith("\"", pos)) {
                        break;
                    }
                    valore.append('"');
                    pos++;
                }
                campi[i] = valore.toString();
                String separatore = i == campi.length - 1 ? "\r\n" : ";";
                if (!testo.startsWith(separatore, pos)) {
                    throw new IOException("Separatore CSV errato.");
                }
                pos += separatore.length();
            }
            try {
                verificaRiga(campi, identificativi);
            } catch (IllegalArgumentException | DateTimeException errore) {
                throw new IOException("Dati storici non validi.", errore);
            }
        }
        return identificativi;
    }

    private static boolean estremoValido(LocalTime ora) {
        return ora.getHour() >= 8 && ora.getHour() <= 18 && ora.getMinute() == 30
                && ora.getSecond() == 0 && ora.getNano() == 0;
    }

    private static void verificaRiga(String[] c, Set<Long> identificativi) throws IOException {
        long id = Long.parseLong(c[0]);
        LocalDateTime istante = LocalDateTime.parse(c[1]);
        int codice = Integer.parseInt(c[2]);
        int piano = Integer.parseInt(c[5]);
        int capienza = Integer.parseInt(c[6]);
        LocalDate data = LocalDate.parse(c[12]);
        LocalTime inizio = LocalTime.parse(c[13]);
        LocalTime fine = LocalTime.parse(c[14]);
        for (int i = 0; i < 15; i++) {
            if (c[i].trim().isEmpty()) {
                throw new IOException("Campo storico obbligatorio assente.");
            }
        }
        if (id < 1 || !identificativi.add(id) || codice < 1 || piano < 0 || piano > 9
                || capienza < 1 || capienza > 9999 || !fine.isAfter(inizio)
                || !estremoValido(inizio) || !estremoValido(fine)
                || istante.isBefore(data.atTime(inizio))) {
            throw new IOException("Voce storica incoerente o duplicata.");
        }
        if (c[15].isEmpty()) {
            for (int i = 16; i < c.length; i++) {
                if (!c[i].isEmpty()) {
                    throw new IOException("Parametri della serie incompleti.");
                }
            }
        } else {
            int serie = Integer.parseInt(c[15]);
            if (serie < 1 || serie > 999999 || data.getDayOfWeek().getValue() > 5
                    || DayOfWeek.valueOf(c[16]) != data.getDayOfWeek()
                    || data.isBefore(LocalDate.parse(c[17])) || data.isAfter(LocalDate.parse(c[18]))
                    || !inizio.equals(LocalTime.parse(c[19])) || !fine.equals(LocalTime.parse(c[20]))) {
                throw new IOException("Serie incoerente con l'attività.");
            }
        }
    }
}
