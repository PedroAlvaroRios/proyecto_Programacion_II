package proyecto_de_algebra.modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RegistroRecords {

    private final Path ruta;

    public RegistroRecords(String archivo) {
        this.ruta = Paths.get(archivo);
        asegurarArchivo();
    }

    /** Crea el archivo .txt con cabecera legible si aun no existe. */
    private void asegurarArchivo() {
        if (Files.exists(ruta)) return;
        try {
            List<String> cabecera = Arrays.asList(
                    "# ESCAPE ROOM DE ALGEBRA - REGISTRO DE RECORDS",
                    "# Formato: fecha;nombre;DIFICULTAD;victoria;salas;totalSalas;puntaje;tiempoRestante"
            );
            Files.write(ruta, cabecera, StandardCharsets.UTF_8, StandardOpenOption.CREATE);
        } catch (IOException e) {
            System.err.println("No se pudo crear " + ruta.toAbsolutePath() + ": " + e.getMessage());
        }
    }

    /** Añade una línea al final del .txt (lo crea si no existe). */
    public void guardar(Puntuacion p) {
        asegurarArchivo();
        try {
            Files.write(ruta,
                    Collections.singletonList(p.aLinea()),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el récord: " + e.getMessage());
        }
    }

    /** Lee todas las puntuaciones del .txt; ignora comentarios (#) y líneas dañadas. */
    public List<Puntuacion> cargar() {
        List<Puntuacion> lista = new ArrayList<>();
        if (!Files.exists(ruta)) return lista;
        try {
            for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) continue;
                Puntuacion p = Puntuacion.desdeLinea(limpia);
                if (p != null) lista.add(p);
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer los récords: " + e.getMessage());
        }
        return lista;
    }

    /** Las mejores puntuaciones de una dificultad, de mayor a menor. */
    public List<Puntuacion> mejores(Dificultad d, int max) {
        List<Puntuacion> filtradas = new ArrayList<>();
        for (Puntuacion p : cargar()) {
            if (p.dificultad == d) filtradas.add(p);
        }
        filtradas.sort((a, b) -> Integer.compare(b.puntaje, a.puntaje));
        if (filtradas.size() > max) return new ArrayList<>(filtradas.subList(0, max));
        return filtradas;
    }

    public String getRutaAbsoluta() {
        return ruta.toAbsolutePath().toString();
    }
}