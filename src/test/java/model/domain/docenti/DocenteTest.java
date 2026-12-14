package model.domain.docenti;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class DocenteTest {
    @Test
    public void testAggiornamentoConservaEmail() {
        Docente docente = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        docente.aggiorna("Luca", "Bianchi");

        assertEquals("Luca", docente.getNome());
        assertEquals("Bianchi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testCostruttoreConNomiAccentiEApostrofi() {
        Docente d = new Docente("José", "D'Amico", "j.damico@unisa.it");
        assertEquals("José", d.getNome());
        assertEquals("D'Amico", d.getCognome());
        assertEquals("j.damico@unisa.it", d.getEmail());
    }

    @Test
    public void testEmailNonIstituzionaliONonValideRifiutate() {
        for (String email : new String[]{null, "", "mario@gmail.com", "@unisa.it",
                "mario@unisa.it.evil", "mario..rossi@unisa.it", "mario rossi@unisa.it"}) {
            assertThrows(IllegalArgumentException.class, () -> new Docente("Mario", "Rossi", email));
        }
    }

    @Test
    public void testNomeECognomeNonValidiRifiutati() {
        for (String testo : new String[]{null, "", "   ", "---", "Mario2", "Rossi@"}) {
            assertThrows(IllegalArgumentException.class, () -> new Docente(testo, "Rossi", "m@unisa.it"));
            assertThrows(IllegalArgumentException.class, () -> new Docente("Mario", testo, "m@unisa.it"));
        }
    }

    @Test
    public void testAggiornamentoNonValidoMantieneAnagraficaEdEmail() {
        Docente d = new Docente("Mario", "Rossi", "m@unisa.it");
        assertThrows(IllegalArgumentException.class, () -> d.aggiorna("Luca", "Bianchi2"));
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals("m@unisa.it", d.getEmail());
    }
}
