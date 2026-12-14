package integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import controller.*;
import model.dto.*;
import model.service.*;
import model.domain.prenotazioni.Prenotazione;
import persistence.archiviooperativo.*;
import persistence.storico.*;
import support.DatiDiProva;

/**
 * @brief Prove di integrazione dei flussi, separate dai test delle singole classi.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class FlussoCompletoTest {
    @TempDir
    public Path cartella;

    @Test
    public void testPrenotazioneStoricoEliminazioneAnagraficheERicaricamento() throws IOException {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PersistenzaBinaria file = new PersistenzaBinaria(cartella.resolve("archivio"));
        Path percorsoCsv = cartella.resolve("storico.csv");
        PersistenzaStoricoCSV csv = new PersistenzaStoricoCSV(percorsoCsv);
        csv.inizializza();
        Riepilogo riepilogo = s.prenotazioni.verifica(DatiDiProva.richiesta(1)).getValore();
        assertEquals(Esito.Stato.SUCCESSO, s.prenotazioni.conferma(riepilogo).getStato());
        Prenotazione p = s.archivio.getPrenotazioni().get(0);
        file.salva(s.archivio);

        StoricoService inizio = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.INIZIO)));
        assertEquals(Esito.Stato.SUCCESSO, inizio.aggiorna().getStato());
        assertTrue(csv.contieneVoce(p.getIdPrenotazione()));
        byte[] storicoPrima = Files.readAllBytes(percorsoCsv);

        StoricoService fine = new StoricoService(s.archivio, file, csv,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        assertEquals(Esito.Stato.SUCCESSO, fine.aggiorna().getStato());
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
        AnagraficaService anagrafiche = new AnagraficaService(s.archivio, s.disponibilita,
                DatiDiProva.orologio(DatiDiProva.DATA.atTime(DatiDiProva.FINE)));
        PianoCancellazione aula = anagrafiche.preparaEliminazione(new Selezione(
                Selezione.TipoSelezione.AULA, 1, null, null, null, null)).getValore();
        assertEquals(Esito.Stato.SUCCESSO, anagrafiche.elimina(aula).getStato());
        PianoCancellazione docente = anagrafiche.preparaEliminazione(new Selezione(
                Selezione.TipoSelezione.DOCENTE, null, DatiDiProva.EMAIL, null, null, null)).getValore();
        assertEquals(Esito.Stato.SUCCESSO, anagrafiche.elimina(docente).getStato());
        file.salva(s.archivio);
        Archivio riletto = file.carica();
        assertTrue(riletto.getAule().isEmpty());
        assertTrue(riletto.getDocenti().isEmpty());
        assertTrue(riletto.getPrenotazioni().isEmpty());
        assertEquals(2L, riletto.getContatori().getProssimoIdPrenotazione());
        assertArrayEquals(storicoPrima, Files.readAllBytes(percorsoCsv));
        assertTrue(csv.contieneVoce(p.getIdPrenotazione()));
    }

    @Test
    public void testCollaborazioneControllerPerInserimentoModificaECancellazione() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        AuleController aule = new AuleController(s.anagrafica, s.disponibilita);
        DocentiController docenti = new DocentiController(s.anagrafica, s.prenotazioni);
        PrenotazioniController prenotazioni = new PrenotazioniController(s.prenotazioni);
        assertEquals(Esito.Stato.SUCCESSO,
                aule.salvaAula(null, new DatiAula(null, "Aula Demo", "Edificio D", 0, 100)).getStato());
        assertEquals(Esito.Stato.SUCCESSO,
                docenti.salvaDocente(null, new DatiDocente("demo@unisa.it", "Anna", "Verdi")).getStato());
        assertEquals(1, aule.cercaAule(new FiltroAule(2, null, null, null, null, null, null, null)).getValore().size());
        assertEquals(1, docenti.cercaDocenti(new FiltroDocenti(null, null, "demo@unisa.it")).getValore().size());
        Richiesta richiesta = new Richiesta(2, "demo@unisa.it", "Lezione", "Analisi",
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, false, null, null);
        Esito<Riepilogo> verifica = prenotazioni.verificaRichiesta(richiesta);
        assertEquals(Esito.Stato.SUCCESSO, verifica.getStato());
        assertEquals(Esito.Stato.SUCCESSO, prenotazioni.confermaPrenotazione(verifica.getValore()).getStato());
        long id = prenotazioni.cercaPrenotazioni(new FiltroPrenotazioni(2, "demo@unisa.it"))
                .getValore().get(0).getIdPrenotazione();
        assertEquals(Esito.Stato.SUCCESSO,
                prenotazioni.modificaPrenotazione(id, new ModificaPrenotazione(2, "Esame", "Analisi")).getStato());
        assertEquals("Esame", docenti.prenotazioniDocente("demo@unisa.it").getValore().get(0).getTipoAttivita());
        assertTrue(aule.mostraDisponibilita(2, DatiDiProva.DATA).getValore().get(0).isOccupata());
        PianoCancellazione piano = prenotazioni.preparaCancellazione(new Selezione(
                Selezione.TipoSelezione.PRENOTAZIONE, null, null, id, null, null)).getValore();
        assertEquals(Esito.Stato.SUCCESSO, prenotazioni.confermaCancellazione(piano).getStato());
        assertTrue(prenotazioni.cercaPrenotazioni(new FiltroPrenotazioni(2, null)).getValore().isEmpty());
        assertEquals(Esito.Stato.SUCCESSO, aule.confermaEliminazione(aule.preparaEliminazione(2).getValore()).getStato());
        assertEquals(Esito.Stato.SUCCESSO,
                docenti.confermaEliminazione(docenti.preparaEliminazione("demo@unisa.it").getValore()).getStato());
        assertEquals(1, s.archivio.getAule().size());
        assertEquals(1, s.archivio.getDocenti().size());
    }
}
