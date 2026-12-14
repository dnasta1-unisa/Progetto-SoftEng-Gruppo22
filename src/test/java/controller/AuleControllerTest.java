package controller;
import model.dto.*;
import model.service.AnagraficaService;
import java.util.Collections;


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
public class AuleControllerTest {
    @Test
    public void testFiltroMancanteRestituisceErroreSenzaModificareArchivio() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        AuleController controller = new AuleController(s.anagrafica, s.disponibilita);

        assertEquals(Esito.Stato.ERRORE, controller.cercaAule(null).getStato());
        assertEquals(1, s.archivio.getAule().size());
        assertSame(s.aula, s.archivio.trovaAula(s.aula.getCodice()).get());
    }

    @Test
    public void testSalvataggioInoltraCodiceEDatiSenzaCambiarli() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        final DatiAula dati = new DatiAula(1, "Aula B", "Edificio G", 1, 100);
        final Esito<Void> atteso = new Esito<>(Esito.Stato.SUCCESSO, "Salvato", null);
        AnagraficaService servizio = new AnagraficaService(s.archivio, s.disponibilita, s.clock) {
            @Override
            public Esito<Void> salvaAula(Integer codice, DatiAula ricevuti) {
                assertEquals(Integer.valueOf(1), codice);
                assertSame(dati, ricevuti);
                return atteso;
            }
        };
        AuleController controller = new AuleController(servizio, s.disponibilita);
        assertSame(atteso, controller.salvaAula(1, dati));
    }

    @Test
    public void testDatiMancantiEPianoDiTipoErratoRifiutati() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        AuleController controller = new AuleController(s.anagrafica, s.disponibilita);
        PianoCancellazione pianoDocente = new PianoCancellazione(
                new Selezione(Selezione.TipoSelezione.DOCENTE, null, DatiDiProva.EMAIL, null, null, null),
                java.time.LocalDateTime.now(s.clock), Collections.emptyList(), null, DatiDocente.convertiInDati(s.docente));
        assertEquals(Esito.Stato.ERRORE, controller.salvaAula(1, null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.confermaEliminazione(null).getStato());
        assertEquals(Esito.Stato.ERRORE, controller.confermaEliminazione(pianoDocente).getStato());
        assertTrue(s.archivio.trovaAula(1).isPresent());
    }
}
