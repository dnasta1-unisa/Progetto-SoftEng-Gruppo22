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
public class FiltroPrenotazioniTest {
    @Test
    public void testDistingueFiltroCombinatoDaElencoCompleto() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(1, DatiDiProva.EMAIL);

        assertEquals(Integer.valueOf(1), filtro.getCodiceAula());
        assertEquals(DatiDiProva.EMAIL, filtro.getEmail());
        assertNotEquals(filtro, new FiltroPrenotazioni(null, null));
        assertEquals(filtro, new FiltroPrenotazioni(1, DatiDiProva.EMAIL));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        FiltroPrenotazioni primo = new FiltroPrenotazioni(1, DatiDiProva.EMAIL);
        FiltroPrenotazioni secondo = new FiltroPrenotazioni(1, DatiDiProva.EMAIL);
        FiltroPrenotazioni modificato = new FiltroPrenotazioni(2, DatiDiProva.EMAIL);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
