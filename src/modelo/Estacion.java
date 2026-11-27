package proyecto_de_algebra.modelo;

public class Estacion {
    public static final int SPR_PIZARRA = 20;
    public static final int SPR_LIBRO = 21;
    public static final int SPR_LAPTOP = 22;
    public static final int SPR_HOJA = 23;
    public static final int SPR_SALIDA = 24;

    public static final int ANCLA_PISO = 0;
    public static final int ANCLA_MESA = 1;
    public static final int ANCLA_PARED = 2;
    public static final int ANCLA_SUELO_BAJO = 3;

    public final String id;
    public final String nombre;
    public final String pistaUbicacion;
    public final double x;
    public final double y;
    public final int tipoSprite;
    public final int ancla;
    public final boolean esSalida;
    public final Problema problema;
    public boolean resuelta;

    public Estacion(String id, String nombre, String pistaUbicacion,
                    double x, double y, int tipoSprite, int ancla,
                    boolean esSalida, Problema problema) {
        this.id = id;
        this.nombre = nombre;
        this.pistaUbicacion = pistaUbicacion;
        this.x = x;
        this.y = y;
        this.tipoSprite = tipoSprite;
        this.ancla = ancla;
        this.esSalida = esSalida;
        this.problema = problema;
        this.resuelta = false;
    }
}