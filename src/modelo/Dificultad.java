package proyecto_de_algebra.modelo;

public enum Dificultad {
    FACIL("Fácil", 480, 15, 30, 10, 1, new TipoProblema[]{
            TipoProblema.UN_PASO_SUMA, TipoProblema.UN_PASO_MULT,
            TipoProblema.DOS_PASOS, TipoProblema.DOS_PASOS,
            TipoProblema.AMBOS_LADOS}),

    MEDIO("Medio", 600, 20, 45, 15, 2, new TipoProblema[]{
            TipoProblema.DOS_PASOS, TipoProblema.AMBOS_LADOS,
            TipoProblema.PARENTESIS, TipoProblema.EDADES,
            TipoProblema.SISTEMA, TipoProblema.DESIGUALDAD}),

    DIFICIL("Difícil", 720, 30, 60, 20, 3, new TipoProblema[]{
            TipoProblema.AMBOS_LADOS, TipoProblema.PARENTESIS,
            TipoProblema.EDADES, TipoProblema.FRACCIONES,
            TipoProblema.SISTEMA, TipoProblema.DESIGUALDAD,
            TipoProblema.CUADRATICA});

    public final String nombre;
    public final int tiempo;          // segundos totales
    public final int penError;        // segundos
    public final int penSolucion;     // segundos
    public final int penPista;        // segundos
    public final int multiplicador;
    public final TipoProblema[] tipos; // un tipo de problema por sala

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