package interfaces;

/**
 * Interfaz para paneles que contienen lógica de ejecución
 * disparada por el usuario (botón Ejecutar).
 */
public interface Ejecutable {
    /**
     * Lógica principal al presionar "Ejecutar".
     * Debe correr el algoritmo y actualizar la UI.
     */
    void ejecutar();

    /**
     * Reinicia el panel a su estado inicial.
     */
    void limpiar();

    /**
     * Devuelve el nombre de la pestaña/sección.
     */
    String getTitulo();
}
