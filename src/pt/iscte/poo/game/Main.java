package pt.iscte.poo.game;

import javax.swing.SwingUtilities;

import pt.iscte.poo.gui.ImageGUI;

public class Main {

    //abre a janela na thread do Swing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ImageGUI gui = ImageGUI.getInstance();
            gui.setName("Box is Magic");
            GameEngine.getInstance().start();
            gui.go();
        });
    }
}
