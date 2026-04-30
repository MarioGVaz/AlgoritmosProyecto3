package interfaces;

/**
 * Interfaz genérica para cualquier algoritmo del sistema.
 * Todo algoritmo recibe un estado de entrada y devuelve
 * un resultado tipado.
 *
 * @param <E> Tipo de entrada (parámetros del algoritmo)
 * @param <R> Tipo de resultado
 */
public interface Algoritmo<E, R> {
    /**
     * Ejecuta el algoritmo con la entrada dada.
     * @param entrada Parámetros necesarios para correr el algoritmo
     * @return Resultado del algoritmo
     */
    R ejecutar(E entrada);

    /**
     * Nombre descriptivo del algoritmo (para mostrar en UI).
     */
    String getNombre();

    /**
     * Descripción breve de la complejidad temporal.
     */
    String getComplejidad();
}
