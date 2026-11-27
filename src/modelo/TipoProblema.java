package proyecto_de_algebra.modelo;

public enum TipoProblema {
    // --- Álgebra Básica ---
    UN_PASO_SUMA("Suma / Resta (1 paso)", "Ej: x + 5 = 12", false),
    UN_PASO_MULT("Multiplicación / División", "Ej: 4x = 28", false),
    DOS_PASOS("Ecuación de 2 pasos", "Ej: 3x − 4 = 11", false),
    AMBOS_LADOS("Incógnita en ambos lados", "Ej: 5x + 2 = 2x + 14", false),
    PARENTESIS("Con paréntesis", "Ej: 3(x − 2) = x + 8", false),
    EDADES("Problema de edades", "Planteo con enunciado", false),
    SISTEMA("Sistema 2×2", "Dos incógnitas: x e y", false),
    DESIGUALDAD("Desigualdades", "Ej: 2x − 3 > 7", false),
    FRACCIONES("Con fracciones", "Ej: x/2 + x/3 = 5", false),
    CUADRATICA("Ecuación cuadrática", "Ej: x² − 5x + 6 = 0", false),

    // --- Álgebra 2 (Lineal) ---
    VECTORES_R3("Vectores en ℝ³", "Producto punto, norma y ángulo", true),
    INDEPENDENCIA_LINEAL("Independencia y base ℝ³", "Base de ℝ³ y valor de k", true),
    DETERMINANTE_3X3("Determinante 3×3", "Regla de Sarrus e invertibilidad", true),
    GAUSS_3X3("Gauss 3×3", "Eliminación y sustitución atrás", true),
    FACTORIZACION_LU("Factorización LU", "A = LU, Ly = b y Ux = y", true),
    CIFRADO_HILL("Hill e inversa mod 26", "K⁻¹ mod 26 y cifrado de texto", true),
    TRANSFORMACION_R2("Transformaciones en ℝ²", "Matriz, composición y núcleo", true),
    MINIMOS_CUADRADOS("Mínimos cuadrados", "Ecuaciones normales y recta ŷ", true);

    public final String nombre;
    public final String ejemplo;
    public final boolean esAlgebra2;

    TipoProblema(String nombre, String ejemplo, boolean esAlgebra2) {
        this.nombre = nombre;
        this.ejemplo = ejemplo;
        this.esAlgebra2 = esAlgebra2;
    }
}