package proyecto_de_algebra.modelo;

public enum TipoProblema {
    UN_PASO_SUMA("Suma / Resta (1 paso)", "Ej: x + 5 = 12"),
    UN_PASO_MULT("Multiplicación / División", "Ej: 4x = 28"),
    DOS_PASOS("Ecuación de 2 pasos", "Ej: 3x − 4 = 11"),
    AMBOS_LADOS("Incógnita en ambos lados", "Ej: 5x + 2 = 2x + 14"),
    PARENTESIS("Con paréntesis", "Ej: 3(x − 2) = x + 8"),
    EDADES("Problema de edades", "Planteo con enunciado"),
    SISTEMA("Sistema de ecuaciones", "Dos incógnitas: x e y"),
    DESIGUALDAD("Desigualdades", "Ej: 2x − 3 > 7"),
    FRACCIONES("Con fracciones", "Ej: x/2 + x/3 = 5"),
    CUADRATICA("Ecuación cuadrática", "Ej: x² − 5x + 6 = 0");

    public final String nombre;
    public final String ejemplo;

    TipoProblema(String nombre, String ejemplo) {
        this.nombre = nombre;
        this.ejemplo = ejemplo;
    }
}