package id.umk.siperpus;

import id.umk.siperpus.view.LoginForm;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik awal aplikasi SIPerpus: membuka form login. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // jika gagal, Swing memakai tampilan bawaan
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
