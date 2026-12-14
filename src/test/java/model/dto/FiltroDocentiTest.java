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
public class FiltroDocentiTest {
    @Test
    public void testRicercaPerEmailSenzaFiltriAnagrafici() {
        FiltroDocenti filtro = new FiltroDocenti(null, null, DatiDiProva.EMAIL);

        assertNull(filtro.getNome());
        assertNull(filtro.getCognome());
        assertEquals(DatiDiProva.EMAIL, filtro.getEmail());
        assertEquals(filtro, new FiltroDocenti(null, null, DatiDiProva.EMAIL));
        assertNotEquals(filtro, new FiltroDocenti("Mario", null, null));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        FiltroDocenti primo = new FiltroDocenti("Mario", "Rossi", null);
        FiltroDocenti secondo = new FiltroDocenti("Mario", "Rossi", null);
        FiltroDocenti modificato = new FiltroDocenti("Luca", "Rossi", null);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
