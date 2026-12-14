package persistence.archiviooperativo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class ContatoriTest {
    @Test
    public void testConservaIProssimiIdentificativiDaSalvare() {
        Contatori contatori = new Contatori(3, 10L, 7);

        assertEquals(3, contatori.getProssimoCodiceAula());
        assertEquals(10L, contatori.getProssimoIdPrenotazione());
        assertEquals(7, contatori.getProssimoIdSerie());
    }
}
