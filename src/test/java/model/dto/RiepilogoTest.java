package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import java.time.LocalDate;
import java.util.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class RiepilogoTest {
    @Test
    public void testDateAmmesseEdEscluseSonoCopieNonModificabili() {
        Richiesta richiesta = DatiDiProva.richiesta(1);
        List<LocalDate> ammesse = new ArrayList<>(Collections.singletonList(DatiDiProva.DATA));
        Map<LocalDate, String> escluse = new LinkedHashMap<>();
        escluse.put(DatiDiProva.DATA.plusWeeks(1), "Aula occupata");
        Riepilogo riepilogo = new Riepilogo(richiesta, ammesse, escluse);
        ammesse.clear();
        escluse.clear();

        assertSame(richiesta, riepilogo.getRichiesta());
        assertEquals(Collections.singletonList(DatiDiProva.DATA), riepilogo.getDateAmmissibili());
        assertEquals("Aula occupata", riepilogo.getDateEscluse().get(DatiDiProva.DATA.plusWeeks(1)));
        assertThrows(UnsupportedOperationException.class, () -> riepilogo.getDateAmmissibili().clear());
        assertThrows(UnsupportedOperationException.class, () -> riepilogo.getDateEscluse().clear());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        Riepilogo primo = new Riepilogo(DatiDiProva.richiesta(1), Collections.singletonList(DatiDiProva.DATA), Collections.emptyMap());
        Riepilogo secondo = new Riepilogo(DatiDiProva.richiesta(1), Collections.singletonList(DatiDiProva.DATA), Collections.emptyMap());
        Riepilogo modificato = new Riepilogo(DatiDiProva.richiesta(1), Collections.emptyList(), Collections.singletonMap(DatiDiProva.DATA, "Aula occupata"));
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
