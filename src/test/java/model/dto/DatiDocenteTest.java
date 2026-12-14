package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.domain.docenti.Docente;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class DatiDocenteTest {
    @Test
    public void testConversioneIndipendenteDalleModificheAnagrafiche() {
        Docente docente = DatiDiProva.docente();
        DatiDocente copia = DatiDocente.convertiInDati(docente);
        docente.aggiorna("Luca", "Bianchi");

        assertEquals(DatiDiProva.EMAIL, copia.getEmail());
        assertEquals("Mario", copia.getNome());
        assertEquals("Rossi", copia.getCognome());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        DatiDocente primo = new DatiDocente(DatiDiProva.EMAIL, "Mario", "Rossi");
        DatiDocente secondo = new DatiDocente(DatiDiProva.EMAIL, "Mario", "Rossi");
        DatiDocente modificato = new DatiDocente(DatiDiProva.EMAIL, "Luca", "Rossi");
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
        assertThrows(NullPointerException.class, () -> DatiDocente.convertiInDati(null));
    }
}
