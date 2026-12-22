package graflab;

import graflab.ui.MainFrame;

import javax.swing.*;

/**
 * Dastur kirish nuqtasi.
 * Mavzu: Barcha juftliklar orasidagi bog'lanish darajasini aniqlash va graf markaziyligini hisoblash algoritmlari.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // standart ko'rinish qoladi
            }
            MainFrame f = new MainFrame(args.length > 0 ? args[0] : "social");
            f.setExtendedState(JFrame.MAXIMIZED_BOTH);
            f.setVisible(true);
        });
    }
}
