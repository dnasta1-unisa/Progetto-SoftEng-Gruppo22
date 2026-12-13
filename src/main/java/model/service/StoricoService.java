/**
 * @file StoricoService.java
 * @brief Contiene il service che aggiorna lo storico delle prenotazioni.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import model.domain.prenotazioni.Prenotazione;
import persistence.archiviooperativo.Archivio;
import model.dto.Esito;
import persistence.archiviooperativo.PersistenzaArchivio;
import persistence.archiviooperativo.Variazione;
import persistence.storico.PersistenzaStoricoCSV;
import persistence.storico.VoceStorico;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Individua le prenotazioni iniziate, crea le relative voci storiche
 * e gestisce la rimozione delle prenotazioni concluse.
 *
 * @invariant Le voci storiche non vengono duplicate.
 * @invariant Le prenotazioni in corso vengono mantenute nell'archivio.
 * @invariant Una prenotazione conclusa viene rimossa solo dopo il corretto
 * salvataggio della relativa voce storica.
 */
public class StoricoService {

    private final Archivio archivio;
    private final PersistenzaArchivio persistenzaArchivio;
    private final PersistenzaStoricoCSV persistenzaStorico;
    private final Clock clock;

    /**
     * @brief Crea il service con l'archivio condiviso, i componenti
     * di persistenza e il riferimento temporale.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] persistenzaArchivio Componente per rendere persistenti
     * le variazioni dell'archivio operativo.
     * @param[in] persistenzaStorico Componente per salvare le voci storiche
     * in formato CSV.
     * @param[in] clock Riferimento temporale usato per individuare
     * le prenotazioni iniziate e concluse.
     *
     * @pre I parametri ricevuti sono valorizzati.
     * @post Se la costruzione termina correttamente, il service conserva
     * i riferimenti ricevuti.
     */
    public StoricoService(Archivio archivio,
                         PersistenzaArchivio persistenzaArchivio,
                         PersistenzaStoricoCSV persistenzaStorico,
                         Clock clock) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        this.persistenzaArchivio = Objects.requireNonNull(
                persistenzaArchivio, "persistenzaArchivio");
        this.persistenzaStorico = Objects.requireNonNull(
                persistenzaStorico, "persistenzaStorico");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * @brief Aggiorna lo storico e lo stato delle prenotazioni nell'archivio.
     *
     * Individua le prenotazioni iniziate e crea e salva le relative voci
     * storiche, evitando duplicazioni. Mantiene le prenotazioni in corso
     * e rimuove quelle concluse soltanto dopo il corretto salvataggio
     * delle rispettive voci. Rende persistenti le variazioni e segnala
     * eventuali errori.
     *
     * Prima della registrazione di nuove voci, rende persistenti
     * l'archivio operativo e i relativi contatori. Se il salvataggio
     * delle rimozioni fallisce, ripristina in memoria le prenotazioni
     * precedentemente rimosse.
     *
     * @return Esito dell'aggiornamento.
     *
     * @pre L'accesso all'archivio e allo storico è esclusivo.
     * @post In caso di successo, le prenotazioni iniziate hanno
     * le relative voci storiche, senza duplicazioni.
     * @post Le prenotazioni in corso sono mantenute nell'archivio.
     * @post Le prenotazioni concluse sono rimosse solo dopo il corretto
     * salvataggio delle rispettive voci storiche.
     * @post Eventuali errori sono segnalati nell'esito dell'operazione.
     */
    public Esito<Void> aggiorna() {
        LocalDateTime istante = LocalDateTime.now(clock);
        List<Prenotazione> concluse = new ArrayList<>();
        List<Long> idDaRimuovere = new ArrayList<>();
        boolean archivioSalvato = false;

        try {
            for (Prenotazione p : archivio.getPrenotazioni()) {
                if (!p.iniziata(istante)) {
                    continue;
                }

                if (!persistenzaStorico.contieneVoce(p.getIdPrenotazione())) {
                    if (!archivioSalvato) {
                        persistenzaArchivio.salva(archivio);
                        archivioSalvato = true;
                    }

                    VoceStorico voce = new VoceStorico(p, istante);
                    persistenzaStorico.salvaVoce(voce);
                }

                if (p.conclusa(istante)) {
                    concluse.add(p);
                    idDaRimuovere.add(p.getIdPrenotazione());
                }
            }
        } catch (UncheckedIOException | IllegalArgumentException
                | IllegalStateException errore) {
            return new Esito<>(Esito.Stato.ERRORE,
                    "Impossibile aggiornare lo storico. "
                    + "Le prenotazioni sono state mantenute nell'archivio.", null);
        }

        if (!concluse.isEmpty()) {
            archivio.applica(new Variazione.RimuoviPrenotazioni(idDaRimuovere));

            try {
                persistenzaArchivio.salva(archivio);
            } catch (UncheckedIOException | IllegalArgumentException
                    | IllegalStateException errore) {
                archivio.applica(new Variazione.RipristinaPrenotazioni(concluse));
                return new Esito<>(Esito.Stato.ERRORE,
                        "Impossibile salvare le rimozioni. "
                        + "Le prenotazioni sono state ripristinate.", null);
            }
        }

        return new Esito<>(Esito.Stato.SUCCESSO,
                "Storico aggiornato correttamente.", null);
    }

    /**
     * @brief Crea lo storico iniziale senza sostituire un CSV esistente.
     * @pre Non risultano salvataggi operativi e l'accesso è esclusivo.
     * @return Esito della creazione dello storico.
     */
    Esito<Void> inizializzaStorico() {
        try {
            persistenzaStorico.inizializza();
            return new Esito<>(Esito.Stato.SUCCESSO, "Storico inizializzato.", null);
        } catch (UncheckedIOException | SecurityException errore) {
            return new Esito<>(Esito.Stato.ERRORE,
                    "Impossibile inizializzare lo storico. Verificare il CSV e i permessi.", null);
        }
    }

    /**
     * @brief Verifica l'integrità dello storico durante il recupero dell'archivio.
     *
     * La verifica dell'integrità dello Storico in CSV è delegata a PersistenzaStoricoCSV.
     *
     * @param[in] stato Archivio recuperato.
     * @return Esito della verifica di integrità dello storico.
     *
     * @pre Lo stato ricevuto è valorizzato.
     * @post L'archivio operativo in uso rimane invariato.
     */
    public Esito<Void> verificaArchivio(Archivio stato) {
        Objects.requireNonNull(stato, "stato");

        try {
            persistenzaStorico.verificaIntegrita();
            return new Esito<>(Esito.Stato.SUCCESSO,
                    "Integrità dello storico verificata.", null);
        } catch (UncheckedIOException errore) {
            return new Esito<>(Esito.Stato.ERRORE,
                    "Storico assente, illeggibile o danneggiato.", null);
        }
    }
}