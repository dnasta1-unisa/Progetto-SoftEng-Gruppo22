/**
 * @file PersistenzaBinaria.java
 * @brief Contiene la persistenza binaria dell'archivio operativo.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package persistence.archiviooperativo;

import model.Archivio;
import java.nio.file.Path;

/**
 * @brief Gestisce l'archivio operativo tramite serializzazione Java.
 *
 * @invariant I tre file utilizzati per il recupero appartengono allo
 * stesso salvataggio completo.
 *
 * @note Scheletro di progettazione. I commenti descrivono il comportamento previsto.
 */
public class PersistenzaBinaria implements PersistenzaArchivio {

    private final Path directory;

    /**
     * @brief Crea il componente per la cartella dell'archivio operativo.
     * @param[in] directory Percorso della cartella utilizzata per i file.
     * @pre Il percorso è valorizzato.
     * @post Il componente conserva il percorso ricevuto.
     */
    public PersistenzaBinaria(Path directory) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Deserializza l'ultima versione completa dell'archivio operativo.
     * @return L'archivio ricostruito con contatori e associazioni tra entità.
     *
     * I docenti sono indicizzati per e-mail istituzionale. Le associazioni
     * sono ricostruite usando gli identificativi di aula, docente e serie.
     * Gli errori vengono segnalati al chiamante.
     */
    @Override
    public Archivio carica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Serializza lo stato nei tre file operativi.
     * @param[in] archivio Archivio operativo da salvare, inclusi i contatori.
     * @post La nuova versione diventa effettiva dopo il completamento
     * corretto di tutte le scritture.
     * @post In caso di errore, l'ultima versione completa resta recuperabile.
     */
    @Override
    public void salva(Archivio archivio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
