package model;

/**
 * Representa un vértice del grafo.
 * Almacena el nombre de la ciudad y su ubicación (coordenadas X, Y) 
 * para su representación en el mapa.
 */
public class Ciudad {
    public final int    id;
    public final String nombre;
    public final int    x, y;

    public Ciudad(int id, String nombre, int x, int y) {
        this.id     = id;
        this.nombre = nombre;
        this.x      = x;
        this.y      = y;
    }

    @Override
    public String toString() { return nombre; }
}
