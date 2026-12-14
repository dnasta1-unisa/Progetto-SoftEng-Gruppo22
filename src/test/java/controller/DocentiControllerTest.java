package controller;
import model.dto.*;
import model.service.AnagraficaService;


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
public class DocentiControllerTest {
    @Test
    public void testRichiestaPrenotazioniSenzaEmailVieneRifiutata() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        DocentiController controller = new DocentiController(s.anagrafica, s.prenotazioni);

        assertEquals(Esito.Stato.ERRORE, controller.prenotazioniDocente(" ").getStato());
        assertEquals(1, s.archivio.getDocenti().size());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSalvataggioInoltraIdentificativoEDatiAlServizio() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        final DatiDocente dati = new DatiDocente(DatiDiProva.EMAIL, "Luca", "Bianchi");
        final Esito<Void> atteso = new Esito<>(Esito.Stato.SUCCESSO, "Salvato", null);
        AnagraficaService servizio = new AnagraficaService(s.archivio, s.disponibilita, s.clock) {
            @Override
            public Esito<Void> salvaDocente(String email, DatiDocente ricevuti) {
                assertEquals(DatiDiProva.EMAIL, email);
                assertSame(dati, ricevuti);
                return atteso;
            }
        };
        DocentiController controller = new DocentiController(servizio, s.prenotazioni);
        assertSame(atteso, controller.salvaDocente(DatiDiProva.EMAIL, dati));
    }

    @Test
    public void testFiltriDatiEmailEPianiNonValidiVengonoRifiutati() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        DocentiController controller = new DocentiController(s.anagrafica, s.prenotazioni);
        assertEquals(Esito.Stato.ERRORE, controller.cercaDocenti(null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.salvaDocente(null, null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.preparaEliminazione(null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.preparaEliminazione(" ").getStato());
        assertEquals(Esito.Stato.ERRORE, controller.confermaEliminazione(null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.prenotazioniDocente(null).getStato());
    }
}
