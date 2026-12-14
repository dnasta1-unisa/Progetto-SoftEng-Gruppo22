package controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.Esito;
import model.service.ArchivioService;
import model.service.StoricoService;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class ArchivioControllerTest {
    @Test
    public void testAvvioRestituisceLOStessoEsitoDelServizio() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        DatiDiProva.ArchivioInMemoria file = new DatiDiProva.ArchivioInMemoria();
        DatiDiProva.StoricoInMemoria csv = new DatiDiProva.StoricoInMemoria();
        StoricoService storico = new StoricoService(s.archivio, file, csv, s.clock);
        final Esito<Void> atteso = new Esito<>(Esito.Stato.SUCCESSO, "Avvio di prova", null);
        ArchivioService servizio = new ArchivioService(s.archivio, file, storico, s.disponibilita, s.clock) {
            @Override
            public Esito<Void> avvia() { return atteso; }
        };
        ArchivioController controller = new ArchivioController(servizio, storico);

        assertSame(atteso, controller.avvia());
    }

    @Test
    public void testOgniOperazioneGlobaleEDelegataAlServizioCorretto() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        DatiDiProva.ArchivioInMemoria file = new DatiDiProva.ArchivioInMemoria();
        DatiDiProva.StoricoInMemoria csv = new DatiDiProva.StoricoInMemoria();
        final Esito<Void> avvio = new Esito<>(Esito.Stato.SUCCESSO, "Avvio", null);
        final Esito<Void> salva = new Esito<>(Esito.Stato.SUCCESSO, "Salva", null);
        final Esito<Void> carica = new Esito<>(Esito.Stato.SUCCESSO, "Carica", null);
        final Esito<Void> chiudi = new Esito<>(Esito.Stato.ERRORE, "Chiusura bloccata", null);
        final Esito<Void> ciclo = new Esito<>(Esito.Stato.SUCCESSO, "Storico", null);
        StoricoService storico = new StoricoService(s.archivio, file, csv, s.clock) {
            @Override public Esito<Void> aggiorna() { return ciclo; }
        };
        ArchivioService servizio = new ArchivioService(s.archivio, file, storico, s.disponibilita, s.clock) {
            @Override public Esito<Void> avvia() { return avvio; }
            @Override public Esito<Void> salva() { return salva; }
            @Override public Esito<Void> carica() { return carica; }
            @Override public Esito<Void> richiediChiusura() { return chiudi; }
        };
        ArchivioController controller = new ArchivioController(servizio, storico);
        assertSame(avvio, controller.avvia());
        assertSame(salva, controller.salva());
        assertSame(carica, controller.carica());
        assertSame(chiudi, controller.richiediChiusura());
        assertSame(ciclo, controller.aggiornaCicloVita());
    }
}
