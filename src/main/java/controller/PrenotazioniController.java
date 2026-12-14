/**
 * @file PrenotazioniController.java
 * @brief Contiene il controller per la gestione delle prenotazioni.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package controller;

import model.dto.DatiPrenotazione;
import model.dto.Esito;
import model.dto.FiltroPrenotazioni;
import model.dto.ModificaPrenotazione;
import model.dto.PianoCancellazione;
import model.dto.Richiesta;
import model.dto.Riepilogo;
import model.dto.Selezione;
import model.service.PrenotazioneService;
import java.util.List;
import java.util.Objects;

/**
 * @brief Gestisce le richieste della vista delle prenotazioni.
 *
 * Verifica preliminarmente gli input e inoltra al servizio le richieste
 * di consultazione, registrazione, modifica e cancellazione.
 *
 * @invariant Dopo la costruzione, il riferimento a PrenotazioneService
 * è valorizzato e resta lo stesso per tutta la vita del controller.
 * @invariant Il controller accede ai dati delle prenotazioni attraverso
 * PrenotazioneService.
 */
public class PrenotazioniController {

    private final PrenotazioneService prenotazioni;

    /**
     * @brief Crea il controller con il servizio delle prenotazioni.
     * @param[in] prenotazioni Servizio per le operazioni sulle prenotazioni.
     * @pre Il servizio è valorizzato.
     * @post Il controller conserva il riferimento al servizio ricevuto.
     */
    public PrenotazioniController(PrenotazioneService prenotazioni) {
        this.prenotazioni = Objects.requireNonNull(prenotazioni, "prenotazioni");
    }

    /**
     * @brief Verifica preliminarmente i filtri e inoltra la ricerca.
     * @param[in] filtro Criteri di ricerca delle prenotazioni.
     * @return Esito con l'elenco delle prenotazioni non concluse trovate.
     */
    public Esito<List<DatiPrenotazione>> cercaPrenotazioni(FiltroPrenotazioni filtro) {
        if (filtro == null) {
            return new Esito<>(Esito.Stato.ERRORE, "Filtro prenotazioni mancante.", null);
        }
        return prenotazioni.cerca(filtro);
    }

    /**
     * @brief Verifica preliminarmente gli input e richiede il riepilogo al servizio.
     * @param[in] richiesta Dati della richiesta singola o ricorrente.
     * @return Esito con il riepilogo delle occorrenze ammissibili ed escluse.
     * @post La verifica lascia invariato l'archivio operativo.
     */
    public Esito<Riepilogo> verificaRichiesta(Richiesta richiesta) {
        if (richiesta == null) {
            return new Esito<>(Esito.Stato.ERRORE, "Dati non conformi", null);
        }
        return prenotazioni.verifica(richiesta);
    }

    /**
     * @brief Inoltra al servizio la conferma del riepilogo di prenotazione.
     * @param[in] riepilogo Riepilogo confermato dal segretario.
     * @return Esito della registrazione oppure un riepilogo aggiornato
     *         da sottoporre a una nuova conferma.
     * @post Se è richiesta una nuova conferma, l'archivio operativo resta invariato.
     */
    public Esito<Riepilogo> confermaPrenotazione(Riepilogo riepilogo) {
        return prenotazioni.conferma(riepilogo);
    }

    /**
     * @brief Inoltra la richiesta di modifica di una prenotazione.
     * @param[in] idPrenotazione Identificativo della prenotazione da modificare.
     * @param[in] dati Nuovi valori di aula, tipo e denominazione dell'attività.
     * @return Esito dell'operazione.
     */
    public Esito<Void> modificaPrenotazione(long idPrenotazione,
                                            ModificaPrenotazione dati) {
        return prenotazioni.modifica(idPrenotazione, dati);
    }

    /**
     * @brief Richiede al servizio il piano di cancellazione da mostrare.
     * @param[in] selezione Prenotazione, occorrenza o serie con data di partenza.
     * @return Esito con il piano di cancellazione da presentare al segretario.
     * @post La preparazione del piano lascia invariato l'archivio operativo.
     */
    public Esito<PianoCancellazione> preparaCancellazione(Selezione selezione) {
        return prenotazioni.preparaCancellazione(selezione);
    }

    /**
     * @brief Inoltra al servizio il piano di cancellazione confermato.
     * @param[in] piano Piano di cancellazione confermato dal segretario.
     * @return Esito dell'operazione.
     */
    public Esito<Void> confermaCancellazione(PianoCancellazione piano) {
        return prenotazioni.cancella(piano);
    }
}
