package model.dto;
import support.DatiDiProva;
import java.util.Collections;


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
public class RichiestaTest {
    @Test
    public void testRichiestaRicorrenteConservaIParametriDellaSerie() {
        Richiesta richiesta = new Richiesta(1, DatiDiProva.EMAIL, "Lezione", "Analisi",
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, true,
                DayOfWeek.TUESDAY, DatiDiProva.DATA.plusWeeks(2));

        assertEquals(1, richiesta.getCodiceAula());
        assertEquals(DatiDiProva.EMAIL, richiesta.getEmail());
        assertEquals("Lezione", richiesta.getTipoAttivita());
        assertEquals("Analisi", richiesta.getDenominazioneAttivita());
        assertEquals(DatiDiProva.DATA, richiesta.getDataInizio());
        assertEquals(DatiDiProva.INIZIO, richiesta.getOraInizio());
        assertEquals(DatiDiProva.FINE, richiesta.getOraFine());
        assertTrue(richiesta.isRicorrente());
        assertEquals(DayOfWeek.TUESDAY, richiesta.getGiornoSettimana());
        assertEquals(DatiDiProva.DATA.plusWeeks(2), richiesta.getDataFine());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        Richiesta primo = DatiDiProva.richiesta(1);
        Richiesta secondo = DatiDiProva.richiesta(1);
        Richiesta modificato = DatiDiProva.richiesta(2);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
