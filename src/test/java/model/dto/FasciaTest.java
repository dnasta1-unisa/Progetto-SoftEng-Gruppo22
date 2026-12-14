package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class FasciaTest {
    @Test
    public void testOccupazioneDeveEssereCoerenteConLaPrenotazione() {
        DatiPrenotazione p = DatiPrenotazione.convertiInDati(DatiDiProva.prenotazione());
        Fascia fascia = new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE, true, p);

        assertEquals(DatiDiProva.INIZIO, fascia.getOraInizio());
        assertEquals(DatiDiProva.FINE, fascia.getOraFine());
        assertTrue(fascia.isOccupata());
        assertSame(p, fascia.getPrenotazione());
        assertThrows(IllegalArgumentException.class,
                () -> new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE, true, null));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        Fascia primo = new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE, false, null);
        Fascia secondo = new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE, false, null);
        Fascia modificato = new Fascia(DatiDiProva.FINE, DatiDiProva.FINE.plusHours(1), false, null);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }

    @Test
    public void testDurataDiversaDaUnOraEFineNonSuccessivaRifiutate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fascia(DatiDiProva.INIZIO, DatiDiProva.INIZIO, false, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE.plusHours(1), false, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Fascia(DatiDiProva.INIZIO, DatiDiProva.FINE, false,
                        DatiPrenotazione.convertiInDati(DatiDiProva.prenotazione())));
    }
}
