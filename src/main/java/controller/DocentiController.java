/**
 * @file DocentiController.java
 * @brief Contiene il controller per la gestione dei docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package controller;

import java.util.List;
import model.dto.DatiDocente;
import model.dto.DatiPrenotazione;
import model.dto.Esito;
import model.dto.FiltroDocenti;
import model.dto.PianoCancellazione;
import model.service.AnagraficaService;
import model.service.PrenotazioneService;

/**
 * @brief Gestisce le richieste della vista dei docenti.
 *
 * Verifica preliminarmente gli input e delega ai servizi la gestione
 * delle anagrafiche e la consultazione delle prenotazioni non concluse.
 *
 * @invariant Dopo la costruzione, entrambi i riferimenti ai servizi sono
 * valorizzati e restano gli stessi per tutta la vita del controller.
 * @invariant Il controller accede ai dati dei docenti e delle prenotazioni
 * attraverso i servizi applicativi.
 *
 * @note Scheletro di progettazione. I commenti descrivono il comportamento previsto.
 */
public class DocentiController {

    private final AnagraficaService anagrafica;
    private final PrenotazioneService prenotazioni;

    /**
     * @brief Crea il controller con i servizi per la gestione dei docenti.
     * @param[in] anagrafica Servizio per le operazioni sull'anagrafica.
     * @param[in] prenotazioni Servizio per la consultazione delle prenotazioni.
     * @pre Entrambi i servizi sono valorizzati.
     * @post Il controller conserva i riferimenti ai servizi ricevuti.
     */
    public DocentiController(AnagraficaService anagrafica,
                             PrenotazioneService prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica preliminarmente i filtri e inoltra la ricerca dei docenti.
     * @param[in] filtro Criteri di ricerca dei docenti.
     * @return Esito della ricerca con l'elenco dei docenti trovati.
     */
    public Esito<List<DatiDocente>> cercaDocenti(FiltroDocenti filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica preliminarmente i dati e inoltra la richiesta di salvataggio.
     * @param[in] emailAttuale E-mail del docente da aggiornare, oppure null in inserimento.
     * @param[in] dati Dati del docente da inserire o aggiornare.
     * @return Esito dell'operazione.
     */
    public Esito<Void> salvaDocente(String emailAttuale, DatiDocente dati) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Richiede al servizio il riepilogo di eliminazione del docente selezionato.
     * @param[in] email Indirizzo e-mail istituzionale che identifica il docente.
     * @return Esito con il piano di eliminazione da presentare al segretario.
     * @post La preparazione del piano lascia invariato l'archivio operativo.
     */
    public Esito<PianoCancellazione> preparaEliminazione(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inoltra al servizio la conferma di eliminazione del docente.
     * @param[in] piano Piano di eliminazione confermato dal segretario.
     * @return Esito dell'operazione.
     */
    public Esito<Void> confermaEliminazione(PianoCancellazione piano) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Richiede le prenotazioni non concluse del docente selezionato.
     * @param[in] email Indirizzo e-mail istituzionale che identifica il docente.
     * @return Esito con l'elenco delle prenotazioni non concluse del docente.
     */
    public Esito<List<DatiPrenotazione>> prenotazioniDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
