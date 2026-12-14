package support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Paths;
import java.time.*;
import java.util.*;
import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import model.dto.*;
import model.service.*;
import persistence.archiviooperativo.*;
import persistence.storico.*;

/**
 * @brief Dati ripetibili e sostituti in memoria per i primi test.
 * @author Gruppo 22
 * @date 2026-12-14
 * @version 1.0
 */
public final class DatiDiProva {
    public static final LocalDate DATA = LocalDate.of(2026, 12, 15);
    public static final LocalTime INIZIO = LocalTime.of(8, 30);
    public static final LocalTime FINE = LocalTime.of(9, 30);
    public static final String EMAIL = "mario.rossi@unisa.it";

    private DatiDiProva() { }

    public static Clock orologio(LocalDateTime istante) {
        return Clock.fixed(istante.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    public static Aula aula() {
        return new Aula(1, "Aula A", "Edificio F", 2, 80);
    }

    public static Docente docente() {
        return new Docente("Mario", "Rossi", EMAIL);
    }

    public static Prenotazione prenotazione() {
        return new Prenotazione(1L, aula(), docente(), "Lezione", "Ingegneria del Software",
                DATA, INIZIO, FINE, null);
    }

    public static Richiesta richiesta(int codiceAula) {
        return new Richiesta(codiceAula, EMAIL, "Lezione", "Ingegneria del Software",
                DATA, INIZIO, FINE, false, null, null);
    }

    /** @brief Ogni test ottiene un archivio nuovo, separato dagli altri test. */
    public static final class Scenario {
        public final Archivio archivio = new Archivio();
        public final Clock clock = orologio(DATA.minusDays(1).atTime(INIZIO));
        public final DisponibilitaService disponibilita =
                new DisponibilitaService(archivio, Collections.emptySet());
        public final AnagraficaService anagrafica =
                new AnagraficaService(archivio, disponibilita, clock);
        public final PrenotazioneService prenotazioni =
                new PrenotazioneService(archivio, disponibilita, clock);
        public final Aula aula;
        public final Docente docente = DatiDiProva.docente();

        public Scenario() {
            aula = new Aula(archivio.assegnaCodiceAula(), "Aula A", "Edificio F", 2, 80);
            archivio.applica(new Variazione.InserisciAula(aula));
            archivio.applica(new Variazione.InserisciDocente(docente));
        }

        public Prenotazione aggiungiPrenotazione() {
            Prenotazione p = new Prenotazione(archivio.assegnaIdPrenotazione(), aula, docente,
                    "Lezione", "Ingegneria del Software", DATA, INIZIO, FINE, null);
            archivio.applica(new Variazione.InserisciPrenotazioni(null, Collections.singletonList(p)));
            return p;
        }
    }

    /** @brief Sostituisce i file operativi nei test dei servizi. */
    public static final class ArchivioInMemoria implements PersistenzaArchivio {
        private Archivio salvato;
        public int salvataggi;

        @Override public Archivio carica() {
            return caricaSePresente().orElseGet(Archivio::new);
        }

        @Override public Optional<Archivio> caricaSePresente() {
            return Optional.ofNullable(salvato);
        }

        @Override public void salva(Archivio archivio) {
            salvataggi++;
            salvato = new Archivio();
            salvato.ripristina(archivio);
        }
    }

    /** @brief Sostituisce il CSV nei test dei servizi, senza eseguire accessi ai file. */
    public static final class StoricoInMemoria extends PersistenzaStoricoCSV {
        public final Map<Long, VoceStorico> voci = new HashMap<>();
        public boolean inizializzato;

        public StoricoInMemoria() {
            super(Paths.get("storico-unit-test-non-scritto.csv"));
        }

        @Override public void inizializza() { inizializzato = true; }
        @Override public boolean contieneVoce(long id) { return voci.containsKey(id); }
        @Override public void salvaVoce(VoceStorico voce) {
            voci.putIfAbsent(voce.getIdPrenotazione(), voce);
        }
        @Override public void verificaIntegrita() {
            if (!inizializzato) {
                throw new UncheckedIOException(new IOException("Storico non inizializzato."));
            }
        }
    }
}
