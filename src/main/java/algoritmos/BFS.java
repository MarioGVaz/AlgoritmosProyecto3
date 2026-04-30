package algoritmos;

import interfaces.Algoritmo;
import model.*;
import java.util.*;

/**
 * Recorrido por Anchura (Breadth-First Search).
 *
 * Entrada: EntradaSemilla  (grafo + id de ciudad semilla)
 * Salida:  ResultadoRecorrido (orden de visita + aristas del árbol)
 *
 * Complejidad: O(V + E)
 */
public class BFS implements Algoritmo<BFS.Entrada, BFS.Resultado> {

    // ---- Tipos de entrada y resultado ----

    /** Parámetros de entrada para BFS */
    public record Entrada(Grafo grafo, int semillaId) {}

    /** Resultado del recorrido BFS */
    public record Resultado(List<Ciudad> orden, List<Arista> arbol) {}

    // ---- Implementación de la interfaz ----

    @Override
    public Resultado ejecutar(Entrada entrada) {
        Grafo grafo    = entrada.grafo();
        int   semilla  = entrada.semillaId();

        boolean[]    visitado = new boolean[grafo.size()];
        List<Ciudad> orden    = new ArrayList<>();
        List<Arista> arbol    = new ArrayList<>();
        Queue<Integer> cola   = new LinkedList<>();

        visitado[semilla] = true;
        cola.add(semilla);

        while (!cola.isEmpty()) {
            int actual = cola.poll();
            orden.add(grafo.getCiudad(actual));

            for (Arista a : grafo.getVecinos(actual)) {
                int vecId = a.destino.id;
                if (!visitado[vecId]) {
                    visitado[vecId] = true;
                    cola.add(vecId);
                    arbol.add(new Arista(grafo.getCiudad(actual),
                            grafo.getCiudad(vecId), a.peso));
                }
            }
        }
        return new Resultado(orden, arbol);
    }

    @Override public String getNombre()      { return "BFS — Recorrido por Anchura"; }
    @Override public String getComplejidad() { return "O(V + E)"; }
}
