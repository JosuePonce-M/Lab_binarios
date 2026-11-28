package Main;

import editor.ui.VentanaPrincipal;

import javax.swing.UIManager;

public class main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo aplicar el Look & Feel del sistema");
        }
        VentanaPrincipal ventana = new VentanaPrincipal();
        ventana.setVisible(true);
    }
}