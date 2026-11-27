package proyecto_de_algebra.modelo;

public enum Dificultad {
    FACIL("Fácil", 480, 15, 30, 10, 1, new TipoProblema[]{
            TipoProblema.UN_PASO_SUMA,
            TipoProblema.DOS_PASOS,
            TipoProblema.AMBOS_LADOS,
            TipoProblema.VECTORES_R3,
            TipoProblema.TRANSFORMACION_R2
    }),

    MEDIO("Medio", 600, 20, 45, 15, 2, new TipoProblema[]{
            TipoProblema.VECTORES_R3,
            TipoProblema.INDEPENDENCIA_LINEAL,
            TipoProblema.DETERMINANTE_3X3,
            TipoProblema.GAUSS_3X3,
            TipoProblema.TRANSFORMACION_R2,
            TipoProblema.FACTORIZACION_LU
    }),

    DIFICIL("Difícil", 780, 30, 60, 20, 3, new TipoProblema[]{
            TipoProblema.VECTORES_R3,
            TipoProblema.INDEPENDENCIA_LINEAL,
            TipoProblema.DETERMINANTE_3X3,
            TipoProblema.GAUSS_3X3,
            TipoProblema.FACTORIZACION_LU,
            TipoProblema.CIFRADO_HILL,
            TipoProblema.MINIMOS_CUADRADOS
    });

    public final String nombre;
    public final int tiempo;           // segundos totales
    public final int penError;         // segundos
    public final int penSolucion;      // segundos
    public final int penPista;         // segundos
    public final int multiplicador;
    public final TipoProblema[] tipos; // un tipo de problema por estación

    Dificultad(String nombre, int tiempo, int penError, int penSolucion,
               int penPista, int multiplicador, TipoProblema[] tipos) {
        this.nombre = nombre;
        this.tiempo = tiempo;
        this.penError = penError;
        this.penSolucion = penSolucion;
        this.penPista = penPista;
        this.multiplicador = multiplicador;
        this.tipos = tipos;
    }

    public int salas() {
        return tipos.length;
    }
}