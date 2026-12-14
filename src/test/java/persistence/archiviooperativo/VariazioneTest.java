package persistence.archiviooperativo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import java.util.*;
import model.dto.*;
import model.domain.prenotazioni.Prenotazione;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class VariazioneTest {
    @Test
    public void testVariantiIdentificanoLOperazioneEProteggonoLeListe() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        List<Prenotazione> prenotazioni = new ArrayList<>(Collections.singletonList(p));
        List<Long> id = new ArrayList<>(Collections.singletonList(p.getIdPrenotazione()));
        Selezione selezione = new Selezione(Selezione.TipoSelezione.AULA,
                s.aula.getCodice(), null, null, null, null);
        Variazione.InserisciPrenotazioni inserimento = new Variazione.InserisciPrenotazioni(null, prenotazioni);
        Variazione.RimuoviPrenotazioni rimozione = new Variazione.RimuoviPrenotazioni(id);
        Variazione.EliminaAnagrafica eliminazione = new Variazione.EliminaAnagrafica(selezione, id);
        Variazione.RipristinaPrenotazioni ripristino = new Variazione.RipristinaPrenotazioni(prenotazioni);
        Variazione[] variazioni = {
            new Variazione.InserisciAula(s.aula),
            new Variazione.AggiornaAula(s.aula.getCodice(), DatiAula.convertiInDati(s.aula)),
            new Variazione.InserisciDocente(s.docente),
            new Variazione.AggiornaDocente(DatiDiProva.EMAIL, DatiDocente.convertiInDati(s.docente)),
            inserimento,
            new Variazione.ModificaPrenotazione(p.getIdPrenotazione(),
                    new ModificaPrenotazione(s.aula.getCodice(), "Esame", "Analisi"),
                    DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO)),
            rimozione, eliminazione, ripristino
        };

        Set<Variazione.TipoVariazione> tipi = EnumSet.noneOf(Variazione.TipoVariazione.class);
        for (Variazione variazione : variazioni) { tipi.add(variazione.getTipo()); }
        assertEquals(EnumSet.allOf(Variazione.TipoVariazione.class), tipi);
        prenotazioni.clear();
        id.clear();
        assertEquals(1, inserimento.getPrenotazioni().size());
        assertEquals(Collections.singletonList(p.getIdPrenotazione()), rimozione.getIdPrenotazioni());
        assertEquals(1, eliminazione.getIdPrenotazioni().size());
        assertEquals(1, ripristino.getPrenotazioni().size());
        assertThrows(UnsupportedOperationException.class, () -> inserimento.getPrenotazioni().clear());
    }

    @Test
    public void testLeVariantiTrasportanoIDatiPerLArchivio() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        DatiAula datiAula = DatiAula.convertiInDati(s.aula);
        DatiDocente datiDocente = DatiDocente.convertiInDati(s.docente);
        Variazione.InserisciAula inserisciAula = new Variazione.InserisciAula(s.aula);
        Variazione.InserisciDocente inserisciDocente = new Variazione.InserisciDocente(s.docente);
        Variazione.AggiornaAula aggiornaAula = new Variazione.AggiornaAula(1, datiAula);
        Variazione.AggiornaDocente aggiornaDocente = new Variazione.AggiornaDocente(DatiDiProva.EMAIL, datiDocente);
        ModificaPrenotazione dati = new ModificaPrenotazione(1, "Esame", "Analisi");
        java.time.LocalDateTime ora = java.time.LocalDateTime.now(s.clock);
        Variazione.ModificaPrenotazione modifica = new Variazione.ModificaPrenotazione(p.getIdPrenotazione(), dati, ora);
        assertSame(s.aula, inserisciAula.getAula());
        assertEquals(Variazione.TipoVariazione.INSERISCI_AULA, inserisciAula.getTipo());
        assertSame(s.docente, inserisciDocente.getDocente());
        assertEquals(Variazione.TipoVariazione.INSERISCI_DOCENTE, inserisciDocente.getTipo());
        assertEquals(1, aggiornaAula.getCodice());
        assertSame(datiAula, aggiornaAula.getDati());
        assertEquals(Variazione.TipoVariazione.AGGIORNA_AULA, aggiornaAula.getTipo());
        assertEquals(DatiDiProva.EMAIL, aggiornaDocente.getEmail());
        assertSame(datiDocente, aggiornaDocente.getDati());
        assertEquals(Variazione.TipoVariazione.AGGIORNA_DOCENTE, aggiornaDocente.getTipo());
        assertEquals(p.getIdPrenotazione(), modifica.getIdPrenotazione());
        assertSame(dati, modifica.getDati());
        assertEquals(ora, modifica.getIstante());
        assertEquals(Variazione.TipoVariazione.MODIFICA_PRENOTAZIONE, modifica.getTipo());
    }
}
