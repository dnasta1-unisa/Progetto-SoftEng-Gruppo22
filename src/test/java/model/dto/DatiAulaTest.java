package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.domain.aule.Aula;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class DatiAulaTest {
    @Test
    public void testConversioneConservaUnaCopiaDeiDati() {
        Aula aula = DatiDiProva.aula();
        DatiAula copia = DatiAula.convertiInDati(aula);
        aula.aggiorna("Aula B", "Edificio G", 3, 100);

        assertEquals(Integer.valueOf(1), copia.getCodice());
        assertEquals("Aula A", copia.getNome());
        assertEquals("Edificio F", copia.getEdificio());
        assertEquals(2, copia.getPiano());
        assertEquals(80, copia.getCapienza());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        DatiAula primo = new DatiAula(1, "A", "F", 2, 80);
        DatiAula secondo = new DatiAula(1, "A", "F", 2, 80);
        DatiAula modificato = new DatiAula(1, "A", "F", 2, 100);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }

    @Test
    public void testConversioneRifiutaUnOggettoMancante() {
        assertThrows(NullPointerException.class, () -> DatiAula.convertiInDati(null));
    }
}
