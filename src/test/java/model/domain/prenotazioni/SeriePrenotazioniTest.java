package model.domain.prenotazioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import java.time.DayOfWeek;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class SeriePrenotazioniTest {
    @Test
    public void testSerieSettimanaleConPeriodoValido() {
        SeriePrenotazioni serie = new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(2), DatiDiProva.INIZIO, DatiDiProva.FINE);

        assertEquals(1, serie.getIdSerie());
        assertEquals(DayOfWeek.TUESDAY, serie.getGiornoSettimana());
        assertEquals(DatiDiProva.DATA, serie.getDataInizio());
        assertEquals(DatiDiProva.DATA.plusWeeks(2), serie.getDataFine());
        assertEquals(DatiDiProva.INIZIO, serie.getOraInizio());
        assertEquals(DatiDiProva.FINE, serie.getOraFine());
    }

    @Test
    public void testCodiciLimiteECodiciNonValidi() {
        for (int id : new int[]{1, 999999}) {
            assertEquals(id, new SeriePrenotazioni(id, DayOfWeek.TUESDAY,
                    DatiDiProva.DATA, DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE).getIdSerie());
        }
        for (int id : new int[]{0, -1, 1000000}) {
            assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(id, DayOfWeek.TUESDAY,
                    DatiDiProva.DATA, DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE));
        }
    }

    @Test
    public void testWeekendEGiornoMancanteRifiutati() {
        for (DayOfWeek giorno : new DayOfWeek[]{null, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY}) {
            assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(1, giorno,
                    DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1), DatiDiProva.INIZIO, DatiDiProva.FINE));
        }
    }

    @Test
    public void testPeriodiInvertitiOIncompletiRifiutati() {
        assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA.minusDays(1), DatiDiProva.INIZIO, DatiDiProva.FINE));
        assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                null, DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE));
        assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                DatiDiProva.DATA, null, DatiDiProva.INIZIO, DatiDiProva.FINE));
    }

    @Test
    public void testIntervalloOrarioNonValidoRifiutato() {
        assertThrows(IllegalArgumentException.class, () -> new SeriePrenotazioni(1, DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA, DatiDiProva.FINE, DatiDiProva.INIZIO));
    }
}
