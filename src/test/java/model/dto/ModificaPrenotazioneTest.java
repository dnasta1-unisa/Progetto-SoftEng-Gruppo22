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
public class ModificaPrenotazioneTest {
    @Test
    public void testTrasportaINuoviDatiModificabili() {
        ModificaPrenotazione modifica = new ModificaPrenotazione(2, "Esame", "Analisi");

        assertEquals(2, modifica.getCodiceAula());
        assertEquals("Esame", modifica.getTipoAttivita());
        assertEquals("Analisi", modifica.getDenominazioneAttivita());
        assertEquals(modifica, new ModificaPrenotazione(2, "Esame", "Analisi"));
        assertNotEquals(modifica, new ModificaPrenotazione(1, "Esame", "Analisi"));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        ModificaPrenotazione primo = new ModificaPrenotazione(1, "Lezione", "Analisi");
        ModificaPrenotazione secondo = new ModificaPrenotazione(1, "Lezione", "Analisi");
        ModificaPrenotazione modificato = new ModificaPrenotazione(1, "Esame", "Analisi");
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
