package support;

import java.io.*;
import java.nio.file.Paths;
import java.time.*;
import java.util.*;
import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.*;
import model.service.*;
import persistence.archiviooperativo.*;
import persistence.storico.*;

/**
 * @brief Dati aggiuntivi e sostituti in memoria per simulare anche gli errori.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public final class CasiDiProva {
    private CasiDiProva() { }

    public static Aula aggiungiAula(DatiDiProva.Scenario s) {
        Aula aula = new Aula(s.archivio.assegnaCodiceAula(), "Aula B", "Edificio G", 1, 120);
        s.archivio.applica(new Variazione.InserisciAula(aula));
        return aula;
    }

    public static Docente aggiungiDocente(DatiDiProva.Scenario s) {
        Docente docente = new Docente("Luca", "Bianchi", "luca.bianchi@unisa.it");
        s.archivio.applica(new Variazione.InserisciDocente(docente));
        return docente;
    }

    public static Prenotazione prenotazione(DatiDiProva.Scenario s, LocalDate data) {
        return prenotazione(s, s.aula, s.docente, data, DatiDiProva.INIZIO, DatiDiProva.FINE);
    }

    public static Prenotazione prenotazione(DatiDiProva.Scenario s, Aula aula, Docente docente,
                                           LocalDate data, LocalTime inizio, LocalTime fine) {
        Prenotazione p = new Prenotazione(s.archivio.assegnaIdPrenotazione(), aula, docente,
                "Lezione", "Analisi", data, inizio, fine, null);
        s.archivio.applica(new Variazione.InserisciPrenotazioni(null, Collections.singletonList(p)));
        return p;
    }

    public static List<Prenotazione> serie(DatiDiProva.Scenario s, LocalDate... date) {
        List<LocalDate> giorni = Arrays.asList(date);
        SeriePrenotazioni serie = new SeriePrenotazioni(s.archivio.assegnaIdSerie(),
                date[0].getDayOfWeek(), Collections.min(giorni), Collections.max(giorni),
                DatiDiProva.INIZIO, DatiDiProva.FINE);
        List<Prenotazione> gruppo = new ArrayList<>();
        for (LocalDate giorno : date) {
            gruppo.add(new Prenotazione(s.archivio.assegnaIdPrenotazione(), s.aula, s.docente,
                    "Lezione", "Analisi", giorno, DatiDiProva.INIZIO, DatiDiProva.FINE, serie));
        }
        s.archivio.applica(new Variazione.InserisciPrenotazioni(serie, gruppo));
        return gruppo;
    }

    /** @brief Consente di simulare un caricamento o uno specifico salvataggio fallito. */
    public static final class FileArchivio implements PersistenzaArchivio {
        public Archivio salvato;
        public int salvataggi;
        public int fallisceAlSalvataggio = -1;
        public boolean erroreLettura;

        @Override public Archivio carica() { return caricaSePresente().orElseGet(Archivio::new); }
        @Override public Optional<Archivio> caricaSePresente() {
            if (erroreLettura) { throw new UncheckedIOException(new IOException("Errore simulato.")); }
            return Optional.ofNullable(salvato);
        }
        @Override public void salva(Archivio archivio) {
            salvataggi++;
            if (salvataggi == fallisceAlSalvataggio) {
                throw new UncheckedIOException(new IOException("Scrittura simulata fallita."));
            }
            salvato = new Archivio();
            salvato.ripristina(archivio);
        }
    }

    /** @brief Simula il CSV senza file reali e permette di provocare errori controllati. */
    public static final class FileStorico extends PersistenzaStoricoCSV {
        public final Map<Long, VoceStorico> voci = new HashMap<>();
        public boolean presente;
        public boolean erroreLettura;
        public boolean erroreScrittura;
        public boolean erroreInizializzazione;
        public int scritture;

        public FileStorico() { super(Paths.get("csv-simulato-non-scritto.csv")); }
        @Override public void inizializza() {
            if (presente || erroreInizializzazione) { fallisci(); }
            presente = true;
        }
        @Override public void verificaIntegrita() {
            if (!presente || erroreLettura) { fallisci(); }
        }
        @Override public boolean contieneVoce(long id) {
            verificaIntegrita();
            return voci.containsKey(id);
        }
        @Override public void salvaVoce(VoceStorico voce) {
            verificaIntegrita();
            if (erroreScrittura) { fallisci(); }
            if (!voci.containsKey(voce.getIdPrenotazione())) {
                voci.put(voce.getIdPrenotazione(), voce);
                scritture++;
            }
        }
        private void fallisci() { throw new UncheckedIOException(new IOException("Errore CSV simulato.")); }
    }
}
