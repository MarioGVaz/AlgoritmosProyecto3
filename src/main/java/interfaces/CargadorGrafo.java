package interfaces;

import model.Ciudad;
import java.util.List;
import model.Arista;

/**
 * Interfaz para cargar los datos del grafo (ciudades y aristas).
 * Permite intercambiar la fuente de datos (hardcoded, archivo, BD, etc.)
 * sin modificar la clase Grafo.
 */
public interface CargadorGrafo {
    /**
     * Devuelve la lista de ciudades del estado.
     */
    List<Ciudad> cargarCiudades();

    /**
     * Devuelve la lista de aristas (carreteras) entre ciudades.
     * @param ciudades Lista de ciudades ya cargadas
     */
    List<Arista> cargarAristas(List<Ciudad> ciudades);
}
