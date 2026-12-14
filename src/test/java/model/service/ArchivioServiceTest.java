package model.service;
import support.CasiDiProva;
import java.time.*;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.Esito;
import persistence.archiviooperativo.Archivio;
import java.time.Clock;
import java.util.Collections;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class ArchivioServiceTest {
    @Test
    public void testPrimoAvvioInizializzaArchivioEStorico() {
        Archivio archivio = new Archivio();
        DatiDiProva.ArchivioInMemoria file = new DatiDiProva.ArchivioInMemoria();
        DatiDiProva.StoricoInMemoria csv = new DatiDiProva.StoricoInMemoria();
        Clock clock = DatiDiProva.orologio(DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO));
        DisponibilitaService disponibilita = new DisponibilitaService(archivio, Collections.emptySet());
        StoricoService storico = new StoricoService(archivio, file, csv, clock);
        ArchivioService servizio = new ArchivioService(archivio, file, storico, disponibilita, clock);

        assertEquals(Esito.Stato.ERRORE, servizio.salva().getStato());
        assertEquals(Esito.Stato.SUCCESSO, servizio.avvia().getStato());
        assertTrue(csv.inizializzato);
        assertTrue(file.caricaSePresente().isPresent());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertEquals(Esito.Stato.SUCCESSO, servizio.salva().getStato());
        assertEquals(Esito.Stato.ERRORE, servizio.avvia().getStato());
    }

    private ArchivioService servizio(Archivio archivio, CasiDiProva.FileArchivio file,
                                     CasiDiProva.FileStorico csv, LocalDateTime ora) {
        Clock clock = DatiDiProva.orologio(ora);
        DisponibilitaService disponibilita = new DisponibilitaService(archivio, Collections.emptySet());
        StoricoService storico = new StoricoService(archivio, file, csv, clock);
        return new ArchivioService(archivio, file, storico, disponibilita, clock);
    }

    @Test
    public void testCaricamentoEsplicitoSenzaFileNonSvuotaLoStatoCorrente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        ArchivioService servizio = servizio(s.archivio, new CasiDiProva.FileArchivio(),
                new CasiDiProva.FileStorico(), LocalDateTime.now(s.clock));
        assertEquals(Esito.Stato.ERRORE, servizio.carica().getStato());
        assertSame(s.aula, s.archivio.trovaAula(1).get());
    }

    @Test
    public void testAvvioDaArchivioSalvatoRicaricaAnagraficheEContatori() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        file.salva(s.archivio);
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.inizializza();
        Archivio vuoto = new Archivio();
        ArchivioService servizio = servizio(vuoto, file, csv, LocalDateTime.now(s.clock));
        assertEquals(Esito.Stato.SUCCESSO, servizio.avvia().getStato());
        assertEquals(1, vuoto.getAule().size());
        assertEquals(1, vuoto.getDocenti().size());
        assertEquals(2, vuoto.getContatori().getProssimoCodiceAula());
    }

    @Test
    public void testErroreCaricamentoImpedisceAvvioESalvataggio() {
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        file.erroreLettura = true;
        ArchivioService servizio = servizio(new Archivio(), file, new CasiDiProva.FileStorico(),
                DatiDiProva.DATA.atTime(19, 0));
        assertEquals(Esito.Stato.ERRORE, servizio.avvia().getStato());
        assertEquals(Esito.Stato.ERRORE, servizio.salva().getStato());
        assertEquals(0, file.salvataggi);
    }

    @Test
    public void testStoricoCorrottoImpedisceIlCaricamentoSenzaSostituireLoStato() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        file.salva(new Archivio());
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.presente = true;
        csv.erroreLettura = true;
        ArchivioService servizio = servizio(s.archivio, file, csv, LocalDateTime.now(s.clock));
        assertEquals(Esito.Stato.ERRORE, servizio.carica().getStato());
        assertSame(s.aula, s.archivio.trovaAula(1).get());
    }

    @Test
    public void testErroreInizializzazioneStoricoImpediscePrimoAvvio() {
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        CasiDiProva.FileStorico csv = new CasiDiProva.FileStorico();
        csv.erroreInizializzazione = true;
        ArchivioService servizio = servizio(new Archivio(), file, csv, DatiDiProva.DATA.atTime(7, 0));
        assertEquals(Esito.Stato.ERRORE, servizio.avvia().getStato());
        assertEquals(0, file.salvataggi);
    }

    @Test
    public void testConfiniDellaFasciaDiBloccoChiusura() {
        for (LocalTime ora : new LocalTime[]{LocalTime.of(7, 59, 59), LocalTime.of(8, 0),
                LocalTime.of(18, 34, 59), LocalTime.of(18, 35)}) {
            CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
            ArchivioService servizio = servizio(new Archivio(), file, new CasiDiProva.FileStorico(),
                    DatiDiProva.DATA.atTime(ora));
            assertEquals(Esito.Stato.SUCCESSO, servizio.avvia().getStato());
            boolean bloccata = !ora.isBefore(LocalTime.of(8, 0)) && ora.isBefore(LocalTime.of(18, 35));
            assertEquals(bloccata ? Esito.Stato.ERRORE : Esito.Stato.SUCCESSO,
                    servizio.richiediChiusura().getStato());
        }
    }

    @Test
    public void testNelWeekendLaChiusuraEConsentitaAncheDiGiorno() {
        ArchivioService servizio = servizio(new Archivio(), new CasiDiProva.FileArchivio(),
                new CasiDiProva.FileStorico(), DatiDiProva.DATA.plusDays(4).atTime(10, 0));
        assertEquals(Esito.Stato.SUCCESSO, servizio.avvia().getStato());
        assertEquals(Esito.Stato.SUCCESSO, servizio.richiediChiusura().getStato());
    }

    @Test
    public void testErroreSalvataggioImpedisceLaChiusuraAncheFuoriFascia() {
        CasiDiProva.FileArchivio file = new CasiDiProva.FileArchivio();
        ArchivioService servizio = servizio(new Archivio(), file, new CasiDiProva.FileStorico(),
                DatiDiProva.DATA.atTime(19, 0));
        assertEquals(Esito.Stato.SUCCESSO, servizio.avvia().getStato());
        file.fallisceAlSalvataggio = file.salvataggi + 1;
        assertEquals(Esito.Stato.ERRORE, servizio.richiediChiusura().getStato());
    }
}
