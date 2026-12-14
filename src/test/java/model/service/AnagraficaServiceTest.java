package model.service;
import support.CasiDiProva;
import java.time.*;
import java.util.*;
import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.dto.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class AnagraficaServiceTest {
    @Test
    public void testEmailDuplicataRifiutataSenzaModificareIlDocenteEsistente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Esito<Void> esito = s.anagrafica.salvaDocente(null,
                new DatiDocente(DatiDiProva.EMAIL, "Luca", "Bianchi"));

        assertEquals(Esito.Stato.ERRORE, esito.getStato());
        assertEquals(1, s.archivio.getDocenti().size());
        assertSame(s.docente, s.archivio.trovaDocente(DatiDiProva.EMAIL).get());
        assertEquals("Mario", s.docente.getNome());
        assertEquals("Rossi", s.docente.getCognome());
    }

    private Selezione selezionaAula(int codice) {
        return new Selezione(Selezione.TipoSelezione.AULA, codice, null, null, null, null);
    }

    private Selezione selezionaDocente(String email) {
        return new Selezione(Selezione.TipoSelezione.DOCENTE, null, email, null, null, null);
    }

    private AnagraficaService alMomento(DatiDiProva.Scenario s, LocalDateTime ora) {
        return new AnagraficaService(s.archivio, s.disponibilita, DatiDiProva.orologio(ora));
    }

    @Test
    public void testInserimentoAulaAssegnaUnCodiceEModificaPreservaLOggetto() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.SUCCESSO, s.anagrafica.salvaAula(null,
                new DatiAula(null, "Aula B", "Edificio G", 1, 100)).getStato());
        Aula nuova = s.archivio.trovaAula(2).get();
        assertEquals(Esito.Stato.SUCCESSO, s.anagrafica.salvaAula(2,
                new DatiAula(2, "Aula C", "Edificio G", 1, 150)).getStato());
        assertSame(nuova, s.archivio.trovaAula(2).get());
        assertEquals("Aula C", nuova.getNome());
        assertEquals(150, nuova.getCapienza());
    }

    @Test
    public void testAulaDuplicataEIdentificativiIncoerentiVengonoRifiutati() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaAula(null,
                new DatiAula(null, "aula a", "edificio f", 2, 100)).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaAula(1,
                new DatiAula(2, "B", "G", 1, 80)).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaAula(99,
                new DatiAula(99, "B", "G", 1, 80)).getStato());
        assertEquals(1, s.archivio.getAule().size());
    }

    @Test
    public void testNomeECognomeModificabiliEmailInvariataEPrenotazioniCollegate() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        assertEquals(Esito.Stato.SUCCESSO, s.anagrafica.salvaDocente(DatiDiProva.EMAIL,
                new DatiDocente(DatiDiProva.EMAIL, "Luca", "Bianchi")).getStato());
        assertSame(s.docente, p.getDocente());
        assertEquals("Luca", p.getDocente().getNome());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaDocente(DatiDiProva.EMAIL,
                new DatiDocente("nuova@unisa.it", "Luca", "Bianchi")).getStato());
        assertEquals(DatiDiProva.EMAIL, s.docente.getEmail());
        assertFalse(s.archivio.trovaDocente("nuova@unisa.it").isPresent());
    }

    @Test
    public void testInserimentoDocenteValidoEDatiNonValidi() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.SUCCESSO, s.anagrafica.salvaDocente(null,
                new DatiDocente("l.bianchi@unisa.it", "Luca", "Bianchi")).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaDocente(null,
                new DatiDocente("m@gmail.com", "Mario", "Rossi")).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.salvaDocente("assente@unisa.it",
                new DatiDocente("assente@unisa.it", "Mario", "Rossi")).getStato());
        assertEquals(2, s.archivio.getDocenti().size());
    }

    @Test
    public void testRicercaAulePerNomeCapienzaEOrdinamento() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Aula altra = CasiDiProva.aggiungiAula(s);
        FiltroAule filtro = new FiltroAule(null, "aula", null, 100, 150, null, null, null);
        List<DatiAula> trovate = s.anagrafica.cercaAule(filtro).getValore();
        assertEquals(1, trovate.size());
        assertEquals(Integer.valueOf(altra.getCodice()), trovate.get(0).getCodice());
        assertEquals(2, s.anagrafica.cercaAule(new FiltroAule(null, null, null, null, null, null, null, null))
                .getValore().size());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.cercaAule(
                new FiltroAule(null, null, null, 150, 100, null, null, null)).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.cercaAule(null).getStato());
    }

    @Test
    public void testRicercaAuleDisponibiliEscludeQuelleOccupateNellIntervallo() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        Aula libera = CasiDiProva.aggiungiAula(s);
        FiltroAule filtro = new FiltroAule(null, null, null, null, null, DatiDiProva.DATA,
                DatiDiProva.INIZIO, DatiDiProva.FINE);
        List<DatiAula> trovate = s.anagrafica.cercaAule(filtro).getValore();
        assertEquals(1, trovate.size());
        assertEquals(Integer.valueOf(libera.getCodice()), trovate.get(0).getCodice());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.cercaAule(
                new FiltroAule(null, null, null, null, null, null, DatiDiProva.INIZIO, DatiDiProva.FINE)).getStato());
    }

    @Test
    public void testRicercaDocentiOrdinaEApplicaFiltriAnagraficiOEmail() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        CasiDiProva.aggiungiDocente(s);
        List<DatiDocente> tutti = s.anagrafica.cercaDocenti(new FiltroDocenti(null, null, null)).getValore();
        assertEquals("Bianchi", tutti.get(0).getCognome());
        assertEquals("Rossi", tutti.get(1).getCognome());
        assertEquals(1, s.anagrafica.cercaDocenti(new FiltroDocenti("MAR", "ross", null)).getValore().size());
        assertEquals(1, s.anagrafica.cercaDocenti(new FiltroDocenti(null, null, DatiDiProva.EMAIL)).getValore().size());
        assertEquals(Esito.Stato.ERRORE,
                s.anagrafica.cercaDocenti(new FiltroDocenti("Mario", null, DatiDiProva.EMAIL)).getStato());
    }

    @Test
    public void testEliminazioneAulaRimuoveLePrenotazioniFutureAncheSottoVentiquattroOre() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        AnagraficaService servizio = alMomento(s, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO).minusSeconds(1));
        Esito<PianoCancellazione> piano = servizio.preparaEliminazione(selezionaAula(s.aula.getCodice()));
        assertEquals(Esito.Stato.SUCCESSO, piano.getStato());
        assertTrue(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());
        assertEquals(Esito.Stato.SUCCESSO, servizio.elimina(piano.getValore()).getStato());
        assertFalse(s.archivio.trovaAula(s.aula.getCodice()).isPresent());
        assertFalse(s.archivio.trovaPrenotazione(p.getIdPrenotazione()).isPresent());
        assertTrue(s.archivio.trovaDocente(DatiDiProva.EMAIL).isPresent());
    }

    @Test
    public void testEliminazioneDocenteNonToccaLePrenotazioniDiAltriDocenti() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione rimossa = s.aggiungiPrenotazione();
        Aula altraAula = CasiDiProva.aggiungiAula(s);
        Docente altroDocente = CasiDiProva.aggiungiDocente(s);
        Prenotazione conservata = CasiDiProva.prenotazione(s, altraAula, altroDocente,
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE);
        PianoCancellazione piano = s.anagrafica.preparaEliminazione(selezionaDocente(DatiDiProva.EMAIL)).getValore();
        assertEquals(Esito.Stato.SUCCESSO, s.anagrafica.elimina(piano).getStato());
        assertFalse(s.archivio.trovaDocente(DatiDiProva.EMAIL).isPresent());
        assertFalse(s.archivio.trovaPrenotazione(rimossa.getIdPrenotazione()).isPresent());
        assertTrue(s.archivio.trovaPrenotazione(conservata.getIdPrenotazione()).isPresent());
    }

    @Test
    public void testEliminazioneBloccataDuranteUnaAttivita() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        AnagraficaService servizio = alMomento(s, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO));
        assertEquals(Esito.Stato.ERRORE, servizio.preparaEliminazione(selezionaAula(1)).getStato());
        assertEquals(Esito.Stato.ERRORE, servizio.preparaEliminazione(selezionaDocente(DatiDiProva.EMAIL)).getStato());
        assertEquals(1, s.archivio.getPrenotazioni().size());
    }

    @Test
    public void testEliminazioneRichiedeNuovoRiepilogoSeIDatiCambiano() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PianoCancellazione piano = s.anagrafica.preparaEliminazione(selezionaAula(1)).getValore();
        s.aula.aggiorna("Aula B", "Edificio F", 2, 100);
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.elimina(piano).getStato());
        assertTrue(s.archivio.trovaAula(1).isPresent());
    }

    @Test
    public void testEliminazioneRifiutaSelezioniAssentiOPrenotazioniConcluseDaStoricizzare() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.preparaEliminazione(null).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.preparaEliminazione(selezionaAula(99)).getStato());
        assertEquals(Esito.Stato.ERRORE, s.anagrafica.elimina(null).getStato());
        s.aggiungiPrenotazione();
        assertEquals(Esito.Stato.ERRORE, alMomento(s, DatiDiProva.DATA.atTime(DatiDiProva.FINE))
                .preparaEliminazione(selezionaAula(1)).getStato());
    }
}
