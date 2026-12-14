package controller;
import model.dto.*;
import model.service.PrenotazioneService;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.Esito;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PrenotazioniControllerTest {
    @Test
    public void testRichiestaMancanteVieneRifiutataSenzaRegistrarePrenotazioni() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PrenotazioniController controller = new PrenotazioniController(s.prenotazioni);

        assertEquals(Esito.Stato.ERRORE, controller.verificaRichiesta(null).getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testVerificaInoltraLaRichiestaERestituisceLoStessoEsito() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        final Richiesta richiesta = DatiDiProva.richiesta(1);
        final Esito<Riepilogo> atteso = new Esito<>(Esito.Stato.ERRORE, "Errore di prova", null);
        PrenotazioneService servizio = new PrenotazioneService(s.archivio, s.disponibilita, s.clock) {
            @Override
            public Esito<Riepilogo> verifica(Richiesta ricevuta) {
                assertSame(richiesta, ricevuta);
                return atteso;
            }
        };
        PrenotazioniController controller = new PrenotazioniController(servizio);
        assertSame(atteso, controller.verificaRichiesta(richiesta));
    }

    @Test
    public void testFiltroMancanteVieneRifiutato() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PrenotazioniController controller = new PrenotazioniController(s.prenotazioni);
        assertEquals(Esito.Stato.ERRORE, controller.cercaPrenotazioni(null).getStato());
    }
}
