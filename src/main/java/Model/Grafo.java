package model;

import interfaces.CargadorGrafo;
import java.util.*;

/**
 * Grafo no dirigido ponderado.
 * Delega la carga de datos a un CargadorGrafo inyectado,
 * siguiendo el principio de inversión de dependencias.
 */
public class Grafo {

    private final List<Ciudad> ciudades   = new ArrayList<>();
    private final List<Arista> aristas    = new ArrayList<>();
    private final Map<Integer, List<Arista>> adyacencia = new HashMap<>();

    /**
     * Constructor: recibe cualquier implementación de CargadorGrafo.
     * @param cargador Fuente de datos del grafo
     */
    public Grafo(CargadorGrafo cargador) {
        List<Ciudad> cs = cargador.cargarCiudades();
        ciudades.addAll(cs);
        for (Ciudad c : ciudades) adyacencia.put(c.id, new ArrayList<>());

        List<Arista> as = cargador.cargarAristas(ciudades);
        for (Arista a : as) {
            // Solo guardamos aristas únicas (sin duplicados de dirección)
            if (!aristas.contains(a)) aristas.add(a);
            adyacencia.get(a.origen.id).add(a);
            adyacencia.get(a.destino.id).add(
                    new Arista(a.destino, a.origen, a.peso)
            );
        }
    }

    public List<Ciudad> getCiudades(){
        return Collections.unmodifiableList(ciudades);
    }
    public List<Arista> getAristas(){
        return Collections.unmodifiableList(aristas);
    }
    public List<Arista> getVecinos(int id){
        return adyacencia.getOrDefault(id, List.of());
    }
    public Ciudad getCiudad(int id){
        return ciudades.get(id);
    }
    public int size(){
        return ciudades.size();
    }
}
