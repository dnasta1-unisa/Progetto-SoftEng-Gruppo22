package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import java.util.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PianoCancellazioneTest {
    @Test
    public void testPianoNonCambiaSeCambiaLaListaOriginale() {
        Selezione selezione = new Selezione(Selezione.TipoSelezione.PRENOTAZIONE,
                null, null, 1L, null, null);
        List<DatiPrenotazione> lista = new ArrayList<>();
        lista.add(DatiPrenotazione.convertiInDati(DatiDiProva.prenotazione()));
        PianoCancellazione piano = new PianoCancellazione(selezione,
                DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO), lista, null, null);
        lista.clear();

        assertSame(selezione, piano.getSelezione());
        assertEquals(1, piano.getPrenotazioni().size());
        assertEquals(DatiDiProva.DATA.minusDays(1).atTime(DatiDiProva.INIZIO), piano.getIstanteRichiesta());
        assertNull(piano.getAula());
        assertNull(piano.getDocente());
        assertThrows(UnsupportedOperationException.class, () -> piano.getPrenotazioni().clear());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        PianoCancellazione primo = new PianoCancellazione(new Selezione(Selezione.TipoSelezione.PRENOTAZIONE, null, null, 1L, null, null), DatiDiProva.DATA.atStartOfDay(), Collections.emptyList(), null, null);
        PianoCancellazione secondo = new PianoCancellazione(new Selezione(Selezione.TipoSelezione.PRENOTAZIONE, null, null, 1L, null, null), DatiDiProva.DATA.atStartOfDay(), Collections.emptyList(), null, null);
        PianoCancellazione modificato = new PianoCancellazione(new Selezione(Selezione.TipoSelezione.PRENOTAZIONE, null, null, 1L, null, null), DatiDiProva.DATA.atStartOfDay().plusSeconds(1), Collections.emptyList(), null, null);
        assertEquals(primo, primo);
        assertEquals(primo, secondo);
        assertEquals(secondo, primo);
        assertEquals(primo.hashCode(), secondo.hashCode());
        assertNotEquals(primo, modificato);
        assertNotEquals(primo, null);
        assertNotEquals(primo, new Object());
    }
}
