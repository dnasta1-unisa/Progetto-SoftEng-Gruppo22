/**
 * @file PersistenzaArchivio.java
 * @brief Definisce il contratto di persistenza dell'archivio operativo.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */
package persistence.archiviooperativo;

import java.util.Optional;

/**
 * @brief Espone le operazioni di salvataggio e recupero dello stato operativo.
 */
public interface PersistenzaArchivio {

    /**
     * @brief Recupera lo stato operativo salvato.
     * @return L'archivio recuperato, compresi i contatori.
     * @post Lo stato operativo in uso resta invariato.
     *
     * Gli errori di caricamento vengono segnalati al chiamante.
     */
    Archivio carica();

    /**
     * @brief Distingue l'assenza di salvataggi da un archivio salvato vuoto.
     * @return Optional vuoto solo in assenza accertata di salvataggi.
     * @note Gli errori di lettura devono essere segnalati al chiamante.
     */
    Optional<Archivio> caricaSePresente();

    /**
     * @brief Salva integralmente l'archivio operativo e i relativi contatori.
     * @param[in] archivio Archivio da salvare.
     * @post In caso di errore, l'ultima versione salvata correttamente
     * resta recuperabile.
     *
     * Il fallimento del salvataggio viene segnalato mediante un'eccezione.
     */
    void salva(Archivio archivio);
}
