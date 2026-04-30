package interfaces;

import model.Arista;
import java.util.List;

/**
 * Interfaz para cualquier panel que pueda dibujar
 * un subconjunto resaltado de aristas sobre el grafo.
 */
public interface Visualizable {
    /**
     * Resalta un conjunto de aristas y opcionalmente una ciudad semilla.
     * @param aristas   Aristas a resaltar (árbol BFS, DFS, MST, etc.)
     * @param semillaId ID de la ciudad semilla (-1 si no aplica)
     */
    void resaltar(List<Arista> aristas, int semillaId);

    /**
     * Limpia cualquier resaltado activo y vuelve al estado base.
     */
    void limpiar();
}
