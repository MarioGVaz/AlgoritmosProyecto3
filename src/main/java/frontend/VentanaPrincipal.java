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
 * Ventana principal de la aplicación (JFrame).
 * Orquesta la interacción entre el panel del mapa, los controles de selección 
 * de algoritmos y el panel de información/consola de ejecución.
 */
public class VentanaPrincipal extends JFrame {

    // Modelo
    private final Grafo grafo = new Grafo(new CargadorSLP());
    private final PanelGrafo panelGrafo = new PanelGrafo(grafo);

    // Estado
    private int algoritmoActual = 0;
    private volatile boolean ejecutando = false;
    private volatile boolean detener = false;
    private volatile boolean pausado = false;

    // Componentes
    private JTextArea areaDescripcion;
    private JTextArea areaEjecucion;
    private JButton btnBfs, btnDfs, btnKruskal, btnDijkstra;
    private JButton btnEjecutar, btnDetener, btnReanudar;
    private JComboBox<Ciudad> comboCiudad;
    private JComboBox<Ciudad> comboCiudadDestino;
    private JLabel lblCiudadDestino;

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

    public VentanaPrincipal() {
        super("Grafo San Luis Potosí — ITSON");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        construirUI();
        seleccionarAlgoritmo(0);

        setVisible(true);
        SwingUtilities.invokeLater(()
                -> ((JSplitPane) getContentPane().getComponent(0))
                        .setDividerLocation((int) (getWidth() * 0.70)));
    }

    //  Construcción de la UI
    private void construirUI() {

        // ── Panel izquierdo ──
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        JPanel panelControlesGrafo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelControlesGrafo.setBackground(Color.WHITE);
        JButton btnInfoGrafo = new JButton("Info del Grafo");
        btnInfoGrafo.addActionListener(e -> mostrarInfoGrafo());
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> panelGrafo.limpiar());
        panelControlesGrafo.add(btnInfoGrafo);
        panelControlesGrafo.add(btnLimpiar);
        panelIzquierdo.add(panelGrafo, BorderLayout.CENTER);
        panelIzquierdo.add(panelControlesGrafo, BorderLayout.SOUTH);

        // Panel derecho
        JPanel panelDerecho = new JPanel(new BorderLayout(10, 15));
        panelDerecho.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Norte: título + botones algoritmo + selector ciudad
        JPanel panelNorte = new JPanel(new BorderLayout(0, 12));

        JLabel lblTitulo = new JLabel("Ejecutar algoritmo", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel panelBotones = new JPanel(new GridLayout(1, 4, 10, 0));
        btnBfs = new JButton("BFS");
        btnDfs = new JButton("DFS");
        btnKruskal = new JButton("Kruskal");
        btnDijkstra = new JButton("Dijkstra");

        for (JButton b : new JButton[]{btnBfs, btnDfs, btnKruskal, btnDijkstra}) {
            b.setForeground(Color.BLACK);
        }

        btnBfs.addActionListener(e -> seleccionarAlgoritmo(0));
        btnDfs.addActionListener(e -> seleccionarAlgoritmo(1));
        btnKruskal.addActionListener(e -> seleccionarAlgoritmo(2));
        btnDijkstra.addActionListener(e -> seleccionarAlgoritmo(3));

        panelBotones.add(btnBfs);
        panelBotones.add(btnDfs);
        panelBotones.add(btnKruskal);
        panelBotones.add(btnDijkstra);

        // --- Selector de ciudades con GridBagLayout para un diseño limpio ---
        JPanel panelAccion = new JPanel(new GridBagLayout());
        panelAccion.setBorder(new EmptyBorder(10, 5, 10, 5));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Espaciado entre elementos
        gbc.fill = GridBagConstraints.HORIZONTAL; // Estirar horizontalmente

        comboCiudad = new JComboBox<>(grafo.getCiudades().toArray(new Ciudad[0]));
        comboCiudad.setFont(new Font("SansSerif", Font.PLAIN, 13));

        comboCiudadDestino = new JComboBox<>(grafo.getCiudades().toArray(new Ciudad[0]));
        comboCiudadDestino.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // Fila 1: Etiqueta y ComboBox de Semilla
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0; // La etiqueta no se estira
        panelAccion.add(new JLabel("Ciudad semilla:", SwingConstants.RIGHT), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0; // El ComboBox toma el espacio sobrante
        panelAccion.add(comboCiudad, gbc);

        // Fila 2: Etiqueta y ComboBox de Destino
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panelAccion.add(new JLabel("Ciudad destino:", SwingConstants.RIGHT), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        panelAccion.add(comboCiudadDestino, gbc);

        panelNorte.add(lblTitulo, BorderLayout.NORTH);
        panelNorte.add(panelBotones, BorderLayout.CENTER);
        panelNorte.add(panelAccion, BorderLayout.SOUTH);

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
        panelDesc.add(panelBotonesEjecucion, BorderLayout.SOUTH);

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

        panelDerecho.add(panelNorte, BorderLayout.NORTH);
        panelDerecho.add(panelCentro, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, panelDerecho);
        split.setResizeWeight(0.70);
        split.setDividerSize(5);
        split.setEnabled(true);
        add(split, BorderLayout.CENTER);
    }

    //  Selección de algoritmo (corregida para manejar pausa)
    private void seleccionarAlgoritmo(int indice) {
        if (ejecutando && !pausado) {
            return;
        }

        if (pausado) {
            detener = true;
            pausado = false;
            synchronized (this) {
                notifyAll();
            }
            // Pequeña pausa para que el hilo termine limpiamente
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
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
    private void ejecutarAlgoritmoActual() {
        areaEjecucion.setText("");
        panelGrafo.limpiar();
        setEjecutando(true);

        switch (algoritmoActual) {
            case 0 ->
                animarBFS();
            case 1 ->
                animarDFS();
            case 2 ->
                animarKruskal();
            case 3 ->
                animarDijkstra();
        }
    }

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

    private void reanudarEjecucion() {
        pausado = false;
        detener = false;
        btnReanudar.setVisible(false);
        btnDetener.setEnabled(true);
        synchronized (this) {
            notifyAll();
        }
    }

    private void esperarSiPausado() {
        synchronized (this) {
            while (pausado) {
                try {
                    wait();
                } catch (InterruptedException ignored) {
                }
            }
        }
    }

    //  Animación BFS (con finally)
    private void animarBFS() {
        Ciudad semilla = (Ciudad) comboCiudad.getSelectedItem();
        if (semilla == null) {
            setEjecutando(false);
            return;
        }

        BFS bfs = new BFS();
        BFS.Resultado resultado = bfs.ejecutar(new BFS.Entrada(grafo, semilla.id));
        agregarLog("=== BFS desde: " + semilla.nombre + " ===\n");

        Thread hilo = new Thread(() -> {
            try {
                Set<Integer> visitados = new LinkedHashSet<>();
                Set<Integer> enCola = new LinkedHashSet<>();
                List<Arista> procesadas = new ArrayList<>();

                enCola.add(semilla.id);

                for (int i = 0; i < resultado.orden().size(); i++) {
                    esperarSiPausado();
                    if (detener) {
                        break;
                    }

                    Ciudad actual = resultado.orden().get(i);
                    Arista aristaActual = null;

                    if (i > 0 && i - 1 < resultado.arbol().size()) {
                        aristaActual = resultado.arbol().get(i - 1);
                        procesadas.add(aristaActual);
                    }

                    enCola.remove(actual.id);
                    visitados.add(actual.id);

                    for (Arista a : grafo.getVecinos(actual.id)) {
                        if (!visitados.contains(a.destino.id)) {
                            enCola.add(a.destino.id);
                        }
                    }

                    String msg = String.format("%2d. Visitando: %s%nEn cola: %s%n%n",
                            i + 1, actual.nombre, nombresDeIds(enCola));
                    agregarLog(msg);

                    final int nId = actual.id;
                    final Set<Integer> vis = new LinkedHashSet<>(visitados);
                    final Set<Integer> cola = new LinkedHashSet<>(enCola);
                    final List<Arista> proc = new ArrayList<>(procesadas);
                    final Arista aF = aristaActual;

                    SwingUtilities.invokeLater(()
                            -> panelGrafo.actualizarPaso(nId, vis, cola, proc, aF));

                    sleep(700);
                }

                SwingUtilities.invokeLater(() -> {
                    if (!detener) {
                        panelGrafo.finalizarAnimacion(resultado.arbol(), semilla.id);
                    }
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

    //  Animación DFS (con finally)
    private void animarDFS() {
        Ciudad semilla = (Ciudad) comboCiudad.getSelectedItem();
        if (semilla == null) {
            setEjecutando(false);
            return;
        }

        DFS dfs = new DFS();
        DFS.Resultado resultado = dfs.ejecutar(new DFS.Entrada(grafo, semilla.id));
        agregarLog("=== DFS desde: " + semilla.nombre + " ===\n");

        Thread hilo = new Thread(() -> {
            try {
                Set<Integer> visitados = new LinkedHashSet<>();
                List<Arista> procesadas = new ArrayList<>();

                for (int i = 0; i < resultado.orden().size(); i++) {
                    esperarSiPausado();
                    if (detener) {
                        break;
                    }

                    Ciudad actual = resultado.orden().get(i);
                    Arista aristaActual = null;

                    if (i > 0 && i - 1 < resultado.arbol().size()) {
                        aristaActual = resultado.arbol().get(i - 1);
                        procesadas.add(aristaActual);
                    }

                    visitados.add(actual.id);

                    String msg = String.format("%2d. Descubriendo: %s%nProfundidad: %d%n%n",
                            i + 1, actual.nombre, procesadas.size());
                    agregarLog(msg);

                    final int nId = actual.id;
                    final Set<Integer> vis = new LinkedHashSet<>(visitados);
                    final List<Arista> proc = new ArrayList<>(procesadas);
                    final Arista aF = aristaActual;

                    SwingUtilities.invokeLater(()
                            -> panelGrafo.actualizarPaso(nId, vis, new HashSet<>(), proc, aF));

                    sleep(700);
                }

                SwingUtilities.invokeLater(() -> {
                    if (!detener) {
                        panelGrafo.finalizarAnimacion(resultado.arbol(), semilla.id);
                    }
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

    //  Animación Kruskal (con finally)
    private void animarKruskal() {
        Kruskal kruskal = new Kruskal();
        Kruskal.Resultado resultado = kruskal.ejecutar(new Kruskal.Entrada(grafo));
        agregarLog("=== Kruskal — Árbol de Expansión Mínima ===\n");

        Thread hilo = new Thread(() -> {
            try {
                List<Arista> mstParcial = new ArrayList<>();

                for (int i = 0; i < resultado.aristas().size(); i++) {
                    esperarSiPausado();
                    if (detener) {
                        break;
                    }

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

    //  Animación Dijkstra (con finally)
    private void animarDijkstra() {
        Ciudad origen = (Ciudad) comboCiudad.getSelectedItem();
        Ciudad destino = (Ciudad) comboCiudadDestino.getSelectedItem();

        if (origen == null || destino == null) {
            setEjecutando(false);
            return;
        }

        if (origen.id == destino.id) {
            agregarLog("⚠ No puedes seleccionar la misma ciudad como origen y destino.\n");
            setEjecutando(false);
            return;
        }

        Dijkstra dijkstra = new Dijkstra();
        Dijkstra.Resultado resultado = dijkstra.ejecutar(
                new Dijkstra.Entrada(grafo, origen.id));

        agregarLog("=== Dijkstra desde: " + origen.nombre + " ===\n");
        agregarLog(String.format("%-25s %s%n", "Ciudad", "Distancia desde origen"));
        agregarLog("─".repeat(45) + "\n");

        Thread hilo = new Thread(() -> {
            try {
                List<Arista> arbolParcial = new ArrayList<>();
                int[] dist = resultado.distancias();
                int[] previo = resultado.previo();

                List<Integer> ordenVisita = new ArrayList<>();
                for (int i = 0; i < grafo.size(); i++) {
                    if (i != origen.id) {
                        ordenVisita.add(i);
                    }
                }
                ordenVisita.sort(Comparator.comparingInt(i -> dist[i]));

                Set<Integer> visitados = new LinkedHashSet<>();
                visitados.add(origen.id);

                for (int i = 0; i < ordenVisita.size(); i++) {
                    esperarSiPausado();
                    if (detener) {
                        break;
                    }

                    int nodo = ordenVisita.get(i);
                    visitados.add(nodo);

                    if (previo[nodo] != -1) {
                        arbolParcial.add(new Arista(
                                grafo.getCiudad(previo[nodo]),
                                grafo.getCiudad(nodo),
                                dist[nodo] - dist[previo[nodo]]
                        ));
                    }

                    String distStr = dist[nodo] == Integer.MAX_VALUE
                            ? "∞" : dist[nodo] + " km";
                    String msg = String.format("Paso %2d | %s%nDistancia: %s%n%n",
                            i + 1, grafo.getCiudad(nodo).nombre, distStr);
                    agregarLog(msg);

                    final int nId = nodo;
                    final Set<Integer> vis = new LinkedHashSet<>(visitados);
                    final List<Arista> arbol = new ArrayList<>(arbolParcial);

                    SwingUtilities.invokeLater(()
                            -> panelGrafo.actualizarPaso(nId, vis, new HashSet<>(), arbol, null));

                    sleep(700);

                    if (nodo == destino.id) {
                        break;
                    }
                }

                // Mostrar resultados FINALES solo si NO se detuvo
                if (!detener) {
                    SwingUtilities.invokeLater(() -> {
                        List<Ciudad> camino = Dijkstra.reconstruirCamino(resultado, grafo, destino.id);
                        if (camino.isEmpty()) {
                            agregarLog("⚠ No existe ruta entre " + origen.nombre + " y " + destino.nombre + "\n");
                        } else {
                            agregarLog("\n=== Camino más corto hacia " + destino.nombre + " ===\n");
                            for (Ciudad c : camino) {
                                agregarLog(" → " + c.nombre);
                            }
                            agregarLog("\nDistancia total: " + resultado.distancias()[destino.id] + " km\n");

                            List<Arista> aristasCamino = new ArrayList<>();
                            for (int i = 1; i < camino.size(); i++) {
                                Ciudad prev = camino.get(i - 1);
                                Ciudad act = camino.get(i);
                                aristasCamino.add(new Arista(prev, act,
                                        resultado.distancias()[act.id] - resultado.distancias()[prev.id]));
                            }
                            panelGrafo.resaltar(aristasCamino, origen.id);
                        }
                        agregarLog("\n✔ Dijkstra completado desde: " + origen.nombre + "\n");
                    });
                } else {
                    // Si se detuvo, solo mostramos el mensaje de detención
                    SwingUtilities.invokeLater(()
                            -> agregarLog("\n⏹ Ejecución detenida.\n"));
                }
            } finally {
                SwingUtilities.invokeLater(() -> setEjecutando(false));
            }
        });
        hilo.start();
    }

    // ================================================================
    //  Utilidades
    // ================================================================
    private void agregarLog(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaEjecucion.append(texto);
            areaEjecucion.setCaretPosition(areaEjecucion.getDocument().getLength());
        });
    }

    private String nombresDeIds(Set<Integer> ids) {
        StringBuilder sb = new StringBuilder("[");
        for (int id : ids) {
            sb.append(grafo.getCiudad(id).nombre).append(", ");
        }
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);
        }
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

    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
