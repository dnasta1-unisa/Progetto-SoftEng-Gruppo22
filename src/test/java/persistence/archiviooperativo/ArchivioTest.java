package persistence.archiviooperativo;
import support.CasiDiProva;
import java.util.*;
import java.time.DayOfWeek;
import model.domain.aule.Aula;
import model.domain.prenotazioni.SeriePrenotazioni;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import model.domain.prenotazioni.Prenotazione;
import model.dto.DatiAula;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class ArchivioTest {
    @Test
    public void testModificaAulaPreservaLeAssociazioniEAnnullaAggiornamentiNonValidi() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        s.archivio.applica(new Variazione.AggiornaAula(s.aula.getCodice(),
                new DatiAula(s.aula.getCodice(), "Aula B", "Edificio G", 3, 100)));

        assertSame(s.aula, s.archivio.trovaAula(s.aula.getCodice()).get());
        assertSame(s.aula, p.getAula());
        assertEquals("Aula B", p.getAula().getNome());
        assertThrows(IllegalArgumentException.class, () -> s.archivio.applica(
                new Variazione.AggiornaAula(s.aula.getCodice(),
                        new DatiAula(s.aula.getCodice(), "Aula C", "Edificio H", 4, 0))));
        assertEquals("Aula B", s.aula.getNome());
        assertEquals(100, s.aula.getCapienza());
        assertDoesNotThrow(s.archivio::verificaIntegrita);
    }

    @Test
    public void testArchivioVuotoERicercheAssenti() {
        Archivio archivio = new Archivio();
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertTrue(archivio.getSerie().isEmpty());
        assertFalse(archivio.trovaAula(1).isPresent());
        assertFalse(archivio.trovaDocente(DatiDiProva.EMAIL).isPresent());
        assertFalse(archivio.trovaPrenotazione(1).isPresent());
        assertFalse(archivio.trovaSerie(1).isPresent());
        assertDoesNotThrow(archivio::verificaIntegrita);
    }

    @Test
    public void testLeRaccolteNonPermettonoModificheStrutturali() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        s.aggiungiPrenotazione();
        assertThrows(UnsupportedOperationException.class, () -> s.archivio.getAule().clear());
        assertThrows(UnsupportedOperationException.class, () -> s.archivio.getDocenti().clear());
        assertThrows(UnsupportedOperationException.class, () -> s.archivio.getPrenotazioni().clear());
        assertThrows(UnsupportedOperationException.class, () -> s.archivio.getSerie().clear());
        List<Aula> precedente = s.archivio.getAule();
        CasiDiProva.aggiungiAula(s);
        assertEquals(1, precedente.size());
        assertEquals(2, s.archivio.getAule().size());
    }

    @Test
    public void testIdentificativiProgressiviNonRiutilizzatiDopoRimozione() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        s.archivio.applica(new Variazione.RimuoviPrenotazioni(Collections.singletonList(p.getIdPrenotazione())));
        assertEquals(2L, s.archivio.assegnaIdPrenotazione());
        assertEquals(2, s.archivio.assegnaCodiceAula());
        assertEquals(1, s.archivio.assegnaIdSerie());
        assertEquals(2, s.archivio.assegnaIdSerie());
    }

    @Test
    public void testDuplicatiNonSostituisconoGliOggettiRegistrati() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        assertThrows(IllegalArgumentException.class,
                () -> s.archivio.applica(new Variazione.InserisciAula(DatiDiProva.aula())));
        assertThrows(IllegalArgumentException.class,
                () -> s.archivio.applica(new Variazione.InserisciDocente(DatiDiProva.docente())));
        assertSame(s.aula, s.archivio.trovaAula(1).get());
        assertSame(s.docente, s.archivio.trovaDocente(DatiDiProva.EMAIL).get());
    }

    @Test
    public void testPrenotazioneConAnagraficheEstraneeRifiutata() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione estranea = new Prenotazione(s.archivio.assegnaIdPrenotazione(),
                DatiDiProva.aula(), s.docente, "Lezione", "Analisi", DatiDiProva.DATA,
                DatiDiProva.INIZIO, DatiDiProva.FINE, null);
        assertThrows(IllegalArgumentException.class, () -> s.archivio.applica(
                new Variazione.InserisciPrenotazioni(null, Collections.singletonList(estranea))));
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testGruppoIncoerenteNonProduceInserimentiParziali() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        SeriePrenotazioni serie = new SeriePrenotazioni(s.archivio.assegnaIdSerie(), DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1), DatiDiProva.INIZIO, DatiDiProva.FINE);
        Prenotazione valida = new Prenotazione(s.archivio.assegnaIdPrenotazione(), s.aula, s.docente,
                "Lezione", "Analisi", DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, serie);
        Prenotazione errata = new Prenotazione(s.archivio.assegnaIdPrenotazione(), s.aula, s.docente,
                "Lezione", "Analisi", DatiDiProva.DATA.plusDays(1), DatiDiProva.INIZIO, DatiDiProva.FINE, serie);
        assertThrows(IllegalArgumentException.class, () -> s.archivio.applica(
                new Variazione.InserisciPrenotazioni(serie, Arrays.asList(valida, errata))));
        assertTrue(s.archivio.getPrenotazioni().isEmpty());
        assertTrue(s.archivio.getSerie().isEmpty());
    }

    @Test
    public void testRimozioneConIdAssenteODuplicatoNonCancellaNiente() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        assertThrows(IllegalArgumentException.class, () -> s.archivio.applica(
                new Variazione.RimuoviPrenotazioni(Arrays.asList(p.getIdPrenotazione(), 999L))));
        assertThrows(IllegalArgumentException.class, () -> s.archivio.applica(
                new Variazione.RimuoviPrenotazioni(Arrays.asList(p.getIdPrenotazione(), p.getIdPrenotazione()))));
        assertSame(p, s.archivio.trovaPrenotazione(p.getIdPrenotazione()).get());
    }

    @Test
    public void testRipristinoConservaRiferimentiEContatori() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Prenotazione p = s.aggiungiPrenotazione();
        Archivio ripristinato = new Archivio();
        ripristinato.ripristina(s.archivio);
        assertSame(p, ripristinato.trovaPrenotazione(p.getIdPrenotazione()).get());
        assertSame(ripristinato.trovaAula(1).get(), p.getAula());
        assertEquals(2L, ripristinato.assegnaIdPrenotazione());
        assertEquals(2L, s.archivio.getContatori().getProssimoIdPrenotazione());
        assertDoesNotThrow(ripristinato::verificaIntegrita);
    }

    @Test
    public void testEsaurimentoIdentificativiSegnalato() {
        Archivio archivio = new Archivio(Collections.emptyMap(), Collections.emptyMap(),
                Collections.emptyMap(), Collections.emptyMap(),
                new Contatori(Integer.MAX_VALUE, Long.MAX_VALUE, 1000000));
        assertThrows(ArithmeticException.class, archivio::assegnaCodiceAula);
        assertThrows(ArithmeticException.class, archivio::assegnaIdPrenotazione);
        assertThrows(IllegalStateException.class, archivio::assegnaIdSerie);
        assertEquals(Integer.MAX_VALUE, archivio.getContatori().getProssimoCodiceAula());
        assertEquals(Long.MAX_VALUE, archivio.getContatori().getProssimoIdPrenotazione());
    }
}
