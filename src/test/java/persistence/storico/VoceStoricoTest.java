package persistence.storico;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.domain.prenotazioni.*;
import java.time.DayOfWeek;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class VoceStoricoTest {
    @Test
    public void testLoStoricoConservaCopieIndipendentiDalleAnagrafiche() {
        SeriePrenotazioni serie = new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1), DatiDiProva.INIZIO, DatiDiProva.FINE);
        Prenotazione p = new Prenotazione(1L, DatiDiProva.aula(), DatiDiProva.docente(),
                "Lezione", "Analisi", DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, serie);
        VoceStorico voce = new VoceStorico(p, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO));
        p.getAula().aggiorna("Aula B", "Edificio G", 4, 100);
        p.getDocente().aggiorna("Luca", "Bianchi");

        assertEquals(1L, voce.getIdPrenotazione());
        assertEquals(DatiDiProva.DATA.atTime(DatiDiProva.INIZIO), voce.getIstanteRegistrazione());
        assertEquals(1, voce.getDatiAula().getCodice());
        assertEquals("Aula A", voce.getDatiAula().getNome());
        assertEquals("Edificio F", voce.getDatiAula().getEdificio());
        assertEquals(2, voce.getDatiAula().getPiano());
        assertEquals(80, voce.getDatiAula().getCapienza());
        assertEquals("Mario", voce.getDatiDocente().getNome());
        assertEquals("Rossi", voce.getDatiDocente().getCognome());
        assertEquals(DatiDiProva.EMAIL, voce.getDatiDocente().getEmail());
        assertEquals("Lezione", voce.getDatiAttivita().getTipoAttivita());
        assertEquals("Analisi", voce.getDatiAttivita().getDenominazioneAttivita());
        assertEquals(DatiDiProva.DATA, voce.getDatiAttivita().getData());
        assertEquals(DatiDiProva.INIZIO, voce.getDatiAttivita().getOraInizio());
        assertEquals(DatiDiProva.FINE, voce.getDatiAttivita().getOraFine());
        assertEquals(1, voce.getDatiSerie().get().getIdSerie());
        assertEquals(DayOfWeek.TUESDAY, voce.getDatiSerie().get().getGiornoSettimana());
        assertEquals(DatiDiProva.DATA, voce.getDatiSerie().get().getDataInizio());
        assertEquals(DatiDiProva.DATA.plusWeeks(1), voce.getDatiSerie().get().getDataFine());
        assertEquals(DatiDiProva.INIZIO, voce.getDatiSerie().get().getOraInizio());
        assertEquals(DatiDiProva.FINE, voce.getDatiSerie().get().getOraFine());
    }

    @Test
    public void testPrenotazioneSingolaNonHaDatiDiSerie() {
        VoceStorico voce = new VoceStorico(DatiDiProva.prenotazione(),
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO));
        assertFalse(voce.getDatiSerie().isPresent());
    }

    @Test
    public void testDatiObbligatoriMancantiRifiutati() {
        assertThrows(IllegalArgumentException.class,
                () -> new VoceStorico(null, DatiDiProva.DATA.atTime(DatiDiProva.INIZIO)));
        assertThrows(IllegalArgumentException.class, () -> new VoceStorico(DatiDiProva.prenotazione(), null));
    }
}
