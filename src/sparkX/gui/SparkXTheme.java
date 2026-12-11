
package sparkX.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Central visual theme system for SparkX.
 *
 * Supports:
 * - Renewable Future dark theme
 * - Renewable Future light theme
 * - Runtime theme switching
 * - Shared Swing component styling
 *
 * This class controls presentation only.
 * It does not contain marketplace or application logic.
 */
final class SparkXTheme {

    // =========================================================
    // THEME TYPES
    // =========================================================

    enum Theme {
        DARK,
        LIGHT
    }

    private static Theme currentTheme = Theme.DARK;

    private SparkXTheme() {
    }

    // =========================================================
    // DARK THEME PALETTE — FOREST GRAPHITE
    // =========================================================

    private static final Color DARK_BACKGROUND =
            new Color(11, 18, 16);

    private static final Color DARK_SIDEBAR =
            new Color(17, 28, 24);

    private static final Color DARK_PANEL =
            new Color(23, 37, 31);

    private static final Color DARK_PANEL_LIGHT =
            new Color(32, 53, 43);

    private static final Color DARK_BORDER =
            new Color(44, 64, 53);

    private static final Color DARK_TEXT =
            new Color(240, 245, 241);

    private static final Color DARK_MUTED =
            new Color(165, 183, 170);

    private static final Color DARK_GREEN =
            new Color(57, 217, 138);

    private static final Color DARK_LIME =
            new Color(163, 230, 53);

    private static final Color DARK_SECONDARY_GREEN =
            new Color(22, 163, 106);

    private static final Color DARK_SELECTION =
            new Color(32, 75, 55);

    private static final Color DARK_INPUT =
            new Color(17, 28, 24);

    private static final Color DARK_BUTTON_TEXT =
            new Color(11, 25, 18);

    // =========================================================
    // LIGHT THEME PALETTE — CLEAN CANOPY
    // =========================================================

    private static final Color LIGHT_BACKGROUND =
            new Color(244, 247, 244);

    private static final Color LIGHT_SIDEBAR =
            Color.WHITE;

    private static final Color LIGHT_PANEL =
            Color.WHITE;

    private static final Color LIGHT_PANEL_LIGHT =
            new Color(237, 243, 237);

    private static final Color LIGHT_BORDER =
            new Color(220, 230, 221);

    private static final Color LIGHT_TEXT =
            new Color(23, 39, 30);

    private static final Color LIGHT_MUTED =
            new Color(104, 121, 110);

    private static final Color LIGHT_GREEN =
            new Color(18, 134, 83);

    private static final Color LIGHT_LIME =
            new Color(101, 163, 13);

    private static final Color LIGHT_SECONDARY_GREEN =
            new Color(8, 116, 73);

    private static final Color LIGHT_SELECTION =
            new Color(218, 241, 226);

    private static final Color LIGHT_INPUT =
            Color.WHITE;

    private static final Color LIGHT_BUTTON_TEXT =
            Color.WHITE;

    // =========================================================
    // BACKWARD-COMPATIBLE COLOR CONSTANTS
    //
    // These retain the original names so existing classes
    // referencing SparkXTheme.BACKGROUND, GREEN, etc. compile.
    //
    // They represent the dark palette.
    // New code should use the active palette methods below.
    // =========================================================

    static final Color BACKGROUND = DARK_BACKGROUND;
    static final Color PANEL = DARK_PANEL;
    static final Color PANEL_LIGHT = DARK_PANEL_LIGHT;
    static final Color GREEN = DARK_GREEN;
    static final Color TEAL = DARK_GREEN;
    static final Color TEXT = DARK_TEXT;
    static final Color MUTED = DARK_MUTED;
    static final Color BORDER = DARK_BORDER;

    // =========================================================
    // ACTIVE PALETTE ACCESSORS
    // =========================================================

    static Theme getTheme() {
        return currentTheme;
    }

    static boolean isDark() {
        return currentTheme == Theme.DARK;
    }

    static Color background() {
        return isDark() ? DARK_BACKGROUND : LIGHT_BACKGROUND;
    }

    static Color sidebar() {
        return isDark() ? DARK_SIDEBAR : LIGHT_SIDEBAR;
    }

    static Color panel() {
        return isDark() ? DARK_PANEL : LIGHT_PANEL;
    }

    static Color panelLight() {
        return isDark() ? DARK_PANEL_LIGHT : LIGHT_PANEL_LIGHT;
    }

    static Color border() {
        return isDark() ? DARK_BORDER : LIGHT_BORDER;
    }

    static Color text() {
        return isDark() ? DARK_TEXT : LIGHT_TEXT;
    }

    static Color muted() {
        return isDark() ? DARK_MUTED : LIGHT_MUTED;
    }

    static Color green() {
        return isDark() ? DARK_GREEN : LIGHT_GREEN;
    }

    static Color lime() {
        return isDark() ? DARK_LIME : LIGHT_LIME;
    }

    static Color secondaryGreen() {
        return isDark()
                ? DARK_SECONDARY_GREEN
                : LIGHT_SECONDARY_GREEN;
    }

    static Color selection() {
        return isDark() ? DARK_SELECTION : LIGHT_SELECTION;
    }

    static Color input() {
        return isDark() ? DARK_INPUT : LIGHT_INPUT;
    }

    static Color buttonText() {
        return isDark() ? DARK_BUTTON_TEXT : LIGHT_BUTTON_TEXT;
    }

    // =========================================================
    // THEME MANAGEMENT
    // =========================================================

    /**
     * Changes the active theme.
     */
    static void setTheme(Theme theme) {

        if (theme == null) {
            return;
        }

        currentTheme = theme;
    }

    /**
     * Toggles between dark and light themes.
     */
    static void toggleTheme() {

        currentTheme = isDark()
                ? Theme.LIGHT
                : Theme.DARK;
    }

    /**
     * Changes the theme and immediately refreshes a frame.
     */
    static void setTheme(Theme theme, JFrame frame) {

        if (theme == null) {
            return;
        }

        currentTheme = theme;

        if (frame != null) {
            applyTheme(frame);
        }
    }

    /**
     * Toggles the theme and refreshes the supplied frame.
     */
    static void toggleTheme(JFrame frame) {

        toggleTheme();

        if (frame != null) {
            applyTheme(frame);
        }
    }

    /**
     * Applies the current palette to an existing frame.
     *
     * Call this after changing the theme.
     */
    static void applyTheme(JFrame frame) {

        if (frame == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {

            frame.getContentPane().setBackground(background());

            styleContainer(frame.getContentPane());

            frame.revalidate();
            frame.repaint();
        });
    }

    // =========================================================
    // FRAME INITIALIZATION
    // =========================================================

    /**
     * Maximizes the frame after its native window is created.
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

    /**
     * Initializes a frame using the active theme.
     */
    static void apply(JFrame frame) {

        if (frame == null) {
            return;
        }

        frame.getContentPane().setBackground(background());

        Dimension requested = frame.getSize();

        Dimension screen =
                Toolkit.getDefaultToolkit().getScreenSize();

        int width = Math.min(
                requested.width,
                Math.max(900, screen.width - 60)
        );

        int height = Math.min(
                requested.height,
                Math.max(620, screen.height - 80)
        );

        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);

        styleContainer(frame.getContentPane());

        frame.revalidate();
        frame.repaint();
    }

    // =========================================================
    // RECURSIVE COMPONENT STYLING
    // =========================================================

    private static void styleContainer(Container parent) {

        for (Component component : parent.getComponents()) {

            if (component instanceof JButton) {
                styleButton((JButton) component);
            }

            else if (component instanceof JTextField) {
                styleTextField((JTextField) component);
            }

            else if (component instanceof JTextArea) {
                styleTextArea((JTextArea) component);
            }

            else if (component instanceof JComboBox<?>) {
                styleComboBox((JComboBox<?>) component);
            }

            else if (component instanceof JTable) {
                styleTable((JTable) component);
            }

            else if (component instanceof JTabbedPane) {
                styleTabbedPane((JTabbedPane) component);
            }

            else if (component instanceof JScrollPane) {
                styleScrollPane((JScrollPane) component);
            }

            else if (component instanceof JLabel) {
                styleLabel((JLabel) component);
            }

            else if (component instanceof JPanel) {
                stylePanel((JPanel) component);
            }

            if (component instanceof Container) {
                styleContainer((Container) component);
            }
        }
    }

    // =========================================================
    // PANEL STYLING
    // =========================================================

    private static void stylePanel(JPanel panel) {

        if (!panel.isOpaque()) {
            return;
        }

        Color old = panel.getBackground();

        if (old == null) {
            panel.setBackground(panel());
            return;
        }

        /*
         * Convert the previous SparkX palette to the new palette.
         * This helps existing screens transition without requiring
         * every old panel color to be manually replaced immediately.
         */

        if (old.equals(new Color(16, 28, 41))
                || old.equals(DARK_BACKGROUND)) {

            panel.setBackground(background());
        }

        else if (old.equals(new Color(23, 43, 56))
                || old.equals(DARK_PANEL)) {

            panel.setBackground(panel());
        }

        else if (old.equals(new Color(31, 56, 70))
                || old.equals(DARK_PANEL_LIGHT)) {

            panel.setBackground(panelLight());
        }

        else if (old.equals(new Color(0, 201, 141))
                || old.equals(new Color(53, 184, 197))) {

            panel.setBackground(green());
        }
    }

    // =========================================================
    // LABEL STYLING
    // =========================================================

    private static void styleLabel(JLabel label) {

        Font old = label.getFont();

        if (old == null) {
            label.setFont(new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    14
            ));

            return;
        }

        label.setFont(new Font(
                "Segoe UI",
                old.isBold() ? Font.BOLD : Font.PLAIN,
                Math.max(12, old.getSize())
        ));

        /*
         * Existing label foreground colors are preserved.
         * This prevents status labels and specially colored
         * headings from losing their semantic colors.
         */
    }

    // =========================================================
    // BUTTON STYLING
    // =========================================================

    private static void styleButton(JButton button) {

        Object existingRole =
                button.getClientProperty("sparkx.buttonRole");

        boolean primary;

        if (existingRole == null) {

            Color original = button.getBackground();

            primary = original != null
                    && original.getGreen() > original.getRed() * 1.20
                    && original.getGreen() > original.getBlue() * 0.85;

            button.putClientProperty(
                    "sparkx.buttonRole",
                    primary ? "primary" : "secondary"
            );

        } else {
            primary = "primary".equals(existingRole);
        }

        Color base = primary
                ? green()
                : panelLight();

        button.putClientProperty(
                "sparkx.baseColor",
                base
        );

        button.setBackground(base);

        button.setForeground(
                primary ? buttonText() : text()
        );

        button.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                13
        ));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setBorder(
                new EmptyBorder(11, 19, 11, 19)
        );

        if (!Boolean.TRUE.equals(
                button.getClientProperty("sparkx.mouseInstalled")
        )) {

            button.putClientProperty(
                    "sparkx.mouseInstalled",
                    Boolean.TRUE
            );

            button.putClientProperty(
                    "sparkx.hovered",
                    Boolean.FALSE
            );

            button.putClientProperty(
                    "sparkx.pressed",
                    Boolean.FALSE
            );

            button.addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {

                    button.putClientProperty(
                            "sparkx.hovered",
                            Boolean.TRUE
                    );

                    button.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {

                    button.putClientProperty(
                            "sparkx.hovered",
                            Boolean.FALSE
                    );

                    button.putClientProperty(
                            "sparkx.pressed",
                            Boolean.FALSE
                    );

                    button.repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {

                    button.putClientProperty(
                            "sparkx.pressed",
                            Boolean.TRUE
                    );

                    button.repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {

                    button.putClientProperty(
                            "sparkx.pressed",
                            Boolean.FALSE
                    );

                    button.repaint();
                }
            });
        }

        button.setUI(new BasicButtonUI() {

            @Override
            public void update(
                    Graphics graphics,
                    JComponent component
            ) {
                paint(graphics, component);
            }

            @Override
            public void paint(
                    Graphics graphics,
                    JComponent component
            ) {

                JButton current = (JButton) component;

                Graphics2D g2 =
                        (Graphics2D) graphics.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int inset = 2;

                boolean pressed = Boolean.TRUE.equals(
                        current.getClientProperty("sparkx.pressed")
                );

                boolean hovered = Boolean.TRUE.equals(
                        current.getClientProperty("sparkx.hovered")
                );

                Color fill = (Color)
                        current.getClientProperty("sparkx.baseColor");

                if (fill == null) {
                    fill = panelLight();
                }

                if (!current.isEnabled()) {

                    fill = isDark()
                            ? new Color(55, 69, 60)
                            : new Color(215, 224, 216);

                } else if (hovered) {

                    fill = fill.brighter();
                }

                int y = pressed ? 2 : 0;

                // Subtle shadow
                if (current.isEnabled()) {

                    g2.setColor(new Color(
                            0, 0, 0,
                            isDark() ? 45 : 18
                    ));

                    g2.fillRoundRect(
                            inset,
                            4,
                            current.getWidth() - inset * 2,
                            current.getHeight() - 6,
                            12,
                            12
                    );
                }

                // Button surface
                g2.setColor(fill);

                g2.fillRoundRect(
                        inset,
                        y,
                        current.getWidth() - inset * 2,
                        current.getHeight() - 5,
                        12,
                        12
                );

                g2.dispose();

                super.paint(graphics, component);
            }
        });
    }

    /**
     * Explicitly marks a button as a primary action.
     *
     * Use this for buttons such as:
     * Publish Offer, Purchase Energy, Login, Register.
     */
    static void setPrimaryButton(JButton button) {

        if (button == null) {
            return;
        }

        button.putClientProperty(
                "sparkx.buttonRole",
                "primary"
        );

        styleButton(button);
    }

    /**
     * Explicitly marks a button as a secondary action.
     */
    static void setSecondaryButton(JButton button) {

        if (button == null) {
            return;
        }

        button.putClientProperty(
                "sparkx.buttonRole",
                "secondary"
        );

        styleButton(button);
    }

    // =========================================================
    // TEXT FIELD STYLING
    // =========================================================

    private static void styleTextField(JTextField field) {

        field.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                14
        ));

        field.setBackground(input());
        field.setForeground(text());
        field.setCaretColor(green());
        field.setSelectionColor(selection());

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(border()),
                        new EmptyBorder(9, 11, 9, 11)
                )
        );
    }

    // =========================================================
    // TEXT AREA STYLING
    // =========================================================

    private static void styleTextArea(JTextArea area) {

        area.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                14
        ));

        area.setBackground(input());
        area.setForeground(text());
        area.setCaretColor(green());
        area.setSelectionColor(selection());

        area.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(border()),
                        new EmptyBorder(9, 11, 9, 11)
                )
        );
    }

    // =========================================================
    // COMBO BOX STYLING
    // =========================================================

    private static void styleComboBox(JComboBox<?> combo) {

        combo.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                14
        ));

        combo.setBackground(panelLight());
        combo.setForeground(text());

        combo.setFocusable(false);

        combo.setBorder(
                BorderFactory.createLineBorder(border())
        );
    }

    // =========================================================
    // TABLE STYLING
    // =========================================================

    private static void styleTable(JTable table) {

        table.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                13
        ));

        table.setForeground(text());
        table.setBackground(panel());

        table.setSelectionBackground(selection());
        table.setSelectionForeground(text());

        table.setGridColor(border());

        table.setRowHeight(
                Math.max(table.getRowHeight(), 34)
        );

        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JTableHeader header = table.getTableHeader();

        if (header != null) {

            header.setFont(new Font(
                    "Segoe UI",
                    Font.BOLD,
                    13
            ));

            header.setBackground(panelLight());
            header.setForeground(text());

            header.setPreferredSize(
                    new Dimension(
                            header.getPreferredSize().width,
                            40
                    )
            );

            header.setReorderingAllowed(false);
        }
    }

    // =========================================================
    // TAB STYLING
    // =========================================================

    private static void styleTabbedPane(JTabbedPane tabs) {

        tabs.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                13
        ));

        tabs.setBackground(panel());
        tabs.setForeground(text());

        tabs.setFocusable(false);
    }

    // =========================================================
    // SCROLL PANE STYLING
    // =========================================================

    private static void styleScrollPane(JScrollPane scroll) {

        scroll.setBorder(
                BorderFactory.createLineBorder(border())
        );

        scroll.getViewport().setBackground(panel());

        scroll.getVerticalScrollBar().setBackground(panel());
        scroll.getHorizontalScrollBar().setBackground(panel());
    }

    // =========================================================
    // COMMON DESIGN HELPERS
    // =========================================================

    /**
     * Creates a standard SparkX panel border.
     */
    static EmptyBorder padding(
            int top,
            int left,
            int bottom,
            int right
    ) {

        return new EmptyBorder(
                top,
                left,
                bottom,
                right
        );
    }

    /**
     * Returns the standard SparkX font.
     */
    static Font font(int size) {

        return new Font(
                "Segoe UI",
                Font.PLAIN,
                size
        );
    }

    /**
     * Returns a bold SparkX font.
     */
    static Font boldFont(int size) {

        return new Font(
                "Segoe UI",
                Font.BOLD,
                size
        );
    }
}
