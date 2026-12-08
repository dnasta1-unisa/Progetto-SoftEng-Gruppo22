/**
 * @file DocentiView.java
 * @brief Contiene la vista JavaFX per la gestione dei docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package view;

import model.dto.DatiDocente;
import model.dto.DatiPrenotazione;
import model.dto.FiltroDocenti;
import model.dto.PianoCancellazione;
import controller.DocentiController;
import java.util.List;
import javafx.scene.Parent;
import javafx.scene.control.TableView;


/**
 * @brief Presenta le anagrafiche dei docenti e le prenotazioni associate.
 *
 * @invariant Le richieste applicative della vista sono inoltrate
 * a DocentiController.
 *
 * @note Scheletro di progettazione. I commenti descrivono il comportamento previsto.
 */
public class DocentiView {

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
     * @brief Aggiorna l'elenco dei docenti secondo i filtri correnti.
     */
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra i docenti nella tabella.
     * @param[in] docenti Dati dei docenti da visualizzare.
     */
    public void mostraDocenti(List<DatiDocente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra i dati del docente selezionato.
     * @param[in] docente Dati del docente da visualizzare.
     */
    public void mostraDettagli(DatiDocente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra le prenotazioni non concluse del docente.
     * @param[in] prenotazioni Prenotazioni associate al docente selezionato.
     */
    public void mostraPrenotazioni(List<DatiPrenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra il riepilogo di eliminazione del docente.
     * @param[in] piano Piano con il docente e le prenotazioni interessate.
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
}
