/**
 * @file AuleView.java
 * @brief Contiene la vista JavaFX per la gestione delle aule.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package view;

import controller.AuleController;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.function.BiConsumer;
import model.dto.*;
import java.util.List;
import java.util.Objects;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static view.MainView.*;

/**
 * @brief Presenta la ricerca, i dettagli e le disponibilità delle aule.
 *
 * @invariant Le richieste applicative relative alle aule sono inoltrate
 * ad AuleController.
 */
public class AuleView {
    private Label dettaglio;
    private TableView<Fascia> disponibilita;
    private DatePicker data;
    private Button prenota;

    private final AuleController controller;
    private Parent root;
    private TableView<DatiAula> tabellaAule;
    private FiltroAule filtro;
    private DatiAula aulaSelezionata;
    private BiConsumer<Integer, LocalDate> aperturaPrenotazione;

    /**
     * @brief Crea la vista delle aule.
     * @param[in] controller Controller della gestione delle aule.
     * @pre Il controller è valorizzato.
     */
    public AuleView(AuleController controller) {
        this.controller = Objects.requireNonNull(controller);
        filtro = new FiltroAule(null, null, null, null, null, null, null, null);
    }

    /**
     * @brief Inizializza il contenitore grafico e i controlli della vista.
     */
    public void inizializza() {
        if (root != null) {
            return;
        }
        TextField codice = new TextField();
        TextField nome = new TextField();
        TextField edificio = new TextField();
        TextField min = new TextField();
        TextField max = new TextField();
        min.setPrefColumnCount(5);
        max.setPrefColumnCount(5);
        data = calendario(null);
        CheckBox intervallo = new CheckBox("Orario");
        Spinner<LocalTime> da = orario(8, 17);
        Spinner<LocalTime> a = orario(9, 18);
        da.disableProperty().bind(intervallo.selectedProperty().not());
        a.disableProperty().bind(intervallo.selectedProperty().not());
        GridPane filtri = modulo(new String[]{"Codice", "Edificio", "Data"}, codice, edificio, data);
        filtri.add(new Label("Nome"), 2, 0);
        filtri.add(nome, 3, 0);
        filtri.add(new Label("Capienza da / a"), 2, 1);
        filtri.add(new HBox(6, min, max), 3, 1);
        filtri.add(intervallo, 2, 2);
        filtri.add(new HBox(6, da, a), 3, 2);
        Button cerca = pulsante("Cerca", () -> {
            try {
                FiltroAule nuovo = new FiltroAule(numero(codice), nome.getText().trim(),
                        edificio.getText().trim(), numero(min), numero(max), data.getValue(),
                        intervallo.isSelected() ? da.getValue() : null,
                        intervallo.isSelected() ? a.getValue() : null);
                cerca(nuovo);
            } catch (NumberFormatException errore) {
                mostraMessaggio("Codice e capienze devono essere numeri interi.");
            }
        });
        Button azzera = pulsante("Azzera filtri", () -> {
            codice.clear();
            nome.clear();
            edificio.clear();
            min.clear();
            max.clear();
            data.setValue(null);
            intervallo.setSelected(false);
            da.getValueFactory().setValue(LocalTime.of(8, 30));
            a.getValueFactory().setValue(LocalTime.of(9, 30));
            cerca.fire();
        });
        tabellaAule = new TableView<>();
        colonna(tabellaAule, "Codice", DatiAula::getCodice);
        colonna(tabellaAule, "Nome", DatiAula::getNome);
        colonna(tabellaAule, "Edificio", DatiAula::getEdificio);
        colonna(tabellaAule, "Piano", DatiAula::getPiano);
        colonna(tabellaAule, "Capienza", DatiAula::getCapienza);
        tabellaAule.setMinHeight(150);
        VBox.setVgrow(tabellaAule, Priority.ALWAYS);
        dettaglio = new Label("Selezionare un'aula");
        tabellaAule.getSelectionModel().selectedItemProperty().addListener(
                (o, prima, dopo) -> mostraDettagli(dopo));
        Button modifica = pulsante("Modifica selezionata", () -> modifica(aulaSelezionata));
        Button elimina = pulsante("Elimina selezionata", this::elimina);
        Button fasce = pulsante("Mostra disponibilità", () -> apriDisponibilita(
                aulaSelezionata.getCodice(), data.getValue()));
        for (Button b : new Button[]{modifica, elimina, fasce}) {
            b.disableProperty().bind(tabellaAule.getSelectionModel().selectedItemProperty().isNull());
        }
        root = pagina("Gestione delle aule", filtri, new HBox(8, cerca, azzera),
                new Separator(), new Label("Elenco delle aule"), tabellaAule, dettaglio,
                new FlowPane(8, 8, pulsante("Nuova aula", () -> modifica(null)), modifica, elimina, fasce));
    }

    /**
     * @brief Restituisce il contenitore grafico della vista.
     * @return Il contenitore grafico inizializzato.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Aggiorna l'elenco delle aule secondo i filtri correnti.
     */
    public void aggiornaElenco() {
        cerca(filtro);
    }

    /**
     * @brief Mostra le aule nella tabella.
     * @param[in] aule Dati delle aule da visualizzare.
     */
    public void mostraAule(List<DatiAula> aule) {
        DatiAula precedente = aulaSelezionata;
        tabellaAule.getItems().setAll(aule);
        tabellaAule.getSelectionModel().clearSelection();
        if (precedente != null) {
            aule.stream().filter(a -> a.getCodice().equals(precedente.getCodice()))
                    .findFirst().ifPresent(a -> tabellaAule.getSelectionModel().select(a));
        }
    }

    /**
     * @brief Mostra i dati dell'aula selezionata.
     * @param[in] aula Dati dell'aula da visualizzare.
     */
    public void mostraDettagli(DatiAula aula) {
        aulaSelezionata = aula;
        dettaglio.setText(aula == null ? "Selezionare un'aula" : descrizione(aula));
    }

    /**
     * @brief Mostra le fasce orarie disponibili e occupate.
     * @param[in] fasce Fasce dell'aula per la data richiesta.
     */
    public void mostraDisponibilita(List<Fascia> fasce) {
        disponibilita.getItems().setAll(fasce);
        prenota.setDisable(fasce.isEmpty());
    }

    /**
     * @brief Mostra il riepilogo di eliminazione dell'aula.
     * @param[in] piano Piano con l'aula e le prenotazioni interessate.
     */
    public void mostraRiepilogo(PianoCancellazione piano) {
        if (confermaPiano("Eliminare " + descrizione(piano.getAula()) + "?", piano)) {
            Esito<Void> esito = controller.confermaEliminazione(piano);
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

    /**
     * @brief Imposta l'azione che apre il modulo di prenotazione.
     * @param[in] azione Azione che riceve il codice dell'aula e la data.
     */
    public void impostaAperturaPrenotazione(BiConsumer<Integer, LocalDate> azione) {
        aperturaPrenotazione = Objects.requireNonNull(azione);
    }

    /** @brief Converte un filtro numerico facoltativo. */
    private Integer numero(TextField campo) {
        String testo = campo.getText().trim();
        return testo.isEmpty() ? null : Integer.valueOf(testo);
    }

    /** @brief Conserva solo l'ultimo filtro accettato. */
    private void cerca(FiltroAule nuovo) {
        Esito<List<DatiAula>> esito = controller.cercaAule(nuovo);
        if (!riuscito(esito)) {
            mostraMessaggio(esito.getMessaggio());
            return;
        }
        filtro = nuovo;
        tabellaAule.setPlaceholder(new Label(esito.getMessaggio()));
        mostraAule(esito.getValore());
    }

    /** @brief Identifica un'aula anche in presenza di omonimie. */
    static String descrizione(DatiAula aula) {
        return aula.getCodice() + " · " + aula.getNome() + " · " + aula.getEdificio()
                + " · Piano " + aula.getPiano() + " · " + aula.getCapienza() + " posti";
    }

    /** @brief Inserisce o aggiorna i dati lasciando il codice al servizio. */
    private void modifica(DatiAula aula) {
        Integer codice = aula == null ? null : aula.getCodice();
        TextField nome = new TextField(aula == null ? "" : aula.getNome());
        TextField edificio = new TextField(aula == null ? "" : aula.getEdificio());
        TextField piano = new TextField(aula == null ? "" : String.valueOf(aula.getPiano()));
        TextField posti = new TextField(aula == null ? "" : String.valueOf(aula.getCapienza()));
        GridPane campi = modulo(new String[]{"Nome", "Edificio", "Piano", "Capienza"},
                nome, edificio, piano, posti);
        if (dialogo(aula == null ? "Nuova aula" : "Modifica aula " + codice, campi, "Salva", () -> {
            DatiAula dati = new DatiAula(codice, nome.getText().trim(), edificio.getText().trim(),
                    Integer.parseInt(piano.getText().trim()), Integer.parseInt(posti.getText().trim()));
            Esito<Void> esito = controller.salvaAula(codice, dati);
            mostraMessaggio(esito.getMessaggio());
            return riuscito(esito);
        })) {
            aggiornaElenco();
        }
    }

    /** @brief Richiede il piano relativo all'aula selezionata. */
    private void elimina() {
        Esito<PianoCancellazione> esito = controller.preparaEliminazione(aulaSelezionata.getCodice());
        if (riuscito(esito)) {
            mostraRiepilogo(esito.getValore());
        } else {
            mostraMessaggio(esito.getMessaggio());
        }
    }

    /** @brief Consulta le fasce dalla scheda Aule o Prenotazioni.
     * @param[in] codice Aula iniziale.
     * @param[in] giorno Data iniziale, oppure null per oggi.
     */
    void apriDisponibilita(int codice, LocalDate giorno) {
        Esito<List<DatiAula>> risultato = controller.cercaAule(
                new FiltroAule(null, null, null, null, null, null, null, null));
        if (!riuscito(risultato)) {
            mostraMessaggio(risultato.getMessaggio());
            return;
        }
        ComboBox<DatiAula> aula = elenco("Seleziona aula", AuleView::descrizione);
        aula.getItems().setAll(risultato.getValore());
        aula.getItems().stream().filter(a -> a.getCodice() == codice).findFirst().ifPresent(aula::setValue);
        DatePicker giornoScelto = calendario(giorno == null ? LocalDate.now() : giorno);
        disponibilita = new TableView<>();
        disponibilita.setPrefSize(665, 295);
        disponibilita.setPlaceholder(new Label("Selezionare aula e data e premere Mostra fasce."));
        colonna(disponibilita, "Fascia oraria", f -> f.getOraInizio() + " – " + f.getOraFine());
        colonna(disponibilita, "Stato", f -> f.isOccupata() ? "OCCUPATA" : "Disponibile");
        disponibilita.getColumns().get(1).setStyle("-fx-font-weight: bold;");
        colonna(disponibilita, "Attività", f -> f.isOccupata()
                ? f.getPrenotazione().getDenominazioneAttivita() : "");
        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Disponibilità dell'aula");
        ButtonType nuova = new ButtonType("Nuova prenotazione", ButtonBar.ButtonData.OK_DONE);
        finestra.getDialogPane().getButtonTypes().addAll(nuova, ButtonType.CLOSE);
        ((Button) finestra.getDialogPane().lookupButton(ButtonType.CLOSE)).setText("Chiudi");
        prenota = (Button) finestra.getDialogPane().lookupButton(nuova);
        Label info = new Label();
        Runnable pulisci = () -> {
            disponibilita.getItems().clear();
            prenota.setDisable(true);
            info.setText("");
        };
        aula.setOnAction(e -> pulisci.run());
        giornoScelto.setOnAction(e -> pulisci.run());
        Button mostra = pulsante("Mostra fasce", () -> {
            pulisci.run();
            if (aula.getValue() == null) {
                info.setText("Selezionare un'aula.");
                return;
            }
            Esito<List<Fascia>> esito = controller.mostraDisponibilita(
                    aula.getValue().getCodice(), giornoScelto.getValue());
            if (riuscito(esito)) {
                info.setText(descrizione(aula.getValue()));
                mostraDisponibilita(esito.getValore());
            } else {
                info.setText(esito.getMessaggio());
            }
        });
        finestra.getDialogPane().setContent(new VBox(10,
                new HBox(8, aula, giornoScelto, mostra), info, disponibilita));
        mostra.fire();
        if (finestra.showAndWait().orElse(ButtonType.CLOSE) == nuova) {
            aperturaPrenotazione.accept(aula.getValue().getCodice(), giornoScelto.getValue());
        }
    }
}
