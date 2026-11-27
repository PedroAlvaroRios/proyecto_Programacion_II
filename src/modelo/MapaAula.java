package proyecto_de_algebra.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapa 2D del aula (14x22) para colisiones, navegacion en primera persona
 * y ubicacion de los objetos interactivos del Escape Room.
 */
public class MapaAula {

    public static final int MAP_W = 14;
    public static final int MAP_H = 22;

    // Texturas de muros
    public static final int TEX_WALL = 1;
    public static final int TEX_WHITEBOARD = 2;
    public static final int TEX_DOOR = 3;
    public static final int TEX_COLUMN = 4;

    // Sprites de mobiliario decorativo
    public static final int SPR_DESK = 10;
    public static final int SPR_TEACHER_DESK = 11;
    public static final int SPR_PODIUM = 12;
    public static final int SPR_MOBILE_BOARD = 13;
    public static final int SPR_CLOTH_TABLE = 14;
    public static final int SPR_TRASH_CAN = 15;
    public static final int SPR_AC = 16;
    public static final int SPR_TV = 17;

    public static class Mueble {
        public final double x, y;
        public final int texturaId;
        public final double anchoEscala;
        public final double altoEscala;
        public final boolean altoPared;
        public final boolean solido;
        public final double radioColision;

        public Mueble(double x, double y, int texturaId, double anchoEscala,
                      double altoEscala, boolean altoPared, boolean solido, double radioColision) {
            this.x = x;
            this.y = y;
            this.texturaId = texturaId;
            this.anchoEscala = anchoEscala;
            this.altoEscala = altoEscala;
            this.altoPared = altoPared;
            this.solido = solido;
            this.radioColision = radioColision;
        }
    }

    private static final String[] WALL_GRID = {
            "###WWWWWW###D#", // y=00 Norte: pizarra principal y puerta NE
            "#............#", // y=01
            "#............#", // y=02
            "D............#", // y=03 Puerta NO
            "D............#", // y=04
            "#............D", // y=05 Puerta doble Este
            "#............D", // y=06
            "#...........O#", // y=07 Columna Este
            "#............#", // y=08
            "D............#", // y=09 Puerta Oeste
            "D............#", // y=10
            "#.O..........#", // y=11 Columna estructural Oeste
            "#.O..........#", // y=12
            "#............#", // y=13
            "#............#", // y=14
            "#............#", // y=15
            "#............#", // y=16
            "#............#", // y=17
            "#............#", // y=18
            "#............#", // y=19
            "#............#", // y=20
            "##DD##########"  // y=21 Sur: puerta principal de salida
    };

    private static final double RADIO_JUGADOR = 0.25;
    private static final double DIST_INTERACCION = 2.15;

    private final int[][] wallMap = new int[MAP_H][MAP_W];
    private final List<Mueble> muebles = new ArrayList<>();
    private final List<Estacion> estaciones = new ArrayList<>();

    // Estado del jugador
    private double playerX = 5.5;
    private double playerY = 19.2;
    private double dirX = 0.0;
    private double dirY = -1.0;
    private double planeX = 0.66;
    private double planeY = 0.0;

    public MapaAula() {
        cargarParedes();
        cargarMuebles();
    }

    private void cargarParedes() {
        for (int y = 0; y < MAP_H; y++) {
            for (int x = 0; x < MAP_W; x++) {
                char c = WALL_GRID[y].charAt(x);
                if (c == '#') wallMap[y][x] = TEX_WALL;
                else if (c == 'W') wallMap[y][x] = TEX_WHITEBOARD;
                else if (c == 'D') wallMap[y][x] = TEX_DOOR;
                else if (c == 'O') wallMap[y][x] = TEX_COLUMN;
                else wallMap[y][x] = 0;
            }
        }
    }

    private void cargarMuebles() {
        muebles.clear();
        // Zona docente
        muebles.add(new Mueble(1.5, 1.6, SPR_PODIUM, 0.70, 0.60, false, true, 0.34));
        muebles.add(new Mueble(9.5, 2.3, SPR_TEACHER_DESK, 1.35, 0.52, false, true, 0.48));
        muebles.add(new Mueble(2.5, 0.65, SPR_AC, 1.15, 0.25, true, false, 0.0));
        muebles.add(new Mueble(9.6, 0.65, SPR_TV, 1.10, 0.34, true, false, 0.0));

        // Pared Oeste
        muebles.add(new Mueble(1.55, 4.3, SPR_MOBILE_BOARD, 1.10, 0.88, false, true, 0.42));
        muebles.add(new Mueble(1.55, 7.2, SPR_CLOTH_TABLE, 1.25, 0.48, false, true, 0.42));
        muebles.add(new Mueble(1.55, 11.4, SPR_TRASH_CAN, 0.45, 0.34, false, true, 0.24));

        // Pared Sur
        muebles.add(new Mueble(8.5, 20.35, SPR_AC, 1.20, 0.25, true, false, 0.0));

        // Pupitres auxiliares frontales
        muebles.add(new Mueble(11.6, 1.8, SPR_DESK, 1.15, 0.48, false, true, 0.40));
        muebles.add(new Mueble(11.8, 3.8, SPR_DESK, 1.15, 0.48, false, true, 0.40));

        // 3 bloques de pupitres con sillas azules
        double[] rowsAB = {5.5, 8.5, 11.5, 14.5, 17.5};
        for (double y : rowsAB) {
            muebles.add(new Mueble(3.7, y, SPR_DESK, 1.35, 0.48, false, true, 0.42));
            muebles.add(new Mueble(7.5, y, SPR_DESK, 1.35, 0.48, false, true, 0.42));
        }
        double[] rowsC = {8.5, 11.5, 14.5, 17.5};
        for (double y : rowsC) {
            muebles.add(new Mueble(10.8, y, SPR_DESK, 1.35, 0.48, false, true, 0.42));
        }
    }

    public void reiniciarJugador() {
        playerX = 5.5;
        playerY = 19.2;
        dirX = 0.0;
        dirY = -1.0;
        planeX = 0.66;
        planeY = 0.0;
    }

    /** Asigna cada problema generado a un objeto interactivo real dentro del aula. */
    public void configurarEstaciones(List<Problema> problemas) {
        estaciones.clear();

        Object[][] plantillas = {
                {"pizarra", "La pizarra principal", "Frente del aula", 6.0, 1.18, Estacion.SPR_PIZARRA, Estacion.ANCLA_PARED},
                {"libro_mesa", "Libro olvidado en una mesa", "Pupitre bloque izquierdo", 3.7, 8.62, Estacion.SPR_LIBRO, Estacion.ANCLA_MESA},
                {"laptop", "Computadora prendida", "Escritorio del docente", 9.5, 2.42, Estacion.SPR_LAPTOP, Estacion.ANCLA_MESA},
                {"hoja_suelo", "Hoja en el suelo", "Pasillo central", 5.6, 13.2, Estacion.SPR_HOJA, Estacion.ANCLA_SUELO_BAJO},
                {"podio", "Apuntes en el podio", "Esquina frente izquierda", 1.62, 1.72, Estacion.SPR_LIBRO, Estacion.ANCLA_MESA},
                {"pizarra_movil", "Pizarra móvil con anotaciones", "Pared izquierda", 1.85, 4.3, Estacion.SPR_PIZARRA, Estacion.ANCLA_PARED},
                {"cuaderno_atras", "Cuaderno olvidado", "Pupitre derecho trasero", 10.8, 14.62, Estacion.SPR_LIBRO, Estacion.ANCLA_MESA}
        };

        int total = Math.min(problemas.size(), plantillas.length);
        for (int i = 0; i < total; i++) {
            Object[] p = plantillas[i];
            estaciones.add(new Estacion(
                    (String) p[0],
                    (String) p[1],
                    (String) p[2],
                    (Double) p[3],
                    (Double) p[4],
                    (Integer) p[5],
                    (Integer) p[6],
                    false,
                    problemas.get(i)
            ));
        }

        // Puerta de salida al fondo del aula
        estaciones.add(new Estacion(
                "puerta_salida",
                "Puerta de salida",
                "Fondo izquierda del aula",
                3.0, 20.55,
                Estacion.SPR_SALIDA,
                Estacion.ANCLA_PARED,
                true,
                null
        ));
    }

    public void moverJugador(double dt, boolean adelante, boolean atras,
                             boolean strafeIzq, boolean strafeDer,
                             boolean girarIzq, boolean girarDer, boolean correr) {
        double vel = (correr ? 4.8 : 2.9) * dt;
        double velGiro = 2.35 * dt;

        double dx = 0;
        double dy = 0;
        if (adelante) {
            dx += dirX * vel;
            dy += dirY * vel;
        }
        if (atras) {
            dx -= dirX * vel;
            dy -= dirY * vel;
        }
        if (strafeDer) {
            dx += -dirY * vel;
            dy += dirX * vel;
        }
        if (strafeIzq) {
            dx += dirY * vel;
            dy += -dirX * vel;
        }

        if (!colisiona(playerX + dx, playerY)) playerX += dx;
        if (!colisiona(playerX, playerY + dy)) playerY += dy;

        if (girarDer) girarJugador(velGiro);
        if (girarIzq) girarJugador(-velGiro);
    }

    public void girarJugador(double angulo) {
        double cos = Math.cos(angulo);
        double sin = Math.sin(angulo);

        double oldDirX = dirX;
        dirX = dirX * cos - dirY * sin;
        dirY = oldDirX * sin + dirY * cos;

        double oldPlaneX = planeX;
        planeX = planeX * cos - planeY * sin;
        planeY = oldPlaneX * sin + planeY * cos;
    }

    private boolean colisiona(double nx, double ny) {
        double[] offsets = {-RADIO_JUGADOR, RADIO_JUGADOR};
        for (double ox : offsets) {
            for (double oy : offsets) {
                int mx = (int) (nx + ox);
                int my = (int) (ny + oy);
                if (mx < 0 || mx >= MAP_W || my < 0 || my >= MAP_H || wallMap[my][mx] != 0) {
                    return true;
                }
            }
        }
        for (Mueble m : muebles) {
            if (!m.solido) continue;
            double ddx = nx - m.x;
            double ddy = ny - m.y;
            double minDist = RADIO_JUGADOR + m.radioColision;
            if (ddx * ddx + ddy * ddy < minDist * minDist) {
                return true;
            }
        }
        return false;
    }

    /** Devuelve la estacion interactuable mas cercana hacia la que apunta el jugador. */
    public Estacion getEstacionCercana() {
        Estacion mejor = null;
        double mejorScore = -999.0;

        for (Estacion e : estaciones) {
            if (!e.esSalida && e.resuelta) continue;
            double dx = e.x - playerX;
            double dy = e.y - playerY;
            double dist = Math.hypot(dx, dy);
            if (dist > DIST_INTERACCION) continue;

            double dot = dist > 0.001 ? (dx * dirX + dy * dirY) / dist : 1.0;
            if (dot < 0.20 && dist > 1.15) continue;

            double score = dot - dist * 0.35;
            if (score > mejorScore) {
                mejorScore = score;
                mejor = e;
            }
        }
        return mejor;
    }

    public int[][] getWallMap() { return wallMap; }
    public List<Mueble> getMuebles() { return muebles; }
    public List<Estacion> getEstaciones() { return estaciones; }
    public double getPlayerX() { return playerX; }
    public double getPlayerY() { return playerY; }
    public double getDirX() { return dirX; }
    public double getDirY() { return dirY; }
    public double getPlaneX() { return planeX; }
    public double getPlaneY() { return planeY; }
}