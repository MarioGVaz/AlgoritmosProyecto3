package algoritmos;

import interfaces.Algoritmo;
import model.*;
import java.util.*;

/**
 * Árbol de Expansión Mínima — Algoritmo de Kruskal.
* Determina el Árbol de Expansión Mínima (MST) para conectar todas las 
 * ciudades de San Luis Potosí con el menor costo total.
 * Complejidad: O(E log E)
 */
public class Kruskal implements Algoritmo<Kruskal.Entrada, Kruskal.Resultado> {

    public record Entrada(Grafo grafo) {}
    public record Resultado(List<Arista> aristas, int pesoTotal) {}

    /**
     * Estructura Union-Find para detectar ciclos en Kruskal.
     */
    private static class UnionFind {
        private final int[] padre;
        private final int[] rango;

        UnionFind(int n) {
            padre = new int[n];
            rango  = new int[n];
            for (int i = 0; i < n; i++) padre[i] = i;
        }

        /** Encuentra raíz con compresión de caminos */
        int find(int x) {
            if (padre[x] != x) padre[x] = find(padre[x]);
            return padre[x];
        }

        /** Une dos componentes; devuelve false si ya estaban unidos (ciclo) */
        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (rango[ra] < rango[rb]) { int t = ra; ra = rb; rb = t; }
            padre[rb] = ra;
            if (rango[ra] == rango[rb]) rango[ra]++;
            return true;
        }
    }

    // Implementación 
    @Override
    public Resultado ejecutar(Entrada entrada) {
        Grafo        grafo    = entrada.grafo();
        List<Arista> todas    = new ArrayList<>(grafo.getAristas());
        Collections.sort(todas);                          // O(E log E)

        UnionFind    uf       = new UnionFind(grafo.size());
        List<Arista> mst      = new ArrayList<>();
        int          pesoTotal = 0;

        for (Arista a : todas) {
            if (uf.union(a.origen.id, a.destino.id)) {   // sin ciclo
                mst.add(a);
                pesoTotal += a.peso;
                if (mst.size() == grafo.size() - 1) break; // MST completo
            }
        }
        return new Resultado(mst, pesoTotal);
    }

    @Override public String getNombre()      { return "Kruskal — MST"; }
    @Override public String getComplejidad() { return "O(E log E)"; }
}
