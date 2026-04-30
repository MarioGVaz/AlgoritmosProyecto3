package algoritmos;

import interfaces.Algoritmo;
import model.*;
import java.util.*;

/**
 * Algoritmo de Dijkstra — Rutas más cortas desde una ciudad origen.
 * Usa una cola de prioridad (min-heap) para procesar siempre
 * el nodo de menor distancia acumulada primero.
 *
 * Complejidad temporal: O((V + E) log V)
 */
public class Dijkstra implements Algoritmo<Dijkstra.Entrada, Dijkstra.Resultado> {

    /**
     * Entrada para ejecutar Dijkstra.
     * Contiene el grafo y el ID de la ciudad origen.
     */
    public record Entrada(Grafo grafo, int origenId) {}

    /**
     * Resultado de ejecutar Dijkstra.
     * Incluye distancias mínimas, arreglo de previos y el árbol de rutas mínimas.
     */
    public record Resultado(
            int[]        distancias,
            int[]        previo,
            List<Arista> arbol
    ) {}

    /**
     * Ejecuta el algoritmo de Dijkstra sobre el grafo desde un nodo origen.
     * @param entrada objeto con grafo y nodo origen
     * @return resultado con distancias, previos y árbol de rutas mínimas
     */
    @Override
    public Resultado ejecutar(Entrada entrada) {
        Grafo grafo  = entrada.grafo();
        int   origen = entrada.origenId();
        int   n      = grafo.size();

        int[]     dist   = new int[n];
        int[]     previo = new int[n];
        boolean[] visto  = new boolean[n];

        Arrays.fill(dist,   Integer.MAX_VALUE);
        Arrays.fill(previo, -1);
        dist[origen] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, origen});

        while (!pq.isEmpty()) {
            int[] top    = pq.poll();
            int   actual = top[1];
            if (visto[actual]) continue;
            visto[actual] = true;

            for (Arista a : grafo.getVecinos(actual)) {
                int vecino    = a.destino.id;
                int nuevaDist = dist[actual] + a.peso;
                if (nuevaDist < dist[vecino]) {
                    dist[vecino]   = nuevaDist;
                    previo[vecino] = actual;
                    pq.offer(new int[]{nuevaDist, vecino});
                }
            }
        }

        List<Arista> arbol = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (previo[i] != -1) {
                arbol.add(new Arista(
                        grafo.getCiudad(previo[i]),
                        grafo.getCiudad(i),
                        dist[i] - dist[previo[i]]
                ));
            }
        }

        return new Resultado(dist, previo, arbol);
    }

    /**
     * Reconstruye el camino más corto desde el origen hasta un destino.
     * @param resultado Resultado de ejecutar Dijkstra
     * @param grafo     Grafo de ciudades
     * @param destino   ID del nodo destino
     * @return Lista de ciudades en orden origen → destino, vacía si no hay camino
     */
    public static List<Ciudad> reconstruirCamino(Resultado resultado, Grafo grafo, int destino) {
        List<Ciudad> camino = new ArrayList<>();
        int[] previo = resultado.previo();

        if (resultado.distancias()[destino] == Integer.MAX_VALUE) return camino;

        for (int at = destino; at != -1; at = previo[at])
            camino.add(grafo.getCiudad(at));

        Collections.reverse(camino);
        return camino;
    }

    /** @return nombre del algoritmo */
    @Override public String getNombre()      { return "Dijkstra — Rutas más cortas"; }

    /** @return complejidad temporal del algoritmo */
    @Override public String getComplejidad() { return "O((V + E) log V)"; }
}
