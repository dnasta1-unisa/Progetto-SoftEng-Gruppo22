/**
 * @file DocentiView.java
 * @brief Contiene la vista JavaFX per la gestione dei docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package view;

import controller.DocentiController;
import model.dto.*;
import java.util.List;
import java.util.Objects;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static view.MainView.*;

/**
 * @brief Presenta le anagrafiche dei docenti e le prenotazioni associate.
 *
 * @invariant Le richieste applicative della vista sono inoltrate
 * a DocentiController.
 */
public class DocentiView {
    private Label dettaglio;

    private final DocentiController controller;
    private Parent root;
    private TableView<DatiDocente> tabellaDocenti;
    private TableView<DatiPrenotazione> tabellaPrenotazioni;
    private FiltroDocenti filtro;
    private DatiDocente docenteSelezionato;

    /**
     * @brief Crea la vista dei docenti.
     * @param[in] controller Controller della gestione dei docenti.
     * @pre Il controller è valorizzato.
     */
    public DocentiView(DocentiController controller) {
        this.controller = Objects.requireNonNull(controller);
        filtro = new FiltroDocenti(null, null, null);
    }

    /**
     * @brief Inizializza il contenitore grafico e i controlli della vista.
     */
    public void inizializza() {
        if (root != null) {
            return;
        }
        TextField nome = new TextField();
        TextField cognome = new TextField();
        TextField email = new TextField();
        GridPane filtri = modulo(new String[]{"Nome", "E-mail"}, nome, email);
        filtri.add(new Label("Cognome"), 2, 0);
        filtri.add(cognome, 3, 0);
        Button cerca = pulsante("Cerca", () -> cerca(new FiltroDocenti(
                nome.getText().trim(), cognome.getText().trim(), email.getText().trim())));
        Button azzera = pulsante("Azzera filtri", () -> {
            nome.clear();
            cognome.clear();
            email.clear();
            cerca.fire();
        });
        tabellaDocenti = new TableView<>();
        colonna(tabellaDocenti, "Cognome", DatiDocente::getCognome);
        colonna(tabellaDocenti, "Nome", DatiDocente::getNome);
        colonna(tabellaDocenti, "E-mail istituzionale", DatiDocente::getEmail);
        tabellaDocenti.setPrefHeight(180);
        tabellaDocenti.setMinHeight(120);
        VBox.setVgrow(tabellaDocenti, Priority.ALWAYS);
        dettaglio = new Label("Selezionare un docente");
        tabellaPrenotazioni = tabella(false);
        tabellaPrenotazioni.setPlaceholder(new Label("Selezionare un docente."));
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener(
                (o, prima, dopo) -> mostraDettagli(dopo));
        Button modifica = pulsante("Modifica selezionato", () -> modifica(docenteSelezionato));
        Button elimina = pulsante("Elimina selezionato", this::elimina);
        modifica.disableProperty().bind(tabellaDocenti.getSelectionModel().selectedItemProperty().isNull());
        elimina.disableProperty().bind(modifica.disableProperty());
        root = pagina("Gestione dei docenti", filtri, new HBox(8, cerca, azzera),
                new Separator(), new Label("Elenco dei docenti"), tabellaDocenti,
                new FlowPane(8, 8, pulsante("Nuovo docente", () -> modifica(null)), modifica, elimina),
                dettaglio, tabellaPrenotazioni);
    }

    /**
     * @brief Restituisce il contenitore grafico della vista.
     * @return Il contenitore grafico inizializzato.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Aggiorna l'elenco dei docenti secondo i filtri correnti.
     */
    public void aggiornaElenco() {
        cerca(filtro);
    }

    /**
     * @brief Mostra i docenti nella tabella.
     * @param[in] docenti Dati dei docenti da visualizzare.
     */
    public void mostraDocenti(List<DatiDocente> docenti) {
        DatiDocente precedente = docenteSelezionato;
        tabellaDocenti.getItems().setAll(docenti);
        tabellaDocenti.getSelectionModel().clearSelection();
        if (precedente != null) {
            docenti.stream().filter(d -> d.getEmail().equals(precedente.getEmail()))
                    .findFirst().ifPresent(d -> tabellaDocenti.getSelectionModel().select(d));
        }
    }

    /**
     * @brief Mostra i dati del docente selezionato.
     * @param[in] docente Dati del docente da visualizzare.
     */
    public void mostraDettagli(DatiDocente docente) {
        docenteSelezionato = docente;
        tabellaPrenotazioni.getItems().clear();
        if (docente == null) {
            dettaglio.setText("Selezionare un docente");
            tabellaPrenotazioni.setPlaceholder(new Label("Selezionare un docente."));
            return;
        }
        dettaglio.setText("Prenotazioni non concluse di " + nominativo(docente));
        Esito<List<DatiPrenotazione>> esito = controller.prenotazioniDocente(docente.getEmail());
        if (riuscito(esito)) {
            mostraPrenotazioni(esito.getValore());
        } else {
            tabellaPrenotazioni.setPlaceholder(new Label(esito.getMessaggio()));
        }
    }

    /**
     * @brief Mostra le prenotazioni non concluse del docente.
     * @param[in] prenotazioni Prenotazioni associate al docente selezionato.
     */
    public void mostraPrenotazioni(List<DatiPrenotazione> prenotazioni) {
        tabellaPrenotazioni.setPlaceholder(new Label("Nessuna prenotazione attiva per questo docente."));
        tabellaPrenotazioni.getItems().setAll(prenotazioni);
    }

    /**
     * @brief Mostra il riepilogo di eliminazione del docente.
     * @param[in] piano Piano con il docente e le prenotazioni interessate.
     */
    public void mostraRiepilogo(PianoCancellazione piano) {
        DatiDocente docente = piano.getDocente();
        if (confermaPiano("Eliminare " + nominativo(docente) + " (" + docente.getEmail() + ")?", piano)) {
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

    /** @brief Applica i criteri solo dopo la verifica del controller. */
    private void cerca(FiltroDocenti nuovo) {
        Esito<List<DatiDocente>> esito = controller.cercaDocenti(nuovo);
        if (!riuscito(esito)) {
            mostraMessaggio(esito.getMessaggio());
            return;
        }
        filtro = nuovo;
        tabellaDocenti.setPlaceholder(new Label(esito.getMessaggio()));
        mostraDocenti(esito.getValore());
    }

    /** @brief Registra o modifica il docente, mantenendo invariata l'e-mail esistente. */
    private void modifica(DatiDocente docente) {
        String attuale = docente == null ? null : docente.getEmail();
        TextField nome = new TextField(docente == null ? "" : docente.getNome());
        TextField cognome = new TextField(docente == null ? "" : docente.getCognome());
        TextField email = new TextField(attuale == null ? "" : attuale);
        email.setPrefColumnCount(26);
        email.setEditable(docente == null);
        GridPane campi = modulo(new String[]{"Nome", "Cognome", "E-mail istituzionale"},
                nome, cognome, email);
        if (dialogo(docente == null ? "Nuovo docente" : "Modifica docente", campi, "Salva", () -> {
            DatiDocente dati = new DatiDocente(email.getText().trim(),
                    nome.getText().trim(), cognome.getText().trim());
            Esito<Void> esito = controller.salvaDocente(attuale, dati);
            mostraMessaggio(esito.getMessaggio());
            return riuscito(esito);
        })) {
            aggiornaElenco();
        }
    }

    /** @brief Prepara il riepilogo prima della conferma. */
    private void elimina() {
        Esito<PianoCancellazione> esito = controller.preparaEliminazione(docenteSelezionato.getEmail());
        if (riuscito(esito)) {
            mostraRiepilogo(esito.getValore());
        } else {
            mostraMessaggio(esito.getMessaggio());
        }
    }
}
