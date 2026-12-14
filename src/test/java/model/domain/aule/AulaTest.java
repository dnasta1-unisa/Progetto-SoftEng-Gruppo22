/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model.domain.aule;
import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @brief Verifica il comportamento della classe Aula.
 *
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class AulaTest {

    /**
     * @brief Verifica che il costruttore conservi i dati validi ricevuti.
     */
    @Test
    public void testCostruttoreConDatiValidi() {

        // Creo un'aula con dati validi.
        Aula aula = new Aula(1, "Aula A", "Edificio F", 2, 80);

        // Controllo le informazioni conservate nell'oggetto.
        assertEquals(1, aula.getCodice());
        assertEquals("Aula A", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(80, aula.getCapienza());
    }

    @Test
    public void testAggiornamentoValidoPreservaIlCodice() {
        Aula aula = new Aula(7, "Aula A", "Edificio F", 2, 80);
        aula.aggiorna("Aula B", "Edificio G", 3, 100);
        assertEquals(7, aula.getCodice());
        assertEquals("Aula B", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals(3, aula.getPiano());
        assertEquals(100, aula.getCapienza());
    }

    @Test
    public void testPianiLimiteAccettati() {
        assertEquals(0, new Aula(1, "A", "F", 0, 80).getPiano());
        assertEquals(9, new Aula(1, "A", "F", 9, 80).getPiano());
    }

    @Test
    public void testPianiFuoriLimiteRifiutati() {
        for (int piano : new int[]{-1, 10}) {
            assertThrows(IllegalArgumentException.class, () -> new Aula(1, "A", "F", piano, 80));
        }
    }

    @Test
    public void testCapienzeLimiteAccettate() {
        assertEquals(1, new Aula(1, "A", "F", 0, 1).getCapienza());
        assertEquals(9999, new Aula(1, "A", "F", 0, 9999).getCapienza());
    }

    @Test
    public void testCapienzeFuoriLimiteRifiutate() {
        for (int capienza : new int[]{-1, 0, 10000}) {
            assertThrows(IllegalArgumentException.class, () -> new Aula(1, "A", "F", 0, capienza));
        }
    }

    @Test
    public void testNomeEdEdificioNonValidiRifiutati() {
        for (String testo : new String[]{null, "", "   ", "---", "Aula@", "Aula_1"}) {
            assertThrows(IllegalArgumentException.class, () -> new Aula(1, testo, "F", 1, 80));
            assertThrows(IllegalArgumentException.class, () -> new Aula(1, "A", testo, 1, 80));
        }
        assertDoesNotThrow(() -> new Aula(1, "Aula É-1", "Edificio d'Ingegneria", 1, 80));
    }

    @Test
    public void testAggiornamentoNonValidoNonCambiaNessunDato() {
        Aula aula = new Aula(1, "Aula A", "Edificio F", 2, 80);
        assertThrows(IllegalArgumentException.class, () -> aula.aggiorna("Aula B", "Edificio G", 3, 0));
        assertEquals("Aula A", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(80, aula.getCapienza());
        assertEquals(1, aula.getCodice());
    }
}
