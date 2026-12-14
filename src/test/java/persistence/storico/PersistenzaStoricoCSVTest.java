package persistence.storico;
import java.io.UncheckedIOException;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import support.DatiDiProva;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * @brief Primo test del contratto pubblico della classe.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public class PersistenzaStoricoCSVTest {
    @TempDir
    public Path cartella;

    @Test
    public void testLaStessaVoceVieneSalvataUnaSolaVolta() throws IOException {
        Path file = cartella.resolve("storico.csv");
        PersistenzaStoricoCSV persistenza = new PersistenzaStoricoCSV(file);
        persistenza.inizializza();
        VoceStorico voce = new VoceStorico(DatiDiProva.prenotazione(),
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO));
        assertFalse(persistenza.contieneVoce(1L));

        persistenza.salvaVoce(voce);
        byte[] primaCopia = Files.readAllBytes(file);
        persistenza.salvaVoce(voce);

        assertTrue(persistenza.contieneVoce(1L));
        assertFalse(persistenza.contieneVoce(99L));
        assertArrayEquals(primaCopia, Files.readAllBytes(file));
        assertEquals(2, Files.readAllLines(file, StandardCharsets.UTF_8).size());
        assertDoesNotThrow(persistenza::verificaIntegrita);
    }

    @Test
    public void testStoricoMancanteProduceErroreNonUnaFalsaAssenza() {
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(cartella.resolve("assente.csv"));
        assertThrows(UncheckedIOException.class, file::verificaIntegrita);
        assertThrows(UncheckedIOException.class, () -> file.contieneVoce(1));
    }

    @Test
    public void testInizializzazioneNonSovrascriveUnFileEsistente() throws IOException {
        Path percorso = cartella.resolve("storico.csv");
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(percorso);
        file.inizializza();
        byte[] prima = Files.readAllBytes(percorso);
        assertThrows(UncheckedIOException.class, file::inizializza);
        assertArrayEquals(prima, Files.readAllBytes(percorso));
    }

    @Test
    public void testCsvCorrottoImpedisceLetturaESalvataggioSenzaSovrascriverlo() throws IOException {
        Path percorso = cartella.resolve("storico.csv");
        byte[] prima = "intestazione non valida".getBytes(StandardCharsets.UTF_8);
        Files.write(percorso, prima);
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(percorso);
        VoceStorico voce = new VoceStorico(DatiDiProva.prenotazione(), DatiDiProva.DATA.atTime(DatiDiProva.INIZIO));
        assertThrows(UncheckedIOException.class, file::verificaIntegrita);
        assertThrows(UncheckedIOException.class, () -> file.contieneVoce(1));
        assertThrows(UncheckedIOException.class, () -> file.salvaVoce(voce));
        assertArrayEquals(prima, Files.readAllBytes(percorso));
    }

    @Test
    public void testVocePrimaDellInizioRifiutataLasciandoIlCsvInvariato() throws IOException {
        Path percorso = cartella.resolve("storico.csv");
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(percorso);
        file.inizializza();
        byte[] prima = Files.readAllBytes(percorso);
        VoceStorico prematura = new VoceStorico(DatiDiProva.prenotazione(),
                DatiDiProva.DATA.atTime(DatiDiProva.INIZIO).minusSeconds(1));
        assertThrows(UncheckedIOException.class, () -> file.salvaVoce(prematura));
        assertArrayEquals(prima, Files.readAllBytes(percorso));
    }

    @Test
    public void testIdentificativiDuplicatiNelCsvVengonoRilevati() throws IOException {
        Path percorso = cartella.resolve("storico.csv");
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(percorso);
        file.inizializza();
        file.salvaVoce(new VoceStorico(DatiDiProva.prenotazione(), DatiDiProva.DATA.atTime(DatiDiProva.INIZIO)));
        String contenuto = new String(Files.readAllBytes(percorso), StandardCharsets.UTF_8);
        String record = contenuto.substring(contenuto.indexOf("\r\n") + 2);
        Files.write(percorso, record.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
        assertThrows(UncheckedIOException.class, file::verificaIntegrita);
    }

    @Test
    public void testCodificaUtf8NonValidaVieneRifiutata() throws IOException {
        Path percorso = cartella.resolve("storico.csv");
        Files.write(percorso, new byte[]{(byte) 0xC3, 0x28});
        PersistenzaStoricoCSV file = new PersistenzaStoricoCSV(percorso);
        assertThrows(UncheckedIOException.class, file::verificaIntegrita);
    }
}
