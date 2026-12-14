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
public class SelezioneTest {
    @Test
    public void testSelezioneDelleOccorrenzeDiUnaSerieDaUnaData() {
        Selezione selezione = new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA,
                null, null, null, 12, DatiDiProva.DATA);

        assertEquals(Selezione.TipoSelezione.SERIE_DA_DATA, selezione.getTipo());
        assertEquals(Integer.valueOf(12), selezione.getIdSerie());
        assertEquals(DatiDiProva.DATA, selezione.getDataDa());
        assertNull(selezione.getCodiceAula());
        assertNull(selezione.getEmail());
        assertNull(selezione.getIdPrenotazione());
        assertThrows(NullPointerException.class, () -> new Selezione(null, null, null, null, null, null));
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        Selezione primo = new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA, null, null, null, 1, DatiDiProva.DATA);
        Selezione secondo = new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA, null, null, null, 1, DatiDiProva.DATA);
        Selezione modificato = new Selezione(Selezione.TipoSelezione.SERIE_DA_DATA, null, null, null, 1, DatiDiProva.DATA.plusWeeks(1));
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
