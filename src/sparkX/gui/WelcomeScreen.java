
package sparkX.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

import sparkX.data.MarketplaceData;

public class WelcomeScreen extends JFrame {

    private final MarketplaceData marketplaceData;

    // Midnight Energy palette
    private final Color background = new Color(16, 28, 41);
    private final Color panel = new Color(23, 43, 56);
    private final Color green = new Color(0, 201, 141);
    private final Color teal = new Color(53, 184, 197);
    private final Color white = new Color(234, 241, 245);
    private final Color muted = new Color(166, 184, 194);

    public WelcomeScreen(MarketplaceData marketplaceData) {

        this.marketplaceData = marketplaceData;

        setTitle("SparkX");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new BorderLayout());

        // GRADIENT BACKGROUND
        GradientPanel mainBackground = new GradientPanel();
        mainBackground.setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(
            BorderFactory.createEmptyBorder(28, 55, 15, 55)
        );

        JLabel logo = new JLabel("SparkX");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 29));
        logo.setForeground(green);

        JLabel status = new JLabel("ENERGY MARKETPLACE");
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));
        status.setForeground(muted);

        header.add(logo, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        mainBackground.add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(panel);
        content.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(65, 91, 104), 1
                ),
                BorderFactory.createEmptyBorder(65, 85, 65, 85)
            )
        );

        // ENERGY ICON
        JLabel icon = new JLabel("⚡");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 58));
        icon.setForeground(green);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // BRAND NAME
        JLabel title = new JLabel("SparkX");
        title.setFont(new Font("Segoe UI", Font.BOLD, 50));
        title.setForeground(white);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // PRODUCT DESCRIPTION
        JLabel subtitle = new JLabel(
            "Decentralized Energy Trading Platform"
        );
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        subtitle.setForeground(green);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "Buy and sell energy through a unified digital marketplace."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        description.setForeground(muted);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        // BUTTONS
        JButton loginButton = createButton(
            "Login", green, background
        );

        JButton registerButton = createButton(
            "Create Account", teal, background
        );

        loginButton.addActionListener(e -> {
            new LoginScreen(marketplaceData);
            dispose();
        });

        registerButton.addActionListener(e -> {
            new RegistrationScreen(marketplaceData);
            dispose();
        });

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 18, 0)
        );
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ADD CONTENT
        content.add(icon);
        content.add(Box.createVerticalStrut(18));
        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(14));
        content.add(description);
        content.add(Box.createVerticalStrut(45));
        content.add(buttonPanel);

        mainPanel.add(content);
        mainBackground.add(mainPanel, BorderLayout.CENTER);

        add(mainBackground, BorderLayout.CENTER);

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // ROUNDED BUTTON WITH DEPTH AND HOVER EFFECT
    private JButton createButton(
            String text, Color buttonColor, Color textColor) {

        JButton button = new JButton(text) {

            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        hovered = false;
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(java.awt.event.MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(java.awt.event.MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int shadowOffset = pressed ? 1 : 4;
                int yOffset = pressed ? 3 : 0;

                // Shadow
                g2.setColor(new Color(0, 0, 0, 65));
                g2.fillRoundRect(
                    2, shadowOffset, getWidth() - 4,
                    getHeight() - shadowOffset,
                    22, 22
                );

                // Button surface
                Color surface = buttonColor;

                if (hovered) {
                    surface = buttonColor.brighter();
                }

                g2.setColor(surface);
                g2.fillRoundRect(
                    2, 0 + yOffset, getWidth() - 4,
                    getHeight() - 5,
                    22, 22
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(textColor);
        button.setPreferredSize(new Dimension(190, 52));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // GRADIENT BACKGROUND PANEL
    private class GradientPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
            );

            GradientPaint gradient = new GradientPaint(
                0, 0, background,
                getWidth(), getHeight(),
                new Color(18, 65, 72)
            );

            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }
}
