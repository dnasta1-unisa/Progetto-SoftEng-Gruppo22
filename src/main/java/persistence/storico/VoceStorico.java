/**
 * @file VoceStorico.java
 * @brief Contiene la classe che rappresenta una voce dello storico.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.3
 */

package persistence.storico;

import model.domain.prenotazioni.Prenotazione;
import java.time.LocalDateTime;

/**
 * @brief Rappresenta una registrazione immutabile nello storico.
 *
 * Conserva l'identificativo della prenotazione,
 * l'istante di registrazione e un oggetto DatiStorico
 * contenente le copie dei dati di aula, docente,
 * attività ed eventuale ricorrenza.
 *
 * Le informazioni rimangono leggibili anche dopo
 * la modifica o l'eliminazione delle anagrafiche originali.
 *
 * Il salvataggio nel file CSV è affidato a PersistenzaStoricoCSV.
 *
 * @invariant I dati della voce non cambiano dopo la creazione.
 * @invariant L'istante di registrazione non è null.
 * @invariant dati non è null e contiene copie
 * indipendenti e immutabili dei valori originali.
 *
 * @note Scheletro di progettazione: i commenti descrivono
 * il comportamento previsto dei metodi ancora da implementare.
 */
public final class VoceStorico {

    private final long idPrenotazione;
    private final LocalDateTime istanteRegistrazione;
    private final DatiStorico dati;

    /**
     * @brief Crea una voce storica dalla prenotazione indicata.
     *
     * Copia i dati disponibili al momento della registrazione
     * in un oggetto DatiStorico, senza conservare riferimenti
     * agli oggetti correnti Aula, Docente e SeriePrenotazioni.
     *
     * @param[in] prenotazione Prenotazione da registrare nello storico.
     * @param[in] istanteRegistrazione Data e ora di creazione della voce.
     *
     * @pre Il servizio ha verificato che la prenotazione sia
     * iniziata nell'istante di registrazione.
     * @post Se la costruzione riesce, la voce conserva
     * l'identificativo della prenotazione, l'istante ricevuto
     * e una copia indipendente dei dati richiesti da RF13.2.
     * @post La prenotazione e le anagrafiche originali
     * rimangono invariate.
     *
     * @throws IllegalArgumentException Se prenotazione
     * oppure istanteRegistrazione è null.
     */
    public VoceStorico(Prenotazione prenotazione,
                       LocalDateTime istanteRegistrazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione di origine.
     * @return L'identificativo della prenotazione registrata.
     */
    public long getIdPrenotazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'istante di registrazione della voce.
     * @return La data e l'ora di creazione della voce storica.
     */
    public LocalDateTime getIstanteRegistrazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i dati conservati nella voce storica.
     * @return L'oggetto immutabile contenente le copie
     * dei dati di aula, docente, attività ed eventuale ricorrenza.
     */
    public DatiStorico getDati() {
        throw new UnsupportedOperationException("Da implementare");
    }
}