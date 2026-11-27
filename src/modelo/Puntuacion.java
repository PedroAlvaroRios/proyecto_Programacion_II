package proyecto_de_algebra.modelo;

public class Puntuacion {
    public final String fecha;
    public final String nombre;
    public final Dificultad dificultad;
    public final boolean victoria;
    public final int salas;
    public final int totalSalas;
    public final int puntaje;
    public final int tiempoRestante;

    public Puntuacion(String fecha, String nombre, Dificultad dificultad, boolean victoria,
                      int salas, int totalSalas, int puntaje, int tiempoRestante) {
        this.fecha = fecha;
        this.nombre = nombre;
        this.dificultad = dificultad;
        this.victoria = victoria;
        this.salas = salas;
        this.totalSalas = totalSalas;
        this.puntaje = puntaje;
        this.tiempoRestante = tiempoRestante;
    }

    /** Formato: fecha;nombre;DIFICULTAD;victoria;salas;totalSalas;puntaje;tiempoRestante */
    public String aLinea() {
        return String.join(";",
                fecha,
                nombre.replace(";", " "),
                dificultad.name(),
                String.valueOf(victoria),
                String.valueOf(salas),
                String.valueOf(totalSalas),
                String.valueOf(puntaje),
                String.valueOf(tiempoRestante));
    }

    /** Devuelve null si la línea está mal formada. */
    public static Puntuacion desdeLinea(String linea) {
        try {
            String[] p = linea.split(";");
            if (p.length != 8) return null;
            return new Puntuacion(
                    p[0],
                    p[1],
                    Dificultad.valueOf(p[2]),
                    Boolean.parseBoolean(p[3]),
                    Integer.parseInt(p[4]),
                    Integer.parseInt(p[5]),
                    Integer.parseInt(p[6]),
                    Integer.parseInt(p[7]));
        } catch (Exception e) {
            return null;
        }
    }
}