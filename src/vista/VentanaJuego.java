package proyecto_de_algebra.vista;

import proyecto_de_algebra.modelo.*;

import javax.swing.JFrame;

public class VentanaJuego extends JFrame {

    public VentanaJuego(Juego juego) {
        super("Escapa de Álgebra");
        PanelJuego panel = new PanelJuego(juego);
        add(panel);
        pack();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
        panel.requestFocusInWindow();
    }
}