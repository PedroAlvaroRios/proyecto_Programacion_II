package proyecto_de_algebra.modelo;

import java.nio.file.Paths;

public class Config {
    public static final int PUNTOS_ACIERTO = 100;
    public static final int PUNTOS_ERROR = 25;
    public static final int PUNTOS_PISTA = 15;
    public static final int PUNTOS_SOLUCION = 40;

    public static final int MAX_NOMBRE = 12;
    public static final int RECORDS_VISIBLES = 10;

    // Se guarda en: C:\Users\TuUsuario\Documents\EscapeRoomAlgebra\records.txt
    // (Cambia "Documents" por "Desktop" si lo prefieres en el Escritorio)
    public static final String ARCHIVO_RECORDS = Paths.get(
            System.getProperty("user.home"), "Documents", "EscapeRoomAlgebra", "records.txt"
    ).toString();
}