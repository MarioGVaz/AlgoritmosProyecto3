package algoritmos;

import interfaces.Algoritmo;
import model.*;
import java.util.*;

/**
 * Implementación del algoritmo de Búsqueda en Profundidad (Depth-First Search).
 * Explora las rutas de San Luis Potosí siguiendo una rama de carreteras 
 * hasta su extremo antes de retroceder.
 * Complejidad: O(V + E)
 */
public class DFS implements Algoritmo<DFS.Entrada, DFS.Resultado> {

    public record Entrada(Grafo grafo, int semillaId) {}
    public record Resultado(List<Ciudad> orden, List<Arista> arbol) {}

    @Override
    public Resultado ejecutar(Entrada entrada) {
        Grafo grafo   = entrada.grafo();
        int   semilla = entrada.semillaId();

        boolean[]      visitado = new boolean[grafo.size()];
        List<Ciudad>   orden    = new ArrayList<>();
        List<Arista>   arbol    = new ArrayList<>();
        // Cada elemento: { nodoActual, padreId, pesoArista }
        Deque<int[]>   pila     = new ArrayDeque<>();

        pila.push(new int[]{semilla, -1, -1});

        while (!pila.isEmpty()) {
            int[] top    = pila.pop();
            int   actual = top[0];
            if (visitado[actual]) continue;

            visitado[actual] = true;
            orden.add(grafo.getCiudad(actual));

            if (top[1] != -1)
                arbol.add(new Arista(grafo.getCiudad(top[1]),
                        grafo.getCiudad(actual), top[2]));

            List<Arista> vecinos = new ArrayList<>(grafo.getVecinos(actual));
            Collections.reverse(vecinos); // mantener orden natural en pila
            for (Arista a : vecinos)
                if (!visitado[a.destino.id])
                    pila.push(new int[]{a.destino.id, actual, a.peso});
        }
        return new Resultado(orden, arbol);
    }

    @Override public String getNombre()      { return "DFS — Recorrido por Profundidad"; }
    @Override public String getComplejidad() { return "O(V + E)"; }
}
