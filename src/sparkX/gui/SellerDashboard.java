
package sparkX.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import javax.imageio.ImageIO;

import sparkX.data.MarketplaceData;
import sparkX.model.Seller;
import sparkX.model.EnergyOffer;
import sparkX.model.Transaction;
import sparkX.ai.GroqService;

public class SellerDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private MarketplaceData marketplaceData;
    private Seller seller;

    // Active theme colours. Refreshed whenever the theme changes.
    private Color backgroundColor;
    private Color sidebarColor;
    private Color panelColor;
    private Color elevatedColor;
    private Color borderColor;
    private Color greenColor;
    private Color limeColor;
    private Color textColor;
    private Color mutedColor;
    private Color inputColor;
    private Color buttonTextColor;
    private Color selectionColor;

    private JPanel mainPanel;
    private JPanel sidebarPanel;
    private JPanel contentHost;
    private JPanel sectionCards;

    private CardLayout sectionLayout;

    private JLabel avatarPreviewLabel;
    private JLabel welcomeLabel;
    private JLabel pageTitleLabel;
    private JLabel pageDescriptionLabel;

    private JButton[] navigationButtons;
    private JButton themeButton;

    private String activeSection = "offers";

    private final String[] sectionKeys = {
        "offers",
        "marketplace",
        "sales",
        "advisor",
        "support",
        "profile"
    };

    private final String[] sectionNames = {
        "My Offers",
        "Marketplace",
        "Sales History",
        "AI Energy Advisor",
        "Platform Support",
        "My Profile"
    };

    private final String[] sectionDescriptions = {
        "Manage your published energy offers and monitor your available energy.",
        "Explore active energy offers published by other platform participants.",
        "Review completed transactions and your recorded sales earnings.",
        "Get AI-assisted suggestions for your next energy offer.",
        "Find assistance and information about using SparkX.",
        "Manage your seller information and profile picture."
    };

    public SellerDashboard(
            MarketplaceData marketplaceData,
            Seller seller) {

        this.marketplaceData = marketplaceData;
        this.seller = seller;

        setTitle("SparkX | Seller Workspace");
        setJMenuBar(SparkXMenuBar.create(this, marketplaceData));

        setSize(1350, 900);
        setMinimumSize(new Dimension(1050, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        applyPalette();

        setLayout(new BorderLayout());
        getContentPane().setBackground(backgroundColor);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(backgroundColor);

        add(mainPanel, BorderLayout.CENTER);

        buildDashboard();

        SparkXTheme.apply(this);

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // =========================================================
    // THEME
    // =========================================================

    private void applyPalette() {

        backgroundColor = SparkXTheme.background();
        sidebarColor = SparkXTheme.sidebar();
        panelColor = SparkXTheme.panel();
        elevatedColor = SparkXTheme.panelLight();
        borderColor = SparkXTheme.border();
        greenColor = SparkXTheme.green();
        limeColor = SparkXTheme.lime();
        textColor = SparkXTheme.text();
        mutedColor = SparkXTheme.muted();
        inputColor = SparkXTheme.input();
        buttonTextColor = SparkXTheme.buttonText();
        selectionColor = SparkXTheme.selection();
    }

    private void changeTheme() {

        SparkXTheme.toggleTheme();

        applyPalette();

        refreshDashboard();

        getContentPane().setBackground(backgroundColor);

        SparkXTheme.applyTheme(this);

        revalidate();
        repaint();
    }

    // =========================================================
    // MAIN DASHBOARD LAYOUT
    // =========================================================

    private void buildDashboard() {

        mainPanel.removeAll();

        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(backgroundColor);

        sidebarPanel = createSidebar();

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(backgroundColor);

        workspace.add(createTopBar(), BorderLayout.NORTH);

        contentHost = new JPanel(new BorderLayout());
        contentHost.setBackground(backgroundColor);
        contentHost.setBorder(
            BorderFactory.createEmptyBorder(10, 28, 24, 28)
        );

        workspace.add(contentHost, BorderLayout.CENTER);

        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(workspace, BorderLayout.CENTER);

        refreshDashboard();

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(sidebarColor);
        sidebar.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 0, 1, borderColor
            )
        );

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(sidebarColor);
        top.setBorder(
            BorderFactory.createEmptyBorder(28, 18, 15, 18)
        );

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setBackground(sidebarColor);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logo = new JLabel("✦");
        logo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        logo.setForeground(greenColor);

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setBackground(sidebarColor);

        JLabel brandName = new JLabel("SparkX");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 23));
        brandName.setForeground(textColor);

        JLabel brandSubtitle = new JLabel("ENERGY EXCHANGE");
        brandSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 9));
        brandSubtitle.setForeground(mutedColor);

        brandText.add(brandName);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(brandSubtitle);

        brandPanel.add(logo);
        brandPanel.add(brandText);

        top.add(brandPanel);
        top.add(Box.createVerticalStrut(35));

        JLabel navigationHeading = new JLabel("WORKSPACE");
        navigationHeading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navigationHeading.setForeground(mutedColor);
        navigationHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(navigationHeading);
        top.add(Box.createVerticalStrut(12));

        navigationButtons = new JButton[sectionKeys.length];

        for (int i = 0; i < sectionKeys.length; i++) {

            final String key = sectionKeys[i];
            final int index = i;

            JButton button = createNavigationButton(sectionNames[i]);

            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(e -> showSection(key, index));

            navigationButtons[i] = button;

            top.add(button);
            top.add(Box.createVerticalStrut(7));
        }

        sidebar.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(sidebarColor);
        bottom.setBorder(
            BorderFactory.createEmptyBorder(15, 18, 22, 18)
        );

        JSeparator separator = new JSeparator();
        separator.setForeground(borderColor);
        separator.setBackground(borderColor);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        bottom.add(separator);
        bottom.add(Box.createVerticalStrut(15));

        JLabel appearanceLabel = new JLabel("APPEARANCE");
        appearanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        appearanceLabel.setForeground(mutedColor);
        appearanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottom.add(appearanceLabel);
        bottom.add(Box.createVerticalStrut(10));

        themeButton = new JButton();
        themeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        themeButton.setPreferredSize(new Dimension(205, 42));
        themeButton.setHorizontalAlignment(SwingConstants.LEFT);
        themeButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        themeButton.setForeground(textColor);
        themeButton.setBackground(elevatedColor);
        themeButton.setFocusPainted(false);
        themeButton.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(0, 13, 0, 13)
            )
        );
        themeButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        updateThemeButtonText();

        themeButton.addActionListener(e -> changeTheme());

        bottom.add(themeButton);
        bottom.add(Box.createVerticalStrut(18));

        JButton logoutButton = new JButton("↪   Log Out");
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutButton.setPreferredSize(new Dimension(205, 42));
        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutButton.setForeground(new Color(220, 105, 105));
        logoutButton.setBackground(sidebarColor);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(
            BorderFactory.createEmptyBorder(0, 13, 0, 13)
        );
        logoutButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        logoutButton.addActionListener(e -> logout());

        bottom.add(logoutButton);

        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavigationButton(String text) {

        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(205, 43));
        button.setMinimumSize(new Dimension(205, 43));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(mutedColor);
        button.setBackground(sidebarColor);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createEmptyBorder(0, 14, 0, 10)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JPanel createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(backgroundColor);
        topBar.setBorder(
            BorderFactory.createEmptyBorder(22, 30, 15, 30)
        );

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        pageTitleLabel = new JLabel("My Offers");
        pageTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        pageTitleLabel.setForeground(textColor);

        pageDescriptionLabel = new JLabel(
            "Manage your published energy offers."
        );
        pageDescriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pageDescriptionLabel.setForeground(mutedColor);

        heading.add(pageTitleLabel);
        heading.add(Box.createVerticalStrut(5));
        heading.add(pageDescriptionLabel);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        userPanel.setBackground(backgroundColor);

        JLabel userInitial = new JLabel(
            getInitials(seller.getFullName()),
            SwingConstants.CENTER
        );

        userInitial.setPreferredSize(new Dimension(38, 38));
        userInitial.setOpaque(true);
        userInitial.setBackground(selectionColor);
        userInitial.setForeground(greenColor);
        userInitial.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userInitial.setBorder(
            BorderFactory.createLineBorder(borderColor)
        );

        JPanel userDetails = new JPanel();
        userDetails.setLayout(new BoxLayout(userDetails, BoxLayout.Y_AXIS));
        userDetails.setBackground(backgroundColor);

        welcomeLabel = new JLabel(seller.getFullName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        welcomeLabel.setForeground(textColor);

        JLabel roleLabel = new JLabel("Seller account");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(mutedColor);

        userDetails.add(welcomeLabel);
        userDetails.add(Box.createVerticalStrut(3));
        userDetails.add(roleLabel);

        userPanel.add(userInitial);
        userPanel.add(userDetails);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(userPanel, BorderLayout.EAST);

        return topBar;
    }

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "S";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
            parts[0].substring(0, 1)
            + parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }

    private void updateThemeButtonText() {

        if (themeButton == null) {
            return;
        }

        themeButton.setText(
            SparkXTheme.isDark()
                ? "☀   Switch to Light Mode"
                : "☾   Switch to Dark Mode"
        );
    }

    // =========================================================
    // NAVIGATION AND SECTION REFRESH
    // =========================================================

    private void refreshDashboard() {

        if (contentHost == null) {
            return;
        }

        contentHost.removeAll();

        sectionLayout = new CardLayout();
        sectionCards = new JPanel(sectionLayout);
        sectionCards.setBackground(backgroundColor);

        sectionCards.add(createSellerMarketplacePanel(), "offers");
        sectionCards.add(createMarketplaceBrowsePanel(), "marketplace");
        sectionCards.add(createSalesHistoryPanel(), "sales");
        sectionCards.add(createSellerAdvisorPanel(), "advisor");
        sectionCards.add(new PlatformSupportPanel("Seller"), "support");
        sectionCards.add(createProfilePanel(), "profile");

        contentHost.add(sectionCards, BorderLayout.CENTER);

        int selectedIndex = getSectionIndex(activeSection);

        if (selectedIndex < 0) {
            activeSection = "offers";
            selectedIndex = 0;
        }

        sectionLayout.show(sectionCards, activeSection);
        updateNavigationSelection(selectedIndex);
        updateThemeButtonText();

        contentHost.revalidate();
        contentHost.repaint();
    }

    private int getSectionIndex(String key) {

        for (int i = 0; i < sectionKeys.length; i++) {
            if (sectionKeys[i].equals(key)) {
                return i;
            }
        }

        return -1;
    }

    private void showSection(String key, int index) {

        activeSection = key;

        if (sectionLayout != null && sectionCards != null) {
            sectionLayout.show(sectionCards, key);
        }

        updateNavigationSelection(index);

        if (pageTitleLabel != null) {
            pageTitleLabel.setText(sectionNames[index]);
            pageDescriptionLabel.setText(sectionDescriptions[index]);
        }

        contentHost.revalidate();
        contentHost.repaint();
    }

    private void updateNavigationSelection(int selectedIndex) {

        if (navigationButtons == null) {
            return;
        }

        for (int i = 0; i < navigationButtons.length; i++) {

            JButton button = navigationButtons[i];
            boolean selected = i == selectedIndex;

            button.setBackground(
                selected ? selectionColor : sidebarColor
            );

            button.setForeground(
                selected ? greenColor : mutedColor
            );

            button.setFont(
                new Font(
                    "Segoe UI",
                    selected ? Font.BOLD : Font.PLAIN,
                    13
                )
            );

            button.setBorder(
                selected
                    ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                            0, 3, 0, 0, greenColor
                        ),
                        BorderFactory.createEmptyBorder(0, 11, 0, 10)
                    )
                    : BorderFactory.createEmptyBorder(0, 14, 0, 10)
            );

            button.repaint();
        }
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new WelcomeScreen(marketplaceData);
        }
    }

    // =========================================================
    // SELLER ACTIONS
    // =========================================================

    private void openProfileScreen() {

        new SellerProfileScreen(seller, marketplaceData);
        setEnabled(false);

        Timer timer = new Timer(300, event -> {

            if (!isDisplayable()) {
                ((Timer) event.getSource()).stop();
                return;
            }

            boolean profileOpen = false;

            for (Window window : Window.getWindows()) {
                if (window instanceof SellerProfileScreen
                        && window.isDisplayable()) {
                    profileOpen = true;
                    break;
                }
            }

            if (!profileOpen) {

                ((Timer) event.getSource()).stop();

                if (marketplaceData.findUserById(
                        seller.getUserId()) != seller) {

                    dispose();
                    new WelcomeScreen(marketplaceData);
                    return;
                }

                refreshDashboard();
                setEnabled(true);
                toFront();
            }
        });

        timer.start();
    }

    private void generateEnergy() {

        if (!seller.isProfileConfigured()) {
            JOptionPane.showMessageDialog(
                this,
                "Please configure your seller profile first.",
                "Profile Required",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (seller.getAvailableUnits() > 0
                || seller.getReservedUnits() > 0) {

            JOptionPane.showMessageDialog(
                this,
                "You still have energy available or reserved "
                + "in the marketplace.\n\n"
                + "Trade or release those units before generating again.",
                "Existing Energy",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Generate daily energy using your saved profile?",
            "Confirm Energy Generation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            double generated = seller.generateDailyEnergy();
            marketplaceData.saveUsers();

            double available = seller.getAvailableUnits();

            refreshDashboard();

            JOptionPane.showMessageDialog(
                this,
                "Energy generation completed!\n\n"
                + "Generated Units: "
                + String.format("%.2f", generated)
                + "\nAvailable Units: "
                + String.format("%.2f", available),
                "Generation Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Generation Not Available",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void publishOffer() {

        if (!seller.isProfileConfigured()) {
            JOptionPane.showMessageDialog(
                this,
                "Please configure your seller profile first.",
                "Profile Required",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        double available = seller.getAvailableUnits();

        if (available <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "No available energy to publish.\n"
                + "Generate daily energy first.",
                "No Energy Available",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String unitsInput = JOptionPane.showInputDialog(
            this,
            "Available Units: "
            + String.format("%.2f", available)
            + "\n\nEnter the number of units to publish:",
            "Publish Energy Offer",
            JOptionPane.QUESTION_MESSAGE
        );

        if (unitsInput == null) {
            return;
        }

        try {

            double units = Double.parseDouble(unitsInput.trim());

            if (!Double.isFinite(units)
                    || units <= 0
                    || units > available) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid quantity between 0 and "
                    + String.format("%.2f", available) + ".",
                    "Invalid Quantity",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String priceInput = JOptionPane.showInputDialog(
                this,
                "Offer Quantity: "
                + String.format("%.2f", units)
                + " units\n\n"
                + "Enter your selling price per unit (Rs.):",
                "Set Offer Price",
                JOptionPane.QUESTION_MESSAGE
            );

            if (priceInput == null) {
                return;
            }

            double pricePerUnit =
                Double.parseDouble(priceInput.trim());

            if (!Double.isFinite(pricePerUnit)
                    || pricePerUnit <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid price greater than zero.",
                    "Invalid Price",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            EnergyOffer offer =
                marketplaceData.getTradingService().publishOffer(
                    seller,
                    units,
                    pricePerUnit
                );

            marketplaceData.saveUsers();
            refreshDashboard();

            JOptionPane.showMessageDialog(
                this,
                "Your energy offer has been published!\n\n"
                + "Offer ID: " + offer.getOfferId()
                + "\nPublished Units: "
                + String.format("%.2f", offer.getOfferedUnits())
                + "\nPrice Per Unit: Rs. "
                + String.format("%.2f", offer.getPricePerUnit())
                + "\nTotal Offer Value: Rs. "
                + String.format("%.2f", offer.getOfferValue()),
                "Offer Published",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Unable to Publish Offer",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // MY OFFERS PAGE
    // =========================================================

    private JPanel createSellerMarketplacePanel() {

        JPanel page = createPagePanel();

        page.setLayout(new BorderLayout(0, 20));

        JPanel overview = createSellerOverviewPanel();
        overview.setOpaque(false);

        page.add(overview, BorderLayout.NORTH);
        page.add(createOffersPanel(), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        actionPanel.setBackground(backgroundColor);

        JButton generateButton = createPrimaryButton(
            "Generate Daily Energy"
        );

        generateButton.addActionListener(e -> generateEnergy());

        JButton publishButton = createSecondaryButton(
            "Publish New Offer"
        );

        publishButton.addActionListener(e -> publishOffer());

        JButton refreshButton = createSecondaryButton("Refresh");

        refreshButton.addActionListener(e -> refreshDashboard());

        actionPanel.add(generateButton);
        actionPanel.add(publishButton);
        actionPanel.add(refreshButton);

        page.add(actionPanel, BorderLayout.SOUTH);

        return page;
    }

    private JPanel createSellerOverviewPanel() {

        JPanel overview = new JPanel(new BorderLayout(0, 16));
        overview.setBackground(backgroundColor);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        JLabel title = createHeading("Performance Overview");
        JLabel description = createDescription(
            "A snapshot of your energy generation and trading activity."
        );

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(description);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setBackground(backgroundColor);

        cards.add(createMetricCard(
            "GENERATED ENERGY",
            String.format("%.2f", seller.getGeneratedUnits()),
            "Units generated"
        ));

        cards.add(createMetricCard(
            "AVAILABLE ENERGY",
            String.format("%.2f", seller.getAvailableUnits()),
            "Units available"
        ));

        cards.add(createMetricCard(
            "RESERVED ENERGY",
            String.format("%.2f", seller.getReservedUnits()),
            "Units reserved"
        ));

        cards.add(createMetricCard(
            "TOTAL EARNINGS",
            "Rs. " + String.format("%.2f", seller.getTotalEarnings()),
            "Recorded earnings"
        ));

        overview.add(heading, BorderLayout.NORTH);
        overview.add(cards, BorderLayout.CENTER);

        overview.setPreferredSize(new Dimension(900, 205));

        return overview;
    }

    private JPanel createOffersPanel() {

        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(0, 15));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setBackground(panelColor);

        JLabel title = createSectionHeading("My Published Offers");
        JLabel subtitle = createDescription(
            "Track the quantity, remaining units, and status of your offers."
        );

        JPanel labels = new JPanel();
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.setBackground(panelColor);
        labels.add(title);
        labels.add(Box.createVerticalStrut(4));
        labels.add(subtitle);

        heading.add(labels, BorderLayout.WEST);

        JButton publishButton = createPrimaryButton("+ Publish Offer");
        publishButton.addActionListener(e -> publishOffer());

        heading.add(publishButton, BorderLayout.EAST);

        panel.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Offer ID",
            "Units",
            "Remaining",
            "Price / Unit",
            "Status"
        };

        DefaultTableModel model = createReadOnlyModel(columns);

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer == null || offer.getSeller() == null) {
                continue;
            }

            if (offer.getSeller().getUserId().equals(
                    seller.getUserId())) {

                String status = offer.isActive()
                    ? "Active"
                    : "Closed";

                model.addRow(new Object[] {
                    offer.getOfferId(),
                    String.format("%.2f", offer.getOfferedUnits()),
                    String.format("%.2f", offer.getRemainingUnits()),
                    "Rs. " + String.format("%.2f", offer.getPricePerUnit()),
                    status
                });
            }
        }

        if (model.getRowCount() == 0) {
            panel.add(
                createEmptyState(
                    "No offers published yet",
                    "Generate energy and publish your first offer to see it here."
                ),
                BorderLayout.CENTER
            );
        } else {
            JTable table = createStyledTable(model);
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
        }

        return panel;
    }

    // =========================================================
    // MARKETPLACE PAGE - READ ONLY FOR SELLERS
    // =========================================================

    private JPanel createMarketplaceBrowsePanel() {

        JPanel page = createPagePanel();
        page.setLayout(new BorderLayout(0, 16));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        heading.add(createHeading("Energy Marketplace"));
        heading.add(Box.createVerticalStrut(5));
        heading.add(createDescription(
            "Browse available energy offers published by platform participants."
        ));

        page.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Offer ID",
            "Seller",
            "Energy Source",
            "Available Units",
            "Price / Unit",
            "Offer Value"
        };

        DefaultTableModel model = createReadOnlyModel(columns);

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer == null
                    || !offer.isActive()
                    || offer.getRemainingUnits() <= 0) {
                continue;
            }

            Seller offerSeller = offer.getSeller();

            String sellerName = offerSeller == null
                ? "Unknown Seller"
                : offerSeller.getFullName();

            String energySource = offerSeller == null
                ? "Unknown"
                : offerSeller.getEnergySource();

            double remaining = offer.getRemainingUnits();
            double price = offer.getPricePerUnit();

            model.addRow(new Object[] {
                offer.getOfferId(),
                sellerName,
                energySource,
                String.format("%.2f", remaining),
                "Rs. " + String.format("%.2f", price),
                "Rs. " + String.format("%.2f", remaining * price)
            });
        }

        if (model.getRowCount() == 0) {
            page.add(
                createEmptyState(
                    "No active marketplace offers",
                    "There are currently no energy offers available to browse."
                ),
                BorderLayout.CENTER
            );
        } else {
            JTable table = createStyledTable(model);
            page.add(new JScrollPane(table), BorderLayout.CENTER);
        }

        JLabel notice = new JLabel(
            "Seller access is read-only. Purchasing energy is available through buyer accounts."
        );

        notice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        notice.setForeground(mutedColor);

        page.add(notice, BorderLayout.SOUTH);

        return page;
    }

    // =========================================================
    // SALES HISTORY
    // =========================================================

    private JPanel createSalesHistoryPanel() {

        JPanel page = createPagePanel();
        page.setLayout(new BorderLayout(0, 16));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        heading.add(createHeading("Completed Sales"));
        heading.add(Box.createVerticalStrut(5));
        heading.add(createDescription(
            "Review your completed transactions and recorded earnings."
        ));

        page.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Transaction ID",
            "Offer ID",
            "Buyer",
            "Units Sold",
            "Price / Unit",
            "Total Earnings",
            "Transaction Date"
        };

        DefaultTableModel model = createReadOnlyModel(columns);

        int transactionCount =
            marketplaceData.getTradingService().getTransactionCount();

        int sellerTransactionCount = 0;
        double totalSales = 0;

        DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

        for (int i = 0; i < transactionCount; i++) {

            Transaction transaction =
                marketplaceData.getTradingService().getTransaction(i);

            if (transaction == null || transaction.getSeller() == null) {
                continue;
            }

            if (transaction.getSeller().getUserId()
                    .equalsIgnoreCase(seller.getUserId())) {

                sellerTransactionCount++;
                totalSales += transaction.getTotalAmount();

                String buyerName = transaction.getBuyer() == null
                    ? "Unknown Buyer"
                    : transaction.getBuyer().getFullName();

                model.addRow(new Object[] {
                    transaction.getTransactionId(),
                    transaction.getOfferId(),
                    buyerName,
                    String.format("%.2f", transaction.getPurchasedUnits()),
                    "Rs. " + String.format("%.2f", transaction.getPricePerUnit()),
                    "Rs. " + String.format("%.2f", transaction.getTotalAmount()),
                    transaction.getTransactionDate().format(dateFormatter)
                });
            }
        }

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 8));
        summary.setBackground(panelColor);
        summary.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            )
        );

        JLabel countLabel = new JLabel(
            "Completed sales: " + sellerTransactionCount
        );

        countLabel.setForeground(textColor);
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel earningsLabel = new JLabel(
            "Recorded transaction earnings: Rs. "
            + String.format("%.2f", totalSales)
        );

        earningsLabel.setForeground(greenColor);
        earningsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        summary.add(countLabel);
        summary.add(earningsLabel);

        page.add(summary, BorderLayout.SOUTH);

        if (sellerTransactionCount == 0) {
            page.add(
                createEmptyState(
                    "No completed sales yet",
                    "Your completed sales and transaction details will appear here."
                ),
                BorderLayout.CENTER
            );
        } else {

            JTable table = createStyledTable(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            int[] widths = {125, 100, 160, 115, 125, 145, 210};

            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
            }

            JScrollPane scroll = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            page.add(scroll, BorderLayout.CENTER);
        }

        return page;
    }

    // =========================================================
    // SELLER AI ADVISOR
    // =========================================================

    private JPanel createSellerAdvisorPanel() {

        JPanel page = createPagePanel();
        page.setLayout(new BorderLayout(0, 18));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        heading.add(createHeading("SparkX Seller AI Advisor"));
        heading.add(Box.createVerticalStrut(5));
        heading.add(createDescription(
            "Get an AI-assisted quantity and price recommendation "
            + "based on your available energy and competing offers."
        ));

        page.add(heading, BorderLayout.NORTH);

        JTextArea output = new JTextArea();

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        output.setForeground(textColor);
        output.setBackground(panelColor);
        output.setBorder(
            BorderFactory.createEmptyBorder(22, 22, 22, 22)
        );

        output.setText(
            "Your recommendation will appear here.\n\n"
            + "Select the button below to analyse your available "
            + "energy and current marketplace offers."
        );

        JScrollPane outputScroll = new JScrollPane(output);
        outputScroll.setBorder(
            BorderFactory.createLineBorder(borderColor)
        );

        page.add(outputScroll, BorderLayout.CENTER);

        JLabel status = createDescription(
            "AI recommendations are advisory and do not publish offers automatically."
        );

        JButton adviceButton = createPrimaryButton(
            "Get Offer Recommendation"
        );

        adviceButton.setPreferredSize(new Dimension(235, 44));

        adviceButton.addActionListener(e -> {

            if (!seller.isProfileConfigured()) {
                status.setText(
                    "Please configure your seller profile first."
                );
                return;
            }

            final double availableUnits = seller.getAvailableUnits();

            if (availableUnits <= 0) {

                output.setText(
                    "No energy is currently available to publish. "
                    + "Generate daily energy first."
                );

                status.setText("No available energy.");
                return;
            }

            String prompt = buildSellerAdvisorPrompt();

            status.setText(
                "Analysing your energy and marketplace offers..."
            );

            output.setText(
                "Analysing your available energy and competing offers..."
            );

            adviceButton.setEnabled(false);
            adviceButton.setText("Analysing...");

            SwingWorker<String, Void> worker =
                new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() throws Exception {
                    GroqService advisor = new GroqService();
                    return advisor.generateResponse(prompt);
                }

                @Override
                protected void done() {

                    adviceButton.setEnabled(true);
                    adviceButton.setText("Get Offer Recommendation");

                    try {

                        String response = get();

                        double recommendedUnits =
                            extractAIValue(response, "RECOMMENDED_QUANTITY");

                        double recommendedPrice =
                            extractAIValue(response, "RECOMMENDED_PRICE");

                        if (!Double.isFinite(recommendedUnits)
                                || recommendedUnits <= 0
                                || recommendedUnits > availableUnits) {

                            throw new IllegalStateException(
                                "AI returned an invalid recommended quantity."
                            );
                        }

                        if (!Double.isFinite(recommendedPrice)
                                || recommendedPrice <= 0) {

                            throw new IllegalStateException(
                                "AI returned an invalid recommended price."
                            );
                        }

                        double potentialRevenue =
                            recommendedUnits * recommendedPrice;

                        String recommendation =
                            "RECOMMENDED OFFER\n\n"
                            + "Publish "
                            + String.format("%.2f", recommendedUnits)
                            + " units of "
                            + seller.getEnergySource()
                            + " energy at Rs. "
                            + String.format("%.2f", recommendedPrice)
                            + " per unit.\n\n"
                            + "Potential gross revenue: Rs. "
                            + String.format("%.2f", potentialRevenue)
                            + "\n\n"
                            + "This is an AI-generated estimate, not a "
                            + "guarantee of a sale or profit. Review the "
                            + "recommendation before publishing.";

                        output.setText(recommendation);
                        output.setCaretPosition(0);

                        status.setText(
                            "Recommendation generated successfully."
                        );

                    } catch (Exception ex) {

                        Throwable cause = ex.getCause();

                        String error = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                        output.setText(
                            "Unable to generate a valid recommendation."
                        );

                        status.setText(
                            "Please try again. " + error
                        );
                    }
                }
            };

            worker.execute();
        });

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBackground(backgroundColor);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        buttonRow.setBackground(backgroundColor);
        buttonRow.add(adviceButton);

        bottom.add(status, BorderLayout.NORTH);
        bottom.add(buttonRow, BorderLayout.SOUTH);

        page.add(bottom, BorderLayout.SOUTH);

        return page;
    }

    private String buildSellerAdvisorPrompt() {

        StringBuilder prompt = new StringBuilder();

        prompt.append(
            "You are the SparkX AI Energy Trading Advisor.\n"
        );

        prompt.append(
            "Recommend the best quantity and price for the seller "
            + "to publish as a new energy offer.\n\n"
        );

        prompt.append("SELLER DATA\n");

        prompt.append("Seller type: ")
            .append(seller.getSellerType()).append("\n");

        prompt.append("Energy source: ")
            .append(seller.getEnergySource()).append("\n");

        prompt.append("Generated units: ")
            .append(seller.getGeneratedUnits()).append("\n");

        prompt.append("Available units to sell: ")
            .append(seller.getAvailableUnits()).append("\n");

        prompt.append("Reserved units: ")
            .append(seller.getReservedUnits()).append("\n");

        prompt.append("Current seller price per unit: Rs. ")
            .append(seller.getPricePerUnit()).append("\n");

        prompt.append("\nSELLER'S EXISTING OFFERS\n");

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        boolean ownOffersFound = false;

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer == null || offer.getSeller() == null) {
                continue;
            }

            if (offer.getSeller().getUserId()
                    .equalsIgnoreCase(seller.getUserId())) {

                ownOffersFound = true;

                prompt.append(
                    "Offer ID: " + offer.getOfferId()
                    + ", Quantity: " + offer.getOfferedUnits()
                    + ", Remaining: " + offer.getRemainingUnits()
                    + ", Price: Rs. " + offer.getPricePerUnit()
                    + ", Active: " + offer.isActive()
                    + "\n"
                );
            }
        }

        if (!ownOffersFound) {
            prompt.append("No existing offers.\n");
        }

        prompt.append("\nCOMPETING MARKETPLACE OFFERS\n");

        boolean competitorsFound = false;

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer == null
                    || !offer.isActive()
                    || offer.getRemainingUnits() <= 0
                    || offer.getSeller() == null) {
                continue;
            }

            if (!offer.getSeller().getUserId()
                    .equalsIgnoreCase(seller.getUserId())) {

                competitorsFound = true;

                prompt.append(
                    "Energy source: "
                    + offer.getSeller().getEnergySource()
                    + ", Available quantity: "
                    + offer.getRemainingUnits()
                    + ", Price per unit: Rs. "
                    + offer.getPricePerUnit()
                    + "\n"
                );
            }
        }

        if (!competitorsFound) {
            prompt.append("No competing active offers.\n");
        }

        prompt.append("\nYOUR TASK\n");

        prompt.append(
            "Analyse the seller's available quantity, existing offers, "
            + "competing prices and competing available quantities.\n"
            + "Recommend a practical quantity and competitive price "
            + "for a new offer.\n\n"
        );

        prompt.append("STRICT RESPONSE FORMAT:\n");

        prompt.append(
            "RECOMMENDED_QUANTITY: [numeric quantity]\n"
        );

        prompt.append(
            "RECOMMENDED_PRICE: [numeric price per unit]\n\n"
        );

        prompt.append("RULES:\n");

        prompt.append(
            "- Recommend a quantity greater than zero.\n"
            + "- Never recommend more than the seller's available units.\n"
            + "- Recommend a competitive and reasonable price.\n"
            + "- Consider competing marketplace prices when available.\n"
            + "- Do not invent market information.\n"
            + "- Do not guarantee a sale or profit.\n"
            + "- Return only the two required lines.\n"
            + "- Do not include explanations, headings, tables or Markdown.\n"
            + "- Return numeric values only after each colon.\n"
        );

        return prompt.toString();
    }

    private double extractAIValue(String response, String key) {

        String[] lines = response.split("\\r?\\n");

        for (String line : lines) {

            String cleanedLine = line.trim();

            if (cleanedLine.startsWith(key + ":")) {

                String value = cleanedLine.substring(
                    key.length() + 1
                ).trim();

                return Double.parseDouble(value);
            }
        }

        throw new IllegalStateException(
            "AI response is missing " + key
        );
    }

    // =========================================================
    // PLATFORM SUPPORT
    // =========================================================

    // =========================================================
    // PROFILE PAGE
    // =========================================================

    private JPanel createProfilePanel() {

        JPanel page = createPagePanel();
        page.setLayout(new BorderLayout(0, 15));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(backgroundColor);

        heading.add(createHeading("Seller Profile"));
        heading.add(Box.createVerticalStrut(5));
        heading.add(createDescription(
            "View your account information and manage your profile picture."
        ));

        page.add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(backgroundColor);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel avatar = createAvatarSection();
        avatar.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(avatar);
        content.add(Box.createVerticalStrut(18));

        JPanel information = new JPanel(new GridLayout(0, 2, 14, 14));
        information.setBackground(backgroundColor);
        information.setAlignmentX(Component.LEFT_ALIGNMENT);

        information.add(createSellerProfileInfo(
            "Full Name", seller.getFullName()
        ));

        information.add(createSellerProfileInfo(
            "Participant ID", seller.getUserId()
        ));

        information.add(createSellerProfileInfo(
            "Email Address", seller.getEmail()
        ));

        information.add(createSellerProfileInfo(
            "Seller Type", seller.getSellerType()
        ));

        information.add(createSellerProfileInfo(
            "Energy Source", seller.getEnergySource()
        ));

        information.add(createSellerProfileInfo(
            "Generation Capacity",
            String.format("%.2f kW", seller.getGenerationCapacityKw())
        ));

        information.add(createSellerProfileInfo(
            "Operating Hours",
            String.format("%.2f hours", seller.getOperatingHours())
        ));

        information.add(createSellerProfileInfo(
            "Performance Ratio",
            String.format("%.2f%%", seller.getPerformanceRatio() * 100)
        ));

        information.add(createSellerProfileInfo(
            "Own Consumption",
            String.format("%.2f units", seller.getOwnConsumptionUnits())
        ));

        content.add(information);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(backgroundColor);
        scroll.getViewport().setBackground(backgroundColor);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        page.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottom.setBackground(backgroundColor);

        JButton configureButton = createSecondaryButton(
            "Configure Seller Profile"
        );

        configureButton.addActionListener(e -> openProfileScreen());

        JButton deleteButton = new JButton("Delete Account");
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(190, 65, 65));
        deleteButton.setFocusPainted(false);
        deleteButton.setBorderPainted(false);
        deleteButton.setPreferredSize(new Dimension(145, 40));
        deleteButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        deleteButton.addActionListener(e -> deleteSellerAccount());

        bottom.add(configureButton);
        bottom.add(deleteButton);

        page.add(bottom, BorderLayout.SOUTH);

        return page;
    }

    private void deleteSellerAccount() {

        JPasswordField passwordField = new JPasswordField(18);

        JPanel passwordPanel = new JPanel(new GridLayout(0, 1, 5, 5));

        passwordPanel.add(
            new JLabel("Enter your account password:")
        );

        passwordPanel.add(passwordField);

        int passwordResult = JOptionPane.showConfirmDialog(
            this,
            passwordPanel,
            "Verify Your Identity",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (passwordResult != JOptionPane.OK_OPTION) {
            return;
        }

        char[] enteredPassword = passwordField.getPassword();

        boolean passwordCorrect;

        try {
            passwordCorrect = seller.verifyPassword(
                new String(enteredPassword)
            );
        } finally {
            Arrays.fill(enteredPassword, '\0');
            passwordField.setText("");
        }

        if (!passwordCorrect) {

            JOptionPane.showMessageDialog(
                this,
                "Incorrect password. Your account has not been deleted.",
                "Verification Failed",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to permanently delete your account?\n\n"
            + "Your account, published offers, and associated "
            + "transaction records will be removed.\n\n"
            + "This action cannot be undone.",
            "Confirm Account Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            marketplaceData.removeUser(seller);

            JOptionPane.showMessageDialog(
                null,
                "Your account has been permanently deleted.",
                "Account Deleted",
                JOptionPane.INFORMATION_MESSAGE
            );

            dispose();
            new WelcomeScreen(marketplaceData);

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Account deletion failed.\n" + ex.getMessage(),
                "Deletion Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // AVATAR SECTION
    // =========================================================

    private JPanel createAvatarSection() {

        JPanel section = new JPanel(new BorderLayout(18, 10));
        section.setBackground(panelColor);

        section.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
            )
        );

        section.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 170)
        );

        avatarPreviewLabel = new JLabel(
            "No Picture",
            SwingConstants.CENTER
        );

        avatarPreviewLabel.setPreferredSize(new Dimension(120, 120));
        avatarPreviewLabel.setMinimumSize(new Dimension(120, 120));
        avatarPreviewLabel.setOpaque(true);
        avatarPreviewLabel.setBackground(elevatedColor);
        avatarPreviewLabel.setForeground(mutedColor);
        avatarPreviewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        avatarPreviewLabel.setBorder(
            BorderFactory.createLineBorder(borderColor, 2)
        );

        loadSellerAvatarPreview();

        section.add(avatarPreviewLabel, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(panelColor);

        JLabel title = new JLabel("Profile Picture");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(textColor);

        JLabel description = new JLabel(
            "Choose a built-in avatar or upload your own picture."
        );

        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(mutedColor);

        JButton selectButton = createSecondaryButton("Select Avatar");
        selectButton.addActionListener(e -> showAvatarGallery());

        JButton uploadButton = createSecondaryButton("Upload Picture");
        uploadButton.addActionListener(e -> chooseCustomAvatar());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 5));
        buttons.setBackground(panelColor);
        buttons.add(selectButton);
        buttons.add(uploadButton);

        info.add(title);
        info.add(Box.createVerticalStrut(7));
        info.add(description);
        info.add(Box.createVerticalStrut(12));
        info.add(buttons);

        section.add(info, BorderLayout.CENTER);

        return section;
    }

    private void loadSellerAvatarPreview() {

        if (avatarPreviewLabel == null) {
            return;
        }

        BufferedImage avatar = getSavedAvatarImage();

        if (avatar != null) {

            Image scaled = avatar.getScaledInstance(
                110, 110, Image.SCALE_SMOOTH
            );

            avatarPreviewLabel.setText("");
            avatarPreviewLabel.setIcon(new ImageIcon(scaled));

        } else {

            avatarPreviewLabel.setIcon(null);
            avatarPreviewLabel.setText("No Picture");
            avatarPreviewLabel.setForeground(mutedColor);
        }

        avatarPreviewLabel.revalidate();
        avatarPreviewLabel.repaint();
    }

    private BufferedImage getSavedAvatarImage() {

        try {

            String type = seller.getAvatarType();
            String reference = seller.getAvatarReference();

            if (reference == null || reference.trim().isEmpty()) {
                return null;
            }

            if ("CUSTOM".equalsIgnoreCase(type)) {

                File avatarFile = new File(
                    "sparkx-data/avatars",
                    reference
                );

                if (avatarFile.isFile()) {
                    return ImageIO.read(avatarFile);
                }
            }

            if ("BUILT_IN".equalsIgnoreCase(type)) {

                File avatarFile = new File(
                    "src/sparkX/resources/avatars",
                    reference
                );

                if (avatarFile.isFile()) {
                    return ImageIO.read(avatarFile);
                }

                java.net.URL resource = getClass().getResource(
                    "/sparkX/resources/avatars/" + reference
                );

                if (resource != null) {
                    return ImageIO.read(resource);
                }
            }

        } catch (Exception ex) {

            System.err.println(
                "Unable to load seller avatar: " + ex.getMessage()
            );
        }

        return null;
    }

    private void chooseCustomAvatar() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose Your Profile Picture");

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "Image Files (JPG, PNG, JPEG, GIF)",
                "jpg", "jpeg", "png", "gif"
            )
        );

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();

        try {

            BufferedImage image = ImageIO.read(selectedFile);

            if (image == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "The selected file is not a supported image.",
                    "Invalid Image",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            openCropEditor(image);

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to open the selected image:\n" + ex.getMessage(),
                "Image Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showAvatarGallery() {

        File avatarDirectory =
            new File("src/sparkX/resources/avatars");

        File[] avatarFiles = avatarDirectory.listFiles(file -> {

            String name = file.getName().toLowerCase();

            return file.isFile()
                && (
                    name.endsWith(".png")
                    || name.endsWith(".jpg")
                    || name.endsWith(".jpeg")
                    || name.endsWith(".gif")
                );
        });

        if (avatarFiles == null || avatarFiles.length == 0) {

            JOptionPane.showMessageDialog(
                this,
                "No built-in avatars were found.\n\n"
                + "Expected location:\n"
                + "src/sparkX/resources/avatars/",
                "Avatar Gallery",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Arrays.sort(
            avatarFiles,
            (first, second) ->
                first.getName().compareToIgnoreCase(second.getName())
        );

        JDialog dialog = new JDialog(
            this,
            "Select an Avatar",
            true
        );

        dialog.setSize(650, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(panelColor);

        JPanel gallery = new JPanel(new GridLayout(0, 5, 12, 12));
        gallery.setBackground(panelColor);
        gallery.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        for (File avatarFile : avatarFiles) {

            try {

                BufferedImage image = ImageIO.read(avatarFile);

                if (image == null) {
                    continue;
                }

                JButton button = new JButton();

                Image thumbnail = image.getScaledInstance(
                    90, 90, Image.SCALE_SMOOTH
                );

                button.setIcon(new ImageIcon(thumbnail));
                button.setPreferredSize(new Dimension(105, 110));
                button.setBackground(elevatedColor);
                button.setFocusPainted(false);
                button.setBorder(
                    BorderFactory.createLineBorder(borderColor)
                );

                button.setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                );

                button.setToolTipText(avatarFile.getName());

                button.addActionListener(e -> {
                    dialog.dispose();
                    openCropEditor(image);
                });

                gallery.add(button);

            } catch (IOException ex) {

                System.err.println(
                    "Could not load avatar " + avatarFile.getName()
                );
            }
        }

        JScrollPane scroll = new JScrollPane(gallery);
        scroll.getViewport().setBackground(panelColor);

        JLabel instruction = createDescription(
            "Select an avatar to crop and adjust it."
        );

        instruction.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 5, 15)
        );

        dialog.add(instruction, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);

        dialog.setVisible(true);
    }

    private void openCropEditor(BufferedImage sourceImage) {

        if (sourceImage == null) {
            return;
        }

        JDialog dialog = new JDialog(
            this,
            "Crop Profile Picture",
            true
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(panelColor);

        CropPanel cropPanel = new CropPanel(sourceImage);

        JPanel previewContainer = new JPanel(new BorderLayout(5, 10));
        previewContainer.setBackground(panelColor);
        previewContainer.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 15)
        );

        JLabel previewHeading = new JLabel("Preview");
        previewHeading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        previewHeading.setForeground(textColor);

        JLabel livePreview = new JLabel();
        livePreview.setPreferredSize(new Dimension(140, 140));
        livePreview.setHorizontalAlignment(SwingConstants.CENTER);
        livePreview.setVerticalAlignment(SwingConstants.CENTER);
        livePreview.setOpaque(true);
        livePreview.setBackground(backgroundColor);
        livePreview.setBorder(
            BorderFactory.createLineBorder(borderColor, 2)
        );

        cropPanel.setPreviewLabel(livePreview);

        previewContainer.add(previewHeading, BorderLayout.NORTH);
        previewContainer.add(livePreview, BorderLayout.CENTER);

        JPanel imageArea = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 15)
        );

        imageArea.setBackground(panelColor);
        imageArea.add(cropPanel);
        imageArea.add(previewContainer);

        JPanel controls = new JPanel(new BorderLayout(10, 10));
        controls.setBackground(panelColor);
        controls.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        JLabel zoomLabel = new JLabel("Zoom");
        zoomLabel.setForeground(textColor);

        JSlider zoomSlider = new JSlider(100, 300, 100);
        zoomSlider.setBackground(panelColor);
        zoomSlider.setForeground(greenColor);
        zoomSlider.setMajorTickSpacing(50);
        zoomSlider.setMinorTickSpacing(25);
        zoomSlider.setPaintTicks(true);
        zoomSlider.setPaintLabels(true);

        zoomSlider.addChangeListener(e ->
            cropPanel.setZoom(zoomSlider.getValue() / 100.0)
        );

        JPanel zoomPanel = new JPanel(new BorderLayout(10, 0));
        zoomPanel.setBackground(panelColor);
        zoomPanel.add(zoomLabel, BorderLayout.WEST);
        zoomPanel.add(zoomSlider, BorderLayout.CENTER);

        controls.add(zoomPanel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        buttons.setBackground(panelColor);

        JButton cancel = createSecondaryButton("Cancel");
        cancel.addActionListener(e -> dialog.dispose());

        JButton confirm = createPrimaryButton("Use This Picture");

        confirm.addActionListener(e -> {

            BufferedImage cropped = cropPanel.getCroppedImage(256);

            if (cropped == null) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Unable to crop this image. Please try again.",
                    "Crop Error",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (saveSellerAvatar(cropped)) {
                dialog.dispose();
            }
        });

        buttons.add(cancel);
        buttons.add(confirm);

        controls.add(buttons, BorderLayout.SOUTH);

        dialog.add(imageArea, BorderLayout.CENTER);
        dialog.add(controls, BorderLayout.SOUTH);

        dialog.setSize(720, 570);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private boolean saveSellerAvatar(BufferedImage croppedImage) {

        try {

            File directory = new File("sparkx-data/avatars");

            if (!directory.exists() && !directory.mkdirs()) {
                throw new IOException(
                    "Could not create the avatar directory."
                );
            }

            String safeUserId = seller.getUserId().replaceAll(
                "[^a-zA-Z0-9_-]",
                "_"
            );

            String fileName = safeUserId + ".jpg";

            File destination = new File(directory, fileName);

            BufferedImage rgbImage = new BufferedImage(
                croppedImage.getWidth(),
                croppedImage.getHeight(),
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D graphics = rgbImage.createGraphics();
            graphics.setColor(Color.WHITE);

            graphics.fillRect(
                0, 0, rgbImage.getWidth(), rgbImage.getHeight()
            );

            graphics.drawImage(croppedImage, 0, 0, null);
            graphics.dispose();

            ImageIO.write(rgbImage, "jpg", destination);

            seller.setAvatar("CUSTOM", fileName);

            marketplaceData.saveUsers();
            loadSellerAvatarPreview();

            JOptionPane.showMessageDialog(
                this,
                "Your profile picture has been updated.",
                "Avatar Updated",
                JOptionPane.INFORMATION_MESSAGE
            );

            return true;

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save your profile picture:\n" + ex.getMessage(),
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // =========================================================
    // IMAGE CROP PANEL
    // =========================================================

    private class CropPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final BufferedImage sourceImage;

        private double zoom = 1.0;

        private int imageX;
        private int imageY;

        private int drawWidth;
        private int drawHeight;

        private boolean initialized = false;

        private int previousMouseX;
        private int previousMouseY;

        private JLabel previewLabel;

        CropPanel(BufferedImage sourceImage) {

            this.sourceImage = sourceImage;

            setPreferredSize(new Dimension(340, 340));
            setMinimumSize(new Dimension(340, 340));
            setBackground(new Color(12, 22, 32));

            setBorder(
                BorderFactory.createLineBorder(borderColor, 1)
            );

            setCursor(
                Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR)
            );

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {
                    previousMouseX = e.getX();
                    previousMouseY = e.getY();
                }
            });

            addMouseMotionListener(new MouseAdapter() {

                @Override
                public void mouseDragged(MouseEvent e) {

                    int deltaX = e.getX() - previousMouseX;
                    int deltaY = e.getY() - previousMouseY;

                    imageX += deltaX;
                    imageY += deltaY;

                    previousMouseX = e.getX();
                    previousMouseY = e.getY();

                    keepImageInsideCrop();

                    repaint();
                    updatePreview();
                }
            });
        }

        void setPreviewLabel(JLabel label) {
            previewLabel = label;
            updatePreview();
        }

        void setZoom(double newZoom) {

            if (!initialized) {
                initializeImage();
            }

            double centerX = getWidth() / 2.0;
            double centerY = getHeight() / 2.0;

            double relativeX = (centerX - imageX) / drawWidth;
            double relativeY = (centerY - imageY) / drawHeight;

            zoom = newZoom;

            calculateImageSize();

            imageX = (int) (centerX - relativeX * drawWidth);
            imageY = (int) (centerY - relativeY * drawHeight);

            keepImageInsideCrop();

            repaint();
            updatePreview();
        }

        private void initializeImage() {

            if (initialized) {
                return;
            }

            calculateImageSize();

            imageX = (getWidth() - drawWidth) / 2;
            imageY = (getHeight() - drawHeight) / 2;

            initialized = true;

            keepImageInsideCrop();
        }

        private void calculateImageSize() {

            int availableWidth = getWidth() - 20;
            int availableHeight = getHeight() - 20;

            double scale = Math.max(
                (double) availableWidth / sourceImage.getWidth(),
                (double) availableHeight / sourceImage.getHeight()
            );

            scale *= zoom;

            drawWidth = Math.max(
                1, (int) (sourceImage.getWidth() * scale)
            );

            drawHeight = Math.max(
                1, (int) (sourceImage.getHeight() * scale)
            );
        }

        private void keepImageInsideCrop() {

            int cropSize = Math.min(getWidth(), getHeight());

            imageX = Math.min(
                0, Math.max(imageX, cropSize - drawWidth)
            );

            imageY = Math.min(
                0, Math.max(imageY, cropSize - drawHeight)
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            if (!initialized) {
                initializeImage();
            }

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int cropSize = Math.min(getWidth(), getHeight());

            g2.setColor(new Color(0, 0, 0, 120));
            g2.fillRect(0, 0, cropSize, cropSize);

            g2.setClip(0, 0, cropSize, cropSize);

            g2.drawImage(
                sourceImage,
                imageX,
                imageY,
                drawWidth,
                drawHeight,
                null
            );

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));

            g2.drawRect(
                0, 0, cropSize - 1, cropSize - 1
            );

            g2.setColor(new Color(255, 255, 255, 110));
            g2.setStroke(new BasicStroke(1));

            int third = cropSize / 3;

            for (int i = 1; i <= 2; i++) {

                g2.drawLine(
                    third * i, 0, third * i, cropSize
                );

                g2.drawLine(
                    0, third * i, cropSize, third * i
                );
            }

            g2.dispose();
        }

        BufferedImage getCroppedImage(int outputSize) {

            if (!initialized) {
                initializeImage();
            }

            int cropSize = Math.min(getWidth(), getHeight());

            if (drawWidth <= 0 || drawHeight <= 0) {
                return null;
            }

            double scaleX =
                (double) sourceImage.getWidth() / drawWidth;

            double scaleY =
                (double) sourceImage.getHeight() / drawHeight;

            int sourceX = (int) Math.round(-imageX * scaleX);
            int sourceY = (int) Math.round(-imageY * scaleY);

            int sourceWidth =
                (int) Math.round(cropSize * scaleX);

            int sourceHeight =
                (int) Math.round(cropSize * scaleY);

            sourceX = Math.max(
                0,
                Math.min(sourceX, sourceImage.getWidth() - 1)
            );

            sourceY = Math.max(
                0,
                Math.min(sourceY, sourceImage.getHeight() - 1)
            );

            sourceWidth = Math.max(
                1,
                Math.min(
                    sourceWidth,
                    sourceImage.getWidth() - sourceX
                )
            );

            sourceHeight = Math.max(
                1,
                Math.min(
                    sourceHeight,
                    sourceImage.getHeight() - sourceY
                )
            );

            BufferedImage cropped = sourceImage.getSubimage(
                sourceX,
                sourceY,
                sourceWidth,
                sourceHeight
            );

            BufferedImage output = new BufferedImage(
                outputSize,
                outputSize,
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g2 = output.createGraphics();

            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, outputSize, outputSize);

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
            );

            g2.drawImage(
                cropped,
                0,
                0,
                outputSize,
                outputSize,
                null
            );

            g2.dispose();

            return output;
        }

        private void updatePreview() {

            if (previewLabel == null || !initialized) {
                return;
            }

            BufferedImage cropped = getCroppedImage(120);

            if (cropped != null) {

                Image preview = cropped.getScaledInstance(
                    120, 120, Image.SCALE_SMOOTH
                );

                previewLabel.setIcon(new ImageIcon(preview));
                previewLabel.setText("");
            }
        }
    }

    // =========================================================
    // SHARED UI COMPONENTS
    // =========================================================

    private JPanel createPagePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(backgroundColor);

        return panel;
    }

    private JPanel createCardPanel() {

        JPanel panel = new JPanel();
        panel.setBackground(panelColor);
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
            )
        );

        return panel;
    }

    private JLabel createHeading(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 23));
        label.setForeground(textColor);

        return label;
    }

    private JLabel createSectionHeading(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(textColor);

        return label;
    }

    private JLabel createDescription(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(mutedColor);

        return label;
    }

    private JPanel createMetricCard(
            String title,
            String value,
            String description) {

        JPanel card = new JPanel(new BorderLayout(0, 9));
        card.setBackground(panelColor);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(17, 16, 17, 16)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        valueLabel.setForeground(greenColor);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        descriptionLabel.setForeground(mutedColor);

        JPanel values = new JPanel();
        values.setLayout(new BoxLayout(values, BoxLayout.Y_AXIS));
        values.setBackground(panelColor);

        values.add(valueLabel);
        values.add(Box.createVerticalStrut(5));
        values.add(descriptionLabel);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(values, BorderLayout.CENTER);

        return card;
    }

    private JPanel createEmptyState(
            String title,
            String description) {

        JPanel empty = new JPanel();
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setBackground(panelColor);
        empty.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(35, 20, 35, 20)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(textColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionLabel.setForeground(mutedColor);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        empty.add(Box.createVerticalGlue());
        empty.add(titleLabel);
        empty.add(Box.createVerticalStrut(8));
        empty.add(descriptionLabel);
        empty.add(Box.createVerticalGlue());

        return empty;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {

        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(borderColor);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(selectionColor);
        table.setSelectionForeground(textColor);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.getTableHeader().setBackground(elevatedColor);
        table.getTableHeader().setForeground(textColor);
        table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        table.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0, borderColor
            )
        );

        table.setRowMargin(2);

        return table;
    }

    private JPanel createSellerProfileInfo(
            String title,
            String value) {

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 8));
        info.setBackground(panelColor);

        info.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(
            value == null || value.trim().isEmpty()
                ? "Not configured"
                : value
        );

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valueLabel.setForeground(textColor);

        info.add(titleLabel);
        info.add(valueLabel);

        return info;
    }

    private JButton createPrimaryButton(String text) {

        JButton button = new RoundedButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(buttonTextColor);
        button.setBackground(greenColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(11, 18, 11, 18)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new RoundedButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(textColor);
        button.setBackground(elevatedColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
            )
        );

        return button;
    }

    // =========================================================
    // ROUNDED BUTTON
    // =========================================================

    private static class RoundedButton extends JButton {

        private static final long serialVersionUID = 1L;

        RoundedButton(String text) {

            super(text);

            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);

            setBorder(
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
            );

            setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color fill = getBackground();

            if (getModel().isPressed()) {
                fill = fill.darker();
            } else if (getModel().isRollover()) {
                fill = fill.brighter();
            }

            g2.setColor(fill);

            g2.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight(),
                14,
                14
            );

            g2.dispose();

            super.paintComponent(graphics);
        }
    }
}
