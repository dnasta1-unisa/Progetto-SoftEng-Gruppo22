package model.service;
import support.CasiDiProva;
import java.time.*;
import java.util.*;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.*;
import model.domain.prenotazioni.Prenotazione;
import java.util.List;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class DisponibilitaServiceTest {
    @Test
    public void testUnaPrenotazioneOccupaLaPropriaFasciaMaNonQuellaAdiacente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();

        assertFalse(s.disponibilita.aulaDisponibile(s.aula.getCodice(),
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO), DatiDiProva.DATA.atTime(DatiDiProva.FINE), null));
        assertFalse(s.disponibilita.docenteDisponibile(DatiDiProva.EMAIL,
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO), DatiDiProva.DATA.atTime(DatiDiProva.FINE), null));
        assertTrue(s.disponibilita.aulaDisponibile(s.aula.getCodice(),
                DatiDiProva.DATA.atTime(DatiDiProva.FINE), DatiDiProva.DATA.atTime(DatiDiProva.FINE.plusHours(1)), null));
        assertTrue(s.disponibilita.aulaDisponibile(s.aula.getCodice(),
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO), DatiDiProva.DATA.atTime(DatiDiProva.FINE), p.getIdPrenotazione()));
        Esito<List<Fascia>> esito = s.disponibilita.disponibilita(s.aula.getCodice(), DatiDiProva.DATA);
        assertEquals(Esito.Stato.SUCCESSO, esito.getStato());
        assertEquals(10, esito.getValore().size());
        assertTrue(esito.getValore().get(0).isOccupata());
        assertFalse(esito.getValore().get(1).isOccupata());
    }

    @Test
    public void testGiorniFestiviWeekendEGiornoMancanteNonPrenotabili() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        DisponibilitaService servizio = new DisponibilitaService(s.archivio,
                Collections.singleton(DatiDiProva.DATA));
        assertFalse(servizio.giornoPrenotabile(DatiDiProva.DATA));
        assertFalse(servizio.giornoPrenotabile(DatiDiProva.DATA.plusDays(4)));
        assertFalse(servizio.giornoPrenotabile(DatiDiProva.DATA.plusDays(5)));
        assertFalse(servizio.giornoPrenotabile(null));
        assertTrue(servizio.giornoPrenotabile(DatiDiProva.DATA.plusDays(1)));
    }

    @Test
    public void testCalendarioNonModificabileDallEsternoEAggiornatoPerAnno() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Set<LocalDate> feste = new HashSet<>();
        DisponibilitaService copia = new DisponibilitaService(s.archivio, feste);
        feste.add(DatiDiProva.DATA);
        assertTrue(copia.giornoPrenotabile(DatiDiProva.DATA));
        DisponibilitaService calendario = new DisponibilitaService(s.archivio, 2026,
                anno -> Collections.singleton(LocalDate.of(anno, 1, 1)));
        assertFalse(calendario.giornoPrenotabile(LocalDate.of(2027, 1, 1)));
    }

    @Test
    public void testIntervalliErratiERisorseAssentiNonRisultanoDisponibili() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertFalse(s.disponibilita.intervalloValido(DatiDiProva.DATA, LocalTime.of(8, 0), DatiDiProva.FINE));
        assertFalse(s.disponibilita.aulaDisponibile(99, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO),
                DatiDiProva.DATA.atTime(DatiDiProva.FINE), null));
        assertFalse(s.disponibilita.docenteDisponibile("assente@unisa.it", DatiDiProva.DATA.atTime(DatiDiProva.INIZIO),
                DatiDiProva.DATA.atTime(DatiDiProva.FINE), null));
        assertFalse(s.disponibilita.aulaDisponibile(1, null, null, null));
        assertEquals(Esito.Stato.ERRORE, s.disponibilita.disponibilita(99, DatiDiProva.DATA).getStato());
        assertEquals(Esito.Stato.ERRORE, s.disponibilita.disponibilita(1, null).getStato());
    }

    @Test
    public void testSovrapposizioneParzialeEContenimentoBloccanoLaRisorsa() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        CasiDiProva.prenotazione(s, s.aula, s.docente, DatiDiProva.DATA,
                LocalTime.of(10, 30), LocalTime.of(12, 30));
        assertFalse(s.disponibilita.aulaDisponibile(1, DatiDiProva.DATA.atTime(9, 30),
                DatiDiProva.DATA.atTime(11, 30), null));
        assertFalse(s.disponibilita.aulaDisponibile(1, DatiDiProva.DATA.atTime(11, 30),
                DatiDiProva.DATA.atTime(13, 30), null));
        assertFalse(s.disponibilita.aulaDisponibile(1, DatiDiProva.DATA.atTime(9, 30),
                DatiDiProva.DATA.atTime(13, 30), null));
        assertTrue(s.disponibilita.aulaDisponibile(1, DatiDiProva.DATA.atTime(12, 30),
                DatiDiProva.DATA.atTime(13, 30), null));
    }
}
