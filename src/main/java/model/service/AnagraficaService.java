/**
 * @file AnagraficaService.java
 * @brief Contiene il servizio per la consultazione e la gestione
 *        delle aule e dei docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import persistence.archiviooperativo.Archivio;
import model.dto.DatiAula;
import model.dto.DatiDocente;
import model.dto.Esito;
import model.dto.FiltroAule;
import model.dto.FiltroDocenti;
import model.dto.PianoCancellazione;
import model.dto.Selezione;
import java.time.Clock;
import java.util.List;

/**
 * @brief Gestisce le operazioni anagrafiche su aule e docenti.
 *
 * @invariant Il servizio opera sull'archivio condiviso ricevuto
 * alla costruzione.
 * @invariant I riferimenti ai servizi e all'orologio non cambiano
 * dopo la costruzione.
 */
public class AnagraficaService {

    private final Archivio archivio;
    private final DisponibilitaService disponibilita;
    private final Clock clock;

    /**
     * @brief Crea il servizio con l'archivio condiviso e i riferimenti
     * necessari.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] disponibilita Servizio usato per verificare le attività
     * in corso associate alle entità.
     * @param[in] clock Orologio usato per le verifiche temporali.
     *
     * @pre I riferimenti ricevuti sono validi.
     * @post Se la costruzione termina correttamente, il servizio conserva
     * i riferimenti ricevuti.
     */
    public AnagraficaService(Archivio archivio,
                             DisponibilitaService disponibilita,
                             Clock clock) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule applicando i criteri indicati.
     *
     * @param[in] filtro Criteri di ricerca delle aule.
     * @return Esito contenente l'elenco delle aule trovate, ordinato
     * per edificio, piano e nome.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<List<DatiAula>> cercaAule(FiltroAule filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti per nome e/o cognome oppure tramite
     * e-mail istituzionale.
     *
     * @param[in] filtro Criteri di ricerca dei docenti.
     * @return Esito contenente l'elenco dei docenti trovati, ordinato
     * per cognome e nome.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<List<DatiDocente>> cercaDocenti(FiltroDocenti filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula oppure aggiorna un'aula esistente.
     *
     * @param[in] codice Codice dell'aula da aggiornare; se nullo,
     * l'operazione inserisce una nuova aula.
     * @param[in] dati Dati dell'aula.
     *
     * @pre I dati ricevuti rispettano i vincoli previsti.
     * @post Se l'operazione termina correttamente, l'aula è inserita
     * o aggiornata nell'archivio.
     * @post In caso di aggiornamento, le prenotazioni associate all'aula
     * restano preservate.
     */
    public Esito<Void> salvaAula(Integer codice, DatiAula dati) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce un nuovo docente oppure aggiorna un docente
     * identificato dalla sua e-mail.
     *
     * @param[in] email E-mail del docente da aggiornare; se nulla,
     * l'operazione inserisce un nuovo docente.
     * @param[in] dati Dati del docente.
     *
     * @pre I dati ricevuti rispettano i vincoli previsti.
     * @post Se l'operazione termina correttamente, il docente è inserito
     * o aggiornato nell'archivio.
     * @post In caso di aggiornamento, l'e-mail del docente resta invariata.
     */
    public Esito<Void> salvaDocente(String email, DatiDocente dati) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Prepara l'eliminazione dell'entità selezionata.
     *
     * Verifica che l'aula o il docente esistano e che non abbiano attività
     * in corso. Predispone il riepilogo dell'entità e delle prenotazioni
     * future interessate, senza modificare l'archivio.
     *
     * @param[in] selezione Entità da eliminare.
     * @return Esito contenente il piano di cancellazione da confermare.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<PianoCancellazione> preparaEliminazione(
            Selezione selezione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina l'entità indicata nel piano di cancellazione
     * confermato.
     *
     * Verifica nuovamente la validità del piano e l'assenza di attività
     * in corso. Elimina l'entità selezionata e le prenotazioni future
     * associate, mantenendo la coerenza dell'archivio.
     *
     * @param[in] piano Piano di cancellazione da eseguire.
     *
     * @post Se l'operazione termina correttamente, l'entità e le relative
     * prenotazioni future sono rimosse dall'archivio.
     */
    public Esito<Void> elimina(PianoCancellazione piano) {
        throw new UnsupportedOperationException("Da implementare");
    }
}