/**
 * @file MainView.java
 * @brief Contiene la finestra principale dell'applicazione JavaFX.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package view;

import controller.ArchivioController;
import model.dto.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

/**
 * @brief Coordina la navigazione e le interazioni globali dell'applicazione.
 *
 * @invariant Le richieste globali sono inoltrate ad ArchivioController.
 * @invariant Il temporizzatore viene attivato dopo il corretto avvio
 * dell'applicazione e interrotto alla chiusura.
 */
public class MainView {
    private Button salva;
    private Label stato;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Stage stage;
    private final ArchivioController controller;
    private TabPane schede;
    private final AuleView auleView;
    private final DocentiView docentiView;
    private final PrenotazioniView prenotazioniView;
    private Timeline temporizzatore;
    private boolean operazioneInCorso;

    /**
     * @brief Crea la finestra principale con le viste e il controller globale.
     * @param[in] stage Finestra principale dell'applicazione.
     * @param[in] controller Controller delle operazioni globali.
     * @param[in] auleView Vista delle aule.
     * @param[in] docentiView Vista dei docenti.
     * @param[in] prenotazioniView Vista delle prenotazioni.
     * @pre La finestra, il controller e le viste sono valorizzati.
     */
    public MainView(Stage stage, ArchivioController controller,
                    AuleView auleView, DocentiView docentiView,
                    PrenotazioniView prenotazioniView) {
        this.stage = Objects.requireNonNull(stage);
        this.controller = Objects.requireNonNull(controller);
        this.auleView = Objects.requireNonNull(auleView);
        this.docentiView = Objects.requireNonNull(docentiView);
        this.prenotazioniView = Objects.requireNonNull(prenotazioniView);
    }

    /**
     * @brief Inizializza le schede, la navigazione e i comandi globali.
     */
    public void inizializza() {
        if (schede != null) {
            return;
        }
        auleView.inizializza();
        docentiView.inizializza();
        prenotazioniView.inizializza();
        auleView.impostaAperturaPrenotazione(this::apriPrenotazione);
        prenotazioniView.impostaDisponibilita(auleView::apriDisponibilita);
        schede = new TabPane(new Tab("Aule", auleView.getRoot()),
                new Tab("Docenti", docentiView.getRoot()),
                new Tab("Prenotazioni", prenotazioniView.getRoot()));
        schede.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        schede.setDisable(true);
        schede.getSelectionModel().selectedIndexProperty().addListener(
                (obs, prima, dopo) -> aggiornaScheda());

        salva = pulsante("Salva archivio", () -> mostraMessaggio(controller.salva().getMessaggio()));
        salva.setDisable(true);
        stato = new Label();
        stato.setWrapText(true);
        HBox barra = new HBox(12, salva, pulsante("Esci", this::chiudi), stato);
        barra.setPadding(new Insets(12));
        BorderPane finestra = new BorderPane(schede);
        finestra.setBottom(barra);
        finestra.setStyle("-fx-font-size: 13px; -fx-accent: #186786; -fx-base: #f1f5f8;");
        stage.setTitle("Prenotazione aule universitarie");
        stage.setScene(new Scene(finestra, 1100, 720));
        stage.setOnCloseRequest(evento -> {
            evento.consume();
            chiudi();
        });
        temporizzatore = new Timeline(new KeyFrame(Duration.minutes(1), evento -> aggiornaCiclo()));
        temporizzatore.setCycleCount(Timeline.INDEFINITE);
        stage.setOnHidden(evento -> temporizzatore.stop());
    }

    /**
     * @brief Richiede l'avvio e attiva la finestra e il temporizzatore
     * dopo la corretta inizializzazione dell'applicazione.
     */
    public void avvia() {
        inizializza();
        if (!schede.isDisabled()) {
            return;
        }
        Esito<Void> esito = controller.avvia();
        stage.show();
        if (!riuscito(esito)) {
            stato.setText("Archivio non disponibile. Ripristinare un archivio valido.");
            mostraMessaggio(esito.getMessaggio());
            return;
        }
        schede.setDisable(false);
        salva.setDisable(false);
        aggiornaScheda();
        temporizzatore.play();
    }

    /**
     * @brief Apre la scheda delle prenotazioni con aula e data precompilate.
     * @param[in] codiceAula Codice identificativo dell'aula selezionata.
     * @param[in] data Data selezionata per la prenotazione.
     */
    public void apriPrenotazione(int codiceAula, LocalDate data) {
        schede.getSelectionModel().select(2);
        prenotazioniView.apriInserimento(codiceAula, data);
    }

    /**
     * @brief Mostra un messaggio relativo alle operazioni globali.
     * @param[in] messaggio Testo da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        avviso(messaggio);
    }

    /** @brief Rilegge i dati della scheda attiva. */
    private void aggiornaScheda() {
        if (schede.isDisabled()) {
            return;
        }
        switch (schede.getSelectionModel().getSelectedIndex()) {
            case 0: auleView.aggiornaElenco(); break;
            case 1: docentiView.aggiornaElenco(); break;
            case 2: prenotazioniView.aggiornaElenco(); break;
            default: break;
        }
    }

    /** @brief Aggiorna lo storico anche in background e ricarica solo la scheda in primo piano. */
    private void aggiornaCiclo() {
        if (operazioneInCorso) {
            return;
        }
        operazioneInCorso = true;
        try {
            Esito<Void> esito = controller.aggiornaCicloVita();
            stato.setText(riuscito(esito) ? "" : esito.getMessaggio());
            if (stage.isFocused()) {
                aggiornaScheda();
            }
        } finally {
            operazioneInCorso = false;
        }
    }

    /** @brief Sottopone anche la chiusura di sistema al controller. */
    private void chiudi() {
        if (operazioneInCorso) {
            return;
        }
        operazioneInCorso = true;
        try {
            Esito<Void> esito = controller.richiediChiusura();
            if (riuscito(esito)) {
                stage.hide();
            } else {
                mostraMessaggio(esito.getMessaggio());
            }
        } finally {
            operazioneInCorso = false;
        }
    }

    /** @brief Riconosce un esito definitivo positivo. */
    static boolean riuscito(Esito<?> esito) {
        return esito.getStato() == Esito.Stato.SUCCESSO;
    }

    /** @brief Mostra il testo restituito dal controller. */
    static void avviso(String testo) {
        Alert dialogo = new Alert(Alert.AlertType.INFORMATION, testo, ButtonType.OK);
        dialogo.setTitle("Prenotazione aule universitarie");
        dialogo.setHeaderText(null);
        dialogo.showAndWait();
    }

    /** @brief Collega un comando all'azione della vista. */
    static Button pulsante(String testo, Runnable azione) {
        Button b = new Button(testo);
        b.setOnAction(e -> azione.run());
        return b;
    }

    /** @brief Crea una sezione scorrevole con titolo e contenuto. */
    static ScrollPane pagina(String titolo, Node... elementi) {
        Label intestazione = new Label(titolo);
        intestazione.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #164463;");
        VBox corpo = new VBox(10, intestazione);
        corpo.setPadding(new Insets(16));
        corpo.getChildren().addAll(elementi);
        ScrollPane pannello = new ScrollPane(corpo);
        pannello.setFitToWidth(true);
        pannello.setFitToHeight(true);
        return pannello;
    }

    /** @brief Dispone i campi con le rispettive etichette. */
    static GridPane modulo(String[] nomi, Node... campi) {
        GridPane griglia = new GridPane();
        griglia.setHgap(12);
        griglia.setVgap(7);
        for (int i = 0; i < campi.length; i++) {
            Label nome = new Label(nomi[i]);
            nome.setLabelFor(campi[i]);
            griglia.addRow(i, nome, campi[i]);
        }
        return griglia;
    }

    /** @brief Mantiene aperto il modulo quando la verifica fallisce. */
    static boolean dialogo(String titolo, Node contenuto, String azione, BooleanSupplier verifica) {
        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle(titolo);
        ButtonType conferma = new ButtonType(azione, ButtonBar.ButtonData.OK_DONE);
        DialogPane pannello = finestra.getDialogPane();
        pannello.setContent(contenuto);
        pannello.getButtonTypes().addAll(conferma, ButtonType.CANCEL);
        ((Button) pannello.lookupButton(ButtonType.CANCEL)).setText("Annulla");
        pannello.lookupButton(conferma).addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            try {
                if (!verifica.getAsBoolean()) {
                    e.consume();
                }
            } catch (NumberFormatException errore) {
                e.consume();
                avviso("Controllare i campi numerici.");
            }
        });
        finestra.setResizable(true);
        return finestra.showAndWait().orElse(ButtonType.CANCEL) == conferma;
    }

    /** @brief Crea una colonna di sola lettura. */
    static <T> void colonna(TableView<T> tabella, String nome, Function<T, ?> valore) {
        TableColumn<T, String> colonna = new TableColumn<>(nome);
        colonna.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                String.valueOf(valore.apply(c.getValue()))));
        colonna.setMinWidth(85);
        colonna.setSortable(false);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.getColumns().add(colonna);
    }

    /** @brief Mostra nome e cognome del docente. */
    static String nominativo(DatiDocente d) {
        return d.getNome() + " " + d.getCognome();
    }

    /** @brief Configura la rappresentazione delle opzioni senza alterare i DTO. */
    static <T> ComboBox<T> elenco(String vuoto, Function<T, String> testo) {
        ComboBox<T> lista = new ComboBox<>();
        lista.setPromptText(vuoto);
        lista.setPrefWidth(300);
        lista.setConverter(new StringConverter<T>() {
            @Override public String toString(T valore) {
                return valore == null ? vuoto : testo.apply(valore);
            }
            @Override public T fromString(String s) {
                throw new IllegalStateException("Elenco di sola selezione.");
            }
        });
        return lista;
    }

    /** @brief Imposta il calendario senza testo libero non convalidato. */
    static DatePicker calendario(LocalDate data) {
        DatePicker campo = new DatePicker(data);
        campo.setEditable(false);
        campo.setConverter(new StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d) {
                return d == null ? "" : DATA.format(d);
            }
            @Override public LocalDate fromString(String s) {
                return s == null || s.isEmpty() ? null : LocalDate.parse(s, DATA);
            }
        });
        return campo;
    }

    /** @brief Seleziona un estremo di fascia, con minuti fissi a 30. */
    static Spinner<LocalTime> orario(int prima, int ultima) {
        Spinner<LocalTime> campo = new Spinner<>();
        javafx.collections.ObservableList<LocalTime> ore =
                javafx.collections.FXCollections.observableArrayList();
        for (int i = prima; i <= ultima; i++) {
            ore.add(LocalTime.of(i, 30));
        }
        campo.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(ore));
        campo.setPrefWidth(95);
        return campo;
    }

    /** @brief Prepara le colonne comuni alle tabelle delle prenotazioni. */
    static TableView<DatiPrenotazione> tabella(boolean docente) {
        TableView<DatiPrenotazione> t = new TableView<>();
        colonna(t, "Aula", p -> p.getAula().getNome());
        if (docente) {
            colonna(t, "Docente", p -> nominativo(p.getDocente()));
        }
        colonna(t, "Data", p -> DATA.format(p.getData()));
        colonna(t, "Inizio", DatiPrenotazione::getOraInizio);
        colonna(t, "Fine", DatiPrenotazione::getOraFine);
        colonna(t, "Tipo", DatiPrenotazione::getTipoAttivita);
        colonna(t, "Attività", DatiPrenotazione::getDenominazioneAttivita);
        t.setMinHeight(145);
        t.setPrefHeight(220);
        VBox.setVgrow(t, Priority.ALWAYS);
        return t;
    }

    /** @brief Mostra tutte le prenotazioni interessate prima di procedere. */
    static boolean confermaPiano(String titolo, PianoCancellazione piano) {
        TableView<DatiPrenotazione> elenco = tabella(true);
        elenco.setPrefWidth(850);
        elenco.setPlaceholder(new Label("Nessuna prenotazione associata."));
        elenco.getItems().setAll(piano.getPrenotazioni());
        return dialogo("Conferma eliminazione", new VBox(10, new Label(titolo),
                new Label("Prenotazioni da eliminare: " + elenco.getItems().size()), elenco),
                "Conferma eliminazione", () -> true);
    }
}
