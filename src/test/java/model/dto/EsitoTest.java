package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class EsitoTest {
    @Test
    public void testEsitoDiRiconfermaTrasportaMessaggioEValore() {
        Esito<String> esito = new Esito<>(Esito.Stato.RICONFERMA,
                "Confermare il nuovo riepilogo", "nuovo riepilogo");

        assertEquals(Esito.Stato.RICONFERMA, esito.getStato());
        assertEquals("Confermare il nuovo riepilogo", esito.getMessaggio());
        assertEquals("nuovo riepilogo", esito.getValore());
        assertThrows(NullPointerException.class, () -> new Esito<String>(null, "", null));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        Esito<String> primo = new Esito<String>(Esito.Stato.SUCCESSO, "Completato", "dato");
        Esito<String> secondo = new Esito<String>(Esito.Stato.SUCCESSO, "Completato", "dato");
        Esito<String> modificato = new Esito<String>(Esito.Stato.ERRORE, "Completato", "dato");
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
