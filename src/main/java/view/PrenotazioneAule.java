/**
 * @file PrenotazioneAule.java
 * @brief Punto di ingresso JavaFX per la prenotazione delle aule.
 *
 * @author Gruppo 22
 * @date 2026-12-13
 * @version 0.1
 */
package view;

import controller.ArchivioController;
import controller.AuleController;
import controller.DocentiController;
import controller.PrenotazioniController;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.util.HashSet;
import java.util.Set;
import javafx.application.Application;
import javafx.stage.Stage;
import model.service.AnagraficaService;
import model.service.ArchivioService;
import model.service.DisponibilitaService;
import model.service.PrenotazioneService;
import model.service.StoricoService;
import persistence.archiviooperativo.Archivio;
import persistence.archiviooperativo.PersistenzaBinaria;
import persistence.storico.PersistenzaStoricoCSV;

/**
 * @brief Collega i componenti dell'applicazione e avvia la finestra principale.
 * @invariant Tutti i servizi utilizzano lo stesso archivio operativo.
 */
public class PrenotazioneAule extends Application {

    /**
     * @brief Avvia JavaFX.
     * @param[in] args Argomenti della riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Costruisce i componenti e delega l'avvio a MainView.
     * @param[in] stage Finestra principale fornita da JavaFX.
     */
    @Override
    public void start(Stage stage) {
        Clock clock = Clock.systemDefaultZone();
        Path dati = Paths.get(System.getProperty("user.home"), "PrenotazioneAule", "dati");
        Archivio archivio = new Archivio();
        PersistenzaBinaria binaria = new PersistenzaBinaria(dati.resolve("archivio"));
        PersistenzaStoricoCSV csv = new PersistenzaStoricoCSV(dati.resolve("storico.csv"));

        DisponibilitaService disponibilita = new DisponibilitaService(
                archivio, Year.now(clock).getValue(), PrenotazioneAule::festivita);
        StoricoService storico = new StoricoService(archivio, binaria, csv, clock);
        ArchivioService gestione = new ArchivioService(
                archivio, binaria, storico, disponibilita, clock);
        AnagraficaService anagrafica = new AnagraficaService(archivio, disponibilita, clock);
        PrenotazioneService prenotazioni = new PrenotazioneService(archivio, disponibilita, clock);

        ArchivioController globale = new ArchivioController(gestione, storico);
        AuleController aule = new AuleController(anagrafica, disponibilita);
        DocentiController docenti = new DocentiController(anagrafica, prenotazioni);
        PrenotazioniController richieste = new PrenotazioniController(prenotazioni);

        MainView finestra = new MainView(stage, globale, new AuleView(aule),
                new DocentiView(docenti), new PrenotazioniView(richieste, aule, docenti));
        finestra.avvia();
    }

    /**
     * @brief Costruisce il calendario locale delle festività nazionali italiane.
     * @param[in] anno Anno del calendario.
     * @return Date festive dell'anno richiesto.
     */
    private static Set<LocalDate> festivita(int anno) {
        Set<LocalDate> date = new HashSet<>();
        date.add(LocalDate.of(anno, 1, 1));
        date.add(LocalDate.of(anno, 1, 6));
        LocalDate pasqua = pasqua(anno);
        date.add(pasqua);
        date.add(pasqua.plusDays(1));
        date.add(LocalDate.of(anno, 4, 25));
        date.add(LocalDate.of(anno, 5, 1));
        date.add(LocalDate.of(anno, 6, 2));
        date.add(LocalDate.of(anno, 8, 15));
        if (anno >= 2026) {
            date.add(LocalDate.of(anno, 10, 4));
        }
        date.add(LocalDate.of(anno, 11, 1));
        date.add(LocalDate.of(anno, 12, 8));
        date.add(LocalDate.of(anno, 12, 25));
        date.add(LocalDate.of(anno, 12, 26));
        return date;
    }

    /**
     * @brief Calcola la Pasqua gregoriana con l'algoritmo di Meeus, Jones e Butcher.
     * @param[in] anno Anno da elaborare.
     * @return Domenica di Pasqua.
     */
    private static LocalDate pasqua(int anno) {
        int a = anno % 19;
        int b = anno / 100;
        int c = anno % 100;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - b / 4 - g + 15) % 30;
        int l = (32 + 2 * (b % 4) + 2 * (c / 4) - h - c % 4) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int valore = h + l - 7 * m + 114;
        return LocalDate.of(anno, valore / 31, valore % 31 + 1);
    }
}
