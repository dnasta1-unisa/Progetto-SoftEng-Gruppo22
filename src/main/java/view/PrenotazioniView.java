/**
 * @file PrenotazioniView.java
 * @brief Contiene la vista JavaFX per la gestione delle prenotazioni.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package view;

import controller.AuleController;
import controller.DocentiController;
import controller.PrenotazioniController;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.BiConsumer;
import model.dto.*;
import java.util.List;
import java.util.Objects;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static view.MainView.*;

/**
 * @brief Presenta le prenotazioni operative e gestisce i relativi moduli e riepiloghi.
 *
 * @invariant Le operazioni sulle prenotazioni sono inoltrate
 * a PrenotazioniController. I dati dei menu sono richiesti
 * ai controller delle aule e dei docenti.
 */
public class PrenotazioniView {
    private ComboBox<DatiAula> aule;
    private ComboBox<DatiDocente> docenti;
    private Label serie;
    private Button modifica;
    private Button cancella;
    private Button cancellaSerie;
    private BiConsumer<Integer, LocalDate> disponibilita;
    private boolean registrata;
    private static final DateTimeFormatter GIORNO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PrenotazioniController controller;
    private final AuleController auleController;
    private final DocentiController docentiController;
    private Parent root;
    private TableView<DatiPrenotazione> tabellaPrenotazioni;
    private FiltroPrenotazioni filtro;
    private DatiPrenotazione prenotazioneSelezionata;

    /**
     * @brief Crea la vista delle prenotazioni.
     * @param[in] controller Controller delle prenotazioni.
     * @param[in] auleController Controller per consultare le aule.
     * @param[in] docentiController Controller per consultare i docenti.
     * @pre Tutti i controller sono valorizzati.
     */
    public PrenotazioniView(PrenotazioniController controller,
                            AuleController auleController,
                            DocentiController docentiController) {
        this.controller = Objects.requireNonNull(controller);
        this.auleController = Objects.requireNonNull(auleController);
        this.docentiController = Objects.requireNonNull(docentiController);
        filtro = new FiltroPrenotazioni(null, null);
    }

    /**
     * @brief Inizializza il contenitore grafico e i controlli della vista.
     */
    public void inizializza() {
        if (root != null) {
            return;
        }
        aule = elenco("Tutte le aule", AuleView::descrizione);
        docenti = elenco("Tutti i docenti", PrenotazioniView::identita);
        Button cerca = pulsante("Cerca", () -> {
            filtro = new FiltroPrenotazioni(aule.getValue() == null ? null : aule.getValue().getCodice(),
                    docenti.getValue() == null ? null : docenti.getValue().getEmail());
            aggiornaElenco();
        });
        Button azzera = pulsante("Azzera filtri", () -> {
            aule.setValue(null);
            docenti.setValue(null);
            cerca.fire();
        });
        tabellaPrenotazioni = tabella(true);
        serie = new Label();
        modifica = pulsante("Modifica selezionata", () -> moduloPrenotazione(prenotazioneSelezionata,
                prenotazioneSelezionata.getAula().getCodice(), prenotazioneSelezionata.getData()));
        cancella = pulsante("Cancella selezionata", () -> cancella(false));
        cancellaSerie = pulsante("Cancella occorrenze future della serie", () -> cancella(true));
        Button fasce = pulsante("Mostra disponibilità", () -> disponibilita.accept(
                prenotazioneSelezionata.getAula().getCodice(), prenotazioneSelezionata.getData()));
        fasce.disableProperty().bind(tabellaPrenotazioni.getSelectionModel().selectedItemProperty().isNull());
        tabellaPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                (o, prima, dopo) -> mostraDettagli(dopo));
        mostraDettagli(null);
        root = pagina("Consultazione delle prenotazioni",
                new FlowPane(10, 8, new Label("Aula"), aule, new Label("Docente"), docenti),
                new HBox(8, cerca, azzera), new Separator(),
                new Label("Elenco delle prenotazioni non concluse"), tabellaPrenotazioni, serie,
                new FlowPane(8, 8, pulsante("Nuova prenotazione", () -> apriInserimento(null, null)),
                        modifica, cancella, cancellaSerie, fasce));
    }

    /**
     * @brief Restituisce il contenitore grafico della vista.
     * @return Il contenitore grafico inizializzato.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Aggiorna l'elenco delle prenotazioni secondo i filtri correnti.
     */
    public void aggiornaElenco() {
        Esito<List<DatiAula>> esitoAule = auleController.cercaAule(
                new FiltroAule(null, null, null, null, null, null, null, null));
        Esito<List<DatiDocente>> esitoDocenti = docentiController.cercaDocenti(
                new FiltroDocenti(null, null, null));
        if (!riuscito(esitoAule) || !riuscito(esitoDocenti)) {
            mostraMessaggio(!riuscito(esitoAule) ? esitoAule.getMessaggio() : esitoDocenti.getMessaggio());
            return;
        }
        DatiAula scelta = aule.getValue();
        DatiDocente scelto = docenti.getValue();
        aule.getItems().setAll(esitoAule.getValore());
        docenti.getItems().setAll(esitoDocenti.getValore());
        aule.setValue(scelta == null ? null : trovaAula(scelta.getCodice()));
        docenti.setValue(scelto == null ? null : trovaDocente(scelto.getEmail()));
        Integer codice = filtro.getCodiceAula();
        String email = filtro.getEmail();
        filtro = new FiltroPrenotazioni(trovaAula(codice) == null ? null : codice,
                trovaDocente(email) == null ? null : email);
        Esito<List<DatiPrenotazione>> esito = controller.cercaPrenotazioni(filtro);
        if (riuscito(esito)) {
            tabellaPrenotazioni.setPlaceholder(new Label("Nessuna prenotazione trovata."));
            mostraPrenotazioni(esito.getValore());
        } else {
            mostraMessaggio(esito.getMessaggio());
        }
    }

    /**
     * @brief Mostra le prenotazioni non concluse nella tabella.
     * @param[in] prenotazioni Prenotazioni da visualizzare.
     */
    public void mostraPrenotazioni(List<DatiPrenotazione> prenotazioni) {
        DatiPrenotazione precedente = prenotazioneSelezionata;
        tabellaPrenotazioni.getItems().setAll(prenotazioni);
        tabellaPrenotazioni.getSelectionModel().clearSelection();
        if (precedente != null) {
            prenotazioni.stream().filter(p -> p.getIdPrenotazione() == precedente.getIdPrenotazione())
                    .findFirst().ifPresent(p -> tabellaPrenotazioni.getSelectionModel().select(p));
        }
        mostraDettagli(tabellaPrenotazioni.getSelectionModel().getSelectedItem());
    }

    /**
     * @brief Mostra i dettagli della prenotazione selezionata.
     * @param[in] prenotazione Dati della prenotazione da visualizzare.
     */
    public void mostraDettagli(DatiPrenotazione prenotazione) {
        prenotazioneSelezionata = prenotazione;
        Integer id = prenotazione == null ? null : prenotazione.getIdSerie();
        serie.setText(prenotazione == null ? "Selezionare una prenotazione" : id == null
                ? "Prenotazione singola" : String.format(Locale.ROOT, "Serie %06d", id));
        cancellaSerie.setDisable(id == null);
        cancella.setDisable(prenotazione == null);
        modifica.setDisable(prenotazione == null || !prenotazione.getData()
                .atTime(prenotazione.getOraInizio()).isAfter(LocalDateTime.now()));
    }

    /**
     * @brief Apre il modulo di inserimento con i dati precompilati disponibili.
     * @param[in] codiceAula Codice da preselezionare, oppure null se assente.
     * @param[in] data Data da precompilare, oppure null se assente.
     */
    public void apriInserimento(Integer codiceAula, LocalDate data) {
        moduloPrenotazione(null, codiceAula, data);
    }

    /**
     * @brief Mostra il riepilogo di una richiesta di prenotazione.
     * @param[in] riepilogo Dati della richiesta e informazioni sulle occorrenze.
     */
    public void mostraRiepilogo(Riepilogo riepilogo) {
        registrata = false;
        Riepilogo corrente = riepilogo;
        while (dialogo("Riepilogo prenotazione", contenuto(corrente),
                "Conferma prenotazione", () -> true)) {
            Esito<Riepilogo> esito = controller.confermaPrenotazione(corrente);
            mostraMessaggio(esito.getMessaggio());
            if (esito.getStato() != Esito.Stato.RICONFERMA) {
                registrata = riuscito(esito);
                return;
            }
            corrente = esito.getValore();
        }
    }

    /**
     * @brief Mostra il piano di cancellazione da sottoporre a conferma.
     * @param[in] piano Piano con le prenotazioni interessate.
     */
    public void mostraPianoCancellazione(PianoCancellazione piano) {
        Selezione s = piano.getSelezione();
        String titolo = s.getIdSerie() == null ? "Cancellare la prenotazione selezionata?"
                : String.format(Locale.ROOT, "Serie %06d dal %s", s.getIdSerie(), GIORNO.format(s.getDataDa()));
        if (confermaPiano(titolo, piano)) {
            Esito<Void> esito = controller.confermaCancellazione(piano);
            mostraMessaggio(esito.getMessaggio());
            aggiornaElenco();
        }
    }

    /**
     * @brief Mostra un messaggio al segretario.
     * @param[in] messaggio Testo da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        avviso(messaggio);
    }

    /** @brief Collega la consultazione delle fasce condivisa con AuleView. */
    void impostaDisponibilita(BiConsumer<Integer, LocalDate> azione) {
        disponibilita = Objects.requireNonNull(azione);
    }

    /** @brief Distingue i docenti omonimi tramite e-mail. */
    private static String identita(DatiDocente docente) {
        return nominativo(docente) + " · " + docente.getEmail();
    }

    /** @brief Individua l'aula dal codice nelle anagrafiche aggiornate. */
    private DatiAula trovaAula(Integer codice) {
        return aule.getItems().stream().filter(a -> a.getCodice().equals(codice))
                .findFirst().orElse(null);
    }

    /** @brief Individua il docente dall'e-mail nelle anagrafiche aggiornate. */
    private DatiDocente trovaDocente(String email) {
        return docenti.getItems().stream().filter(d -> d.getEmail().equals(email))
                .findFirst().orElse(null);
    }

    /** @brief Presenta la richiesta o le sole modifiche consentite sulla singola occorrenza. */
    private void moduloPrenotazione(DatiPrenotazione p, Integer codice, LocalDate data) {
        if (aule.getItems().isEmpty() || docenti.getItems().isEmpty()) {
            mostraMessaggio("Registrare almeno un'aula e un docente.");
            return;
        }
        ComboBox<DatiAula> aula = elenco("Seleziona aula", AuleView::descrizione);
        aula.getItems().setAll(aule.getItems());
        aula.setValue(trovaAula(codice));
        ComboBox<DatiDocente> docente = elenco("Seleziona docente", PrenotazioniView::identita);
        docente.getItems().setAll(docenti.getItems());
        ComboBox<String> tipo = new ComboBox<>();
        tipo.getItems().addAll("Lezione", "Seminario", "Esame", "Altro");
        TextField nome = new TextField();
        DatePicker inizio = calendario(data);
        Spinner<LocalTime> da = orario(8, 17);
        Spinner<LocalTime> a = orario(9, 18);
        CheckBox ripeti = new CheckBox("Ricorrenza settimanale");
        ComboBox<DayOfWeek> giorno = elenco("Seleziona giorno",
                g -> g.getDisplayName(TextStyle.FULL, Locale.ITALIAN));
        giorno.getItems().addAll(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        DatePicker fine = calendario(null);
        giorno.disableProperty().bind(ripeti.selectedProperty().not());
        fine.disableProperty().bind(ripeti.selectedProperty().not());
        GridPane campi = modulo(new String[]{"Aula", "Docente", "Tipo di attività", "Denominazione",
                "Data / inizio periodo", "Ora di inizio", "Ora di fine"},
                aula, docente, tipo, nome, inizio, da, a);
        if (p == null) {
            campi.add(ripeti, 1, 7);
            campi.addRow(8, new Label("Giorno della settimana"), giorno);
            campi.addRow(9, new Label("Data di fine periodo"), fine);
        } else {
            docente.setValue(trovaDocente(p.getDocente().getEmail()));
            tipo.setValue(p.getTipoAttivita());
            nome.setText(p.getDenominazioneAttivita());
            da.getValueFactory().setValue(p.getOraInizio());
            a.getValueFactory().setValue(p.getOraFine());
            docente.setDisable(true);
            inizio.setDisable(true);
            da.setDisable(true);
            a.setDisable(true);
            campi.add(new Label(serie.getText()), 1, 7);
        }
        boolean salvata = dialogo(p == null ? "Nuova prenotazione" : "Modifica prenotazione",
                campi, p == null ? "Verifica e mostra riepilogo" : "Salva modifiche", () -> {
            if (aula.getValue() == null || docente.getValue() == null || tipo.getValue() == null
                    || nome.getText().trim().isEmpty() || inizio.getValue() == null) {
                mostraMessaggio("Completare i dati della prenotazione.");
                return false;
            }
            int id = aula.getValue().getCodice();
            String attivita = nome.getText().trim();
            if (p != null) {
                Esito<Void> esito = controller.modificaPrenotazione(p.getIdPrenotazione(),
                        new ModificaPrenotazione(id, tipo.getValue(), attivita));
                mostraMessaggio(esito.getMessaggio());
                return riuscito(esito);
            }
            if (!a.getValue().isAfter(da.getValue())) {
                mostraMessaggio("L'ora di fine deve seguire quella di inizio.");
                return false;
            }
            boolean ricorrente = ripeti.isSelected();
            if (ricorrente && (giorno.getValue() == null || fine.getValue() == null
                    || fine.getValue().isBefore(inizio.getValue()))) {
                mostraMessaggio("Controllare il giorno settimanale e la data di fine periodo.");
                return false;
            }
            Richiesta richiesta = new Richiesta(id, docente.getValue().getEmail(),
                    tipo.getValue(), attivita, inizio.getValue(), da.getValue(), a.getValue(),
                    ricorrente, ricorrente ? giorno.getValue() : null, ricorrente ? fine.getValue() : null);
            Esito<Riepilogo> esito = controller.verificaRichiesta(richiesta);
            if (!riuscito(esito)) {
                mostraMessaggio(esito.getMessaggio());
                return false;
            }
            mostraRiepilogo(esito.getValore());
            return registrata;
        });
        if (salvata) {
            aggiornaElenco();
        }
    }

    /** @brief Separa le date ammesse dalle esclusioni e dai relativi motivi. */
    private VBox contenuto(Riepilogo riepilogo) {
        Richiesta r = riepilogo.getRichiesta();
        String periodo = GIORNO.format(r.getDataInizio());
        if (r.isRicorrente()) {
            periodo += " – " + GIORNO.format(r.getDataFine()) + " · "
                    + r.getGiornoSettimana().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
        }
        ListView<String> ammesse = new ListView<>();
        ListView<String> escluse = new ListView<>();
        ammesse.setPrefSize(220, 160);
        escluse.setPrefSize(410, 160);
        ammesse.setPlaceholder(new Label("Nessuna data"));
        escluse.setPlaceholder(new Label("Nessuna esclusione"));
        riepilogo.getDateAmmissibili().forEach(d -> ammesse.getItems().add(GIORNO.format(d)));
        riepilogo.getDateEscluse().forEach((d, motivo) ->
                escluse.getItems().add(GIORNO.format(d) + " · " + motivo));
        int n = ammesse.getItems().size();
        int m = escluse.getItems().size();
        return new VBox(10, new Label(AuleView.descrizione(trovaAula(r.getCodiceAula()))),
                new Label(identita(trovaDocente(r.getEmail()))),
                new Label(r.getTipoAttivita() + " · " + r.getDenominazioneAttivita()),
                new Label(periodo + " · " + r.getOraInizio() + " – " + r.getOraFine()),
                new HBox(10, new VBox(5, new Label("Registrabili (" + n + ")"), ammesse),
                        new VBox(5, new Label("Escluse (" + m + ")"), escluse)),
                new Label("Verranno registrate " + n + " occorrenze su " + (n + m) + "."));
    }

    /** @brief Distingue l'occorrenza singola dalla serie a partire da una data. */
    private void cancella(boolean interaSerie) {
        DatiPrenotazione p = prenotazioneSelezionata;
        Selezione selezione;
        if (interaSerie) {
            DatePicker da = calendario(p.getData());
            if (!dialogo("Cancella occorrenze future", modulo(new String[]{"A partire dal"}, da),
                    "Mostra riepilogo", () -> da.getValue() != null)) {
                return;
            }
            selezione = new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA,
                    null, null, null, p.getIdSerie(), da.getValue());
        } else {
            selezione = new Selezione(Selezione.TipoSelezione.PRENOTAZIONE,
                    null, null, p.getIdPrenotazione(), null, null);
        }
        Esito<PianoCancellazione> esito = controller.preparaCancellazione(selezione);
        if (riuscito(esito)) {
            mostraPianoCancellazione(esito.getValore());
        } else {
            mostraMessaggio(esito.getMessaggio());
        }
    }
}
