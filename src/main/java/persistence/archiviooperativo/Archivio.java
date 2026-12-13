/**
 * @file Archivio.java
 * @brief Contiene lo stato operativo dell'applicazione.
 *
 * @author Gruppo 22
 * @date 2026-12-11
 * @version 0.1
 */
package persistence.archiviooperativo;

import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import model.domain.prenotazioni.SeriePrenotazioni;
import model.dto.DatiAula;
import model.dto.DatiDocente;
import model.dto.ModificaPrenotazione;
import model.dto.Selezione;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Raccoglie le entità operative e i contatori degli identificativi.
 *
 * @invariant Ogni chiave delle mappe corrisponde all'identificativo
 * dell'entità associata, oppure all'e-mail istituzionale per i docenti.
 * @invariant Ogni prenotazione operativa fa riferimento alle entità
 * registrate nell'archivio, inclusa l'eventuale serie.
 * @invariant I contatori mantengono la progressione degli identificativi
 * anche dopo il ripristino dello stato salvato.
 * @invariant Il prossimo ID serie è compreso tra 1 e 1000000 inclusi.
 * Il valore 1000000 indica che tutti i codici assegnabili sono esauriti.
 */
public class Archivio {

    private static final int PRIMO_ID_SERIE = 1;
    private static final int ULTIMO_ID_SERIE = 999999;

    private Map<Integer, Aula> aule;
    private Map<String, Docente> docenti;
    private Map<Long, Prenotazione> prenotazioni;
    private Map<Integer, SeriePrenotazioni> serie;
    private int prossimoCodiceAula;
    private long prossimoIdPrenotazione;
    private int prossimoIdSerie;

    /**
     * @brief Inizializza un archivio operativo vuoto e i relativi contatori.
     */
    public Archivio() {
        aule = new HashMap<>();
        docenti = new HashMap<>();
        prenotazioni = new HashMap<>();
        serie = new HashMap<>();
        prossimoCodiceAula = 1;
        prossimoIdPrenotazione = 1L;
        prossimoIdSerie = PRIMO_ID_SERIE;
    }

    /**
     * @brief Ricostruisce un archivio operativo a partire dai dati deserializzati.
     *
     * Acquisisce copie delle quattro mappe, preservando i riferimenti tra
     * le entità, ripristina i contatori e verifica l'integrità strutturale.
     *
     * @param[in] aule Aule indicizzate per codice.
     * @param[in] docenti Docenti indicizzati per e-mail istituzionale.
     * @param[in] prenotazioni Prenotazioni indicizzate per identificativo.
     * @param[in] serie Serie ricorrenti indicizzate per identificativo.
     * @param[in] contatori Prossimi identificativi da assegnare.
     */
    Archivio(Map<Integer, Aula> aule,
             Map<String, Docente> docenti,
             Map<Long, Prenotazione> prenotazioni,
             Map<Integer, SeriePrenotazioni> serie,
             Contatori contatori) {
        this.aule = new HashMap<>(aule);
        this.docenti = new HashMap<>(docenti);
        this.prenotazioni = new HashMap<>(prenotazioni);
        this.serie = new HashMap<>(serie);
        prossimoCodiceAula = contatori.getProssimoCodiceAula();
        prossimoIdPrenotazione = contatori.getProssimoIdPrenotazione();
        prossimoIdSerie = contatori.getProssimoIdSerie();
        controllaStato();
    }

    /**
     * @brief Restituisce le aule registrate.
     * @return L'elenco delle aule, non modificabile strutturalmente.
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(new ArrayList<>(aule.values()));
    }

    /**
     * @brief Restituisce i docenti registrati.
     * @return L'elenco dei docenti, non modificabile strutturalmente.
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(new ArrayList<>(docenti.values()));
    }

    /**
     * @brief Restituisce le prenotazioni operative.
     * @return L'elenco delle prenotazioni, non modificabile strutturalmente.
     */
    public List<Prenotazione> getPrenotazioni() {
        return Collections.unmodifiableList(new ArrayList<>(prenotazioni.values()));
    }

    /**
     * @brief Restituisce le serie ricorrenti presenti nell'archivio.
     * @return L'elenco delle serie, non modificabile strutturalmente.
     */
    public List<SeriePrenotazioni> getSerie() {
        return Collections.unmodifiableList(new ArrayList<>(serie.values()));
    }

    /**
     * @brief Cerca un'aula per codice.
     * @param[in] codice Codice identificativo dell'aula.
     * @return L'aula corrispondente, se presente.
     */
    public Optional<Aula> trovaAula(int codice) {
        return Optional.ofNullable(aule.get(codice));
    }

    /**
     * @brief Cerca un docente per e-mail istituzionale.
     * @param[in] email Indirizzo e-mail istituzionale del docente.
     * @return Il docente corrispondente, se presente.
     */
    public Optional<Docente> trovaDocente(String email) {
        return Optional.ofNullable(docenti.get(email));
    }

    /**
     * @brief Cerca una prenotazione per identificativo.
     * @param[in] idPrenotazione Identificativo interno della prenotazione.
     * @return La prenotazione corrispondente, se presente.
     */
    public Optional<Prenotazione> trovaPrenotazione(long idPrenotazione) {
        return Optional.ofNullable(prenotazioni.get(idPrenotazione));
    }

    /**
     * @brief Cerca una serie ricorrente per codice.
     * @param[in] idSerie Codice identificativo della serie.
     * @return La serie corrispondente, se presente.
     */
    public Optional<SeriePrenotazioni> trovaSerie(int idSerie) {
        return Optional.ofNullable(serie.get(idSerie));
    }

    /**
     * @brief Assegna il successivo codice progressivo per un'aula.
     * @return Il codice assegnato.
     * @throws ArithmeticException Se il contatore non può più avanzare.
     */
    public int assegnaCodiceAula() {
        int codice = prossimoCodiceAula;
        prossimoCodiceAula = Math.incrementExact(codice);
        return codice;
    }

    /**
     * @brief Assegna il successivo identificativo interno per una prenotazione.
     * @return L'identificativo assegnato.
     * @throws ArithmeticException Se il contatore non può più avanzare.
     */
    public long assegnaIdPrenotazione() {
        long id = prossimoIdPrenotazione;
        prossimoIdPrenotazione = Math.incrementExact(id);
        return id;
    }

    /**
     * @brief Assegna il successivo codice di serie senza riutilizzare i precedenti.
     * @return Il codice numerico assegnato, da 1 a 999999 inclusi.
     * Il codice 1 corrisponde alla rappresentazione 000001 nella GUI.
     * @throws IllegalStateException Se i codici di serie sono esauriti.
     */
    public int assegnaIdSerie() {
        if (prossimoIdSerie > ULTIMO_ID_SERIE) {
            throw new IllegalStateException("Codici di serie esauriti.");
        }
        return prossimoIdSerie++;
    }

    /**
     * @brief Applica una variazione coordinata allo stato operativo.
     * @param[in] variazione Inserimenti, modifiche o rimozioni da applicare.
     * @pre La variazione è stata preparata dal service con i dati obbligatori.
     * @post In caso di successo, le associazioni restano coerenti.
     * @post In caso di errore, lo stato precedente è preservato.
     */
    public void applica(Variazione variazione) {
        switch (variazione.getTipo()) {
            case INSERISCI_AULA:
                Aula aula = ((Variazione.InserisciAula) variazione).getAula();
                verificaIdAssegnato(aula.getCodice(), prossimoCodiceAula);
                if (aule.putIfAbsent(aula.getCodice(), aula) != null) {
                    throw new IllegalArgumentException("Codice aula già presente.");
                }
                break;
            case INSERISCI_DOCENTE:
                Docente docente = ((Variazione.InserisciDocente) variazione).getDocente();
                if (docenti.putIfAbsent(docente.getEmail(), docente) != null) {
                    throw new IllegalArgumentException("E-mail già presente.");
                }
                break;
            case AGGIORNA_AULA:
                aggiornaAula((Variazione.AggiornaAula) variazione);
                break;
            case AGGIORNA_DOCENTE:
                aggiornaDocente((Variazione.AggiornaDocente) variazione);
                break;
            case INSERISCI_PRENOTAZIONI:
                inserisciPrenotazioni((Variazione.InserisciPrenotazioni) variazione);
                break;
            case MODIFICA_PRENOTAZIONE:
                modificaPrenotazione((Variazione.ModificaPrenotazione) variazione);
                break;
            case RIMUOVI_PRENOTAZIONI:
                Set<Long> id = verificaRimozioni(
                        ((Variazione.RimuoviPrenotazioni) variazione).getIdPrenotazioni());
                prenotazioni.keySet().removeAll(id);
                break;
            case ELIMINA_ANAGRAFICA:
                eliminaAnagrafica((Variazione.EliminaAnagrafica) variazione);
                break;
            case RIPRISTINA_PRENOTAZIONI:
                List<Prenotazione> rimosse =
                        ((Variazione.RipristinaPrenotazioni) variazione).getPrenotazioni();
                Map<Long, Prenotazione> recuperate = preparaInserimento(rimosse);
                verificaDateDiSerie(prenotazioni.values(), recuperate.values());
                for (Prenotazione p : recuperate.values()) {
                    verificaSerieRegistrata(p);
                }
                prenotazioni.putAll(recuperate);
                break;
            default:
                throw new IllegalArgumentException("Tipo di variazione non previsto.");
        }
    }

    /**
     * @brief Restituisce lo stato dei contatori da conservare.
     * @return Una copia dei contatori, incluso il valore 1000000 se i codici serie sono esauriti.
     */
    public Contatori getContatori() {
        return new Contatori(prossimoCodiceAula, prossimoIdPrenotazione, prossimoIdSerie);
    }

    /**
     * @brief Verifica gli identificativi e i riferimenti tra le entità.
     *
     * Segnala eventuali incoerenze rilevate nello stato operativo.
     */
    public void verificaIntegrita() {
        controllaStato();
    }

    /**
     * @brief Ripristina lo stato operativo e i contatori.
     * @param[in] stato Archivio da cui acquisire lo stato.
     * @pre Lo stato ricevuto è stato validato.
     * @post Lo stato in uso corrisponde allo stato ricevuto.
     */
    public void ripristina(Archivio stato) {
        Archivio copia = new Archivio(stato.aule, stato.docenti, stato.prenotazioni,
                stato.serie, stato.getContatori());
        aule = copia.aule;
        docenti = copia.docenti;
        prenotazioni = copia.prenotazioni;
        serie = copia.serie;
        prossimoCodiceAula = copia.prossimoCodiceAula;
        prossimoIdPrenotazione = copia.prossimoIdPrenotazione;
        prossimoIdSerie = copia.prossimoIdSerie;
    }

    /** @brief Applica i dati alla stessa aula già referenziata dalle prenotazioni. */
    private void aggiornaAula(Variazione.AggiornaAula modifica) {
        Aula aula = richiedi(aule, modifica.getCodice());
        DatiAula dati = modifica.getDati();
        if (!Integer.valueOf(aula.getCodice()).equals(dati.getCodice())) {
            throw new IllegalArgumentException("Codice aula incoerente con la modifica.");
        }
        aula.aggiorna(dati.getNome(), dati.getEdificio(), dati.getPiano(), dati.getCapienza());
    }

    /** @brief Aggiorna il nominativo preservando l'identità del docente. */
    private void aggiornaDocente(Variazione.AggiornaDocente modifica) {
        Docente docente = richiedi(docenti, modifica.getEmail());
        DatiDocente dati = modifica.getDati();
        if (!docente.getEmail().equals(dati.getEmail())) {
            throw new IllegalArgumentException("E-mail incoerente con la modifica.");
        }
        docente.aggiorna(dati.getNome(), dati.getCognome());
    }

    /** @brief Aggiorna la prenotazione utilizzando l'aula registrata. */
    private void modificaPrenotazione(Variazione.ModificaPrenotazione modifica) {
        Prenotazione p = richiedi(prenotazioni, modifica.getIdPrenotazione());
        ModificaPrenotazione dati = modifica.getDati();
        Aula aula = richiedi(aule, dati.getCodiceAula());
        p.aggiorna(aula, dati.getTipoAttivita(), dati.getDenominazioneAttivita(),
                modifica.getIstante());
    }

    /** @brief Valida il gruppo completo prima di inserire la serie e le occorrenze. */
    private void inserisciPrenotazioni(Variazione.InserisciPrenotazioni inserimento) {
        List<Prenotazione> gruppo = inserimento.getPrenotazioni();
        SeriePrenotazioni nuovaSerie = inserimento.getSerie();
        if (gruppo.isEmpty() || (nuovaSerie == null && gruppo.size() != 1)) {
            throw new IllegalArgumentException("Numero di prenotazioni incoerente.");
        }
        Map<Long, Prenotazione> nuove = preparaInserimento(gruppo);
        Prenotazione prima = gruppo.get(0);
        Set<LocalDate> date = new HashSet<>();
        for (Prenotazione p : gruppo) {
            if (p.getSerie().orElse(null) != nuovaSerie || !date.add(p.getData())
                    || p.getAula() != prima.getAula() || p.getDocente() != prima.getDocente()
                    || !p.getTipoAttivita().equals(prima.getTipoAttivita())
                    || !p.getDenominazioneAttivita().equals(prima.getDenominazioneAttivita())) {
                throw new IllegalArgumentException("Occorrenze iniziali incoerenti.");
            }
        }
        if (nuovaSerie != null) {
            int id = nuovaSerie.getIdSerie();
            verificaIdAssegnato(id, prossimoIdSerie);
            if (serie.putIfAbsent(id, nuovaSerie) != null) {
                throw new IllegalArgumentException("Codice serie già presente.");
            }
        }
        prenotazioni.putAll(nuove);
    }

    /** @brief Prepara le nuove associazioni in una mappa temporanea. */
    private Map<Long, Prenotazione> preparaInserimento(List<Prenotazione> gruppo) {
        Map<Long, Prenotazione> nuove = new HashMap<>();
        for (Prenotazione p : gruppo) {
            long id = p.getIdPrenotazione();
            verificaIdAssegnato(id, prossimoIdPrenotazione);
            verificaRiferimenti(p);
            if (prenotazioni.containsKey(id) || nuove.put(id, p) != null) {
                throw new IllegalArgumentException("Identificativo di prenotazione duplicato.");
            }
        }
        return nuove;
    }

    /** @brief Verifica l'esistenza e l'unicità degli identificativi da rimuovere. */
    private Set<Long> verificaRimozioni(List<Long> identificativi) {
        Set<Long> id = new HashSet<>(identificativi);
        if (id.size() != identificativi.size() || !prenotazioni.keySet().containsAll(id)) {
            throw new IllegalArgumentException("Rimozione con identificativi duplicati o assenti.");
        }
        return id;
    }

    /** @brief Rimuove l'anagrafica solo se il piano comprende esattamente i suoi riferimenti. */
    private void eliminaAnagrafica(Variazione.EliminaAnagrafica eliminazione) {
        Selezione selezione = eliminazione.getSelezione();
        Set<Long> id = verificaRimozioni(eliminazione.getIdPrenotazioni());
        Aula aula = null;
        Docente docente = null;
        switch (selezione.getTipo()) {
            case AULA:
                aula = richiedi(aule, selezione.getCodiceAula());
                break;
            case DOCENTE:
                docente = richiedi(docenti, selezione.getEmail());
                break;
            default:
                throw new IllegalArgumentException("Selezionare un'aula o un docente.");
        }
        for (Prenotazione p : prenotazioni.values()) {
            boolean associata = p.getAula() == aula || p.getDocente() == docente;
            if (associata != id.contains(p.getIdPrenotazione())) {
                throw new IllegalArgumentException("Elenco delle prenotazioni associate incoerente.");
            }
        }
        prenotazioni.keySet().removeAll(id);
        if (aula != null) {
            aule.remove(selezione.getCodiceAula());
        } else {
            docenti.remove(selezione.getEmail());
        }
    }

    /** @brief Verifica chiavi, riferimenti canonici e progressione dei contatori operativi. */
    private void controllaStato() {
        if (prossimoCodiceAula < 1 || prossimoIdPrenotazione < 1
                || prossimoIdSerie < PRIMO_ID_SERIE || prossimoIdSerie > ULTIMO_ID_SERIE + 1) {
            throw new IllegalArgumentException("Contatori operativi non validi.");
        }
        for (Map.Entry<Integer, Aula> voce : aule.entrySet()) {
            int codice = voce.getValue().getCodice();
            verificaChiave(voce.getKey(), codice);
            verificaIdAssegnato(codice, prossimoCodiceAula);
        }
        for (Map.Entry<String, Docente> voce : docenti.entrySet()) {
            verificaChiave(voce.getKey(), voce.getValue().getEmail());
        }
        for (Map.Entry<Integer, SeriePrenotazioni> voce : serie.entrySet()) {
            int id = voce.getValue().getIdSerie();
            verificaChiave(voce.getKey(), id);
            if (id < PRIMO_ID_SERIE) {
                throw new IllegalArgumentException("Codice serie non valido.");
            }
            verificaIdAssegnato(id, prossimoIdSerie);
        }
        verificaDateDiSerie(prenotazioni.values(), Collections.emptyList());
        for (Map.Entry<Long, Prenotazione> voce : prenotazioni.entrySet()) {
            Prenotazione p = voce.getValue();
            verificaChiave(voce.getKey(), p.getIdPrenotazione());
            verificaIdAssegnato(p.getIdPrenotazione(), prossimoIdPrenotazione);
            verificaRiferimenti(p);
            verificaSerieRegistrata(p);
        }
    }

    /** @brief Verifica le anagrafiche e i parametri temporali dell'eventuale serie. */
    private void verificaRiferimenti(Prenotazione p) {
        if (aule.get(p.getAula().getCodice()) != p.getAula()
                || docenti.get(p.getDocente().getEmail()) != p.getDocente()) {
            throw new IllegalArgumentException("Anagrafiche estranee all'archivio.");
        }
        SeriePrenotazioni s = p.getSerie().orElse(null);
        if (s != null && (p.getData().isBefore(s.getDataInizio())
                || p.getData().isAfter(s.getDataFine())
                || p.getData().getDayOfWeek() != s.getGiornoSettimana()
                || !p.getOraInizio().equals(s.getOraInizio())
                || !p.getOraFine().equals(s.getOraFine()))) {
            throw new IllegalArgumentException("Prenotazione incompatibile con la serie.");
        }
    }

    /** @brief Verifica l'identità della serie nelle prenotazioni già operative o ripristinate. */
    private void verificaSerieRegistrata(Prenotazione p) {
        SeriePrenotazioni s = p.getSerie().orElse(null);
        if (s != null && serie.get(s.getIdSerie()) != s) {
            throw new IllegalArgumentException("Serie estranea all'archivio.");
        }
    }

    /** @brief Esclude due occorrenze della stessa serie nella medesima data. */
    private static void verificaDateDiSerie(Collection<Prenotazione> presenti,
                                            Collection<Prenotazione> recuperate) {
        Map<Integer, Set<LocalDate>> date = new HashMap<>();
        for (Prenotazione p : presenti) {
            registraData(date, p);
        }
        for (Prenotazione p : recuperate) {
            registraData(date, p);
        }
    }

    private static void registraData(Map<Integer, Set<LocalDate>> date, Prenotazione p) {
        SeriePrenotazioni s = p.getSerie().orElse(null);
        if (s != null && !date.computeIfAbsent(s.getIdSerie(), id -> new HashSet<>()).add(p.getData())) {
            throw new IllegalArgumentException("Data duplicata nella stessa serie.");
        }
    }

    private static void verificaIdAssegnato(long id, long prossimo) {
        if (id < 1 || id >= prossimo) {
            throw new IllegalArgumentException("Identificativo incompatibile con il contatore.");
        }
    }

    private static void verificaChiave(Object chiave, Object identificativo) {
        if (chiave == null || !chiave.equals(identificativo)) {
            throw new IllegalArgumentException("La chiave non corrisponde all'entità.");
        }
    }

    private static <K, T> T richiedi(Map<K, T> mappa, K chiave) {
        T valore = mappa.get(chiave);
        if (valore == null) {
            throw new IllegalArgumentException("Entità assente dall'archivio: " + chiave);
        }
        return valore;
    }
}
