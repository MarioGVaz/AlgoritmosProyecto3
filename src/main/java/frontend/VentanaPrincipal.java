package frontend;

import algoritmos.BFS;
import algoritmos.DFS;
import algoritmos.Dijkstra;
import algoritmos.Kruskal;
import grafo.PanelGrafo;
import model.Arista;
import model.Ciudad;
import model.CargadorSLP;
import model.Grafo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Ventana principal de la aplicación de visualización de grafos.
 * Permite seleccionar y animar los algoritmos BFS, DFS, Kruskal y Dijkstra
 * sobre el grafo de municipios de San Luis Potosí. Gestiona el estado de
 * ejecución (iniciando, pausando, reanudando y deteniendo) y actualiza
 * el panel gráfico y el área de log en tiempo real.
 */
public class VentanaPrincipal extends JFrame {

    // Modelo

    private final Grafo      grafo      = new Grafo(new CargadorSLP());
    /** Panel Swing que dibuja el grafo y sus animaciones. */
    private final PanelGrafo panelGrafo = new PanelGrafo(grafo);


    /** Índice del algoritmo actualmente seleccionado (0=BFS, 1=DFS, 2=Kruskal, 3=Dijkstra). */

    // Estado
    private int              algoritmoActual = 0;
    /** true mientras hay un hilo de animación en ejecución. */
    private volatile boolean ejecutando      = false;
    /** Señal para que el hilo de animación se detenga. */
    private volatile boolean detener         = false;
    /** true cuando la ejecución ha sido pausada por el usuario. */
    private volatile boolean pausado         = false;

    // ── Componentes ──
    /** Área de texto que muestra la descripción y complejidad del algoritmo seleccionado. */
    private JTextArea         areaDescripcion;
    /** Área de texto que muestra el log de ejecución paso a paso. */
    private JTextArea         areaEjecucion;
    /** Botones de selección de algoritmo. */
    private JButton           btnBfs, btnDfs, btnKruskal, btnDijkstra;
    /** Botones de control de ejecución. */
    private JButton           btnEjecutar, btnDetener, btnReanudar;
    /** Selector de ciudad semilla (origen). */
    private JComboBox<Ciudad> comboCiudad;
    /** Selector de ciudad destino (usado solo en Dijkstra). */
    private JComboBox<Ciudad> comboCiudadDestino;



    /**
     * Textos descriptivos de cada algoritmo, indexados igual que algoritmoActual.
     * Índices: 0=BFS, 1=DFS, 2=Kruskal, 3=Dijkstra.
     */

    // Descripciones
    private static final String[] DESCRIPCIONES = {
            // BFS
            """
        BFS — Recorrido por Anchura (Breadth-First Search)

        Complejidad temporal: O(V + E)

        Descripción:
        Explora el grafo nivel por nivel partiendo de un vértice
        semilla. Utiliza una cola (FIFO) para garantizar que los
        nodos más cercanos al origen se visiten primero.

        Características:
        • Encuentra el camino más corto en grafos no ponderados.
        • Visita todos los nodos alcanzables desde la semilla.
        • Genera un árbol de expansión por anchura.

        Selecciona una ciudad semilla y presiona Ejecutar.
        """,
            // DFS
            """
        DFS — Recorrido por Profundidad (Depth-First Search)

        Complejidad temporal: O(V + E)

        Descripción:
        Explora el grafo yendo lo más profundo posible por cada
        rama antes de retroceder. Utiliza una pila (LIFO) de
        forma iterativa.

        Características:
        • Útil para detectar ciclos y componentes conexas.
        • No garantiza el camino más corto.
        • Genera un árbol de expansión por profundidad.

        Selecciona una ciudad semilla y presiona Ejecutar.
        """,
            // Kruskal
            """
        Kruskal — Árbol de Expansión Mínima (MST)

        Complejidad temporal: O(E log E)

        Descripción:
        Construye el árbol de expansión mínima ordenando todas
        las aristas por peso y agregándolas si no forman ciclo.
        Usa la estructura Union-Find con compresión de caminos.

        Características:
        • No requiere ciudad semilla (opera sobre todo el grafo).
        • Garantiza el árbol de menor peso total.
        • Union-Find: O(E · α(V)) ≈ O(E) prácticamente.

        Presiona Ejecutar para iniciar.
        """,
            // Dijkstra
            """
        Dijkstra — Rutas más cortas

        Complejidad temporal: O((V + E) log V)

        Descripción:
        Encuentra el camino más corto desde una ciudad origen
        hacia todos los demás nodos del grafo. Usa una cola de
        prioridad (min-heap) para procesar siempre el nodo más
        cercano primero.

        Características:
        • Solo funciona con pesos no negativos.
        • Garantiza la ruta óptima a cada nodo.
        • Genera un árbol de rutas mínimas.

        Selecciona una ciudad semilla y presiona Ejecutar.
        """
    };

    /**
     * Construye y muestra la ventana principal.
     * Inicializa el modelo, construye todos los componentes Swing,
     * selecciona BFS como algoritmo por defecto y maximiza la ventana.
     */
    public VentanaPrincipal() {
        super("Grafo San Luis Potosí — ITSON");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        construirUI();
        seleccionarAlgoritmo(0);

        setVisible(true);
        SwingUtilities.invokeLater(() ->
                ((JSplitPane) getContentPane().getComponent(0))
                        .setDividerLocation((int)(getWidth() * 0.63)));
    }

    //  Construcción de la UI
    /**
     * Construye y ensambla todos los componentes de la interfaz gráfica.
     * Crea el panel izquierdo (grafo + controles), el panel derecho
     * (selector de algoritmo, descripción, log) y los une en un
     * JSplitPane con peso 70/30.
     */


    private void construirUI() {

        // ── Panel izquierdo ──
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        JPanel panelControlesGrafo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelControlesGrafo.setBackground(Color.WHITE);
        JButton btnInfoGrafo = new JButton("Info del Grafo");
        btnInfoGrafo.addActionListener(e -> mostrarInfoGrafo());
        JButton btnLimpiar   = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> panelGrafo.limpiar());
        panelControlesGrafo.add(btnInfoGrafo);
        panelControlesGrafo.add(btnLimpiar);
        panelIzquierdo.add(panelGrafo,          BorderLayout.CENTER);
        panelIzquierdo.add(panelControlesGrafo, BorderLayout.SOUTH);

        // Panel derecho
        JPanel panelDerecho = new JPanel(new BorderLayout(10, 15));
        panelDerecho.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Norte: título + botones algoritmo + selector ciudad
        JPanel panelNorte = new JPanel(new BorderLayout(0, 12));

        JLabel lblTitulo = new JLabel("Ejecutar algoritmo", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel panelBotones = new JPanel(new GridLayout(1, 4, 10, 0));
        btnBfs      = new JButton("BFS");
        btnDfs      = new JButton("DFS");
        btnKruskal  = new JButton("Kruskal");
        btnDijkstra = new JButton("Dijkstra");

        for (JButton b : new JButton[]{btnBfs, btnDfs, btnKruskal, btnDijkstra})
            b.setForeground(Color.BLACK);

        btnBfs.addActionListener(e      -> seleccionarAlgoritmo(0));
        btnDfs.addActionListener(e      -> seleccionarAlgoritmo(1));
        btnKruskal.addActionListener(e  -> seleccionarAlgoritmo(2));
        btnDijkstra.addActionListener(e -> seleccionarAlgoritmo(3));

        panelBotones.add(btnBfs);
        panelBotones.add(btnDfs);
        panelBotones.add(btnKruskal);
        panelBotones.add(btnDijkstra);

        // --- Selector de ciudades con BoxLayout para evitar ocultamiento ---
        JPanel panelAccion = new JPanel();
        panelAccion.setLayout(new BoxLayout(panelAccion, BoxLayout.X_AXIS));
        panelAccion.setBorder(new EmptyBorder(5, 5, 5, 5));

        comboCiudad = new JComboBox<>(grafo.getCiudades().toArray(new Ciudad[0]));
        comboCiudad.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboCiudad.setPreferredSize(new Dimension(200, 30));
        comboCiudad.setMaximumSize(new Dimension(200, 30));

        comboCiudadDestino = new JComboBox<>(grafo.getCiudades().toArray(new Ciudad[0]));
        comboCiudadDestino.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboCiudadDestino.setPreferredSize(new Dimension(200, 30));
        comboCiudadDestino.setMaximumSize(new Dimension(200, 30));

        panelAccion.add(new JLabel("Ciudad semilla:"));
        panelAccion.add(Box.createRigidArea(new Dimension(5, 0)));
        panelAccion.add(comboCiudad);
        panelAccion.add(Box.createRigidArea(new Dimension(20, 0)));
        panelAccion.add(new JLabel("Ciudad destino:"));
        panelAccion.add(Box.createRigidArea(new Dimension(5, 0)));
        panelAccion.add(comboCiudadDestino);
        panelAccion.add(Box.createHorizontalGlue()); // empuja todo a la izquierda

        panelNorte.add(lblTitulo,    BorderLayout.NORTH);
        panelNorte.add(panelBotones, BorderLayout.CENTER);
        panelNorte.add(panelAccion,  BorderLayout.SOUTH);

        // Botones Ejecutar / Detener / Reanudar
        btnEjecutar = new JButton("▶  Ejecutar");
        btnEjecutar.setBackground(new Color(34, 139, 34));
        btnEjecutar.setForeground(Color.BLACK);
        btnEjecutar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEjecutar.setFocusPainted(false);
        btnEjecutar.addActionListener(e -> ejecutarAlgoritmoActual());

        btnDetener = new JButton("■  Detener");
        btnDetener.setBackground(new Color(180, 40, 40));
        btnDetener.setForeground(Color.BLACK);
        btnDetener.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDetener.setFocusPainted(false);
        btnDetener.setEnabled(false);
        btnDetener.addActionListener(e -> detenerEjecucion());

        btnReanudar = new JButton("▶▶  Reanudar ejecución");
        btnReanudar.setBackground(new Color(255, 152, 0));
        btnReanudar.setForeground(Color.BLACK);
        btnReanudar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnReanudar.setFocusPainted(false);
        btnReanudar.setVisible(false);
        btnReanudar.addActionListener(e -> reanudarEjecucion());

        JPanel panelBotonesEjecucion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotonesEjecucion.add(btnEjecutar);
        panelBotonesEjecucion.add(btnDetener);
        panelBotonesEjecucion.add(btnReanudar);

        // Panel descripción
        areaDescripcion = new JTextArea();
        areaDescripcion.setEditable(false);
        areaDescripcion.setLineWrap(true);
        areaDescripcion.setWrapStyleWord(true);
        areaDescripcion.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel panelDesc = new JPanel(new BorderLayout(0, 5));
        panelDesc.add(new JScrollPane(areaDescripcion), BorderLayout.CENTER);
        panelDesc.add(panelBotonesEjecucion,            BorderLayout.SOUTH);

        TitledBorder bDesc = BorderFactory.createTitledBorder("Descripción y complejidad temporal");
        bDesc.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        panelDesc.setBorder(bDesc);

        // Panel ejecución
        areaEjecucion = new JTextArea();
        areaEjecucion.setEditable(false);
        areaEjecucion.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollEjec = new JScrollPane(areaEjecucion);
        TitledBorder bEjec = BorderFactory.createTitledBorder("Visualización a tiempo real de la ejecución");
        bEjec.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        scrollEjec.setBorder(bEjec);

        JPanel panelCentro = new JPanel(new GridLayout(2, 1, 0, 15));
        panelCentro.add(panelDesc);
        panelCentro.add(scrollEjec);

        panelDerecho.add(panelNorte,  BorderLayout.NORTH);
        panelDerecho.add(panelCentro, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, panelDerecho);
        split.setResizeWeight(0.63);
        split.setDividerSize(5);
        split.setEnabled(true);
        add(split, BorderLayout.CENTER);
    }


    /**
     * Cambia el algoritmo activo y reinicia el estado visual.
     * Si hay una ejecución pausada, la cancela antes de cambiar.
     * Actualiza la descripción, habilita/deshabilita los selectores
     * de ciudad y resalta el botón del algoritmo elegido.
     *
     * @param indice índice del algoritmo (0=BFS, 1=DFS, 2=Kruskal, 3=Dijkstra)
     */
    private void seleccionarAlgoritmo(int indice) {
        if (ejecutando && !pausado) return;

        if (pausado) {
            detener = true;
            pausado = false;
            synchronized (this) { notifyAll(); }
            // Pequeña pausa para que el hilo termine limpiamente
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            ejecutando = false;
            btnReanudar.setVisible(false);
            // Restaurar controles como si la ejecución hubiera terminado
            btnEjecutar.setEnabled(true);
            btnDetener.setEnabled(false);
            btnBfs.setEnabled(true);
            btnDfs.setEnabled(true);
            btnKruskal.setEnabled(true);
            btnDijkstra.setEnabled(true);
            comboCiudad.setEnabled(true);
            comboCiudadDestino.setEnabled(false);
        }

        algoritmoActual = indice;
        areaDescripcion.setText(DESCRIPCIONES[indice]);
        areaDescripcion.setCaretPosition(0);
        areaEjecucion.setText("");
        panelGrafo.limpiar();

        boolean necesitaSemilla = (indice != 2);
        comboCiudad.setEnabled(necesitaSemilla);
        comboCiudadDestino.setEnabled(indice == 3);

        JButton[] botones = {btnBfs, btnDfs, btnKruskal, btnDijkstra};
        for (int i = 0; i < botones.length; i++) {
            botones[i].setBackground(i == indice
                    ? new Color(33, 150, 243)
                    : UIManager.getColor("Button.background"));
            botones[i].setForeground(Color.BLACK);
        }

        btnEjecutar.setEnabled(true);
        btnDetener.setEnabled(false);
        btnReanudar.setVisible(false);
    }

    //  Control de ejecución

    /**
     * Limpia el estado previo y lanza la animación del algoritmo actualmente seleccionado.
     */
    private void ejecutarAlgoritmoActual() {
        areaEjecucion.setText("");
        panelGrafo.limpiar();
        setEjecutando(true);

        switch (algoritmoActual) {
            case 0 -> animarBFS();
            case 1 -> animarDFS();
            case 2 -> animarKruskal();
            case 3 -> animarDijkstra();
        }
    }

    /**
     * Activa o desactiva el modo de ejecución, ajustando el estado
     * de todos los botones e indicadores de control.
     *
     * @param estado {@code true} para indicar que hay ejecución en curso
     */
    private void setEjecutando(boolean estado) {
        ejecutando = estado;
        if (estado) {
            detener = false;
            pausado = false;
        }
        btnBfs.setEnabled(!estado);
        btnDfs.setEnabled(!estado);
        btnKruskal.setEnabled(!estado);
        btnDijkstra.setEnabled(!estado);
        btnEjecutar.setEnabled(!estado);
        btnDetener.setEnabled(estado);
        btnReanudar.setVisible(false);
        comboCiudad.setEnabled(!estado && algoritmoActual != 2);
        comboCiudadDestino.setEnabled(!estado && algoritmoActual == 3);
    }

    /**
     * Pausa la animación en curso y muestra el botón de reanudar.
     * Habilita los botones de selección de algoritmo para permitir
     * cambiar de algoritmo mientras se está pausado.
     */
    private void detenerEjecucion() {
        pausado = true;
        detener = true;
        btnReanudar.setVisible(true);
        btnDetener.setEnabled(false);
        // Permitir cambiar de algoritmo mientras está pausado
        btnBfs.setEnabled(true);
        btnDfs.setEnabled(true);
        btnKruskal.setEnabled(true);
        btnDijkstra.setEnabled(true);
        comboCiudad.setEnabled(true);
        comboCiudadDestino.setEnabled(algoritmoActual == 3);
    }

    /**
     * Reanuda una animación previamente pausada.
     * Reinicia las banderas de control y despierta el hilo bloqueado en
     * {@link #esperarSiPausado()}.
     */
    private void reanudarEjecucion() {
        pausado = false;
        detener = false;
        btnReanudar.setVisible(false);
        btnDetener.setEnabled(true);
        synchronized (this) { notifyAll(); }
    }

    /**
     * Bloquea el hilo de animación mientras la ejecución esté pausada.
     * Se desbloquea cuando reanudarEjecucion() invoca notifyAll(),
     * o cuando seleccionarAlgoritmo() cancela la pausa al cambiar de algoritmo.
     */
    private void esperarSiPausado() {
        synchronized (this) {
            while (pausado) {
                try { wait(); } catch (InterruptedException ignored) {}
            }
        }
    }


    /**
     * Ejecuta y anima BFS desde la ciudad semilla seleccionada.
     * Corre el algoritmo completo primero y luego reproduce los pasos
     * en un hilo secundario, actualizando el panel y el log con cada
     * nodo visitado. Respeta las señales de pausa y detención.
     */
    private void animarBFS() {
        Ciudad semilla = (Ciudad) comboCiudad.getSelectedItem();
        if (semilla == null) { setEjecutando(false); return; }

        BFS bfs = new BFS();
        BFS.Resultado resultado = bfs.ejecutar(new BFS.Entrada(grafo, semilla.id));
        agregarLog("=== BFS desde: " + semilla.nombre + " ===\n");

        Thread hilo = new Thread(() -> {
            try {
                Set<Integer> visitados  = new LinkedHashSet<>();
                Set<Integer> enCola     = new LinkedHashSet<>();
                List<Arista> procesadas = new ArrayList<>();

                enCola.add(semilla.id);

                for (int i = 0; i < resultado.orden().size(); i++) {
                    esperarSiPausado();
                    if (detener) break;

                    Ciudad actual       = resultado.orden().get(i);
                    Arista aristaActual = null;

                    if (i > 0 && i - 1 < resultado.arbol().size()) {
                        aristaActual = resultado.arbol().get(i - 1);
                        procesadas.add(aristaActual);
                    }

                    enCola.remove(actual.id);
                    visitados.add(actual.id);

                    for (Arista a : grafo.getVecinos(actual.id))
                        if (!visitados.contains(a.destino.id))
                            enCola.add(a.destino.id);

                    String msg = String.format("%2d. Visitando: %s%nEn cola: %s%n%n",
                            i + 1, actual.nombre, nombresDeIds(enCola));
                    agregarLog(msg);

                    final int          nId  = actual.id;
                    final Set<Integer> vis  = new LinkedHashSet<>(visitados);
                    final Set<Integer> cola = new LinkedHashSet<>(enCola);
                    final List<Arista> proc = new ArrayList<>(procesadas);
                    final Arista       aF   = aristaActual;

                    SwingUtilities.invokeLater(() ->
                            panelGrafo.actualizarPaso(nId, vis, cola, proc, aF));

                    sleep(700);
                }

                SwingUtilities.invokeLater(() -> {
                    if (!detener)
                        panelGrafo.finalizarAnimacion(resultado.arbol(), semilla.id);
                    agregarLog(detener
                            ? "\n⏹ Ejecución detenida."
                            : "\n✔ BFS completado. Nodos visitados: " + resultado.orden().size());
                });
            } finally {
                SwingUtilities.invokeLater(() -> setEjecutando(false));
            }
        });
        hilo.start();
    }


    /**
     * Ejecuta y anima DFS desde la ciudad semilla seleccionada.
     * Reproduce los pasos del recorrido en un hilo secundario,
     * mostrando la profundidad alcanzada en cada paso.
     * Respeta las señales de pausa y detención.
     */
    private void animarDFS() {
        Ciudad semilla = (Ciudad) comboCiudad.getSelectedItem();
        if (semilla == null) { setEjecutando(false); return; }

        DFS dfs = new DFS();
        DFS.Resultado resultado = dfs.ejecutar(new DFS.Entrada(grafo, semilla.id));
        agregarLog("=== DFS desde: " + semilla.nombre + " ===\n");

        Thread hilo = new Thread(() -> {
            try {
                Set<Integer> visitados  = new LinkedHashSet<>();
                List<Arista> procesadas = new ArrayList<>();

                for (int i = 0; i < resultado.orden().size(); i++) {
                    esperarSiPausado();
                    if (detener) break;

                    Ciudad actual       = resultado.orden().get(i);
                    Arista aristaActual = null;

                    if (i > 0 && i - 1 < resultado.arbol().size()) {
                        aristaActual = resultado.arbol().get(i - 1);
                        procesadas.add(aristaActual);
                    }

                    visitados.add(actual.id);

                    String msg = String.format("%2d. Descubriendo: %s%nProfundidad: %d%n%n",
                            i + 1, actual.nombre, procesadas.size());
                    agregarLog(msg);

                    final int          nId  = actual.id;
                    final Set<Integer> vis  = new LinkedHashSet<>(visitados);
                    final List<Arista> proc = new ArrayList<>(procesadas);
                    final Arista       aF   = aristaActual;

                    SwingUtilities.invokeLater(() ->
                            panelGrafo.actualizarPaso(nId, vis, new HashSet<>(), proc, aF));

                    sleep(700);
                }

                SwingUtilities.invokeLater(() -> {
                    if (!detener)
                        panelGrafo.finalizarAnimacion(resultado.arbol(), semilla.id);
                    agregarLog(detener
                            ? "\n⏹ Ejecución detenida."
                            : "\n✔ DFS completado. Nodos visitados: " + resultado.orden().size());
                });
            } finally {
                SwingUtilities.invokeLater(() -> setEjecutando(false));
            }
        });
        hilo.start();
    }


    /**
     * Ejecuta y anima el algoritmo de Kruskal para obtener el MST.
     * No requiere ciudad semilla. Muestra cada arista añadida al árbol
     * parcial junto con el peso acumulado. Respeta pausa y detención.
     */
    private void animarKruskal() {
        Kruskal kruskal = new Kruskal();
        Kruskal.Resultado resultado = kruskal.ejecutar(new Kruskal.Entrada(grafo));
        agregarLog("=== Kruskal — Árbol de Expansión Mínima ===\n");

        Thread hilo = new Thread(() -> {
            try {
                List<Arista> mstParcial = new ArrayList<>();

                for (int i = 0; i < resultado.aristas().size(); i++) {
                    esperarSiPausado();
                    if (detener) break;

                    Arista a = resultado.aristas().get(i);
                    mstParcial.add(a);

                    int pesoAcum = mstParcial.stream().mapToInt(ar -> ar.peso).sum();
                    String msg = String.format("Arista %2d | %s → %s  (%d km)%nAcumulado: %d km%n%n",
                            i + 1, a.origen.nombre, a.destino.nombre, a.peso, pesoAcum);
                    agregarLog(msg);

                    final List<Arista> parcial = new ArrayList<>(mstParcial);
                    SwingUtilities.invokeLater(() -> panelGrafo.resaltar(parcial, -1));

                    sleep(800);
                }

                SwingUtilities.invokeLater(() -> {
                    agregarLog(detener
                            ? "\n⏹ Ejecución detenida."
                            : String.format("%n✔ MST completado. Peso total: %d km",
                            resultado.pesoTotal()));
                });
            } finally {
                SwingUtilities.invokeLater(() -> setEjecutando(false));
            }
        });
        hilo.start();
    }

    /**
     * Ejecuta Dijkstra y anima tanto el recorrido interno del algoritmo
     * como el camino más corto final. Respeta pausa y detención.
     */
    private void animarDijkstra() {
        Ciudad origen  = (Ciudad) comboCiudad.getSelectedItem();
        Ciudad destino = (Ciudad) comboCiudadDestino.getSelectedItem();

        if (origen == null || destino == null) { setEjecutando(false); return; }

        if (origen.id == destino.id) {
            agregarLog("⚠ No puedes seleccionar la misma ciudad como origen y destino.\n");
            setEjecutando(false);
            return;
        }

        Dijkstra dijkstra = new Dijkstra();
        Dijkstra.Resultado resultado = dijkstra.ejecutar(
                new Dijkstra.Entrada(grafo, origen.id));

        int[] dist   = resultado.distancias();
        int[] previo = resultado.previo();

        // Ordenar nodos por distancia para animarlos de menor a mayor
        // (así se refleja visualmente cómo Dijkstra expande desde el origen)
        List<Integer> ordenVisita = new ArrayList<>();
        for (int i = 0; i < grafo.size(); i++)
            if (i != origen.id) ordenVisita.add(i);
        ordenVisita.sort(Comparator.comparingInt(i -> dist[i]));

        agregarLog("=== Dijkstra desde: " + origen.nombre + " ===\n");
        agregarLog(String.format("%-25s %s%n", "Ciudad", "Distancia desde origen"));
        agregarLog("─".repeat(45) + "\n");

        new Thread(() -> {
            List<Arista> arbolParcial = new ArrayList<>();
            Set<Integer> visitados    = new LinkedHashSet<>();
            visitados.add(origen.id);

            // ── Fase 1: animar el recorrido interno nodo a nodo ──
            for (int i = 0; i < ordenVisita.size(); i++) {
                esperarSiPausado();
                if (detener) break;

                int nodo = ordenVisita.get(i);
                visitados.add(nodo);

                // Agregar arista al árbol parcial si tiene previo
                if (previo[nodo] != -1) {
                    arbolParcial.add(new Arista(
                            grafo.getCiudad(previo[nodo]),
                            grafo.getCiudad(nodo),
                            dist[nodo] - dist[previo[nodo]]
                    ));
                }

                String distStr = dist[nodo] == Integer.MAX_VALUE
                        ? "∞" : dist[nodo] + " km";
                agregarLog(String.format("Paso %2d | %s%nDistancia: %s%n%n",
                        i + 1, grafo.getCiudad(nodo).nombre, distStr));

                final int          nId   = nodo;
                final Set<Integer> vis   = new LinkedHashSet<>(visitados);
                final List<Arista> arbol = new ArrayList<>(arbolParcial);
                // Arista actual: la que conecta previo → nodo
                final Arista aristaActual = (previo[nodo] != -1)
                        ? new Arista(grafo.getCiudad(previo[nodo]),
                        grafo.getCiudad(nodo),
                        dist[nodo] - dist[previo[nodo]])
                        : null;

                SwingUtilities.invokeLater(() ->
                        panelGrafo.actualizarPaso(nId, vis, new HashSet<>(), arbol, aristaActual));

                sleep(600);

                // Detener la fase de exploración al llegar al destino
                if (nodo == destino.id) break;
            }

            if (detener) {
                SwingUtilities.invokeLater(() -> {
                    agregarLog("\n⏹ Ejecución detenida.");
                    setEjecutando(false);
                });
                return;
            }

            // ── Fase 2: resaltar el camino más corto arista por arista ──
            List<Ciudad> camino = Dijkstra.reconstruirCamino(resultado, grafo, destino.id);

            if (camino.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    agregarLog("⚠ No existe ruta entre " + origen.nombre
                            + " y " + destino.nombre + "\n");
                    setEjecutando(false);
                });
                return;
            }

            // Construir aristas del camino final
            List<Arista> aristasCamino = new ArrayList<>();
            for (int i = 1; i < camino.size(); i++) {
                Ciudad prev = camino.get(i - 1);
                Ciudad act  = camino.get(i);
                aristasCamino.add(new Arista(prev, act,
                        dist[act.id] - dist[prev.id]));
            }

            // Log del camino
            SwingUtilities.invokeLater(() -> {
                agregarLog("\n Camino más corto hacia " + destino.nombre + "\n");
                for (Ciudad c : camino)
                    agregarLog(" → " + c.nombre + "\n");
                agregarLog("\nDistancia total: " + dist[destino.id] + " km\n");
            });

            // Animar el camino final arista por arista encima del recorrido
            List<Arista> caminoParcial = new ArrayList<>();
            for (int i = 0; i < aristasCamino.size(); i++) {
                esperarSiPausado();
                if (detener) break;

                caminoParcial.add(aristasCamino.get(i));
                final List<Arista> cp = new ArrayList<>(caminoParcial);
                SwingUtilities.invokeLater(() -> panelGrafo.resaltar(cp, origen.id));

                sleep(500);
            }

            SwingUtilities.invokeLater(() -> {
                if (!detener) {
                    // Mostrar camino completo final
                    panelGrafo.resaltar(aristasCamino, origen.id);
                    agregarLog("\n✔ Dijkstra completado desde: " + origen.nombre + "\n");
                } else {
                    agregarLog("\n⏹ Ejecución detenida.");
                }
                setEjecutando(false);
            });
        }).start();
    }

    //  Utilidades

    /**
     * Añade texto al área de log de ejecución, siempre en el EDT.
     * Desplaza automáticamente el scroll al final del contenido.
     *
     * @param texto texto a añadir al log
     */
    private void agregarLog(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaEjecucion.append(texto);
            areaEjecucion.setCaretPosition(areaEjecucion.getDocument().getLength());
        });
    }

    /**
     * Convierte un conjunto de IDs de ciudades en una cadena con sus nombres.
     *
     * @param ids conjunto de identificadores de ciudades
     * @return cadena con formato [Nombre1, Nombre2, ...]
     */
    private String nombresDeIds(Set<Integer> ids) {
        StringBuilder sb = new StringBuilder("[");
        for (int id : ids)
            sb.append(grafo.getCiudad(id).nombre).append(", ");
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("]");
        return sb.toString();
    }



    //  Ventana de Información del Grafo (sin cambios, solo por completitud)
    private void mostrarInfoGrafo() {
        JDialog dialog = new JDialog(this, "Información del Grafo de San Luis Potosi", true);
        dialog.setSize(800, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        String[] columnas = {"#", "Nombre", "Conexiones"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Ciudad c : grafo.getCiudades()) {
            StringBuilder conexionesStr = new StringBuilder();
            List<Arista> vecinos = grafo.getVecinos(c.id);
            for (int i = 0; i < vecinos.size(); i++) {
                Arista a = vecinos.get(i);
                conexionesStr.append(a.destino.nombre)
                        .append(" (").append(a.destino.id).append(")");
                if (i < vecinos.size() - 1) {
                    conexionesStr.append(", ");
                }
            }
            modelo.addRow(new Object[]{c.id, c.nombre, conexionesStr.toString()});
        }

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setFont(new Font("SansSerif", Font.ITALIC, 14));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tabla.getTableHeader().setForeground(Color.BLACK);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(550);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setBackground(new Color(40, 40, 40));
        btnCerrar.setForeground(Color.BLACK);
        btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCerrar.setFocusPainted(false);
        btnCerrar.addActionListener(e -> dialog.dispose());
        panelInferior.add(btnCerrar);
        dialog.add(panelInferior, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * Pausa el hilo actual durante el número de milisegundos indicado.
     * Las interrupciones se ignoran silenciosamente.
     *
     * @param ms milisegundos de espera
     */
    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}