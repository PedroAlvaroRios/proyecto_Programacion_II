package proyecto_de_algebra.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Juego {

    private static final String[] TITULOS = {
            "La pizarra principal", "Libro olvidado en una mesa", "Computadora prendida",
            "Hoja en el suelo", "Apuntes en el podio", "Pizarra móvil", "Cuaderno trasero"
    };
    private static final int OPCIONES_MENU = 5; // 3 dificultades + toggle ejercicios + récords

    private final Random azar = new Random();
    private final RegistroRecords registro = new RegistroRecords(Config.ARCHIVO_RECORDS);
    private final MapaAula mapa = new MapaAula();
    private final Set<TipoProblema> tiposActivos = EnumSet.allOf(TipoProblema.class);

    private Estado estado = Estado.MENU;
    private Estado estadoAntesDePausa = Estado.EXPLORANDO;

    // Menú, toggle de temas y récords
    private String nombre = "";
    private int opcionMenu = 0;
    private int indiceTema = 0;
    private int pestana = 0;
    private List<Puntuacion> recordsMostrados = new ArrayList<>();

    // Partida
    private Dificultad dificultad = Dificultad.FACIL;
    private List<Problema> problemas = new ArrayList<>();
    private Estacion estacionActual = null;
    private int sala;                       // pistas resueltas
    private boolean[] descartadas = new boolean[4];
    private int seleccion;
    private int pasoVisible;
    private boolean resueltaConAyuda;

    private double tiempoRestante;
    private double tiempoPerdido;
    private int aciertos, errores, pistas, soluciones, puntaje;

    private String mensaje = "";
    private double mensajeTiempo;

    // ------------------------------------------------------------------
    // Menú
    // ------------------------------------------------------------------

    public void escribirCaracter(char c) {
        if (estado != Estado.MENU) return;
        if ((Character.isLetterOrDigit(c) || c == ' ') && nombre.length() < Config.MAX_NOMBRE) {
            nombre += c;
        }
    }

    public void borrarCaracter() {
        if (estado == Estado.MENU && !nombre.isEmpty()) {
            nombre = nombre.substring(0, nombre.length() - 1);
        }
    }

    public void moverMenu(int dir) {
        if (estado != Estado.MENU) return;
        opcionMenu = (opcionMenu + dir + OPCIONES_MENU) % OPCIONES_MENU;
    }

    public void activarOpcionMenu() {
        elegirOpcionMenu(opcionMenu);
    }

    /** 0, 1, 2 = dificultades; 3 = toggle de ejercicios; 4 = ver récords. */
    public void elegirOpcionMenu(int i) {
        if (estado != Estado.MENU) return;
        opcionMenu = i;
        if (i >= 0 && i < 3) iniciar(Dificultad.values()[i]);
        else if (i == 3) abrirTemas();
        else if (i == 4) verRecords(0);
    }

    public void volverAlMenu() {
        estacionActual = null;
        estado = Estado.MENU;
    }

    // ------------------------------------------------------------------
    // Menú Toggle de tipos de ejercicios
    // ------------------------------------------------------------------

    public void abrirTemas() {
        indiceTema = 0;
        mensaje = "";
        mensajeTiempo = 0;
        estado = Estado.TEMAS;
    }

    public void moverTema(int dir) {
        if (estado != Estado.TEMAS) return;
        int n = TipoProblema.values().length;
        indiceTema = (indiceTema + dir + n) % n;
    }

    public void toggleTemaSeleccionado() {
        if (estado != Estado.TEMAS) return;
        toggleTipo(TipoProblema.values()[indiceTema]);
    }

    public void toggleTipo(TipoProblema tipo) {
        if (tiposActivos.contains(tipo)) {
            if (tiposActivos.size() <= 1) {
                avisar("Debe quedar al menos 1 tipo de ejercicio activado.");
                return;
            }
            tiposActivos.remove(tipo);
        } else {
            tiposActivos.add(tipo);
        }
    }

    public void activarTodosTipos() {
        tiposActivos.addAll(EnumSet.allOf(TipoProblema.class));
        avisar("Todos los tipos de ejercicios activados.");
    }

    public boolean isTipoActivo(TipoProblema tipo) {
        return tiposActivos.contains(tipo);
    }

    public int getCantidadTiposActivos() {
        return tiposActivos.size();
    }

    // ------------------------------------------------------------------
    // Récords (.txt)
    // ------------------------------------------------------------------

    public void verRecords(int pest) {
        pestana = pest;
        recordsMostrados = registro.mejores(Dificultad.values()[pestana], Config.RECORDS_VISIBLES);
        estado = Estado.RECORDS;
    }

    public void cambiarPestana(int dir) {
        if (estado != Estado.RECORDS) return;
        verRecords((pestana + dir + 3) % 3);
    }

    // ------------------------------------------------------------------
    // Partida y exploración 3D
    // ------------------------------------------------------------------

    public void iniciar(Dificultad d) {
        dificultad = d;
        GeneradorProblemas gen = new GeneradorProblemas(azar);
        problemas = new ArrayList<>();

        List<TipoProblema> pool = construirPoolTipos(d);
        for (int i = 0; i < d.salas(); i++) {
            TipoProblema tipo = pool.get(i % pool.size());
            problemas.add(gen.generar(tipo, d.ordinal(), TITULOS[i % TITULOS.length]));
        }

        mapa.reiniciarJugador();
        mapa.configurarEstaciones(problemas);

        estacionActual = null;
        sala = 0;
        aciertos = 0;
        errores = 0;
        pistas = 0;
        soluciones = 0;
        puntaje = 0;
        tiempoRestante = d.tiempo;
        tiempoPerdido = 0;
        estado = Estado.EXPLORANDO;
        avisar("Explora el aula y resuelve los " + problemas.size() + " lugares (pulsa E para interactuar).");
    }

    private List<TipoProblema> construirPoolTipos(Dificultad d) {
        List<TipoProblema> filtrados = new ArrayList<>();
        for (TipoProblema t : d.tipos) {
            if (tiposActivos.contains(t)) {
                filtrados.add(t);
            }
        }
        if (!filtrados.isEmpty()) {
            return filtrados;
        }
        // Si el usuario desactivó todos los de esta dificultad, usa los que dejó activos en el Toggle
        List<TipoProblema> elegidos = new ArrayList<>(tiposActivos);
        Collections.shuffle(elegidos, azar);
        return elegidos;
    }

    public void jugarDeNuevo() {
        iniciar(dificultad);
    }

    public void interactuar() {
        if (estado != Estado.EXPLORANDO) return;
        Estacion cercana = mapa.getEstacionCercana();
        if (cercana == null) {
            avisar("Acércate a un objeto brillante del aula y pulsa E.");
            return;
        }
        if (cercana.esSalida) {
            if (todasResueltas()) {
                terminar(Estado.VICTORIA);
            } else {
                int faltan = problemas.size() - sala;
                avisar("Puerta cerrada con llave. Faltan " + faltan + " problema(s) por resolver.");
            }
            return;
        }
        if (!cercana.resuelta && cercana.problema != null) {
            estacionActual = cercana;
            prepararSala();
        }
    }

    private void prepararSala() {
        estado = Estado.RESOLVIENDO;
        descartadas = new boolean[4];
        seleccion = 0;
        resueltaConAyuda = false;
    }

    public void actualizar(double dt) {
        if (estado == Estado.EXPLORANDO || estado == Estado.RESOLVIENDO) {
            tiempoRestante -= dt;
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                terminar(Estado.DERROTA);
            }
        }
        if (estado != Estado.PAUSA && mensajeTiempo > 0) {
            mensajeTiempo -= dt;
        }
    }

    public void alternarPausa() {
        if (estado == Estado.EXPLORANDO || estado == Estado.RESOLVIENDO) {
            estadoAntesDePausa = estado;
            estado = Estado.PAUSA;
        } else if (estado == Estado.PAUSA) {
            estado = estadoAntesDePausa;
        }
    }

    // ------------------------------------------------------------------
    // Acciones resolviendo un problema
    // ------------------------------------------------------------------

    public void seleccionar(int i) {
        if (estado != Estado.RESOLVIENDO) return;
        if (i >= 0 && i < 4 && !descartadas[i]) seleccion = i;
    }

    public void moverSeleccion(int dir) {
        if (estado != Estado.RESOLVIENDO) return;
        for (int i = 0; i < 4; i++) {
            seleccion = (seleccion + dir + 4) % 4;
            if (!descartadas[seleccion]) return;
        }
    }

    public void confirmar() {
        if (estado != Estado.RESOLVIENDO) return;
        if (seleccion == getProblema().correcta) {
            aciertos++;
            empezarExplicacion(false);
        } else {
            errores++;
            descartadas[seleccion] = true;
            penalizar(dificultad.penError);
            if (estado != Estado.RESOLVIENDO) return;
            avisar("Incorrecto: −" + dificultad.penError + " s");
            moverSeleccion(1);
        }
    }

    public boolean puedePedirPista() {
        return estado == Estado.RESOLVIENDO && falsasRestantes() > 1;
    }

    public void pedirPista() {
        if (!puedePedirPista()) return;
        List<Integer> candidatas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != getProblema().correcta && !descartadas[i]) candidatas.add(i);
        }
        int idx = candidatas.get(azar.nextInt(candidatas.size()));
        descartadas[idx] = true;
        pistas++;
        if (seleccion == idx) moverSeleccion(1);
        penalizar(dificultad.penPista);
        if (estado != Estado.RESOLVIENDO) return;
        avisar("Pista: se descartó una opción incorrecta (−" + dificultad.penPista + " s)");
    }

    public void verSolucion() {
        if (estado != Estado.RESOLVIENDO) return;
        soluciones++;
        penalizar(dificultad.penSolucion);
        if (estado != Estado.RESOLVIENDO) return;
        empezarExplicacion(true);
    }

    public void avanzarExplicacion() {
        if (estado != Estado.EXPLICANDO) return;
        if (pasoVisible < getProblema().pasos.length) {
            pasoVisible++;
        } else {
            if (estacionActual != null && !estacionActual.resuelta) {
                estacionActual.resuelta = true;
                sala++;
            }
            estacionActual = null;
            estado = Estado.EXPLORANDO;
            if (todasResueltas()) {
                avisar("¡PUERTA DESBLOQUEADA! Ve a la puerta de salida (verde) y pulsa E para escapar.");
            } else {
                avisar("¡Resuelto! Sigue explorando: faltan " + (problemas.size() - sala) + " pistas.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private int falsasRestantes() {
        int n = 0;
        for (int i = 0; i < 4; i++) {
            if (i != getProblema().correcta && !descartadas[i]) n++;
        }
        return n;
    }

    private void empezarExplicacion(boolean conAyuda) {
        resueltaConAyuda = conAyuda;
        pasoVisible = 1;
        estado = Estado.EXPLICANDO;
    }

    private void penalizar(int segundos) {
        tiempoPerdido += Math.min(segundos, tiempoRestante);
        tiempoRestante -= segundos;
        if (tiempoRestante <= 0) {
            tiempoRestante = 0;
            terminar(Estado.DERROTA);
        }
    }

    private void avisar(String texto) {
        mensaje = texto;
        mensajeTiempo = 4.0;
    }

    private void terminar(Estado fin) {
        if (estado == Estado.VICTORIA || estado == Estado.DERROTA) return;
        estado = fin;
        boolean victoria = fin == Estado.VICTORIA;

        int bruto = aciertos * Config.PUNTOS_ACIERTO
                + (victoria ? (int) tiempoRestante : 0)
                - errores * Config.PUNTOS_ERROR
                - pistas * Config.PUNTOS_PISTA
                - soluciones * Config.PUNTOS_SOLUCION;
        puntaje = Math.max(0, bruto) * dificultad.multiplicador;

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        registro.guardar(new Puntuacion(fecha, getNombreEfectivo(), dificultad, victoria,
                sala, problemas.size(), puntaje, (int) tiempoRestante));
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public Estado getEstado() { return estado; }
    public MapaAula getMapa() { return mapa; }
    public Estacion getEstacionCercana() { return mapa.getEstacionCercana(); }
    public Estacion getEstacionActual() { return estacionActual; }
    public boolean todasResueltas() { return !problemas.isEmpty() && sala >= problemas.size(); }

    public String getNombre() { return nombre; }
    public String getNombreEfectivo() { return nombre.trim().isEmpty() ? "Jugador" : nombre.trim(); }
    public int getOpcionMenu() { return opcionMenu; }
    public int getIndiceTema() { return indiceTema; }
    public int getPestana() { return pestana; }
    public List<Puntuacion> getRecordsMostrados() { return recordsMostrados; }
    public String getRutaRecords() { return registro.getRutaAbsoluta(); }

    public Dificultad getDificultad() { return dificultad; }
    public Problema getProblema() {
        if (estacionActual != null) return estacionActual.problema;
        if (problemas.isEmpty()) return null;
        return problemas.get(Math.min(sala, problemas.size() - 1));
    }
    public int getSala() { return sala; }
    public int getTotalSalas() { return problemas.size(); }
    public boolean isDescartada(int i) { return descartadas[i]; }
    public int getSeleccion() { return seleccion; }
    public int getPasoVisible() { return pasoVisible; }
    public boolean isResueltaConAyuda() { return resueltaConAyuda; }
    public boolean esUltimaSala() { return sala + 1 >= problemas.size(); }

    public double getTiempoRestante() { return tiempoRestante; }
    public double getTiempoPerdido() { return tiempoPerdido; }
    public int getAciertos() { return aciertos; }
    public int getErrores() { return errores; }
    public int getPistas() { return pistas; }
    public int getSoluciones() { return soluciones; }
    public int getPuntaje() { return puntaje; }
    public String getMensaje() { return mensajeTiempo > 0 ? mensaje : ""; }
}