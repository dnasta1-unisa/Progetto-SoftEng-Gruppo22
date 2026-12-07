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
import java.util.List;
import java.util.function.BiConsumer;
import javafx.scene.Parent;
import javafx.scene.control.TableView;
import model.dto.DatiAula;
import model.dto.Fascia;
import model.dto.FiltroAule;
import model.dto.PianoCancellazione;

/**
 * @brief Presenta la ricerca, i dettagli e le disponibilità delle aule.
 *
 * @invariant Le richieste applicative relative alle aule sono inoltrate
 * ad AuleController.
 *
 * @note Scheletro di progettazione. I commenti descrivono il comportamento previsto.
 */
public class AuleView {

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inizializza il contenitore grafico e i controlli della vista.
     */
    public void inizializza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il contenitore grafico della vista.
     * @return Il contenitore grafico inizializzato.
     */
    public Parent getRoot() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna l'elenco delle aule secondo i filtri correnti.
     */
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra le aule nella tabella.
     * @param[in] aule Dati delle aule da visualizzare.
     */
    public void mostraAule(List<DatiAula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra i dati dell'aula selezionata.
     * @param[in] aula Dati dell'aula da visualizzare.
     */
    public void mostraDettagli(DatiAula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra le fasce orarie disponibili e occupate.
     * @param[in] fasce Fasce dell'aula per la data richiesta.
     */
    public void mostraDisponibilita(List<Fascia> fasce) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra il riepilogo di eliminazione dell'aula.
     * @param[in] piano Piano con l'aula e le prenotazioni interessate.
     */
    public void mostraRiepilogo(PianoCancellazione piano) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio al segretario.
     * @param[in] messaggio Testo da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta l'azione che apre il modulo di prenotazione.
     * @param[in] azione Azione che riceve il codice dell'aula e la data.
     */
    public void impostaAperturaPrenotazione(BiConsumer<Integer, LocalDate> azione) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
