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
public class FiltroAuleTest {
    @Test
    public void testConservaICriteriDiRicercaCombinati() {
        FiltroAule filtro = new FiltroAule(1, "Aula A", "Edificio F", 50, 100,
                DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE);

        assertEquals(Integer.valueOf(1), filtro.getCodice());
        assertEquals("Aula A", filtro.getNome());
        assertEquals("Edificio F", filtro.getEdificio());
        assertEquals(Integer.valueOf(50), filtro.getCapienzaMin());
        assertEquals(Integer.valueOf(100), filtro.getCapienzaMax());
        assertEquals(DatiDiProva.DATA, filtro.getData());
        assertEquals(DatiDiProva.INIZIO, filtro.getOraInizio());
        assertEquals(DatiDiProva.FINE, filtro.getOraFine());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        FiltroAule primo = new FiltroAule(null, null, null, 50, 100, null, null, null);
        FiltroAule secondo = new FiltroAule(null, null, null, 50, 100, null, null, null);
        FiltroAule modificato = new FiltroAule(null, null, null, 80, 100, null, null, null);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
