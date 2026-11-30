package app;


import modelo.*;
import vista.*;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Juego juego = new Juego();
        SwingUtilities.invokeLater(() -> new VentanaJuego(juego));
    }
}
