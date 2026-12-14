package model.service;
import support.CasiDiProva;
import java.time.*;
import java.util.*;
import model.domain.aule.Aula;
import model.domain.docenti.Docente;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.*;
import model.domain.prenotazioni.Prenotazione;
import java.util.Collections;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PrenotazioneServiceTest {
    @Test
    public void testVerificaNonRegistraEConfermaAccettaEsattamenteVentiquattroOre() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Richiesta richiesta = DatiDiProva.richiesta(s.aula.getCodice());
        Esito<Riepilogo> verifica = s.prenotazioni.verifica(richiesta);

        assertEquals(Esito.Stato.SUCCESSO, verifica.getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
        assertEquals(Collections.singletonList(DatiDiProva.DATA), verifica.getValore().getDateAmmissibili());
        Esito<Riepilogo> conferma = s.prenotazioni.conferma(verifica.getValore());
        assertEquals(Esito.Stato.SUCCESSO, conferma.getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
        Prenotazione p = s.archivio.getPrenotazioni().get(0);
        assertSame(s.aula, p.getAula());
        assertSame(s.docente, p.getDocente());
        assertEquals(DatiDiProva.DATA, p.getData());
        assertFalse(p.getSerie().isPresent());
    }

    private PrenotazioneService alMomento(DatiDiProva.Scenario s, LocalDateTime istante) {
        return new PrenotazioneService(s.archivio, s.disponibilita, DatiDiProva.orologio(istante));
    }

    private Richiesta ricorrente(DatiDiProva.Scenario s) {
        return new Richiesta(s.aula.getCodice(), DatiDiProva.EMAIL, "Lezione", "Analisi",
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE,
                true, DayOfWeek.TUESDAY, DatiDiProva.DATA.plusWeeks(2));
    }

    private Selezione singola(long id) {
        return new Selezione(Selezione.TipoSelezione.PRENOTAZIONE, null, null, id, null, null);
    }

    private Selezione serieDa(int id, LocalDate data) {
        return new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA, null, null, null, id, data);
    }

    @Test
    public void testPreavvisoInferioreAlleVentiquattroOreNonRegistra() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PrenotazioneService servizio = alMomento(s,
                DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO).plusSeconds(1));
        assertEquals(Esito.Stato.ERRORE, servizio.verifica(DatiDiProva.richiesta(s.aula.getCodice())).getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testPreavvisoAppenaSuperioreAlleVentiquattroOreAccettato() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PrenotazioneService servizio = alMomento(s,
                DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO).minusSeconds(1));
        assertEquals(Esito.Stato.SUCCESSO, servizio.verifica(DatiDiProva.richiesta(s.aula.getCodice())).getStato());
    }

    @Test
    public void testConflittoAulaRifiutatoAncheConUnAltroDocente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        Docente altro = CasiDiProva.aggiungiDocente(s);
        Richiesta r = new Richiesta(s.aula.getCodice(), altro.getEmail(), "Esame", "Analisi",
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, false, null, null);
        Esito<Riepilogo> esito = s.prenotazioni.verifica(r);
        assertEquals(Esito.Stato.ERRORE, esito.getStato());
        assertTrue(esito.getMessaggio().contains("Aula"));
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testConflittoDocenteRifiutatoAncheInUnAltraAula() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        Aula altra = CasiDiProva.aggiungiAula(s);
        Esito<Riepilogo> esito = s.prenotazioni.verifica(DatiDiProva.richiesta(altra.getCodice()));
        assertEquals(Esito.Stato.ERRORE, esito.getStato());
        assertTrue(esito.getMessaggio().contains("Docente"));
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testConflittoComparsoDopoLaVerificaBloccaLaConferma() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Riepilogo prima = s.prenotazioni.verifica(DatiDiProva.richiesta(s.aula.getCodice())).getValore();
        s.aggiungiPrenotazione();
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.conferma(prima).getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testConfermaRivalutaIlPreavviso() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Riepilogo prima = s.prenotazioni.verifica(DatiDiProva.richiesta(s.aula.getCodice())).getValore();
        PrenotazioneService dopo = alMomento(s,
                DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO).plusSeconds(1));
        assertEquals(Esito.Stato.ERRORE, dopo.conferma(prima).getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testDatiMancantiRisorseAssentiEGiornoNonPrenotabile() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.verifica(null).getStato());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.verifica(DatiDiProva.richiesta(99)).getStato());
        Richiesta sabato = new Richiesta(1, DatiDiProva.EMAIL, "Lezione", "Analisi",
                DatiDiProva.DATA.plusDays(4), DatiDiProva.INIZIO, DatiDiProva.FINE, false, null, null);
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.verifica(sabato).getStato());
        Richiesta errata = new Richiesta(1, "assente@unisa.it", "Lezione", "Analisi",
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, false, null, null);
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.verifica(errata).getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSerieRegistraSoloLeDateAmmissibili() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione occupata = CasiDiProva.prenotazione(s, DatiDiProva.DATA.plusWeeks(1));
        Esito<Riepilogo> verifica = s.prenotazioni.verifica(ricorrente(s));
        assertEquals(Esito.Stato.SUCCESSO, verifica.getStato());
        assertEquals(Arrays.asList(DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(2)),
                verifica.getValore().getDateAmmissibili());
        assertTrue(verifica.getValore().getDateEscluse().containsKey(DatiDiProva.DATA.plusWeeks(1)));
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.conferma(verifica.getValore()).getStato());
        assertEquals(3, s.archivio.getPrenotazioni().size());
        assertEquals(1, s.archivio.getSerie().size());
        assertFalse(occupata.getSerie().isPresent());
        assertEquals(2L, s.archivio.getPrenotazioni().stream().filter(p -> p.getSerie().isPresent()).count());
    }

    @Test
    public void testSerieCambiataRichiedeRiconfermaPrimaDiRegistrare() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Riepilogo originale = s.prenotazioni.verifica(ricorrente(s)).getValore();
        CasiDiProva.prenotazione(s, DatiDiProva.DATA.plusWeeks(1));
        Esito<Riepilogo> esito = s.prenotazioni.conferma(originale);
        assertEquals(Esito.Stato.RICONFERMA, esito.getStato());
        assertEquals(2, esito.getValore().getDateAmmissibili().size());
        assertEquals(1, s.archivio.getPrenotazioni().size());
        assertTrue(s.archivio.getSerie().isEmpty());
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.conferma(esito.getValore()).getStato());
        assertEquals(3, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testSerieSenzaDateAmmissibiliNonVieneRegistrata() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Set<LocalDate> festive = new HashSet<>(Arrays.asList(DatiDiProva.DATA,
                DatiDiProva.DATA.plusWeeks(1), DatiDiProva.DATA.plusWeeks(2)));
        PrenotazioneService servizio = new PrenotazioneService(s.archivio,
                new DisponibilitaService(s.archivio, festive), s.clock);
        Esito<Riepilogo> esito = servizio.verifica(ricorrente(s));
        assertEquals(Esito.Stato.ERRORE, esito.getStato());
        assertEquals(3, esito.getValore().getDateEscluse().size());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
        assertTrue(s.archivio.getSerie().isEmpty());
    }

    @Test
    public void testModificaValidaESoloCampiConsentiti() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        Aula altra = CasiDiProva.aggiungiAula(s);
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.modifica(p.getIdPrenotazione(),
                new ModificaPrenotazione(altra.getCodice(), "Esame", "Analisi")).getStato());
        assertSame(altra, p.getAula());
        assertSame(s.docente, p.getDocente());
        assertEquals(DatiDiProva.DATA, p.getData());
        assertEquals(DatiDiProva.INIZIO, p.getOraInizio());
        assertEquals(DatiDiProva.FINE, p.getOraFine());
        assertEquals("Esame", p.getTipoAttivita());
    }

    @Test
    public void testModificaVersoAulaOccupataNonCambiaLaPrenotazione() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        Aula altra = CasiDiProva.aggiungiAula(s);
        Docente altro = CasiDiProva.aggiungiDocente(s);
        CasiDiProva.prenotazione(s, altra, altro, DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE);
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.modifica(p.getIdPrenotazione(),
                new ModificaPrenotazione(altra.getCodice(), "Esame", "Analisi")).getStato());
        assertSame(s.aula, p.getAula());
        assertEquals("Lezione", p.getTipoAttivita());
    }

    @Test
    public void testModificaRifiutaPrenotazioneIniziataDatiMancantiOIdAssente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        ModificaPrenotazione dati = new ModificaPrenotazione(1, "Esame", "Analisi");
        assertEquals(Esito.Stato.ERRORE, alMomento(s, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO))
                .modifica(p.getIdPrenotazione(), dati).getStato());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.modifica(p.getIdPrenotazione(), null).getStato());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.modifica(999, dati).getStato());
        assertEquals("Lezione", p.getTipoAttivita());
    }

    @Test
    public void testRicercaFiltraOrdinaEdEscludeLePrenotazioniConcluse() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        CasiDiProva.prenotazione(s, DatiDiProva.DATA.plusWeeks(1));
        Prenotazione prima = s.aggiungiPrenotazione();
        CasiDiProva.prenotazione(s, DatiDiProva.DATA.minusWeeks(1));
        Esito<List<DatiPrenotazione>> esito = s.prenotazioni.cerca(new FiltroPrenotazioni(1, DatiDiProva.EMAIL));
        assertEquals(2, esito.getValore().size());
        assertEquals(prima.getIdPrenotazione(), esito.getValore().get(0).getIdPrenotazione());
        assertTrue(s.prenotazioni.cerca(new FiltroPrenotazioni(99, null)).getValore().isEmpty());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.cerca(null).getStato());
    }

    @Test
    public void testCancellaUnaOccorrenzaLasciandoLeAltre() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        List<Prenotazione> gruppo = CasiDiProva.serie(s, DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1));
        Esito<PianoCancellazione> piano = s.prenotazioni.preparaCancellazione(singola(gruppo.get(0).getIdPrenotazione()));
        assertEquals(Esito.Stato.SUCCESSO, piano.getStato());
        assertEquals(2, s.archivio.getPrenotazioni().size());
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.cancella(piano.getValore()).getStato());
        assertFalse(s.archivio.trovaPrenotazione(gruppo.get(0).getIdPrenotazione()).isPresent());
        assertTrue(s.archivio.trovaPrenotazione(gruppo.get(1).getIdPrenotazione()).isPresent());
    }

    @Test
    public void testCancellaSoloLeOccorrenzeDallaDataScelta() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        List<Prenotazione> gruppo = CasiDiProva.serie(s, DatiDiProva.DATA,
                DatiDiProva.DATA.plusWeeks(1), DatiDiProva.DATA.plusWeeks(2));
        int idSerie = gruppo.get(0).getSerie().get().getIdSerie();
        PianoCancellazione piano = s.prenotazioni.preparaCancellazione(
                serieDa(idSerie, DatiDiProva.DATA.plusWeeks(1))).getValore();
        assertEquals(2, piano.getPrenotazioni().size());
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.cancella(piano).getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
        assertTrue(s.archivio.trovaPrenotazione(gruppo.get(0).getIdPrenotazione()).isPresent());
    }

    @Test
    public void testCancellazioneSerieSottoSogliaRifiutaTuttoIlGruppo() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        List<Prenotazione> gruppo = CasiDiProva.serie(s, DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1));
        PrenotazioneService servizio = alMomento(s,
                DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO).plusSeconds(1));
        int idSerie = gruppo.get(0).getSerie().get().getIdSerie();
        assertEquals(Esito.Stato.ERRORE, servizio.preparaCancellazione(serieDa(idSerie, DatiDiProva.DATA)).getStato());
        assertEquals(2, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testPreavvisoCancellazioneRiferitoAllaRichiestaNonAllaConferma() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        PianoCancellazione piano = s.prenotazioni.preparaCancellazione(singola(p.getIdPrenotazione())).getValore();
        PrenotazioneService dopo = alMomento(s, DatiDiProva.DATA.atStartOfDay());
        assertEquals(Esito.Stato.SUCCESSO, dopo.cancella(piano).getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCancellazioneRifiutaAttivitaIniziataOPianoCambiato() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        PianoCancellazione piano = s.prenotazioni.preparaCancellazione(singola(p.getIdPrenotazione())).getValore();
        assertEquals(Esito.Stato.ERRORE, alMomento(s, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO))
                .cancella(piano).getStato());
        p.aggiorna(s.aula, "Esame", "Analisi", LocalDateTime.now(s.clock));
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.cancella(piano).getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testCancellazioneRifiutaSelezioniEPianiNonValidi() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.preparaCancellazione(null).getStato());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.preparaCancellazione(singola(999)).getStato());
        assertEquals(Esito.Stato.ERRORE, s.prenotazioni.cancella(null).getStato());
    }
}
