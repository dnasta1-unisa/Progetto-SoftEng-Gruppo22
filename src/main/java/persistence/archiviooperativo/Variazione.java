/**
 * @file Variazione.java
 * @brief Descrive le operazioni applicabili all'archivio operativo.
 * 
 * @author Gruppo 22
 * @date 2026-12-11
 * @version 0.1
 */

package persistence.archiviooperativo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import model.domain.prenotazioni.SeriePrenotazioni;
import model.dto.DatiAula;
import model.dto.DatiDocente;
import model.dto.Selezione;

/**
 * @brief Rappresenta una modifica predisposta per Archivio.applica().
 *
 * Le liste sono copiate difensivamente. Gli elementi che rappresentano
 * entità operative conservano i riferimenti originali.
 */
public interface Variazione {

    /** @brief Identifica l'operazione da applicare all'archivio. */
    enum TipoVariazione {
        INSERISCI_AULA,
        AGGIORNA_AULA,
        INSERISCI_DOCENTE,
        AGGIORNA_DOCENTE,
        INSERISCI_PRENOTAZIONI,
        MODIFICA_PRENOTAZIONE,
        RIMUOVI_PRENOTAZIONI,
        ELIMINA_ANAGRAFICA,
        RIPRISTINA_PRENOTAZIONI
    }

    /** @return Tipo dell'operazione rappresentata dalla variazione. */
    TipoVariazione getTipo();

    /** @brief Predispone l'inserimento di una nuova aula. */
    final class InserisciAula implements Variazione {

        private final Aula aula;

        /**
         * @brief Acquisisce l'aula da inserire.
         * @param[in] aula Nuova aula.
         */
        public InserisciAula(Aula aula) {
            this.aula = aula;
        }

        /** @return Tipo INSERISCI_AULA. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.INSERISCI_AULA;
        }

        /** @return Aula da inserire. */
        public Aula getAula() {
            return aula;
        }
    }

    /** @brief Predispone l'aggiornamento dei dati di un'aula. */
    final class AggiornaAula implements Variazione {

        private final int codice;
        private final DatiAula dati;

        /**
         * @brief Acquisisce il codice dell'aula e i nuovi dati.
         * @param[in] codice Codice dell'aula esistente.
         * @param[in] dati Nuovi dati descrittivi dell'aula.
         */
        public AggiornaAula(int codice, DatiAula dati) {
            this.codice = codice;
            this.dati = dati;
        }

        /** @return Tipo AGGIORNA_AULA. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.AGGIORNA_AULA;
        }

        /** @return Codice dell'aula da aggiornare. */
        public int getCodice() {
            return codice;
        }

        /** @return Nuovi dati dell'aula. */
        public DatiAula getDati() {
            return dati;
        }
    }

    /** @brief Predispone l'inserimento di un nuovo docente. */
    final class InserisciDocente implements Variazione {

        private final Docente docente;

        /**
         * @brief Acquisisce il docente da inserire.
         * @param[in] docente Nuovo docente.
         */
        public InserisciDocente(Docente docente) {
            this.docente = docente;
        }

        /** @return Tipo INSERISCI_DOCENTE. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.INSERISCI_DOCENTE;
        }

        /** @return Docente da inserire. */
        public Docente getDocente() {
            return docente;
        }
    }

    /** @brief Predispone l'aggiornamento dei dati di un docente. */
    final class AggiornaDocente implements Variazione {

        private final String email;
        private final DatiDocente dati;

        /**
         * @brief Acquisisce la chiave del docente e i dati dell'aggiornamento.
         * @param[in] email E-mail del docente presente in archivio.
         * @param[in] dati Dati anagrafici proposti.
         */
        public AggiornaDocente(String email, DatiDocente dati) {
            this.email = email;
            this.dati = dati;
        }

        /** @return E-mail che identifica il docente nell'archivio. */
        public String getEmail() {
            return email;
        }

        /** @return Dati anagrafici proposti. */
        public DatiDocente getDati() {
            return dati;
        }

        /** @return Tipo AGGIORNA_DOCENTE. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.AGGIORNA_DOCENTE;
        }
    }

    /** @brief Predispone l'inserimento di una prenotazione o di una serie. */
    final class InserisciPrenotazioni implements Variazione {

        private final SeriePrenotazioni serie;
        private final List<Prenotazione> prenotazioni;

        /**
         * @brief Acquisisce la serie e le prenotazioni da inserire.
         * @param[in] serie Serie associata, oppure null per una prenotazione singola.
         * @param[in] prenotazioni Prenotazioni ammesse da inserire.
         */
        public InserisciPrenotazioni(SeriePrenotazioni serie,
                                     List<Prenotazione> prenotazioni) {
            this.serie = serie;
            this.prenotazioni = Collections.unmodifiableList(new ArrayList<>(prenotazioni));
        }

        /** @return Tipo INSERISCI_PRENOTAZIONI. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.INSERISCI_PRENOTAZIONI;
        }

        /** @return Serie associata, oppure null per una prenotazione singola. */
        public SeriePrenotazioni getSerie() {
            return serie;
        }

        /** @return Lista non modificabile delle prenotazioni da inserire. */
        public List<Prenotazione> getPrenotazioni() {
            return prenotazioni;
        }
    }

    /** @brief Predispone la modifica di una singola prenotazione. */
    final class ModificaPrenotazione implements Variazione {

        private final long idPrenotazione;
        private final model.dto.ModificaPrenotazione dati;
        private final LocalDateTime istante;

        /**
         * @brief Acquisisce la prenotazione da modificare e i dati della modifica.
         * @param[in] idPrenotazione Identificativo della prenotazione esistente.
         * @param[in] dati Nuova aula, tipo e denominazione dell'attività.
         * @param[in] istante Riferimento temporale per la modifica.
         */
        public ModificaPrenotazione(long idPrenotazione,
                                    model.dto.ModificaPrenotazione dati,
                                    LocalDateTime istante) {
            this.idPrenotazione = idPrenotazione;
            this.dati = dati;
            this.istante = istante;
        }

        /** @return Tipo MODIFICA_PRENOTAZIONE. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.MODIFICA_PRENOTAZIONE;
        }

        /** @return Identificativo della prenotazione da modificare. */
        public long getIdPrenotazione() {
            return idPrenotazione;
        }

        /** @return Dati della modifica. */
        public model.dto.ModificaPrenotazione getDati() {
            return dati;
        }

        /** @return Riferimento temporale della modifica. */
        public LocalDateTime getIstante() {
            return istante;
        }
    }

    /** @brief Predispone la rimozione di prenotazioni dall'archivio. */
    final class RimuoviPrenotazioni implements Variazione {

        private final List<Long> idPrenotazioni;

        /**
         * @brief Acquisisce gli identificativi delle prenotazioni da rimuovere.
         * @param[in] idPrenotazioni Identificativi delle prenotazioni selezionate.
         */
        public RimuoviPrenotazioni(List<Long> idPrenotazioni) {
            this.idPrenotazioni = Collections.unmodifiableList(new ArrayList<>(idPrenotazioni));
        }

        /** @return Tipo RIMUOVI_PRENOTAZIONI. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.RIMUOVI_PRENOTAZIONI;
        }

        /** @return Lista non modificabile degli identificativi da rimuovere. */
        public List<Long> getIdPrenotazioni() {
            return idPrenotazioni;
        }
    }

    /** @brief Predispone l'eliminazione di un'anagrafica e delle prenotazioni associate. */
    final class EliminaAnagrafica implements Variazione {

        private final Selezione selezione;
        private final List<Long> idPrenotazioni;

        /**
         * @brief Acquisisce l'anagrafica e le prenotazioni future da rimuovere.
         * @param[in] selezione Aula o docente da eliminare.
         * @param[in] idPrenotazioni Identificativi delle prenotazioni future coinvolte.
         */
        public EliminaAnagrafica(Selezione selezione, List<Long> idPrenotazioni) {
            this.selezione = selezione;
            this.idPrenotazioni = Collections.unmodifiableList(new ArrayList<>(idPrenotazioni));
        }

        /** @return Tipo ELIMINA_ANAGRAFICA. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.ELIMINA_ANAGRAFICA;
        }

        /** @return Selezione dell'aula o del docente da eliminare. */
        public Selezione getSelezione() {
            return selezione;
        }

        /** @return Lista non modificabile degli identificativi da rimuovere. */
        public List<Long> getIdPrenotazioni() {
            return idPrenotazioni;
        }
    }

    /** @brief Predispone il ripristino interno dopo un salvataggio operativo fallito. */
    final class RipristinaPrenotazioni implements Variazione {

        private final List<Prenotazione> prenotazioni;

        /**
         * @brief Acquisisce le prenotazioni da ripristinare in memoria.
         * @param[in] prenotazioni Prenotazioni precedentemente rimosse.
         */
        public RipristinaPrenotazioni(List<Prenotazione> prenotazioni) {
            this.prenotazioni = Collections.unmodifiableList(new ArrayList<>(prenotazioni));
        }

        /** @return Tipo RIPRISTINA_PRENOTAZIONI. */
        @Override
        public TipoVariazione getTipo() {
            return TipoVariazione.RIPRISTINA_PRENOTAZIONI;
        }

        /** @return Lista non modificabile delle prenotazioni da ripristinare. */
        public List<Prenotazione> getPrenotazioni() {
            return prenotazioni;
        }
    }
}
