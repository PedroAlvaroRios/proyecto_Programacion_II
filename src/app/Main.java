package proyecto_de_algebra.app;


import proyecto_de_algebra.modelo.*;
import proyecto_de_algebra.vista.*;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Juego juego = new Juego();
        SwingUtilities.invokeLater(() -> new VentanaJuego(juego));
    }
}
