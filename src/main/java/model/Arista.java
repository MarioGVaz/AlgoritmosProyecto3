package model;

/**
 * Representa una carretera federal o tramo vial que conecta dos ciudades.
 * Contiene información sobre el peso (distancia) y los nodos que enlaza.
 */
public class Arista implements Comparable<Arista> {
    public final Ciudad origen;
    public final Ciudad destino;
    public final int    peso;   // distancia en km por carretera

    public Arista(Ciudad origen, Ciudad destino, int peso) {
        this.origen  = origen;
        this.destino = destino;
        this.peso    = peso;
    }

    @Override
    public int compareTo(Arista otra) {
        return Integer.compare(this.peso, otra.peso);
    }

    @Override
    public String toString() {
        return origen.nombre + " — " + destino.nombre + " (" + peso + " km)";
    }
}
