package model.domain.prenotazioni;
import java.time.LocalTime;
import java.util.Collections;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import java.time.LocalDateTime;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PrenotazioneTest {
    @Test
    public void testStatoTemporaleAiConfiniDellIntervallo() {
        Prenotazione p = DatiDiProva.prenotazione();
        LocalDateTime inizio = DatiDiProva.DATA.atTime(DatiDiProva.INIZIO);
        LocalDateTime fine = DatiDiProva.DATA.atTime(DatiDiProva.FINE);

        assertFalse(p.iniziata(inizio.minusSeconds(1)));
        assertTrue(p.iniziata(inizio));
        assertTrue(p.inCorso(inizio));
        assertFalse(p.conclusa(fine.minusSeconds(1)));
        assertTrue(p.conclusa(fine));
        assertFalse(p.inCorso(fine));
    }

    @Test
    public void testCostruttoreERiferimentiDiUnaPrenotazioneSingola() {
        Prenotazione p = DatiDiProva.prenotazione();
        assertEquals(1L, p.getIdPrenotazione());
        assertNotNull(p.getAula());
        assertEquals(DatiDiProva.EMAIL, p.getDocente().getEmail());
        assertEquals("Lezione", p.getTipoAttivita());
        assertEquals("Ingegneria del Software", p.getDenominazioneAttivita());
        assertEquals(DatiDiProva.DATA, p.getData());
        assertEquals(DatiDiProva.INIZIO, p.getOraInizio());
        assertEquals(DatiDiProva.FINE, p.getOraFine());
        assertFalse(p.getSerie().isPresent());
    }

    @Test
    public void testFasceLimiteValideEIntervalliNonValidi() {
        assertTrue(Prenotazione.intervalloDiFasceValido(LocalTime.of(8, 30), LocalTime.of(18, 30)));
        LocalTime[][] errati = {
            {null, LocalTime.of(9, 30)}, {LocalTime.of(8, 30), null},
            {LocalTime.of(8, 0), LocalTime.of(9, 30)},
            {LocalTime.of(7, 30), LocalTime.of(9, 30)},
            {LocalTime.of(8, 30), LocalTime.of(19, 30)},
            {LocalTime.of(9, 30), LocalTime.of(9, 30)},
            {LocalTime.of(10, 30), LocalTime.of(9, 30)},
            {LocalTime.of(8, 30, 1), LocalTime.of(9, 30)}
        };
        for (LocalTime[] orari : errati) {
            assertFalse(Prenotazione.intervalloDiFasceValido(orari[0], orari[1]));
            assertThrows(IllegalArgumentException.class, () -> new Prenotazione(1,
                    DatiDiProva.aula(), DatiDiProva.docente(), "Lezione", "Analisi",
                    DatiDiProva.DATA, orari[0], orari[1], null));
        }
    }

    @Test
    public void testAttivitaAmmesseEDenominazioniLimite() {
        for (String tipo : new String[]{"Lezione", "Seminario", "Esame", "Altro"}) {
            assertDoesNotThrow(() -> Prenotazione.verificaAttivita(tipo, "A"));
        }
        String cinquanta = String.join("", Collections.nCopies(50, "A"));
        assertDoesNotThrow(() -> Prenotazione.verificaAttivita("Lezione", cinquanta));
        assertThrows(IllegalArgumentException.class,
                () -> Prenotazione.verificaAttivita("Lezione", cinquanta + "A"));
        for (String nome : new String[]{null, "", "   ", "Analisi@"}) {
            assertThrows(IllegalArgumentException.class, () -> Prenotazione.verificaAttivita("Lezione", nome));
        }
        assertThrows(IllegalArgumentException.class, () -> Prenotazione.verificaAttivita("Sport", "Analisi"));
    }

    @Test
    public void testRiferimentiObbligatori() {
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(1, null,
                DatiDiProva.docente(), "Lezione", "Analisi", DatiDiProva.DATA,
                DatiDiProva.INIZIO, DatiDiProva.FINE, null));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(1, DatiDiProva.aula(),
                null, "Lezione", "Analisi", DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, null));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(1, DatiDiProva.aula(),
                DatiDiProva.docente(), "Lezione", "Analisi", null, DatiDiProva.INIZIO, DatiDiProva.FINE, null));
    }

    @Test
    public void testModificaConsentitaPreservaIdentitaDocenteEIntervallo() {
        Prenotazione p = DatiDiProva.prenotazione();
        model.domain.docenti.Docente docente = p.getDocente();
        model.domain.aule.Aula nuova = new model.domain.aule.Aula(2, "B", "G", 1, 100);
        p.aggiorna(nuova, "Esame", "Analisi", DatiDiProva.DATA.atTime(DatiDiProva.INIZIO).minusSeconds(1));
        assertSame(nuova, p.getAula());
        assertEquals("Esame", p.getTipoAttivita());
        assertEquals("Analisi", p.getDenominazioneAttivita());
        assertSame(docente, p.getDocente());
        assertEquals(1L, p.getIdPrenotazione());
        assertEquals(DatiDiProva.DATA, p.getData());
        assertEquals(DatiDiProva.INIZIO, p.getOraInizio());
        assertEquals(DatiDiProva.FINE, p.getOraFine());
    }

    @Test
    public void testModificaAllInizioODopoVieneRifiutata() {
        Prenotazione p = DatiDiProva.prenotazione();
        for (LocalDateTime ora : new LocalDateTime[]{DatiDiProva.DATA.atTime(DatiDiProva.INIZIO),
                DatiDiProva.DATA.atTime(DatiDiProva.FINE)}) {
            assertThrows(IllegalStateException.class, () -> p.aggiorna(p.getAula(), "Esame", "Analisi", ora));
        }
        assertEquals("Lezione", p.getTipoAttivita());
    }

    @Test
    public void testModificaConDatiNonValidiMantieneLoStato() {
        Prenotazione p = DatiDiProva.prenotazione();
        model.domain.aule.Aula originale = p.getAula();
        assertThrows(IllegalArgumentException.class, () -> p.aggiorna(DatiDiProva.aula(), "Sport", "Analisi",
                DatiDiProva.DATA.minusDays(1).atStartOfDay()));
        assertSame(originale, p.getAula());
        assertEquals("Lezione", p.getTipoAttivita());
        assertThrows(IllegalArgumentException.class, () -> p.aggiorna(originale, "Esame", "Analisi", null));
    }
}
