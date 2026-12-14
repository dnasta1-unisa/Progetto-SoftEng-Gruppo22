package persistence.archiviooperativo;
import java.nio.file.Files;
import java.io.IOException;
import java.io.UncheckedIOException;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.Collections;
import model.domain.prenotazioni.*;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PersistenzaBinariaTest {
    @TempDir
    public Path cartella;

    @Test
    public void testSalvataggioERicaricamentoPreservanoDatiRiferimentiEContatori() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        SeriePrenotazioni serie = new SeriePrenotazioni(s.archivio.assegnaIdSerie(), DayOfWeek.TUESDAY,
                DatiDiProva.DATA, DatiDiProva.DATA.plusWeeks(1), DatiDiProva.INIZIO, DatiDiProva.FINE);
        Prenotazione p = new Prenotazione(s.archivio.assegnaIdPrenotazione(), s.aula, s.docente,
                "Lezione", "Analisi", DatiDiProva.DATA, DatiDiProva.INIZIO, DatiDiProva.FINE, serie);
        s.archivio.applica(new Variazione.InserisciPrenotazioni(serie, Collections.singletonList(p)));
        PersistenzaArchivio persistenza = new PersistenzaBinaria(cartella.resolve("archivio"));
        assertFalse(persistenza.caricaSePresente().isPresent());
        assertTrue(persistenza.carica().getAule().isEmpty());

        persistenza.salva(s.archivio);
        Archivio caricato = persistenza.carica();
        Prenotazione riletta = caricato.trovaPrenotazione(p.getIdPrenotazione()).get();

        assertEquals("Aula A", riletta.getAula().getNome());
        assertEquals(DatiDiProva.EMAIL, riletta.getDocente().getEmail());
        assertEquals("Analisi", riletta.getDenominazioneAttivita());
        assertSame(caricato.trovaAula(s.aula.getCodice()).get(), riletta.getAula());
        assertSame(caricato.trovaDocente(DatiDiProva.EMAIL).get(), riletta.getDocente());
        assertSame(caricato.trovaSerie(serie.getIdSerie()).get(), riletta.getSerie().get());
        assertEquals(2, caricato.getContatori().getProssimoCodiceAula());
        assertEquals(2L, caricato.getContatori().getProssimoIdPrenotazione());
        assertEquals(2, caricato.getContatori().getProssimoIdSerie());
        assertTrue(persistenza.caricaSePresente().isPresent());
        assertDoesNotThrow(caricato::verificaIntegrita);
    }

    @Test
    public void testRicaricaLUltimoSalvataggio() {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        PersistenzaBinaria file = new PersistenzaBinaria(cartella.resolve("archivio"));
        file.salva(s.archivio);
        s.aula.aggiorna("Aula B", "Edificio G", 3, 100);
        file.salva(s.archivio);
        assertEquals("Aula B", file.carica().trovaAula(1).get().getNome());
        assertEquals(100, file.carica().trovaAula(1).get().getCapienza());
    }

    @Test
    public void testUnaReplicaCorrottaVieneRecuperataDallAltra() throws IOException {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Path radice = cartella.resolve("archivio");
        PersistenzaBinaria file = new PersistenzaBinaria(radice);
        file.salva(s.archivio);
        Files.write(radice.resolve("A/aule.bin"), new byte[]{1, 2, 3});
        Archivio recuperato = file.carica();
        assertEquals("Aula A", recuperato.trovaAula(1).get().getNome());
        assertArrayEquals(Files.readAllBytes(radice.resolve("B/aule.bin")),
                Files.readAllBytes(radice.resolve("A/aule.bin")));
    }

    @Test
    public void testDueReplicheCorrotteProduconoErroreSenzaSovrascrittura() throws IOException {
        DatiDiProva.Scenario s = new DatiDiProva.Scenario();
        Path radice = cartella.resolve("archivio");
        PersistenzaBinaria file = new PersistenzaBinaria(radice);
        file.salva(s.archivio);
        Path a = radice.resolve("A/aule.bin");
        Path b = radice.resolve("B/aule.bin");
        byte[] danneggiati = {1, 2, 3};
        Files.write(a, danneggiati);
        Files.write(b, danneggiati);
        assertThrows(UncheckedIOException.class, file::carica);
        assertThrows(UncheckedIOException.class, () -> file.salva(new Archivio()));
        assertArrayEquals(danneggiati, Files.readAllBytes(a));
        assertArrayEquals(danneggiati, Files.readAllBytes(b));
    }

    @Test
    public void testArchivioIncompletoNonVieneScambiatoPerUnPrimoAvvio() throws IOException {
        Path radice = cartella.resolve("archivio");
        Files.createDirectories(radice.resolve("A"));
        Files.write(radice.resolve("A/aule.bin"), new byte[]{1});
        PersistenzaBinaria file = new PersistenzaBinaria(radice);
        assertThrows(UncheckedIOException.class, file::caricaSePresente);
    }

    @Test
    public void testDestinazioneNonScrivibileSegnalata() throws IOException {
        Path ostacolo = cartella.resolve("file-non-cartella");
        Files.write(ostacolo, new byte[]{1});
        PersistenzaBinaria file = new PersistenzaBinaria(ostacolo.resolve("archivio"));
        assertThrows(UncheckedIOException.class, () -> file.salva(new Archivio()));
        assertArrayEquals(new byte[]{1}, Files.readAllBytes(ostacolo));
    }
}
