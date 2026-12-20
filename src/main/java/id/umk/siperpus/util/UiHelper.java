package id.umk.siperpus.util;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/** Class bantu untuk menyusun form dan model tabel Swing supaya kode form tidak berulang. */
public class UiHelper {
    private UiHelper() {
    }

    /** Membuat panel berisi pasangan label dan komponen input, satu pasangan per baris. */
    public static JPanel panelForm(JLabel[] label, JComponent[] input) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < label.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            panel.add(label[i], c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(input[i], c);
        }
        return panel;
    }

    /** Model tabel yang selnya tidak bisa diedit langsung. */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
    }
}
