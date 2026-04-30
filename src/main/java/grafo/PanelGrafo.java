package grafo;

import interfaces.Visualizable;
import model.Arista;
import model.Ciudad;
import model.Grafo;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Componente gráfico (Canvas) encargado de renderizar el mapa de San Luis Potosí.
 * Dibuja visualmente los nodos (ciudades) y las aristas (carreteras), 
 * gestionando la interactividad y las animaciones de los algoritmos.
 * 
 */
public class PanelGrafo extends JPanel implements Visualizable {

    // Dimensiones reales de la imagen
    private static final int MAPA_W = 1025;
    private static final int MAPA_H = 852;

    // Colores base
    private static final Color COLOR_ARISTA_BASE = new Color(144, 164, 174, 150);
    private static final Color COLOR_ARISTA_RESALT = new Color(255, 82, 82);
    private static final Color COLOR_ARISTA_PROCESADA = new Color(76, 175, 80);   // verde — ya recorrida
    private static final Color COLOR_ARISTA_ACTUAL = new Color(255, 152, 0);    // naranja — moviéndose ahora
    private static final Color COLOR_PESO_TEXTO = new Color(55, 71, 79);

    // Colores de nodos
    private static final Color COLOR_NODO_BORDE = new Color(33, 150, 243);     // azul normal
    private static final Color COLOR_NODO_SEMILLA = new Color(255, 193, 7);       // amarillo — ciudad inicial
    private static final Color COLOR_NODO_ACTUAL = new Color(255, 87, 34);      // rojo-naranja — procesándose
    private static final Color COLOR_NODO_EN_COLA = new Color(189, 189, 189);     // gris claro — descubierto
    private static final Color COLOR_NODO_VISITADO = new Color(66, 66, 66);      // gris oscuro — ya procesado

    private static final int RADIO = 8;

    // Estado base
    private final Grafo grafo;
    private BufferedImage mapaFondo;
    private List<Arista> aristasResaltadas = null;
    private int semillaId = -1;

    // Estado de animación
    private boolean modoAnimacion = false;
    private int nodoActual = -1;
    private Set<Integer> nodosVisitados = new HashSet<>();
    private Set<Integer> nodosEnCola = new HashSet<>();
    private List<Arista> aristasProcesadas = new ArrayList<>();
    private Arista aristaActual = null;

    public PanelGrafo(Grafo grafo) {
        this.grafo = grafo;
        setBackground(Color.WHITE);
        cargarMapa();
    }

    //  Visualizable — resultado final
    @Override
    public void resaltar(List<Arista> aristas, int semillaId) {
        modoAnimacion = false;
        aristasResaltadas = aristas;
        this.semillaId = semillaId;
        limpiarEstadoAnimacion();
        repaint();
    }

    @Override
    public void limpiar() {
        modoAnimacion = false;
        aristasResaltadas = null;
        semillaId = -1;
        limpiarEstadoAnimacion();
        repaint();
    }

    /**
     * Actualiza el estado visual paso a paso durante la animación. Debe
     * llamarse siempre desde SwingUtilities.invokeLater().
     *
     * @param nodoActual ID del nodo procesándose ahora (-1 si no aplica)
     * @param nodosVisitados IDs de nodos ya completamente procesados
     * @param nodosEnCola IDs de nodos descubiertos pero pendientes
     * @param aristasProcesadas Aristas ya recorridas (verde)
     * @param aristaActual Arista recorriéndose ahora (naranja), null si no
     * aplica
     */
    public void actualizarPaso(int nodoActual,
            Set<Integer> nodosVisitados,
            Set<Integer> nodosEnCola,
            List<Arista> aristasProcesadas,
            Arista aristaActual) {
        modoAnimacion = true;
        this.nodoActual = nodoActual;
        this.nodosVisitados = new HashSet<>(nodosVisitados);
        this.nodosEnCola = new HashSet<>(nodosEnCola);
        this.aristasProcesadas = new ArrayList<>(aristasProcesadas);
        this.aristaActual = aristaActual;
        repaint();
    }

    /**
     * Finaliza la animación y muestra el resultado completo.
     *
     * @param aristasResultado Aristas del árbol final
     * @param semillaId ID de la ciudad semilla (-1 si no aplica)
     */
    public void finalizarAnimacion(List<Arista> aristasResultado, int semillaId) {
        modoAnimacion = false;
        aristasResaltadas = aristasResultado;
        this.semillaId = semillaId;
        limpiarEstadoAnimacion();
        repaint();
    }

    private void limpiarEstadoAnimacion() {
        nodoActual = -1;
        nodosVisitados = new HashSet<>();
        nodosEnCola = new HashSet<>();
        aristasProcesadas = new ArrayList<>();
        aristaActual = null;
    }

    //  Tamaño preferido
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(MAPA_W, MAPA_H);
    }

    //  Carga de imagen
    private void cargarMapa() {
        try {
            String[] rutas = {
                "resources/mapa-slp.jpg",
                "../resources/mapa-slp.jpg",
                "../../../resources/mapa-slp.jpg",};
            for (String ruta : rutas) {
                java.io.File archivo = new java.io.File(ruta);
                if (archivo.exists()) {
                    mapaFondo = ImageIO.read(archivo);
                    return;
                }
            }
            java.net.URL url = getClass().getResource("/mapa-slp.jpg");
            if (url != null) {
                mapaFondo = ImageIO.read(url);
            }
        } catch (Exception e) {
            mapaFondo = null;
        }
    }

    //  Pintado
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        activarAntialias(g2);
        dibujarFondo(g2);

        if (modoAnimacion) {
            dibujarAristasBase(g2);
            dibujarAristasProcesadas(g2);
            if (aristaActual != null) {
                dibujarAristaActual(g2);
            }
            dibujarNodos(g2);
        } else {
            dibujarAristasBase(g2);
            if (aristasResaltadas != null) {
                dibujarAristasResaltadas(g2);
            }
            dibujarNodos(g2);
        }
    }

    private void activarAntialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // Fondo
    private void dibujarFondo(Graphics2D g2) {
        if (mapaFondo != null) {
            g2.drawImage(mapaFondo, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("mapa-slp.jpg no encontrado en resources/", 30, 40);
        }
    }

    // Aristas
    private void dibujarAristasBase(Graphics2D g2) {
        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(COLOR_ARISTA_BASE);
        for (Arista a : grafo.getAristas()) {
            g2.drawLine(px(a.origen.x), py(a.origen.y),
                    px(a.destino.x), py(a.destino.y));
        }
    }

    /**
     * Aristas ya recorridas en la animación — verde
     */
    private void dibujarAristasProcesadas(Graphics2D g2) {
        g2.setStroke(new BasicStroke(3.0f));
        g2.setColor(COLOR_ARISTA_PROCESADA);
        for (Arista a : aristasProcesadas) {
            g2.drawLine(px(a.origen.x), py(a.origen.y),
                    px(a.destino.x), py(a.destino.y));
        }
    }

    /**
     * Arista recorriéndose ahora — naranja con etiqueta de peso
     */
    private void dibujarAristaActual(Graphics2D g2) {
        int x1 = px(aristaActual.origen.x), y1 = py(aristaActual.origen.y);
        int x2 = px(aristaActual.destino.x), y2 = py(aristaActual.destino.y);
        g2.setStroke(new BasicStroke(4.0f));
        g2.setColor(COLOR_ARISTA_ACTUAL);
        g2.drawLine(x1, y1, x2, y2);
        int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(mx - 15, my - 10, 34, 14, 4, 4);
        g2.setColor(COLOR_PESO_TEXTO);
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        g2.drawString(aristaActual.peso + "km", mx - 13, my + 1);
    }

    /**
     * Aristas del resultado final — rojo
     */
    private void dibujarAristasResaltadas(Graphics2D g2) {
        g2.setStroke(new BasicStroke(3.5f));
        for (Arista a : aristasResaltadas) {
            int x1 = px(a.origen.x), y1 = py(a.origen.y);
            int x2 = px(a.destino.x), y2 = py(a.destino.y);
            g2.setColor(COLOR_ARISTA_RESALT);
            g2.drawLine(x1, y1, x2, y2);
            int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(mx - 15, my - 10, 34, 14, 4, 4);
            g2.setColor(COLOR_PESO_TEXTO);
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.drawString(a.peso + "km", mx - 13, my + 1);
        }
    }

    // Nodos
    private void dibujarNodos(Graphics2D g2) {
        for (Ciudad c : grafo.getCiudades()) {
            int cx = px(c.x);
            int cy = py(c.y);
            Color colorRell = resolverColorNodo(c.id);

            // Relleno
            g2.setColor(colorRell);
            g2.fillOval(cx - RADIO, cy - RADIO, RADIO * 2, RADIO * 2);

            // Borde blanco
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(cx - RADIO, cy - RADIO, RADIO * 2, RADIO * 2);

            // Nombre con halo blanco para legibilidad
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.setColor(Color.WHITE);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        g2.drawString(c.nombre, cx + RADIO + 3 + dx, cy + 4 + dy);
                    }
                }
            }

            g2.setColor(new Color(20, 40, 80));
            g2.drawString(c.nombre, cx + RADIO + 3, cy + 4);
        }
    }

    /**
     * Resuelve el color de relleno de un nodo según su estado. Prioridad:
     * actual > semilla > visitado > enCola > normal
     */
    private Color resolverColorNodo(int id) {
        if (id == nodoActual) {
            return COLOR_NODO_ACTUAL;
        }
        if (id == semillaId) {
            return COLOR_NODO_SEMILLA;
        }
        if (nodosVisitados.contains(id)) {
            return COLOR_NODO_VISITADO;
        }
        if (nodosEnCola.contains(id)) {
            return COLOR_NODO_EN_COLA;
        }
        return COLOR_NODO_BORDE;
    }

    //  Escalado de coordenadas
    private int px(int x) {
        return x * getWidth() / MAPA_W;
    }

    private int py(int y) {
        return y * getHeight() / MAPA_H;
    }
}
