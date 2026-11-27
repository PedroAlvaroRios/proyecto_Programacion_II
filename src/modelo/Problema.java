package proyecto_de_algebra.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Problema {
    public final String titulo;
    public final String enunciado;
    public final String ecuacion;
    public final String[] opciones;
    public final int correcta;      // índice de la opción correcta
    public final String[] pasos;

    public Problema(String titulo, String enunciado, String ecuacion,
                    String[] opciones, int correcta, String[] pasos) {
        this.titulo = titulo;
        this.enunciado = enunciado;
        this.ecuacion = ecuacion;
        this.opciones = opciones;
        this.correcta = correcta;
        this.pasos = pasos;
    }

    /** Devuelve una copia con las opciones mezcladas (recalcula cuál es la correcta). */
    public Problema mezclado(Random r) {
        List<Integer> orden = new ArrayList<>();
        for (int i = 0; i < opciones.length; i++) orden.add(i);
        Collections.shuffle(orden, r);

        String[] nuevas = new String[opciones.length];
        int nuevaCorrecta = 0;
        for (int i = 0; i < opciones.length; i++) {
            int original = orden.get(i);
            nuevas[i] = opciones[original];
            if (original == correcta) nuevaCorrecta = i;
        }
        return new Problema(titulo, enunciado, ecuacion, nuevas, nuevaCorrecta, pasos);
    }
}