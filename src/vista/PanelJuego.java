package proyecto_de_algebra.vista;

import proyecto_de_algebra.modelo.Config;
import proyecto_de_algebra.modelo.Dificultad;
import proyecto_de_algebra.modelo.Estacion;
import proyecto_de_algebra.modelo.Estado;
import proyecto_de_algebra.modelo.Juego;
import proyecto_de_algebra.modelo.Problema;
import proyecto_de_algebra.modelo.Puntuacion;
import proyecto_de_algebra.modelo.TipoProblema;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class PanelJuego extends JPanel {

    public static final int ANCHO = 900;
    public static final int ALTO = 640;

    private static final Color FONDO1 = new Color(15, 18, 32);
    private static final Color FONDO2 = new Color(32, 28, 58);
    private static final Color PANEL = new Color(40, 44, 70);
    private static final Color BORDE = new Color(90, 100, 160);
    private static final Color TEXTO = new Color(235, 235, 245);
    private static final Color TENUE = new Color(160, 165, 190);
    private static final Color ORO = new Color(255, 205, 80);
    private static final Color VERDE = new Color(90, 210, 130);
    private static final Color ROJO = new Color(235, 90, 90);
    private static final Color AZUL = new Color(90, 150, 255);
    private static final Color CIAN = new Color(130, 215, 255);

    private final Font fTitulo = new Font("SansSerif", Font.BOLD, 38);
    private final Font fGrande = new Font("SansSerif", Font.BOLD, 25);
    private final Font fEcuacion = new Font("SansSerif", Font.BOLD, 30);
    private final Font fOpcion = new Font("SansSerif", Font.BOLD, 19);
    private final Font fNeg = new Font("SansSerif", Font.BOLD, 17);
    private final Font fNormal = new Font("SansSerif", Font.PLAIN, 17);
    private final Font fPaso = new Font("SansSerif", Font.PLAIN, 16);
    private final Font fBoton = new Font("SansSerif", Font.BOLD, 15);
    private final Font fPeq = new Font("SansSerif", Font.PLAIN, 13);

    private final Juego juego;
    private final Renderizador3D render3D = new Renderizador3D();
    private final boolean[] teclas = new boolean[256];
    private boolean mostrarMinimapa = true;

    private Point raton = new Point(-1, -1);
    private int ultimoArrastreX = -1;
    private long ultimo = System.nanoTime();

    // Scroll del menú Toggle de ejercicios
    private final Rectangle areaTemas = new Rectangle(48, 112, 782, 384);
    private final Rectangle barraScroll = new Rectangle(840, 112, 16, 384);
    private int scrollTemas = 0;
    private boolean arrastrandoScroll = false;
    private int offsetArrastreScrollY = 0;

    // Zonas clicables
    private final Rectangle[] btnMenu = new Rectangle[5];
    private final Rectangle btnActivarTodos = new Rectangle(180, 545, 250, 48);
    private final Rectangle btnVolverTemas = new Rectangle(470, 545, 250, 48);

    private final Rectangle[] cajas = new Rectangle[4];
    private final Rectangle[] tabs = new Rectangle[3];
    private final Rectangle[] btnFin = new Rectangle[3];
    private final Rectangle btnPista = new Rectangle(60, 540, 200, 46);
    private final Rectangle btnSolucion = new Rectangle(280, 540, 200, 46);
    private final Rectangle btnPausa = new Rectangle(500, 540, 140, 46);
    private final Rectangle btnConfirmar = new Rectangle(660, 540, 180, 46);
    private final Rectangle btnSiguiente = new Rectangle(300, 565, 300, 50);
    private final Rectangle btnContinuar = new Rectangle(300, 280, 300, 54);
    private final Rectangle btnAlMenu = new Rectangle(300, 350, 300, 54);
    private final Rectangle btnVolver = new Rectangle(350, 565, 200, 46);

    public PanelJuego(Juego juego) {
        this.juego = juego;
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setFocusable(true);
        crearRectangulos();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code >= 0 && code < teclas.length) teclas[code] = true;
                teclado(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code >= 0 && code < teclas.length) teclas[code] = false;
            }
        });

        MouseAdapter raton1 = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                Point p = e.getPoint();
                ultimoArrastreX = e.getX();

                if (juego.getEstado() == Estado.TEMAS && iniciarArrastreScroll(p)) {
                    return;
                }
                clic(p);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                ultimoArrastreX = -1;
                arrastrandoScroll = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                raton = e.getPoint();
                if (juego.getEstado() == Estado.TEMAS && arrastrandoScroll) {
                    actualizarScrollPorArrastre(e.getY());
                    return;
                }
                if (juego.getEstado() == Estado.EXPLORANDO && ultimoArrastreX >= 0) {
                    int deltaX = e.getX() - ultimoArrastreX;
                    ultimoArrastreX = e.getX();
                    juego.getMapa().girarJugador(deltaX * 0.008);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                raton = e.getPoint();
            }
        };
        addMouseListener(raton1);
        addMouseMotionListener(raton1);

        // Rueda del ratón para deslizar la lista de ejercicios en el menú Toggle
        addMouseWheelListener(e -> {
            if (juego.getEstado() == Estado.TEMAS) {
                scrollTemas = limitarScroll(scrollTemas + e.getWheelRotation() * 34);
            }
        });

        Timer timer = new Timer(16, e -> {
            long ahora = System.nanoTime();
            double dt = (ahora - ultimo) / 1e9;
            ultimo = ahora;
            if (dt > 0.1) dt = 0.1;

            if (juego.getEstado() == Estado.EXPLORANDO) {
                juego.getMapa().moverJugador(
                        dt,
                        teclas[KeyEvent.VK_W] || teclas[KeyEvent.VK_UP],
                        teclas[KeyEvent.VK_S] || teclas[KeyEvent.VK_DOWN],
                        teclas[KeyEvent.VK_A],
                        teclas[KeyEvent.VK_D],
                        teclas[KeyEvent.VK_LEFT],
                        teclas[KeyEvent.VK_RIGHT],
                        teclas[KeyEvent.VK_SHIFT]
                );
            } else {
                Arrays.fill(teclas, false);
            }

            juego.actualizar(dt);
            repaint();
        });
        timer.start();
    }

    private void crearRectangulos() {
        for (int i = 0; i < 5; i++) {
            btnMenu[i] = new Rectangle(230, 220 + i * 60, 440, 50);
        }
        for (int i = 0; i < 4; i++) {
            cajas[i] = new Rectangle(60 + (i % 2) * 400, 360 + (i / 2) * 80, 380, 66);
        }
        for (int i = 0; i < 3; i++) {
            tabs[i] = new Rectangle(150 + i * 200, 100, 190, 44);
            btnFin[i] = new Rectangle(40 + i * 290, 540, 270, 50);
        }
    }

    // ------------------------------------------------------------------
    // Lógica de scroll para el menú Toggle de ejercicios
    // ------------------------------------------------------------------

    private int getMaxScrollTemas() {
        int filas = (TipoProblema.values().length + 1) / 2;
        int alturaContenido = 10 + filas * 68;
        return Math.max(0, alturaContenido - areaTemas.height);
    }

    private int limitarScroll(int valor) {
        return Math.max(0, Math.min(getMaxScrollTemas(), valor));
    }

    private Rectangle rectTema(int i) {
        int col = i % 2;
        int fila = i / 2;
        int x = areaTemas.x + 10 + col * 387;
        int y = areaTemas.y + 8 + fila * 68 - scrollTemas;
        return new Rectangle(x, y, 375, 58);
    }

    private Rectangle rectThumbScroll() {
        int maxScroll = getMaxScrollTemas();
        if (maxScroll <= 0) return new Rectangle(barraScroll);
        int alturaContenido = areaTemas.height + maxScroll;
        int thumbH = Math.max(40, (int) ((double) areaTemas.height * areaTemas.height / alturaContenido));
        int recorrido = barraScroll.height - thumbH;
        int thumbY = barraScroll.y + (int) Math.round((double) scrollTemas / maxScroll * recorrido);
        return new Rectangle(barraScroll.x, thumbY, barraScroll.width, thumbH);
    }

    private boolean iniciarArrastreScroll(Point p) {
        if (getMaxScrollTemas() <= 0) return false;
        Rectangle thumb = rectThumbScroll();
        if (thumb.contains(p)) {
            arrastrandoScroll = true;
            offsetArrastreScrollY = p.y - thumb.y;
            return true;
        }
        if (barraScroll.contains(p)) {
            arrastrandoScroll = true;
            offsetArrastreScrollY = thumb.height / 2;
            actualizarScrollPorArrastre(p.y);
            return true;
        }
        return false;
    }

    private void actualizarScrollPorArrastre(int mouseY) {
        int maxScroll = getMaxScrollTemas();
        if (maxScroll <= 0) return;
        Rectangle thumb = rectThumbScroll();
        int recorrido = barraScroll.height - thumb.height;
        if (recorrido <= 0) return;
        double ratio = (double) (mouseY - offsetArrastreScrollY - barraScroll.y) / recorrido;
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        scrollTemas = (int) Math.round(ratio * maxScroll);
    }

    private void asegurarTemaVisible() {
        int fila = juego.getIndiceTema() / 2;
        int top = 8 + fila * 68;
        int bottom = top + 58;
        if (top < scrollTemas) {
            scrollTemas = limitarScroll(top - 8);
        } else if (bottom > scrollTemas + areaTemas.height) {
            scrollTemas = limitarScroll(bottom - areaTemas.height + 10);
        }
    }

    private String nombreArchivoRecords() {
        try {
            return Paths.get(Config.ARCHIVO_RECORDS).getFileName().toString();
        } catch (Exception e) {
            return "records.txt";
        }
    }

    // ------------------------------------------------------------------
    // Entrada
    // ------------------------------------------------------------------

    private void teclado(KeyEvent e) {
        int k = e.getKeyCode();
        switch (juego.getEstado()) {
            case MENU:
                if (k == KeyEvent.VK_UP) juego.moverMenu(-1);
                else if (k == KeyEvent.VK_DOWN) juego.moverMenu(1);
                else if (k == KeyEvent.VK_ENTER) {
                    scrollTemas = 0;
                    juego.activarOpcionMenu();
                } else if (k == KeyEvent.VK_BACK_SPACE) juego.borrarCaracter();
                else juego.escribirCaracter(e.getKeyChar());
                break;

            case TEMAS:
                if (k == KeyEvent.VK_UP) {
                    juego.moverTema(-2);
                    asegurarTemaVisible();
                } else if (k == KeyEvent.VK_DOWN) {
                    juego.moverTema(2);
                    asegurarTemaVisible();
                } else if (k == KeyEvent.VK_LEFT) {
                    juego.moverTema(-1);
                    asegurarTemaVisible();
                } else if (k == KeyEvent.VK_RIGHT) {
                    juego.moverTema(1);
                    asegurarTemaVisible();
                } else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER) {
                    juego.toggleTemaSeleccionado();
                } else if (k == KeyEvent.VK_A) {
                    juego.activarTodosTipos();
                } else if (k == KeyEvent.VK_ESCAPE) {
                    scrollTemas = 0;
                    juego.volverAlMenu();
                }
                break;

            case RECORDS:
                if (k == KeyEvent.VK_LEFT) juego.cambiarPestana(-1);
                else if (k == KeyEvent.VK_RIGHT) juego.cambiarPestana(1);
                else if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER) juego.volverAlMenu();
                break;

            case EXPLORANDO:
                if (k == KeyEvent.VK_E || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER) {
                    Arrays.fill(teclas, false);
                    juego.interactuar();
                } else if (k == KeyEvent.VK_M) {
                    mostrarMinimapa = !mostrarMinimapa;
                } else if (k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) {
                    Arrays.fill(teclas, false);
                    juego.alternarPausa();
                }
                break;

            case RESOLVIENDO:
                if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_UP) juego.moverSeleccion(-1);
                else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_DOWN) juego.moverSeleccion(1);
                else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_4) juego.seleccionar(k - KeyEvent.VK_1);
                else if (k == KeyEvent.VK_ENTER) juego.confirmar();
                else if (k == KeyEvent.VK_H) juego.pedirPista();
                else if (k == KeyEvent.VK_S) juego.verSolucion();
                else if (k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) juego.alternarPausa();
                break;

            case EXPLICANDO:
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) juego.avanzarExplicacion();
                break;

            case PAUSA:
                if (k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER) juego.alternarPausa();
                else if (k == KeyEvent.VK_M) juego.volverAlMenu();
                break;

            case VICTORIA:
            case DERROTA:
                if (k == KeyEvent.VK_R) juego.jugarDeNuevo();
                else if (k == KeyEvent.VK_M) juego.volverAlMenu();
                else if (k == KeyEvent.VK_V) juego.verRecords(juego.getDificultad().ordinal());
                break;
        }
    }

    private void clic(Point p) {
        switch (juego.getEstado()) {
            case MENU:
                for (int i = 0; i < btnMenu.length; i++) {
                    if (btnMenu[i].contains(p)) {
                        scrollTemas = 0;
                        juego.elegirOpcionMenu(i);
                        return;
                    }
                }
                break;

            case TEMAS:
                if (areaTemas.contains(p)) {
                    TipoProblema[] tipos = TipoProblema.values();
                    for (int i = 0; i < tipos.length; i++) {
                        if (rectTema(i).contains(p)) {
                            juego.toggleTipo(tipos[i]);
                            return;
                        }
                    }
                }
                if (btnActivarTodos.contains(p)) juego.activarTodosTipos();
                else if (btnVolverTemas.contains(p)) {
                    scrollTemas = 0;
                    juego.volverAlMenu();
                }
                break;

            case RECORDS:
                for (int i = 0; i < 3; i++) {
                    if (tabs[i].contains(p)) juego.verRecords(i);
                }
                if (btnVolver.contains(p)) juego.volverAlMenu();
                break;

            case EXPLORANDO:
                if (juego.getEstacionCercana() != null) {
                    Rectangle prompt = new Rectangle(230, 505, 440, 44);
                    if (prompt.contains(p)) {
                        Arrays.fill(teclas, false);
                        juego.interactuar();
                    }
                }
                break;

            case RESOLVIENDO:
                for (int i = 0; i < 4; i++) {
                    if (cajas[i].contains(p)) juego.seleccionar(i);
                }
                if (btnPista.contains(p)) juego.pedirPista();
                else if (btnSolucion.contains(p)) juego.verSolucion();
                else if (btnPausa.contains(p)) juego.alternarPausa();
                else if (btnConfirmar.contains(p)) juego.confirmar();
                break;

            case EXPLICANDO:
                if (btnSiguiente.contains(p)) juego.avanzarExplicacion();
                break;

            case PAUSA:
                if (btnContinuar.contains(p)) juego.alternarPausa();
                else if (btnAlMenu.contains(p)) juego.volverAlMenu();
                break;

            case VICTORIA:
            case DERROTA:
                if (btnFin[0].contains(p)) juego.jugarDeNuevo();
                else if (btnFin[1].contains(p)) juego.volverAlMenu();
                else if (btnFin[2].contains(p)) juego.verRecords(juego.getDificultad().ordinal());
                break;
        }
    }

    // ------------------------------------------------------------------
    // Dibujo general
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Estado est = juego.getEstado();
        if (est == Estado.EXPLORANDO || est == Estado.RESOLVIENDO || est == Estado.EXPLICANDO || est == Estado.PAUSA) {
            render3D.renderizar(g, ANCHO, ALTO, juego.getMapa(), juego.todasResueltas(),
                    est == Estado.EXPLORANDO && mostrarMinimapa);
            if (est != Estado.EXPLORANDO) {
                g.setColor(new Color(12, 14, 28, 215));
                g.fillRect(0, 0, ANCHO, ALTO);
            }
        } else {
            g.setPaint(new GradientPaint(0, 0, FONDO1, 0, ALTO, FONDO2));
            g.fillRect(0, 0, ANCHO, ALTO);
        }

        switch (est) {
            case MENU:        dibujarMenu(g); break;
            case TEMAS:       dibujarTemas(g); break;
            case RECORDS:     dibujarRecords(g); break;
            case EXPLORANDO:  dibujarHudExploracion(g); break;
            case RESOLVIENDO: dibujarProblema(g); break;
            case EXPLICANDO:  dibujarExplicacion(g); break;
            case PAUSA:       dibujarPausa(g); break;
            case VICTORIA:
            case DERROTA:     dibujarFin(g); break;
        }
    }

    // ------------------------------------------------------------------
    // Pantallas
    // ------------------------------------------------------------------

    private void dibujarMenu(Graphics2D g) {
        textoCentrado(g, "ESCAPE ROOM 2.5D", ANCHO / 2, 74, fTitulo, ORO);
        textoCentrado(g, "de Álgebra en el Aula", ANCHO / 2, 110, fGrande, TEXTO);

        textoCentrado(g, "Tu nombre", ANCHO / 2, 148, fPeq, TENUE);
        Rectangle caja = new Rectangle(300, 158, 300, 40);
        g.setColor(new Color(25, 28, 50));
        g.fillRoundRect(caja.x, caja.y, caja.width, caja.height, 14, 14);
        g.setColor(BORDE);
        g.drawRoundRect(caja.x, caja.y, caja.width, caja.height, 14, 14);

        String n = juego.getNombre();
        g.setFont(fNormal);
        FontMetrics fm = g.getFontMetrics();
        int ty = caja.y + (caja.height + fm.getAscent() - fm.getDescent()) / 2;
        if (n.isEmpty()) {
            texto(g, "Jugador", caja.x + 14, ty, fNormal, new Color(110, 115, 140));
        } else {
            texto(g, n, caja.x + 14, ty, fNormal, TEXTO);
        }
        if ((System.currentTimeMillis() / 500) % 2 == 0) {
            int cx = caja.x + 14 + (n.isEmpty() ? 0 : fm.stringWidth(n)) + 2;
            g.setColor(TEXTO);
            g.fillRect(cx, caja.y + 9, 2, caja.height - 18);
        }

        Dificultad[] ds = Dificultad.values();
        for (int i = 0; i < btnMenu.length; i++) {
            String t;
            if (i < 3) {
                t = ds[i].nombre + "  ·  " + tiempo(ds[i].tiempo) + "  ·  "
                        + ds[i].salas() + " pistas  ·  ×" + ds[i].multiplicador;
            } else if (i == 3) {
                t = "Elegir ejercicios (Toggle: " + juego.getCantidadTiposActivos()
                        + "/" + TipoProblema.values().length + " activos)";
            } else {
                t = "Ver récords";
            }
            boton(g, btnMenu[i], t, true, i == juego.getOpcionMenu());
        }

        textoCentrado(g, "Escribe tu nombre · ↑ ↓ y ENTER, o usa el ratón", ANCHO / 2, 560, fPeq, TENUE);
        textoCentrado(g, "En el aula: WASD mover · ← → o arrastrar ratón para girar · E interactuar", ANCHO / 2, 584, fPeq, TENUE);
    }

    private void dibujarTemas(Graphics2D g) {
        scrollTemas = limitarScroll(scrollTemas);

        textoCentrado(g, "CONFIGURAR EJERCICIOS", ANCHO / 2, 58, fTitulo, ORO);
        textoCentrado(g, "Activa o desactiva qué tipos de problemas pueden aparecer (desliza para ver todos)",
                ANCHO / 2, 92, fPeq, TENUE);

        // Marco del contenedor desplazable
        g.setColor(new Color(20, 23, 42, 185));
        g.fillRoundRect(areaTemas.x, areaTemas.y, areaTemas.width, areaTemas.height, 14, 14);
        g.setColor(BORDE);
        g.drawRoundRect(areaTemas.x, areaTemas.y, areaTemas.width, areaTemas.height, 14, 14);

        // Recorte para que las tarjetas no se salgan del área visible
        Shape clipAnterior = g.getClip();
        g.setClip(areaTemas.x + 2, areaTemas.y + 2, areaTemas.width - 4, areaTemas.height - 4);

        TipoProblema[] tipos = TipoProblema.values();
        for (int i = 0; i < tipos.length; i++) {
            Rectangle r = rectTema(i);
            if (r.y + r.height < areaTemas.y || r.y > areaTemas.y + areaTemas.height) continue;

            boolean activo = juego.isTipoActivo(tipos[i]);
            boolean sel = i == juego.getIndiceTema();
            boolean hover = areaTemas.contains(raton) && r.contains(raton);

            g.setColor(activo ? (hover ? new Color(54, 72, 115) : new Color(42, 54, 88))
                    : (hover ? new Color(42, 42, 60) : new Color(30, 32, 48)));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
            g.setColor(sel ? ORO : (activo ? (tipos[i].esAlgebra2 ? CIAN : VERDE) : new Color(75, 78, 100)));
            g.setStroke(new BasicStroke(sel ? 3 : 2));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);
            g.setStroke(new BasicStroke(1));

            texto(g, tipos[i].nombre, r.x + 14, r.y + 24, fNeg, activo ? TEXTO : TENUE);

            String subtitulo = (tipos[i].esAlgebra2 ? "[Álg. 2] " : "[Básica] ") + tipos[i].ejemplo;
            Color colSub = !activo ? new Color(110, 114, 135) : (tipos[i].esAlgebra2 ? CIAN : TENUE);
            texto(g, subtitulo, r.x + 14, r.y + 45, fPeq, colSub);

            // Interruptor visual Toggle ON / OFF
            int swX = r.x + r.width - 72;
            int swY = r.y + 15;
            int swW = 58;
            int swH = 28;
            g.setColor(activo ? VERDE : new Color(80, 84, 105));
            g.fillRoundRect(swX, swY, swW, swH, 28, 28);
            int knobX = activo ? (swX + swW - 24) : (swX + 4);
            g.setColor(Color.WHITE);
            g.fillOval(knobX, swY + 4, 20, 20);
        }

        g.setClip(clipAnterior);

        // Barra deslizadora (scrollbar) lateral derecha
        if (getMaxScrollTemas() > 0) {
            g.setColor(new Color(28, 32, 54));
            g.fillRoundRect(barraScroll.x, barraScroll.y, barraScroll.width, barraScroll.height, 12, 12);
            g.setColor(BORDE);
            g.drawRoundRect(barraScroll.x, barraScroll.y, barraScroll.width, barraScroll.height, 12, 12);

            Rectangle thumb = rectThumbScroll();
            boolean hoverThumb = thumb.contains(raton) || arrastrandoScroll;
            g.setColor(hoverThumb ? ORO : AZUL);
            g.fillRoundRect(thumb.x + 2, thumb.y + 2, thumb.width - 4, thumb.height - 4, 10, 10);
        }

        String m = juego.getMensaje();
        if (!m.isEmpty()) {
            textoCentrado(g, m, ANCHO / 2, 524, fNeg, ORO);
        } else {
            textoCentrado(g, "Rueda del ratón / barra lateral para deslizar · Activos: "
                    + juego.getCantidadTiposActivos() + "/" + tipos.length, ANCHO / 2, 524, fPeq, TENUE);
        }

        boton(g, btnActivarTodos, "Activar todos (A)", true, false);
        boton(g, btnVolverTemas, "Guardar y volver (ESC)", true, true);
    }

    private void dibujarHudExploracion(Graphics2D g) {
        dibujarBarraSuperior(g);

        int cx = ANCHO / 2;
        int cy = ALTO / 2;
        g.setColor(new Color(255, 255, 255, 190));
        g.drawLine(cx - 7, cy, cx + 7, cy);
        g.drawLine(cx, cy - 7, cx, cy + 7);

        List<Estacion> estaciones = juego.getMapa().getEstaciones();
        int panelW = 248;
        int panelX = ANCHO - panelW - 14;
        int panelY = 82;
        int panelH = 34 + estaciones.size() * 22;
        g.setColor(new Color(10, 12, 24, 185));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 12, 12);
        g.setColor(BORDE);
        g.drawRoundRect(panelX, panelY, panelW, panelH, 12, 12);
        texto(g, "LUGARES DEL AULA", panelX + 12, panelY + 21, fPeq, ORO);

        for (int i = 0; i < estaciones.size(); i++) {
            Estacion e = estaciones.get(i);
            int ey = panelY + 42 + i * 22;
            String icono;
            Color col;
            if (e.esSalida) {
                icono = juego.todasResueltas() ? "[LIBRE] " : "[LOCK] ";
                col = juego.todasResueltas() ? VERDE : ROJO;
            } else if (e.resuelta) {
                icono = "[OK] ";
                col = VERDE;
            } else {
                icono = "[ ? ] ";
                col = TEXTO;
            }
            texto(g, icono + e.nombre, panelX + 12, ey, fPeq, col);
        }

        String msg = juego.getMensaje();
        if (!msg.isEmpty()) {
            g.setColor(new Color(12, 15, 28, 200));
            g.fillRoundRect(160, 452, 580, 38, 14, 14);
            textoCentrado(g, msg, ANCHO / 2, 476, fNeg, ORO);
        }

        Estacion cerca = juego.getEstacionCercana();
        if (cerca != null) {
            Rectangle prompt = new Rectangle(230, 505, 440, 44);
            Color bordePrompt = cerca.esSalida ? (juego.todasResueltas() ? VERDE : ROJO) : ORO;
            g.setColor(new Color(18, 22, 40, 225));
            g.fillRoundRect(prompt.x, prompt.y, prompt.width, prompt.height, 16, 16);
            g.setColor(bordePrompt);
            g.setStroke(new BasicStroke(2.5f));
            g.drawRoundRect(prompt.x, prompt.y, prompt.width, prompt.height, 16, 16);
            g.setStroke(new BasicStroke(1));

            String txt = cerca.esSalida
                    ? (juego.todasResueltas() ? "[E] ¡ESCAPAR POR LA PUERTA!" : "[E] Probar puerta (cerrada)")
                    : "[E] Examinar: " + cerca.nombre;
            textoEnCaja(g, txt, prompt, fBoton, Color.WHITE);
        }

        g.setColor(new Color(10, 12, 24, 215));
        g.fillRect(0, ALTO - 34, ANCHO, 34);
        textoCentrado(g, "[WASD] Mover   [←/→ o arrastrar] Girar   [SHIFT] Correr   [E] Interactuar   [M] Mapa   [P] Pausa",
                ANCHO / 2, ALTO - 12, fPeq, TENUE);
    }

    private void dibujarRecords(Graphics2D g) {
        textoCentrado(g, "RÉCORDS", ANCHO / 2, 70, fTitulo, ORO);

        Dificultad[] ds = Dificultad.values();
        for (int i = 0; i < 3; i++) {
            boton(g, tabs[i], ds[i].nombre, true, i == juego.getPestana());
        }

        int y = 188;
        texto(g, "#", 80, y, fNeg, TENUE);
        texto(g, "Nombre", 120, y, fNeg, TENUE);
        texto(g, "Puntaje", 340, y, fNeg, TENUE);
        texto(g, "Pistas", 450, y, fNeg, TENUE);
        texto(g, "Resultado", 540, y, fNeg, TENUE);
        texto(g, "Fecha", 710, y, fNeg, TENUE);
        g.setColor(BORDE);
        g.drawLine(60, y + 10, 840, y + 10);

        List<Puntuacion> lista = juego.getRecordsMostrados();
        if (lista.isEmpty()) {
            textoCentrado(g, "Aún no hay partidas guardadas en esta dificultad.", ANCHO / 2, 320, fNormal, TENUE);
        }
        for (int i = 0; i < lista.size(); i++) {
            Puntuacion p = lista.get(i);
            int ry = 222 + i * 30;
            Color c = i == 0 ? ORO : TEXTO;
            texto(g, String.valueOf(i + 1), 80, ry, fNormal, c);
            texto(g, p.nombre, 120, ry, fNormal, c);
            texto(g, String.valueOf(p.puntaje), 340, ry, fNormal, c);
            texto(g, p.salas + "/" + p.totalSalas, 450, ry, fNormal, c);
            texto(g, p.victoria ? "Escapó (" + tiempo(p.tiempoRestante) + ")" : "Atrapado", 540, ry, fNormal, c);
            texto(g, p.fecha, 710, ry, fPeq, c);
        }

        textoCentrado(g, "Guardado en " + nombreArchivoRecords() + "  ·  ← → cambiar pestaña",
                ANCHO / 2, 550, fPeq, TENUE);
        boton(g, btnVolver, "Volver (ESC)", true, false);
    }

    private void dibujarBarraSuperior(Graphics2D g) {
        Dificultad d = juego.getDificultad();
        double t = juego.getTiempoRestante();
        boolean urgente = t <= 30;

        g.setColor(new Color(10, 12, 24, 225));
        g.fillRect(0, 0, ANCHO, 70);

        texto(g, d.nombre + "  ·  Resueltas " + juego.getSala() + "/" + juego.getTotalSalas(),
                30, 38, fNeg, TEXTO);
        textoCentrado(g, tiempo(t), ANCHO / 2, 44, fGrande, urgente ? ROJO : TEXTO);
        textoDerecha(g, "Penalizaciones: " + tiempo(juego.getTiempoPerdido()),
                870, 38, fPeq, TENUE);

        g.setColor(new Color(50, 54, 80));
        g.fillRect(0, 64, ANCHO, 6);
        g.setColor(urgente ? ROJO : AZUL);
        g.fillRect(0, 64, (int) (ANCHO * t / d.tiempo), 6);
    }

    private void dibujarProblema(Graphics2D g) {
        Problema p = juego.getProblema();
        Dificultad d = juego.getDificultad();
        dibujarBarraSuperior(g);

        Estacion est = juego.getEstacionActual();
        String titulo = est != null ? est.nombre : p.titulo;
        texto(g, titulo, 60, 112, fGrande, ORO);
        parrafo(g, p.enunciado, 60, 148, 780, fNormal, TEXTO);

        Rectangle cajaEc = new Rectangle(60, 215, 780, 76);
        g.setColor(new Color(25, 28, 50));
        g.fillRoundRect(cajaEc.x, cajaEc.y, cajaEc.width, cajaEc.height, 20, 20);
        g.setColor(BORDE);
        g.drawRoundRect(cajaEc.x, cajaEc.y, cajaEc.width, cajaEc.height, 20, 20);
        textoEnCajaAjustado(g, p.ecuacion, cajaEc, fEcuacion, 14, new Color(190, 230, 255));

        String m = juego.getMensaje();
        if (!m.isEmpty()) textoCentrado(g, m, ANCHO / 2, 338, fNeg, ORO);

        for (int i = 0; i < 4; i++) {
            Rectangle r = cajas[i];
            boolean desc = juego.isDescartada(i);
            boolean sel = juego.getSeleccion() == i;
            boolean hover = !desc && r.contains(raton);

            g.setColor(desc ? new Color(35, 36, 50)
                    : sel ? new Color(70, 95, 170)
                    : hover ? new Color(55, 62, 100) : PANEL);
            g.fillRoundRect(r.x, r.y, r.width, r.height, 18, 18);
            g.setColor(desc ? new Color(70, 70, 90) : sel ? ORO : BORDE);
            g.setStroke(new BasicStroke(sel ? 3 : 2));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 18, 18);
            g.setStroke(new BasicStroke(1));

            String t = (i + 1) + ")  " + p.opciones[i];
            Color col = desc ? new Color(110, 110, 130) : TEXTO;
            Font fuenteUsada = textoEnCajaAjustado(g, t, r, fOpcion, 12, col);
            if (desc) {
                int w = g.getFontMetrics(fuenteUsada).stringWidth(t);
                g.setColor(col);
                g.drawLine(r.x + r.width / 2 - w / 2, r.y + r.height / 2,
                        r.x + r.width / 2 + w / 2, r.y + r.height / 2);
            }
        }

        boton(g, btnPista, "Pista (H)  −" + d.penPista + " s", juego.puedePedirPista(), false);
        boton(g, btnSolucion, "Solución (S)  −" + d.penSolucion + " s", true, false);
        boton(g, btnPausa, "Pausa (P)", true, false);
        boton(g, btnConfirmar, "Confirmar (ENTER)", true, true);
    }

    private void dibujarExplicacion(Graphics2D g) {
        Problema p = juego.getProblema();
        dibujarBarraSuperior(g);

        boolean ayuda = juego.isResueltaConAyuda();
        texto(g, ayuda ? "Solución revelada" : "¡Correcto!", 60, 112, fGrande, ayuda ? ORO : VERDE);
        textoAjustado(g, "Problema: " + p.ecuacion, 60, 148, 780, fNormal, 13, TENUE);
        textoAjustado(g, "Respuesta correcta: " + p.opciones[p.correcta], 60, 178, 780, fNeg, 13, VERDE);
        g.setColor(BORDE);
        g.drawLine(60, 195, 840, 195);

        boolean compacto = p.pasos.length >= 8;
        Font fTexto = compacto ? new Font("SansSerif", Font.PLAIN, 14) : fPaso;
        Font fFlecha = compacto ? new Font("SansSerif", Font.BOLD, 14) : fNeg;
        int espacio = compacto ? 2 : 5;

        int y = 216;
        for (int i = 0; i < juego.getPasoVisible(); i++) {
            String s = p.pasos[i];
            if (s.startsWith("→")) {
                y = parrafo(g, s, 85, y, 755, fFlecha, ORO);
            } else {
                y = parrafo(g, s, 60, y, 780, fTexto, TEXTO);
            }
            y += espacio;
        }

        textoCentrado(g, "Paso " + juego.getPasoVisible() + " de " + p.pasos.length
                + "  ·  el tiempo está detenido", ANCHO / 2, 553, fPeq, TENUE);

        String txt;
        if (juego.getPasoVisible() < p.pasos.length) txt = "Siguiente paso (ENTER)";
        else if (juego.esUltimaSala()) txt = "Volver al aula e ir a la salida (ENTER)";
        else txt = "Volver al aula (ENTER)";
        boton(g, btnSiguiente, txt, true, true);
    }

    private void dibujarPausa(Graphics2D g) {
        textoCentrado(g, "PAUSA", ANCHO / 2, 170, fTitulo, ORO);
        textoCentrado(g, "El tiempo está detenido.", ANCHO / 2, 220, fNormal, TEXTO);
        boton(g, btnContinuar, "Continuar (P)", true, true);
        boton(g, btnAlMenu, "Salir al menú (M)", true, false);
        textoCentrado(g, "Si sales al menú, esta partida no se guardará.", ANCHO / 2, 445, fPeq, ROJO);
    }

    private void dibujarFin(Graphics2D g) {
        boolean ok = juego.getEstado() == Estado.VICTORIA;
        textoCentrado(g, ok ? "¡ESCAPASTE DEL AULA!" : "TIEMPO AGOTADO", ANCHO / 2, 100, fTitulo, ok ? VERDE : ROJO);
        textoCentrado(g, juego.getNombreEfectivo() + "  ·  " + juego.getDificultad().nombre,
                ANCHO / 2, 145, fGrande, TEXTO);

        String[] filas = {
                "Pistas resueltas: " + juego.getSala() + " / " + juego.getTotalSalas(),
                "Respuestas correctas: " + juego.getAciertos() + "      Errores: " + juego.getErrores(),
                "Pistas usadas: " + juego.getPistas() + "      Soluciones vistas: " + juego.getSoluciones(),
                "Tiempo perdido por penalizaciones: " + tiempo(juego.getTiempoPerdido()),
                ok ? "Tiempo sobrante: " + tiempo(juego.getTiempoRestante()) + "  (1 punto por segundo)"
                        : "Te quedaste sin tiempo antes de escapar"
        };
        for (int i = 0; i < filas.length; i++) {
            textoCentrado(g, filas[i], ANCHO / 2, 210 + i * 34, fNormal, TEXTO);
        }

        textoCentrado(g, "PUNTAJE FINAL: " + juego.getPuntaje(), ANCHO / 2, 440, fTitulo, ORO);
        textoCentrado(g, "(multiplicador de dificultad ×" + juego.getDificultad().multiplicador + ")",
                ANCHO / 2, 472, fPeq, TENUE);
        textoCentrado(g, "Resultado guardado en " + nombreArchivoRecords(), ANCHO / 2, 508, fPeq, TENUE);

        boton(g, btnFin[0], "Jugar de nuevo (R)", true, true);
        boton(g, btnFin[1], "Menú (M)", true, false);
        boton(g, btnFin[2], "Ver récords (V)", true, false);
    }

    // ------------------------------------------------------------------
    // Utilidades de dibujo
    // ------------------------------------------------------------------

    private void boton(Graphics2D g, Rectangle r, String texto, boolean activo, boolean resaltado) {
        boolean hover = activo && r.contains(raton);
        g.setColor(!activo ? new Color(50, 52, 70) : hover ? new Color(75, 90, 150) : PANEL);
        g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setColor(!activo ? new Color(80, 80, 100) : resaltado ? ORO : BORDE);
        g.setStroke(new BasicStroke(resaltado ? 3 : 2));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setStroke(new BasicStroke(1));
        textoEnCajaAjustado(g, texto, r, fBoton, 12, activo ? TEXTO : new Color(120, 120, 140));
    }

    private void texto(Graphics2D g, String s, int x, int y, Font f, Color c) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    private void textoAjustado(Graphics2D g, String s, int x, int y, int maxAncho, Font base, int minTam, Color c) {
        Font f = ajustarFuente(g, s, base, minTam, maxAncho);
        texto(g, s, x, y, f, c);
    }

    private void textoCentrado(Graphics2D g, String s, int cx, int y, Font f, Color c) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    private void textoDerecha(Graphics2D g, String s, int xDerecha, int y, Font f, Color c) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, xDerecha - g.getFontMetrics().stringWidth(s), y);
    }

    private void textoEnCaja(Graphics2D g, String s, Rectangle r, Font f, Color c) {
        g.setFont(f);
        g.setColor(c);
        FontMetrics fm = g.getFontMetrics();
        int x = r.x + (r.width - fm.stringWidth(s)) / 2;
        int y = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(s, x, y);
    }

    private Font textoEnCajaAjustado(Graphics2D g, String s, Rectangle r, Font base, int minTam, Color c) {
        Font f = ajustarFuente(g, s, base, minTam, r.width - 24);
        textoEnCaja(g, s, r, f, c);
        return f;
    }

    private Font ajustarFuente(Graphics2D g, String s, Font base, int minTam, int maxAncho) {
        Font f = base;
        int tam = base.getSize();
        while (tam > minTam && g.getFontMetrics(f).stringWidth(s) > maxAncho) {
            tam--;
            f = base.deriveFont((float) tam);
        }
        return f;
    }

    private int parrafo(Graphics2D g, String s, int x, int y, int ancho, Font f, Color c) {
        g.setFont(f);
        g.setColor(c);
        FontMetrics fm = g.getFontMetrics();
        StringBuilder linea = new StringBuilder();
        for (String palabra : s.split(" ")) {
            String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (fm.stringWidth(prueba) > ancho && linea.length() > 0) {
                g.drawString(linea.toString(), x, y);
                y += fm.getHeight();
                linea = new StringBuilder(palabra);
            } else {
                linea = new StringBuilder(prueba);
            }
        }
        if (linea.length() > 0) {
            g.drawString(linea.toString(), x, y);
            y += fm.getHeight();
        }
        return y;
    }

    private String tiempo(double segundos) {
        int t = (int) Math.ceil(Math.max(0, segundos));
        return (t / 60) + ":" + String.format("%02d", t % 60);
    }
}