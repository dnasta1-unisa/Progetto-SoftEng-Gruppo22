package model.dto;
import support.DatiDiProva;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.domain.prenotazioni.Prenotazione;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class DatiPrenotazioneTest {
    @Test
    public void testConversioneDiUnaPrenotazioneSingola() {
        Prenotazione p = DatiDiProva.prenotazione();
        DatiPrenotazione dati = DatiPrenotazione.convertiInDati(p);
        p.getDocente().aggiorna("Luca", "Bianchi");

        assertEquals(1L, dati.getIdPrenotazione());
        assertEquals(Integer.valueOf(1), dati.getAula().getCodice());
        assertEquals("Mario", dati.getDocente().getNome());
        assertEquals("Lezione", dati.getTipoAttivita());
        assertEquals("Ingegneria del Software", dati.getDenominazioneAttivita());
        assertEquals(DatiDiProva.DATA, dati.getData());
        assertEquals(DatiDiProva.INIZIO, dati.getOraInizio());
        assertEquals(DatiDiProva.FINE, dati.getOraFine());
        assertNull(dati.getIdSerie());
    }

    @Test
    public void testUguaglianzaPerValoreEHashCodeCoerenti() {
        DatiPrenotazione primo = DatiPrenotazione.convertiInDati(DatiDiProva.prenotazione());
        DatiPrenotazione secondo = DatiPrenotazione.convertiInDati(DatiDiProva.prenotazione());
        DatiPrenotazione modificato = new DatiPrenotazione(1L, DatiAula.convertiInDati(DatiDiProva.aula()), DatiDocente.convertiInDati(DatiDiProva.docente()), "Esame", "Ingegneria del Software", DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, null);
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
        assertThrows(NullPointerException.class, () -> DatiPrenotazione.convertiInDati(null));
    }
}
