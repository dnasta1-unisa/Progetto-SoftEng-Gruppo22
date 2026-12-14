package model.service;
import support.CasiDiProva;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.Esito;
import model.domain.prenotazioni.Prenotazione;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class StoricoServiceTest {
    @Test
    public void testPrenotazioneInCorsoRestaOperativaEConclusaVieneRimossa() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        DatiDiProva.ArchivioInMemoria file = new DatiDiProva.ArchivioInMemoria();
        DatiDiProva.StoricoInMemoria csv = new DatiDiProva.StoricoInMemoria();
        csv.inizializza();
        StoricoService iniziata = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.INIZIO)));

        assertEquals(Esito.Stato.SUCCESSO, iniziata.aggiorna().getStato());
        assertTrue(csv.contieneVoce(p.getIdPrenotazione()));
        assertTrue(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());

        StoricoService conclusa = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        assertEquals(Esito.Stato.SUCCESSO, conclusa.aggiorna().getStato());
        assertFalse(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());
        assertEquals(1, csv.voci.size());
        assertEquals(Esito.Stato.SUCCESSO, conclusa.aggiorna().getStato());
        assertEquals(1, csv.voci.size());
    }

    @Test
    public void testLePrenotazioniFutureNonEntranoNelloStorico() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.inizializza();
        StoricoService servizio = new StoricoService(s.archivio, file, csv, s.clock);
        assertEquals(Esito.Stato.SUCCESSO, servizio.aggiorna().getStato());
        assertTrue(csv.voci.isEmpty());
        assertEquals(0, file.salvataggi);
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testScritturaStoricoFallitaMantieneLaPrenotazione() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.inizializza();
        csv.erroreScrittura = true;
        StoricoService servizio = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        assertEquals(Esito.Stato.ERRORE, servizio.aggiorna().getStato());
        assertTrue(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());
        assertTrue(csv.voci.isEmpty());
    }

    @Test
    public void testSalvataggioRimozioniFallitoRipristinaLaPrenotazione() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        file.fallisceAlSalvataggio = 2;
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.inizializza();
        StoricoService servizio = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        assertEquals(Esito.Stato.ERRORE, servizio.aggiorna().getStato());
        assertSame(p, s.archivio.trovaPrenotazione(p.getIdPrenotazione()).get());
        assertTrue(csv.contieneVoce(p.getIdPrenotazione()));
        assertDoesNotThrow(s.archivio::verificaIntegrita);
        assertEquals(Esito.Stato.SUCCESSO, servizio.aggiorna().getStato());
        assertFalse(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());
        assertEquals(1, csv.scritture);
    }

    @Test
    public void testStoricoIlleggibileSegnalatoSenzaRimozioni() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.inizializza();
        csv.erroreLettura = true;
        StoricoService servizio = new StoricoService(s.archivio, new CasiDiProva.FileArchivio(), csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        assertEquals(Esito.Stato.ERRORE, servizio.verificaArchivio(s.archivio).getStato());
        assertEquals(Esito.Stato.ERRORE, servizio.aggiorna().getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }
}
