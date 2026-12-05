package sparkX.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Shared visual styling for SparkX Swing screens.
 * This class changes presentation only; it does not contain application logic.
 */
final class SparkXTheme {

    static final Color BACKGROUND = new Color(16, 28, 41);
    static final Color PANEL = new Color(23, 43, 56);
    static final Color PANEL_LIGHT = new Color(31, 56, 70);
    static final Color GREEN = new Color(0, 201, 141);
    static final Color TEAL = new Color(53, 184, 197);
    static final Color TEXT = new Color(234, 241, 245);
    static final Color MUTED = new Color(166, 184, 194);
    static final Color BORDER = new Color(65, 91, 104);

    private SparkXTheme() {
    }


    /**
     * Maximizes the frame after its native window has been created.
     * Applying the usable desktop bounds here avoids an early maximize
     * request being ignored by the Windows window manager.
     */
    static void maximize(JFrame frame) {
        SwingUtilities.invokeLater(() -> {
            frame.setResizable(true);
            Rectangle usableBounds = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
            frame.setBounds(usableBounds);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.validate();
            frame.repaint();
        });
    }

    static void apply(JFrame frame) {

        frame.getContentPane().setBackground(BACKGROUND);

        Dimension requested = frame.getSize();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        int width = Math.min(requested.width, Math.max(900, screen.width - 60));
        int height = Math.min(requested.height, Math.max(620, screen.height - 80));

        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);

        SwingUtilities.updateComponentTreeUI(frame);
        styleContainer(frame.getContentPane());

        frame.revalidate();
        frame.repaint();
    }

    private static void styleContainer(Container parent) {

        for (Component component : parent.getComponents()) {

            if (component instanceof JButton) {
                styleButton((JButton) component);
            }

            if (component instanceof JTextField) {
                styleTextField((JTextField) component);
            }

            if (component instanceof JTextArea) {
                JTextArea area = (JTextArea) component;
                area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                area.setBackground(BACKGROUND);
                area.setForeground(TEXT);
                area.setCaretColor(TEAL);
                area.setSelectionColor(new Color(35, 125, 139));
                area.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    new EmptyBorder(9, 11, 9, 11)
                ));
            }

            if (component instanceof JComboBox<?>) {
                JComboBox<?> combo = (JComboBox<?>) component;
                combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                combo.setBackground(PANEL_LIGHT);
                combo.setForeground(TEXT);
                combo.setFocusable(false);
            }

            if (component instanceof JTable) {
                styleTable((JTable) component);
            }

            if (component instanceof JTabbedPane) {
                JTabbedPane tabs = (JTabbedPane) component;
                tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
                tabs.setBackground(PANEL);
                tabs.setForeground(TEXT);
                tabs.setFocusable(false);
            }

            if (component instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) component;
                scroll.setBorder(BorderFactory.createLineBorder(BORDER));
                scroll.getViewport().setBackground(PANEL);
            }

            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                Font old = label.getFont();
                if (old != null) {
                    label.setFont(new Font(
                        "Segoe UI",
                        old.isBold() ? Font.BOLD : Font.PLAIN,
                        Math.max(12, old.getSize())
                    ));
                }
            }

            if (component instanceof JPanel) {
                JPanel panel = (JPanel) component;
                Color c = panel.getBackground();

                // Preserve transparent panels and special painted panels.
                if (panel.isOpaque() && c != null) {
                    if (isDarkBackground(c)) {
                        panel.setBackground(BACKGROUND);
                    } else if (isOldPanel(c) || isPanelTone(c)) {
                        panel.setBackground(PANEL);
                    }
                }
            }

            if (component instanceof Container) {
                styleContainer((Container) component);
            }
        }
    }

    private static boolean isDarkBackground(Color color) {
        return color.getRed() <= 20
            && color.getGreen() <= 35
            && color.getBlue() <= 48;
    }

    private static boolean isOldPanel(Color color) {
        return color.getRed() <= 35
            && color.getGreen() <= 55
            && color.getBlue() <= 70;
    }

    private static boolean isPanelTone(Color color) {
        return color.getRed() < 55
            && color.getGreen() < 80
            && color.getBlue() < 100;
    }

    private static void styleButton(JButton button) {

        Color base = button.getBackground();

        if (base == null || isDarkBackground(base) || isOldPanel(base)) {
            base = PANEL_LIGHT;
        } else if (base.getGreen() > base.getRed() * 1.25) {
            base = GREEN;
        } else if (base.getBlue() > base.getRed() * 1.25) {
            base = TEAL;
        }

        button.setBackground(base);
        button.setForeground(TEXT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(11, 19, 13, 19));

        button.putClientProperty("sparkx.baseColor", base);
        button.putClientProperty("sparkx.hovered", Boolean.FALSE);
        button.putClientProperty("sparkx.pressed", Boolean.FALSE);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.putClientProperty("sparkx.hovered", Boolean.TRUE);
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.putClientProperty("sparkx.hovered", Boolean.FALSE);
                button.putClientProperty("sparkx.pressed", Boolean.FALSE);
                button.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.putClientProperty("sparkx.pressed", Boolean.TRUE);
                button.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                button.putClientProperty("sparkx.pressed", Boolean.FALSE);
                button.repaint();
            }
        });

        button.setUI(new BasicButtonUI() {
            @Override
            public void update(Graphics graphics, JComponent component) {
                paint(graphics, component);
            }

            @Override
            public void paint(Graphics graphics, JComponent component) {

                JButton current = (JButton) component;
                Graphics2D g2 = (Graphics2D) graphics.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int inset = 3;
                boolean pressed = Boolean.TRUE.equals(
                    current.getClientProperty("sparkx.pressed")
                );
                boolean hovered = Boolean.TRUE.equals(
                    current.getClientProperty("sparkx.hovered")
                );

                Color fill = (Color) current.getClientProperty("sparkx.baseColor");

                if (current.isEnabled() && hovered) {
                    fill = fill.brighter();
                }

                if (!current.isEnabled()) {
                    fill = new Color(67, 83, 92);
                }

                int y = pressed ? 2 : 0;

                g2.setColor(new Color(0, 0, 0, 75));
                g2.fillRoundRect(
                    inset, 5, current.getWidth() - inset * 2,
                    current.getHeight() - 7, 20, 20
                );

                g2.setColor(fill);
                g2.fillRoundRect(
                    inset, y, current.getWidth() - inset * 2,
                    current.getHeight() - 7, 20, 20
                );

                g2.dispose();

                super.paint(graphics, component);
            }
        });
    }

    private static void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(BACKGROUND);
        field.setForeground(TEXT);
        field.setCaretColor(TEAL);
        field.setSelectionColor(new Color(35, 125, 139));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    private static void styleTable(JTable table) {

        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(PANEL);
        table.setSelectionBackground(new Color(35, 125, 139));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER);
        table.setRowHeight(Math.max(table.getRowHeight(), 30));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(new Font("Segoe UI", Font.BOLD, 13));
            header.setBackground(PANEL_LIGHT);
            header.setForeground(TEXT);
            header.setPreferredSize(
                new Dimension(header.getPreferredSize().width, 36)
            );
            header.setReorderingAllowed(false);
        }
    }
}
