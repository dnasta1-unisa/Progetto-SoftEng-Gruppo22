/**
 * @file AuleController.java
 * @brief Contiene il controller per la gestione delle aule.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package controller;

import model.dto.DatiAula;
import model.dto.Esito;
import model.dto.Fascia;
import model.dto.FiltroAule;
import model.dto.PianoCancellazione;
import model.dto.Selezione;
import model.service.AnagraficaService;
import model.service.DisponibilitaService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * @brief Gestisce le richieste della vista delle aule.
 *
 * Esegue le verifiche preliminari sugli input e delega ai servizi la
 * ricerca, il salvataggio, l'eliminazione e la consultazione delle
 * disponibilità. Restituisce gli esiti alla vista.
 *
 * @invariant Dopo la costruzione, entrambi i riferimenti ai servizi sono
 * valorizzati e restano gli stessi per tutta la vita del controller.
 * @invariant Il controller accede ai dati delle aule e delle prenotazioni
 * attraverso i servizi applicativi.
 */
public class AuleController {

    private final AnagraficaService anagrafica;
    private final DisponibilitaService disponibilita;

    /**
     * @brief Crea il controller con i servizi per la gestione delle aule.
     * @param[in] anagrafica Servizio per le operazioni sull'anagrafica.
     * @param[in] disponibilita Servizio per la consultazione delle fasce orarie.
     * @pre Entrambi i servizi sono valorizzati.
     * @post Il controller conserva i riferimenti ai servizi ricevuti.
     */
    public AuleController(AnagraficaService anagrafica,
                          DisponibilitaService disponibilita) {
        this.anagrafica = Objects.requireNonNull(anagrafica, "anagrafica");
        this.disponibilita = Objects.requireNonNull(disponibilita, "disponibilita");
    }

    /**
     * @brief Verifica preliminarmente i filtri e inoltra la ricerca delle aule.
     * @param[in] filtro Criteri di ricerca delle aule.
     * @return Esito della ricerca con l'elenco delle aule trovate.
     */
    public Esito<List<DatiAula>> cercaAule(FiltroAule filtro) {
        if (filtro == null) {
            return new Esito<>(Esito.Stato.ERRORE, "Filtro aule mancante.", null);
        }
        return anagrafica.cercaAule(filtro);
    }

    /**
     * @brief Verifica preliminarmente i dati e inoltra la richiesta di salvataggio.
     * @param[in] codice Codice dell'aula da aggiornare, oppure null in inserimento.
     * @param[in] dati Dati dell'aula da inserire o aggiornare.
     * @return Esito dell'operazione.
     */
    public Esito<Void> salvaAula(Integer codice, DatiAula dati) {
        if (dati == null) {
            return new Esito<>(Esito.Stato.ERRORE, "Dati non conformi", null);
        }
        return anagrafica.salvaAula(codice, dati);
    }

    /**
     * @brief Richiede al servizio il riepilogo di eliminazione dell'aula selezionata.
     * @param[in] codiceAula Codice identificativo dell'aula da eliminare.
     * @return Esito con il piano di eliminazione da presentare al segretario.
     * @post La preparazione del piano lascia invariato l'archivio operativo.
     */
    public Esito<PianoCancellazione> preparaEliminazione(int codiceAula) {
        Selezione selezione = new Selezione(Selezione.TipoSelezione.AULA,
                codiceAula, null, null, null, null);
        return anagrafica.preparaEliminazione(selezione);
    }

    /**
     * @brief Inoltra al servizio la conferma di eliminazione dell'aula.
     * @param[in] piano Piano di eliminazione confermato dal segretario.
     * @return Esito dell'operazione.
     */
    public Esito<Void> confermaEliminazione(PianoCancellazione piano) {
        if (piano == null || piano.getSelezione() == null
                || piano.getSelezione().getTipo() != Selezione.TipoSelezione.AULA) {
            return new Esito<>(Esito.Stato.ERRORE, "Piano di eliminazione aula non valido.", null);
        }
        return anagrafica.elimina(piano);
    }

    /**
     * @brief Richiede le fasce orarie dell'aula per la data indicata.
     * @param[in] codiceAula Codice identificativo dell'aula selezionata.
     * @param[in] data Data per cui consultare la disponibilità.
     * @return Esito con le fasce orarie disponibili e occupate da mostrare.
     */
    public Esito<List<Fascia>> mostraDisponibilita(int codiceAula, LocalDate data) {
        return disponibilita.disponibilita(codiceAula, data);
    }
}
