package sparkX.gui;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import sparkX.data.MarketplaceData;

/** Shared application menus used by both participant dashboards. */
final class SparkXMenuBar {
    private SparkXMenuBar() { }

    static JMenuBar create(JFrame owner, MarketplaceData data) {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save Data");
        save.addActionListener(event -> {
            try {
                data.saveUsers();
                JOptionPane.showMessageDialog(owner, "SparkX data saved successfully.");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(owner, exception.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JMenuItem home = new JMenuItem("Return to Home");
        home.addActionListener(event -> {
            new WelcomeScreen(data);
            owner.dispose();
        });
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(event -> owner.dispose());
        file.add(save);
        file.addSeparator();
        file.add(home);
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem activity = new JMenuItem("View Activity Log");
        activity.addActionListener(event -> {
            StringBuilder content = new StringBuilder();
            for (String entry : data.getActivityLog()) {
                content.append(entry).append('\n');
            }
            JTextArea area = new JTextArea(content.toString(), 18, 65);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(owner, new javax.swing.JScrollPane(area),
                "SparkX Activity Log", JOptionPane.INFORMATION_MESSAGE);
        });
        JMenuItem about = new JMenuItem("About SparkX");
        about.addActionListener(event -> JOptionPane.showMessageDialog(owner,
            "SparkX is a peer-to-peer energy trading marketplace.\n"
            + "Buyers and sellers are marketplace participants.",
            "About SparkX", JOptionPane.INFORMATION_MESSAGE));
        help.add(activity);
        help.add(about);

        bar.add(file);
        bar.add(help);
        return bar;
    }
}
