/**
 * @file ArchivioController.java
 * @brief Contiene il controller delle operazioni globali dell'applicazione.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package controller;

import model.dto.Esito;
import model.service.ArchivioService;
import model.service.StoricoService;
import java.util.Objects;

/**
 * @brief Inoltra le richieste di avvio, persistenza, aggiornamento e chiusura.
 *
 * @invariant Dopo la costruzione, entrambi i riferimenti ai servizi sono
 * valorizzati e restano gli stessi per tutta la vita del controller.
 */
public class ArchivioController {

    private final ArchivioService archivioService;
    private final StoricoService storicoService;

    /**
     * @brief Crea il controller con i servizi per le operazioni globali.
     * @param[in] archivioService Servizio per avvio, archivio e chiusura.
     * @param[in] storicoService Servizio per l'aggiornamento del ciclo di vita.
     * @pre Entrambi i servizi sono valorizzati.
     * @post Il controller conserva i riferimenti ai servizi ricevuti.
     */
    public ArchivioController(ArchivioService archivioService,
                              StoricoService storicoService) {
        this.archivioService = Objects.requireNonNull(archivioService, "archivioService");
        this.storicoService = Objects.requireNonNull(storicoService, "storicoService");
    }

    /**
     * @brief Richiede l'inizializzazione dell'applicazione.
     * @return Esito dell'avvio.
     */
    public Esito<Void> avvia() {
        return archivioService.avvia();
    }

    /**
     * @brief Inoltra la richiesta di salvataggio dell'archivio operativo.
     * @return Esito del salvataggio.
     */
    public Esito<Void> salva() {
        return archivioService.salva();
    }

    /**
     * @brief Inoltra la richiesta di caricamento dell'archivio operativo.
     * @return Esito del caricamento.
     */
    public Esito<Void> carica() {
        return archivioService.carica();
    }

    /**
     * @brief Richiede al servizio l'aggiornamento del ciclo di vita.
     * @return Esito dell'aggiornamento delle prenotazioni e dello storico.
     */
    public Esito<Void> aggiornaCicloVita() {
        return storicoService.aggiorna();
    }

    /**
     * @brief Richiede al servizio di verificare le condizioni di chiusura.
     * @return Esito positivo se la chiusura è autorizzata. Se l'avvio è
     * fallito, si verifica solo il vincolo temporale senza salvare.
     */
    public Esito<Void> richiediChiusura() {
        return archivioService.richiediChiusura();
    }
}
