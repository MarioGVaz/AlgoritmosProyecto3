package model;

import interfaces.CargadorGrafo;
import java.util.*;

/**
 * Clase especializada en la carga de datos geográficos de San Luis Potosí.
 * Lee y procesa las coordenadas y nombres de las ciudades y sus 
 * conexiones viales para construir el modelo del grafo.
 */
public class CargadorSLP implements CargadorGrafo {

    @Override
    public List<Ciudad> cargarCiudades() {
        // Coordenadas en PÍXELES (X, Y)
        // 1hr y 1/2 poniendo coordenadas. MV
        int[][] coords = {
                {363, 597}, //  0 San Luis Potosí (capital)
                {399, 565}, //  1 Soledad de G.S.
                {838, 610}, //  2 Ciudad Valles
                {470, 287}, //  3 Matehuala
                {600, 693}, //  4 Rioverde
                {515, 622}, //  5 Cd. Fernández
                {970, 600}, //  6 Ébano
                {899, 815}, //  7 Tamazunchale
                {195, 465}, //  8 Salinas de Hidalgo
                {907, 630}, //  9 Tamuín
                {545, 522}, // 10 Cerritos
                {683, 642}, // 11 Cárdenas
                {425, 683}, // 12 Santa María del Río
                {330, 335}, // 13 Charcas
                {443, 173}, // 14 Cedral
                {435, 350}, // 15 Villa de Guadalupe
                {330, 682}, // 16 Villa de Reyes
                {370, 615}, // 17 Villa de Zaragoza
                {760, 510}, // 18 El Naranjo
                {670, 530}, // 19 Ciudad del Maíz
                {370, 580}, // 20 Rancho Nuevo
                {935, 730}, // 21 Tanquián de Esc.
                {400, 480}, // 22 Villa de Arista
                {875, 772}, // 23 Axtla de Terrazas
                {360, 630}, // 24 La Pila
                {600, 750}, // 25 San Ciro de Acosta
                {943, 685}, // 26 San Vicente T.
                {830, 785}, // 27 Xilitla
                {330, 420}, // 28 Venado
                {190, 300}, // 29 Santo Domingo
        };

        String[] nombres = {
                "San Luis Potosí",    "Soledad de G.S.",   "Ciudad Valles",
                "Matehuala",          "Rioverde",           "Cd. Fernández",
                "Ébano",              "Tamazunchale",       "Salinas de Hidalgo",
                "Tamuín",             "Cerritos",           "Cárdenas",
                "Santa María del Río","Charcas",            "Cedral",
                "Villa de Guadalupe", "Villa de Reyes",     "Villa de Zaragoza",
                "El Naranjo",         "Ciudad del Maíz",   "Rancho Nuevo",
                "Tanquián de Esc.",   "Villa de Arista",   "Axtla de Terrazas",
                "La Pila",            "San Ciro de Acosta","San Vicente T.",
                "Xilitla",            "Venado",             "Santo Domingo",
        };

        List<Ciudad> lista = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            lista.add(new Ciudad(i, nombres[i], coords[i][0], coords[i][1]));
        }
        return lista;
    }

    @Override
    public List<Arista> cargarAristas(List<Ciudad> c) {
        List<Arista> lista = new ArrayList<>();

        java.util.function.BiConsumer<int[], Integer> add = (par, km) ->
                lista.add(new Arista(c.get(par[0]), c.get(par[1]), km));

        // MEX-57: SLP ↔ Venado ↔ Matehuala ↔ Cedral
        add.accept(new int[]{0,  28},  98);
        add.accept(new int[]{28,  3},  95);
        add.accept(new int[]{3,  14},  85);
        add.accept(new int[]{14, 15},  45);

        // MEX-49: SLP ↔ Salinas ↔ Charcas ↔ Santo Domingo
        add.accept(new int[]{0,   8}, 148);
        add.accept(new int[]{8,  13},  67);
        add.accept(new int[]{13, 29},  58);
        add.accept(new int[]{22, 28},  72);
        add.accept(new int[]{22,  8},  55);
        add.accept(new int[]{15,  8},  78);
        add.accept(new int[]{1,  22},  60);

        // MEX-70: SLP ↔ Rioverde ↔ Ciudad Valles
        add.accept(new int[]{0,   4}, 196);
        add.accept(new int[]{4,   5},  28);
        add.accept(new int[]{4,   2}, 173);
        add.accept(new int[]{0,  25}, 135);
        add.accept(new int[]{25,  4},  62);
        add.accept(new int[]{4,  19},  82);
        add.accept(new int[]{10,  4},  82);
        add.accept(new int[]{10, 19},  45);
        add.accept(new int[]{1,  10},  90);

        // MEX-85: Ciudad Valles ↔ Tamazunchale ↔ Xilitla
        add.accept(new int[]{2,   7}, 130);
        add.accept(new int[]{7,  27},  80);
        add.accept(new int[]{7,  23},  45);
        add.accept(new int[]{2,  11},  95);

        // Huasteca: Valles ↔ Tamuín ↔ Ébano
        add.accept(new int[]{2,   9},  86);
        add.accept(new int[]{9,   6},  42);
        add.accept(new int[]{6,  26},  35);
        add.accept(new int[]{9,  21},  95);
        add.accept(new int[]{2,  18}, 120);

        // Zona centro SLP
        add.accept(new int[]{0,   1},   8);
        add.accept(new int[]{0,  20},  12);
        add.accept(new int[]{0,  24},  15);
        add.accept(new int[]{0,  12},  68);
        add.accept(new int[]{12, 17},  35);
        add.accept(new int[]{17, 16},  28);
        add.accept(new int[]{16, 12},  42);

        return lista;
    }
}