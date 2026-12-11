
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

import sparkX.ai.GroqService;
import sparkX.data.MarketplaceData;
import sparkX.model.Buyer;
import sparkX.model.EnergyOffer;
import sparkX.model.Transaction;

public class BuyerDashboard extends JFrame {

    private final MarketplaceData marketplaceData;
    private final Buyer buyer;
    private final GroqService groqService;

    private JPanel sidebarPanel;
    private JPanel mainPanel;
    private JPanel sectionCards;

    private CardLayout sectionLayout;

    private JButton[] navigationButtons;
    private JButton themeButton;

    private JTable offersTable;
    private EnergyOffer[] displayedOffers;
    private int displayedOfferCount;

    private JTextArea advisorOutput;
    private JButton advisorButton;

    private String currentSection = "marketplace";

    private static final String[] SECTION_KEYS = {
        "marketplace",
        "history",
        "advisor",
        "support",
        "profile"
    };

    private static final String[] SECTION_NAMES = {
        "Marketplace",
        "Transaction History",
        "AI Energy Advisor",
        "Platform Support",
        "My Profile"
    };

    public BuyerDashboard(
            MarketplaceData marketplaceData,
            Buyer buyer) {

        this.marketplaceData = marketplaceData;
        this.buyer = buyer;

        this.groqService = new GroqService();

        setTitle("SparkX | Buyer Dashboard");
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new BorderLayout());

        rebuildInterface();

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void rebuildInterface() {

        getContentPane().removeAll();

        getContentPane().setBackground(
            SparkXTheme.background()
        );

        sidebarPanel = createSidebar();

        mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(
            SparkXTheme.background()
        );

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        );

        add(sidebarPanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        refreshDashboard();

        revalidate();
        repaint();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBackground(SparkXTheme.sidebar());

        sidebar.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 0, 1,
                SparkXTheme.border()
            )
        );

        // BRAND
        JPanel brandPanel = new JPanel(
            new BorderLayout(12, 0)
        );

        brandPanel.setBackground(SparkXTheme.sidebar());

        brandPanel.setBorder(
            BorderFactory.createEmptyBorder(
                28, 22, 28, 18
            )
        );

        JPanel logo = new JPanel(new GridBagLayout());

        logo.setPreferredSize(new Dimension(42, 42));
        logo.setBackground(SparkXTheme.green());

        JLabel logoText = new JLabel("S");

        logoText.setFont(
            new Font("Segoe UI", Font.BOLD, 25)
        );

        logoText.setForeground(SparkXTheme.buttonText());

        logo.add(logoText);

        JPanel brandText = new JPanel();

        brandText.setBackground(SparkXTheme.sidebar());

        brandText.setLayout(
            new BoxLayout(brandText, BoxLayout.Y_AXIS)
        );

        JLabel brandName = new JLabel("SparkX");

        brandName.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        brandName.setForeground(SparkXTheme.text());

        JLabel brandSubtitle = new JLabel("ENERGY MARKETPLACE");

        brandSubtitle.setFont(
            new Font("Segoe UI", Font.BOLD, 9)
        );

        brandSubtitle.setForeground(SparkXTheme.muted());

        brandText.add(brandName);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(brandSubtitle);

        brandPanel.add(logo, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // NAVIGATION
        JPanel navigationPanel = new JPanel();

        navigationPanel.setBackground(SparkXTheme.sidebar());

        navigationPanel.setLayout(
            new BoxLayout(navigationPanel, BoxLayout.Y_AXIS)
        );

        navigationPanel.setBorder(
            BorderFactory.createEmptyBorder(
                10, 14, 10, 14
            )
        );

        JLabel navigationHeading = new JLabel("WORKSPACE");

        navigationHeading.setFont(
            new Font("Segoe UI", Font.BOLD, 10)
        );

        navigationHeading.setForeground(SparkXTheme.muted());

        navigationHeading.setBorder(
            BorderFactory.createEmptyBorder(
                0, 12, 12, 0
            )
        );

        navigationHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationPanel.add(navigationHeading);

        navigationButtons = new JButton[SECTION_KEYS.length];

        for (int i = 0; i < SECTION_KEYS.length; i++) {

            final int index = i;

            JButton button = createNavigationButton(
                SECTION_NAMES[i],
                i == 0
            );

            button.setAlignmentX(Component.LEFT_ALIGNMENT);

            button.addActionListener(e ->
                showSection(SECTION_KEYS[index], index)
            );

            navigationButtons[i] = button;

            navigationPanel.add(button);
            navigationPanel.add(Box.createVerticalStrut(6));
        }

        sidebar.add(navigationPanel, BorderLayout.CENTER);

        // SIDEBAR BOTTOM
        JPanel bottomPanel = new JPanel();

        bottomPanel.setBackground(SparkXTheme.sidebar());

        bottomPanel.setLayout(
            new BoxLayout(bottomPanel, BoxLayout.Y_AXIS)
        );

        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(
                12, 14, 22, 14
            )
        );

        JSeparator separator = new JSeparator();

        separator.setForeground(SparkXTheme.border());
        separator.setBackground(SparkXTheme.border());

        separator.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 1)
        );

        bottomPanel.add(separator);
        bottomPanel.add(Box.createVerticalStrut(15));

        themeButton = createNavigationButton(
            SparkXTheme.isDark()
                ? "Switch to Light Mode"
                : "Switch to Dark Mode",
            false
        );

        themeButton.addActionListener(e -> {

            SparkXTheme.toggleTheme();

            rebuildInterface();
        });

        themeButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton logoutButton = createNavigationButton(
            "Log Out",
            false
        );

        logoutButton.setForeground(
            new Color(220, 90, 90)
        );

        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoutButton.addActionListener(e -> {
            new WelcomeScreen(marketplaceData);
            dispose();
        });

        bottomPanel.add(themeButton);
        bottomPanel.add(Box.createVerticalStrut(6));
        bottomPanel.add(logoutButton);

        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavigationButton(
            String text,
            boolean selected) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setPreferredSize(new Dimension(220, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createEmptyBorder(
                0, 14, 0, 10
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        setNavigationButtonState(button, selected);

        return button;
    }

    private void setNavigationButtonState(
            JButton button,
            boolean selected) {

        if (selected) {

            button.setBackground(SparkXTheme.selection());
            button.setForeground(SparkXTheme.green());

        } else {

            button.setBackground(SparkXTheme.sidebar());
            button.setForeground(SparkXTheme.muted());
        }

        button.setOpaque(true);
        button.repaint();
    }

    private void showSection(
            String section,
            int selectedIndex) {

        currentSection = section;

        sectionLayout.show(sectionCards, section);

        for (int i = 0; i < navigationButtons.length; i++) {

            setNavigationButtonState(
                navigationButtons[i],
                i == selectedIndex
            );
        }

        updatePageHeader();
    }

    // =========================================================
    // DASHBOARD CONTENT
    // =========================================================

    private void refreshDashboard() {

        mainPanel.removeAll();

        JPanel headerPanel = createHeaderPanel();

        sectionLayout = new CardLayout();

        sectionCards = new JPanel(sectionLayout);

        sectionCards.setBackground(
            SparkXTheme.background()
        );

        sectionCards.add(
            createBuyerMarketplacePanel(),
            "marketplace"
        );

        sectionCards.add(
            createTransactionHistoryPanel(),
            "history"
        );

        sectionCards.add(
            createAdvisorPanel(),
            "advisor"
        );

        sectionCards.add(
            new PlatformSupportPanel("Buyer"),
            "support"
        );

        sectionCards.add(
            createProfilePage(),
            "profile"
        );

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        mainPanel.add(
            sectionCards,
            BorderLayout.CENTER
        );

        int selectedIndex = 0;

        for (int i = 0; i < SECTION_KEYS.length; i++) {

            if (SECTION_KEYS[i].equals(currentSection)) {
                selectedIndex = i;
                break;
            }
        }

        showSection(currentSection, selectedIndex);

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private JPanel createHeaderPanel() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(
            SparkXTheme.background()
        );

        header.setBorder(
            BorderFactory.createEmptyBorder(
                27, 32, 18, 32
            )
        );

        JPanel titlePanel = new JPanel();

        titlePanel.setBackground(
            SparkXTheme.background()
        );

        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        JLabel pageTitle = new JLabel(
            getSectionTitle(currentSection)
        );

        pageTitle.setName("pageTitle");

        pageTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 25)
        );

        pageTitle.setForeground(
            SparkXTheme.text()
        );

        JLabel subtitle = new JLabel(
            getSectionSubtitle(currentSection)
        );

        subtitle.setName("pageSubtitle");

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitle.setForeground(
            SparkXTheme.muted()
        );

        titlePanel.add(pageTitle);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JPanel userPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        userPanel.setBackground(
            SparkXTheme.background()
        );

        JLabel userInitial = new JLabel(
            getUserInitial()
        );

        userInitial.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        userInitial.setPreferredSize(
            new Dimension(38, 38)
        );

        userInitial.setOpaque(true);
        userInitial.setBackground(
            SparkXTheme.selection()
        );

        userInitial.setForeground(
            SparkXTheme.green()
        );

        userInitial.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        JLabel userName = new JLabel(
            buyer.getFullName()
        );

        userName.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        userName.setForeground(
            SparkXTheme.text()
        );

        userPanel.add(userInitial);
        userPanel.add(userName);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    private void updatePageHeader() {

        if (mainPanel == null) {
            return;
        }

        Component[] components =
            ((BorderLayout) mainPanel.getLayout()).getLayoutComponent(
                BorderLayout.NORTH
            ) instanceof JPanel
                ? ((JPanel) ((BorderLayout) mainPanel.getLayout())
                    .getLayoutComponent(BorderLayout.NORTH)).getComponents()
                : new Component[0];

        for (Component component : components) {

            if (component instanceof JLabel) {

                JLabel label = (JLabel) component;

                if ("pageTitle".equals(label.getName())) {
                    label.setText(getSectionTitle(currentSection));
                }

                if ("pageSubtitle".equals(label.getName())) {
                    label.setText(getSectionSubtitle(currentSection));
                }
            }

            if (component instanceof JPanel) {

                for (Component nested :
                        ((JPanel) component).getComponents()) {

                    if (nested instanceof JLabel) {

                        JLabel label = (JLabel) nested;

                        if ("pageTitle".equals(label.getName())) {
                            label.setText(
                                getSectionTitle(currentSection)
                            );
                        }

                        if ("pageSubtitle".equals(label.getName())) {
                            label.setText(
                                getSectionSubtitle(currentSection)
                            );
                        }
                    }
                }
            }
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private String getSectionTitle(String section) {

        switch (section) {
            case "history":
                return "Transaction History";

            case "advisor":
                return "AI Energy Advisor";

            case "support":
                return "Platform Support";

            case "profile":
                return "My Profile";

            default:
                return "Energy Marketplace";
        }
    }

    private String getSectionSubtitle(String section) {

        switch (section) {
            case "history":
                return "Review your completed energy purchases";

            case "advisor":
                return "Get recommendations based on your energy needs";

            case "support":
                return "Get assistance with your SparkX account";

            case "profile":
                return "Manage your personal information and account";

            default:
                return "Discover and purchase renewable energy";
        }
    }

    private String getUserInitial() {

        String name = buyer.getFullName();

        if (name == null || name.trim().isEmpty()) {
            return "B";
        }

        return name.trim().substring(0, 1).toUpperCase();
    }

    // =========================================================
    // MARKETPLACE
    // =========================================================

    private JPanel createBuyerMarketplacePanel() {

        JPanel page = createPagePanel();

        page.setLayout(
            new BorderLayout(0, 20)
        );

        JPanel overview = createBuyerOverviewPanel();

        JPanel marketplace = createMarketplacePanel();

        page.add(overview, BorderLayout.NORTH);
        page.add(marketplace, BorderLayout.CENTER);

        return page;
    }

    private JPanel createBuyerOverviewPanel() {

        JPanel overview = new JPanel(
            new BorderLayout(0, 14)
        );

        overview.setBackground(
            SparkXTheme.background()
        );

        JLabel heading = createSectionHeading(
            "Your Energy Overview"
        );

        overview.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(
            new GridLayout(1, 3, 16, 0)
        );

        cards.setBackground(
            SparkXTheme.background()
        );

        cards.add(createInfoCard(
            "Remaining Demand",
            String.format(
                "%.2f units",
                buyer.getRequiredUnits()
            ),
            "ENERGY NEEDED"
        ));

        cards.add(createInfoCard(
            "Maximum Price / Unit",
            "Rs. " + String.format(
                "%.2f",
                buyer.getMaxPricePerUnit()
            ),
            "YOUR PRICE LIMIT"
        ));

        cards.add(createInfoCard(
            "Total Spent",
            "Rs. " + String.format(
                "%.2f",
                buyer.getTotalSpent()
            ),
            "PURCHASE HISTORY"
        ));

        overview.add(cards, BorderLayout.CENTER);

        return overview;
    }

    private JPanel createMarketplacePanel() {

        JPanel panel = createSurfacePanel();

        panel.setLayout(
            new BorderLayout(0, 15)
        );

        JPanel titlePanel = new JPanel(
            new BorderLayout()
        );

        titlePanel.setBackground(
            SparkXTheme.panel()
        );

        JLabel title = createSectionHeading(
            "Available Energy Offers"
        );

        JLabel description = new JLabel(
            "Browse active offers from energy producers"
        );

        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        description.setForeground(
            SparkXTheme.muted()
        );

        JPanel titleText = new JPanel();

        titleText.setBackground(
            SparkXTheme.panel()
        );

        titleText.setLayout(
            new BoxLayout(titleText, BoxLayout.Y_AXIS)
        );

        titleText.add(title);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(description);

        titlePanel.add(titleText, BorderLayout.WEST);

        String[] columns = {
            "Offer ID",
            "Seller",
            "Energy Source",
            "Available Units",
            "Price / Unit"
        };

        DefaultTableModel model = new DefaultTableModel(
            columns,
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int totalOffers =
            marketplaceData.getTradingService().getOfferCount();

        displayedOffers = new EnergyOffer[totalOffers];
        displayedOfferCount = 0;

        for (int i = 0; i < totalOffers; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer.isActive()
                    && offer.getRemainingUnits() > 0) {

                displayedOffers[displayedOfferCount] = offer;
                displayedOfferCount++;

                model.addRow(new Object[] {
                    offer.getOfferId(),
                    offer.getSeller().getFullName(),
                    offer.getSeller().getEnergySource(),
                    String.format(
                        "%.2f",
                        offer.getRemainingUnits()
                    ),
                    "Rs. " + String.format(
                        "%.2f",
                        offer.getPricePerUnit()
                    )
                });
            }
        }

        offersTable = new JTable(model);

        styleTable(offersTable);

        offersTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(offersTable);

        styleScrollPane(scrollPane);

        JPanel bottomPanel = new JPanel(
            new BorderLayout()
        );

        bottomPanel.setBackground(
            SparkXTheme.panel()
        );

        JLabel offerCountLabel = new JLabel(
            displayedOfferCount + " active offers available"
        );

        offerCountLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        offerCountLabel.setForeground(
            SparkXTheme.muted()
        );

        JButton purchaseButton = createPrimaryButton(
            "Purchase Selected Offer"
        );

        purchaseButton.addActionListener(
            e -> purchaseSelectedOffer()
        );

        bottomPanel.add(offerCountLabel, BorderLayout.WEST);
        bottomPanel.add(purchaseButton, BorderLayout.EAST);

        if (displayedOfferCount == 0) {

            JPanel emptyPanel = createEmptyState(
                "No active energy offers",
                "There are currently no available offers. Check again later."
            );

            panel.add(titlePanel, BorderLayout.NORTH);
            panel.add(emptyPanel, BorderLayout.CENTER);

        } else {

            panel.add(titlePanel, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);
            panel.add(bottomPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    // =========================================================
    // TRANSACTION HISTORY
    // =========================================================

    private JPanel createTransactionHistoryPanel() {

        JPanel panel = createPagePanel();

        panel.setLayout(
            new BorderLayout()
        );

        JPanel surface = createSurfacePanel();

        surface.setLayout(
            new BorderLayout(0, 16)
        );

        JLabel title = createSectionHeading(
            "Your Purchase History"
        );

        String[] columns = {
            "Transaction ID",
            "Offer ID",
            "Seller",
            "Units Purchased",
            "Price / Unit",
            "Total Paid",
            "Transaction Date"
        };

        DefaultTableModel model = new DefaultTableModel(
            columns,
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int transactionCount =
            marketplaceData.getTradingService()
                .getTransactionCount();

        int buyerTransactionCount = 0;

        DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                "dd MMM yyyy, hh:mm a"
            );

        for (int i = 0; i < transactionCount; i++) {

            Transaction transaction =
                marketplaceData.getTradingService()
                    .getTransaction(i);

            if (transaction.getBuyer().getUserId()
                    .equalsIgnoreCase(buyer.getUserId())) {

                buyerTransactionCount++;

                model.addRow(new Object[] {
                    transaction.getTransactionId(),
                    transaction.getOfferId(),
                    transaction.getSeller().getFullName(),
                    String.format(
                        "%.2f",
                        transaction.getPurchasedUnits()
                    ),
                    "Rs. " + String.format(
                        "%.2f",
                        transaction.getPricePerUnit()
                    ),
                    "Rs. " + String.format(
                        "%.2f",
                        transaction.getTotalAmount()
                    ),
                    transaction.getTransactionDate()
                        .format(dateFormatter)
                });
            }
        }

        JTable historyTable = new JTable(model);

        styleTable(historyTable);

        historyTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        int[] columnWidths = {
            125, 100, 160, 135, 125, 125, 210
        };

        for (int i = 0; i < columnWidths.length; i++) {

            historyTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(columnWidths[i]);
        }

        JLabel countLabel = new JLabel(
            "Total Transactions: " + buyerTransactionCount
        );

        countLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        countLabel.setForeground(
            SparkXTheme.muted()
        );

        surface.add(title, BorderLayout.NORTH);
        surface.add(countLabel, BorderLayout.SOUTH);

        if (buyerTransactionCount == 0) {

            surface.add(
                createEmptyState(
                    "No purchases yet",
                    "Your completed energy purchases will appear here."
                ),
                BorderLayout.CENTER
            );

        } else {

            JScrollPane scrollPane = new JScrollPane(
                historyTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            styleScrollPane(scrollPane);

            surface.add(scrollPane, BorderLayout.CENTER);
        }

        panel.add(surface, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================
    // AI ENERGY ADVISOR
    // =========================================================

    private JPanel createAdvisorPanel() {

        JPanel page = createPagePanel();

        page.setLayout(
            new BorderLayout()
        );

        JPanel advisorPanel = createSurfacePanel();

        advisorPanel.setLayout(
            new BorderLayout(0, 18)
        );

        JPanel headingPanel = new JPanel();

        headingPanel.setBackground(
            SparkXTheme.panel()
        );

        headingPanel.setLayout(
            new BoxLayout(headingPanel, BoxLayout.Y_AXIS)
        );

        JLabel heading = createSectionHeading(
            "Your Personal Energy Advisor"
        );

        JLabel description = new JLabel(
            "Get a practical recommendation based on your demand, "
            + "price limit and available marketplace offers."
        );

        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        description.setForeground(
            SparkXTheme.muted()
        );

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(6));
        headingPanel.add(description);

        advisorOutput = new JTextArea();

        advisorOutput.setEditable(false);
        advisorOutput.setLineWrap(true);
        advisorOutput.setWrapStyleWord(true);

        advisorOutput.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        advisorOutput.setBackground(
            SparkXTheme.input()
        );

        advisorOutput.setForeground(
            SparkXTheme.text()
        );

        advisorOutput.setCaretColor(
            SparkXTheme.text()
        );

        advisorOutput.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        advisorOutput.setText(
            "Your recommendation will appear here.\n\n"
            + "Select the button below to analyse your current "
            + "energy demand and eligible marketplace offers."
        );

        JScrollPane outputScrollPane =
            new JScrollPane(advisorOutput);

        styleScrollPane(outputScrollPane);

        advisorButton = createPrimaryButton(
            "Get Offer Recommendation"
        );

        advisorButton.setPreferredSize(
            new Dimension(235, 44)
        );

        advisorButton.addActionListener(
            e -> generateBuyerAdvice()
        );

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        bottomPanel.setBackground(
            SparkXTheme.panel()
        );

        bottomPanel.add(advisorButton);

        advisorPanel.add(headingPanel, BorderLayout.NORTH);
        advisorPanel.add(outputScrollPane, BorderLayout.CENTER);
        advisorPanel.add(bottomPanel, BorderLayout.SOUTH);

        page.add(advisorPanel, BorderLayout.CENTER);

        return page;
    }

    private void generateBuyerAdvice() {

        if (!buyer.isProfileConfigured()) {

            JOptionPane.showMessageDialog(
                this,
                "Please configure your buyer profile first.",
                "Profile Required",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (buyer.getRequiredUnits() <= 0) {

            advisorOutput.setText(
                "Your energy demand has already been satisfied."
            );

            return;
        }

        boolean suitableOfferFound = false;

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer.isActive()
                    && offer.getRemainingUnits() > 0
                    && offer.getPricePerUnit()
                        <= buyer.getMaxPricePerUnit()) {

                suitableOfferFound = true;
                break;
            }
        }

        if (!suitableOfferFound) {

            advisorOutput.setText(
                "No active energy offer currently meets your "
                + "maximum price of Rs. "
                + String.format(
                    "%.2f",
                    buyer.getMaxPricePerUnit()
                )
                + " per unit."
            );

            return;
        }

        String prompt = buildBuyerPrompt();

        advisorButton.setEnabled(false);
        advisorButton.setText("Analysing Offers...");

        advisorOutput.setText(
            "Analysing your demand and available offers..."
        );

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() throws Exception {
                    return groqService.generateResponse(prompt);
                }

                @Override
                protected void done() {

                    advisorButton.setEnabled(true);

                    advisorButton.setText(
                        "Get Offer Recommendation"
                    );

                    try {

                        String response = get();

                        String recommendedOfferId =
                            extractAIField(response, "OFFER_ID");

                        double recommendedUnits =
                            Double.parseDouble(
                                extractAIField(response, "QUANTITY")
                            );

                        EnergyOffer recommendedOffer = null;

                        int count =
                            marketplaceData.getTradingService()
                                .getOfferCount();

                        for (int i = 0; i < count; i++) {

                            EnergyOffer offer =
                                marketplaceData.getTradingService()
                                    .getOffer(i);

                            if (String.valueOf(offer.getOfferId())
                                    .equalsIgnoreCase(
                                        recommendedOfferId
                                    )) {

                                recommendedOffer = offer;
                                break;
                            }
                        }

                        if (recommendedOffer == null
                                || !recommendedOffer.isActive()
                                || recommendedOffer.getRemainingUnits() <= 0
                                || recommendedOffer.getPricePerUnit()
                                    > buyer.getMaxPricePerUnit()) {

                            throw new IllegalStateException(
                                "AI selected an offer that is no longer "
                                + "available or does not meet your price limit."
                            );
                        }

                        double maximumQuantity = Math.min(
                            buyer.getRequiredUnits(),
                            recommendedOffer.getRemainingUnits()
                        );

                        if (Double.isNaN(recommendedUnits)
                                || Double.isInfinite(recommendedUnits)
                                || recommendedUnits <= 0
                                || recommendedUnits > maximumQuantity) {

                            throw new IllegalStateException(
                                "AI returned an invalid purchase quantity."
                            );
                        }

                        double price =
                            recommendedOffer.getPricePerUnit();

                        double totalPayment =
                            recommendedUnits * price;

                        String advice =
                            "Recommended Purchase\n\n"
                            + "Purchase "
                            + String.format("%.2f", recommendedUnits)
                            + " units of "
                            + recommendedOffer.getSeller().getEnergySource()
                            + " energy from Offer #"
                            + recommendedOffer.getOfferId()
                            + ".\n\nPrice per unit: Rs. "
                            + String.format("%.2f", price)
                            + "\nRecommended quantity: "
                            + String.format("%.2f", recommendedUnits)
                            + " units\nEstimated total: Rs. "
                            + String.format("%.2f", totalPayment)
                            + "\n\nThis is an AI recommendation only. "
                            + "No purchase has been made.";

                        advisorOutput.setText(advice);
                        advisorOutput.setCaretPosition(0);

                    } catch (Exception ex) {

                        Throwable cause = ex.getCause();

                        String error = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                        advisorOutput.setText(
                            "Unable to generate a valid offer "
                            + "recommendation. Please try again.\n\n"
                            + "Details: " + error
                        );

                        advisorOutput.setCaretPosition(0);
                    }
                }
            };

        worker.execute();
    }

    private String buildBuyerPrompt() {

        StringBuilder prompt = new StringBuilder();

        prompt.append(
            "You are the AI Energy Advisor inside SparkX, "
            + "a decentralized peer-to-peer energy trading system.\n\n"
        );

        prompt.append("BUYER INFORMATION\n");

        prompt.append("Buyer: ")
            .append(buyer.getFullName()).append("\n");

        prompt.append("Remaining demand: ")
            .append(buyer.getRequiredUnits())
            .append(" units\n");

        prompt.append("Maximum price per unit: Rs. ")
            .append(buyer.getMaxPricePerUnit()).append("\n");

        prompt.append("Amount already spent: Rs. ")
            .append(buyer.getTotalSpent()).append("\n");

        prompt.append("\nELIGIBLE MARKETPLACE OFFERS\n");

        prompt.append(
            "Only offers at or below the buyer's maximum price "
            + "are listed below.\n"
        );

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer.isActive()
                    && offer.getRemainingUnits() > 0
                    && offer.getPricePerUnit()
                        <= buyer.getMaxPricePerUnit()) {

                prompt.append("\nOffer ID: ")
                    .append(offer.getOfferId());

                prompt.append("\nSeller: ")
                    .append(offer.getSeller().getFullName());

                prompt.append("\nEnergy source: ")
                    .append(offer.getSeller().getEnergySource());

                prompt.append("\nAvailable quantity: ")
                    .append(offer.getRemainingUnits());

                prompt.append("\nPrice per unit: Rs. ")
                    .append(offer.getPricePerUnit());

                prompt.append("\n");
            }
        }

        prompt.append(
            "\nYOUR TASK\n"
            + "Choose the most economical suitable offer for the buyer.\n"
            + "Prefer the lowest price per unit, while ensuring that "
            + "the offer has enough available energy.\n"
            + "Recommend a quantity that does not exceed the buyer's "
            + "remaining demand or the offer's available quantity.\n\n"
        );

        prompt.append("STRICT RESPONSE FORMAT:\n");
        prompt.append("OFFER_ID: [exact offer ID]\n");
        prompt.append("QUANTITY: [numeric quantity]\n\n");

        prompt.append(
            "Return only these two lines. Do not include explanations, "
            + "headings, Markdown, or additional text. Do not invent "
            + "offer IDs, prices, or quantities. Do not claim that "
            + "a purchase has been completed."
        );

        return prompt.toString();
    }

    private String extractAIField(
            String response,
            String key) {

        String[] lines = response.split("\\r?\\n");

        for (String line : lines) {

            String cleanedLine = line.trim();

            if (cleanedLine.startsWith(key + ":")) {

                return cleanedLine.substring(
                    key.length() + 1
                ).trim();
            }
        }

        throw new IllegalStateException(
            "AI response is missing " + key
        );
    }

    // =========================================================
    // PROFILE
    // =========================================================

    private JPanel createProfilePage() {

        JPanel page = createPagePanel();

        page.setLayout(
            new BorderLayout()
        );

        JPanel profilePanel = createProfilePanel();

        JScrollPane scrollPane = new JScrollPane(
            profilePanel,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        styleScrollPane(scrollPane);

        page.add(scrollPane, BorderLayout.CENTER);

        return page;
    }

    private JPanel createProfilePanel() {

        JPanel outerPanel = new JPanel(
            new BorderLayout(0, 18)
        );

        outerPanel.setBackground(
            SparkXTheme.background()
        );

        outerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                0, 0, 10, 0
            )
        );

        // AVATAR SECTION
        JPanel avatarPanel = createSurfacePanel();

        avatarPanel.setLayout(
            new BorderLayout(20, 0)
        );

        JLabel avatarLabel = new JLabel();

        avatarLabel.setPreferredSize(
            new Dimension(116, 116)
        );

        avatarLabel.setMinimumSize(
            new Dimension(116, 116)
        );

        avatarLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        avatarLabel.setVerticalAlignment(
            SwingConstants.CENTER
        );

        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(
            SparkXTheme.selection()
        );

        avatarLabel.setBorder(
            BorderFactory.createLineBorder(
                SparkXTheme.border(), 2
            )
        );

        displayBuyerAvatar(avatarLabel);

        JPanel avatarInfo = new JPanel();

        avatarInfo.setBackground(
            SparkXTheme.panel()
        );

        avatarInfo.setLayout(
            new BoxLayout(avatarInfo, BoxLayout.Y_AXIS)
        );

        JLabel avatarHeading = createSectionHeading(
            "Profile Picture"
        );

        JLabel avatarDescription = new JLabel(
            "Choose a built-in avatar or upload your own picture."
        );

        avatarDescription.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        avatarDescription.setForeground(
            SparkXTheme.muted()
        );

        JButton selectAvatarButton = createPrimaryButton(
            "Select Avatar"
        );

        selectAvatarButton.addActionListener(
            e -> openAvatarGallery(avatarLabel)
        );

        JButton uploadPictureButton = createSecondaryButton(
            "Upload Picture"
        );

        uploadPictureButton.addActionListener(
            e -> uploadBuyerAvatar(avatarLabel)
        );

        JPanel avatarButtons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        avatarButtons.setBackground(
            SparkXTheme.panel()
        );

        avatarButtons.add(selectAvatarButton);
        avatarButtons.add(uploadPictureButton);

        avatarInfo.add(avatarHeading);
        avatarInfo.add(Box.createVerticalStrut(7));
        avatarInfo.add(avatarDescription);
        avatarInfo.add(Box.createVerticalStrut(14));
        avatarInfo.add(avatarButtons);

        avatarPanel.add(avatarLabel, BorderLayout.WEST);
        avatarPanel.add(avatarInfo, BorderLayout.CENTER);

        // BUYER DETAILS
        JPanel detailsPanel = createSurfacePanel();

        detailsPanel.setLayout(
            new GridLayout(0, 2, 14, 14)
        );

        addProfileDetail(
            detailsPanel, "Full Name", buyer.getFullName()
        );

        addProfileDetail(
            detailsPanel, "Email Address", buyer.getEmail()
        );

        addProfileDetail(
            detailsPanel, "Participant ID", buyer.getUserId()
        );

        addProfileDetail(
            detailsPanel, "Participant Role", "Buyer"
        );

        addProfileDetail(
            detailsPanel, "Consumer Type", buyer.getConsumerType()
        );

        addProfileDetail(
            detailsPanel,
            "Remaining Demand",
            String.format("%.2f units", buyer.getRequiredUnits())
        );

        addProfileDetail(
            detailsPanel,
            "Maximum Price per Unit",
            "Rs. " + String.format(
                "%.2f",
                buyer.getMaxPricePerUnit()
            )
        );

        // ACCOUNT ACTIONS
        JPanel accountPanel = createSurfacePanel();

        accountPanel.setLayout(
            new BorderLayout(10, 10)
        );

        JLabel accountHeading = createSectionHeading(
            "Account Management"
        );

        JLabel accountDescription = new JLabel(
            "Permanently remove your SparkX account."
        );

        accountDescription.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        accountDescription.setForeground(
            SparkXTheme.muted()
        );

        JPanel accountText = new JPanel();

        accountText.setBackground(
            SparkXTheme.panel()
        );

        accountText.setLayout(
            new BoxLayout(accountText, BoxLayout.Y_AXIS)
        );

        accountText.add(accountHeading);
        accountText.add(Box.createVerticalStrut(5));
        accountText.add(accountDescription);

        JButton deleteAccountButton = new JButton(
            "Delete Account"
        );

        deleteAccountButton.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        deleteAccountButton.setBackground(
            new Color(180, 55, 65)
        );

        deleteAccountButton.setForeground(Color.WHITE);
        deleteAccountButton.setFocusPainted(false);
        deleteAccountButton.setBorderPainted(false);
        deleteAccountButton.setOpaque(true);

        deleteAccountButton.setBorder(
            BorderFactory.createEmptyBorder(
                11, 18, 11, 18
            )
        );

        deleteAccountButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        deleteAccountButton.addActionListener(
            e -> deleteBuyerAccount()
        );

        accountPanel.add(accountText, BorderLayout.CENTER);
        accountPanel.add(deleteAccountButton, BorderLayout.EAST);

        JPanel content = new JPanel();

        content.setBackground(
            SparkXTheme.background()
        );

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.add(avatarPanel);
        content.add(Box.createVerticalStrut(16));
        content.add(detailsPanel);
        content.add(Box.createVerticalStrut(16));
        content.add(accountPanel);

        outerPanel.add(content, BorderLayout.NORTH);

        return outerPanel;
    }

    private void addProfileDetail(
            JPanel panel,
            String heading,
            String value) {

        JPanel detail = new JPanel();

        detail.setBackground(
            SparkXTheme.panelLight()
        );

        detail.setLayout(
            new BoxLayout(detail, BoxLayout.Y_AXIS)
        );

        detail.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    SparkXTheme.border()
                ),
                BorderFactory.createEmptyBorder(
                    13, 16, 13, 16
                )
            )
        );

        JLabel headingLabel = new JLabel(heading);

        headingLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 11)
        );

        headingLabel.setForeground(
            SparkXTheme.muted()
        );

        JLabel valueLabel = new JLabel(
            value == null || value.trim().isEmpty()
                ? "Not configured"
                : value
        );

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        valueLabel.setForeground(
            SparkXTheme.text()
        );

        detail.add(headingLabel);
        detail.add(Box.createVerticalStrut(7));
        detail.add(valueLabel);

        panel.add(detail);
    }

    // =========================================================
    // ACCOUNT DELETION
    // =========================================================

    private void deleteBuyerAccount() {

        JPasswordField passwordField = new JPasswordField(20);

        JPanel passwordPanel = new JPanel(
            new BorderLayout(5, 10)
        );

        passwordPanel.add(
            new JLabel("Enter your password to continue:"),
            BorderLayout.NORTH
        );

        passwordPanel.add(
            passwordField,
            BorderLayout.CENTER
        );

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

            passwordCorrect = buyer.verifyPassword(
                new String(enteredPassword)
            );

        } finally {

            Arrays.fill(enteredPassword, '\0');
        }

        if (!passwordCorrect) {

            JOptionPane.showMessageDialog(
                this,
                "Incorrect password. Your account has not been deleted.",
                "Authentication Failed",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you absolutely sure you want to permanently delete "
            + "your SparkX account?\n\n"
            + "Participant ID: " + buyer.getUserId()
            + "\nEmail: " + buyer.getEmail()
            + "\n\nYour account and associated marketplace records "
            + "will be permanently removed.\n"
            + "This action cannot be undone.",
            "Confirm Account Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            marketplaceData.removeUser(buyer);

            JOptionPane.showMessageDialog(
                this,
                "Your SparkX buyer account has been permanently deleted.",
                "Account Deleted",
                JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

            new WelcomeScreen(marketplaceData);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Account deletion could not be completed.\n\n"
                + ex.getMessage(),
                "Deletion Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // AVATAR DISPLAY AND SELECTION
    // =========================================================

    private void displayBuyerAvatar(JLabel label) {

        try {

            String avatarType = buyer.getAvatarType();
            String avatarReference = buyer.getAvatarReference();

            if (avatarType == null
                    || avatarType.equals("NONE")
                    || avatarReference == null
                    || avatarReference.trim().isEmpty()) {

                label.setText("No Picture");
                label.setIcon(null);
                label.setForeground(SparkXTheme.muted());
                return;
            }

            File avatarFile = new File(
                "sparkx-data/avatars",
                avatarReference
            );

            if (!avatarFile.exists()) {

                label.setText("No Picture");
                label.setIcon(null);
                label.setForeground(SparkXTheme.muted());
                return;
            }

            BufferedImage image = ImageIO.read(avatarFile);

            if (image == null) {

                label.setText("No Picture");
                label.setIcon(null);
                return;
            }

            Image scaledImage = image.getScaledInstance(
                110,
                110,
                Image.SCALE_SMOOTH
            );

            label.setText("");
            label.setIcon(new ImageIcon(scaledImage));

        } catch (IOException ex) {

            label.setText("No Picture");
            label.setIcon(null);
        }
    }

    private void openAvatarGallery(JLabel previewLabel) {

        File avatarDirectory = new File(
            "src/sparkX/resources/avatars"
        );

        if (!avatarDirectory.exists()
                || !avatarDirectory.isDirectory()) {

            JOptionPane.showMessageDialog(
                this,
                "The built-in avatar folder could not be found:\n"
                + avatarDirectory.getAbsolutePath(),
                "Avatar Folder Missing",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        File[] avatarFiles = avatarDirectory.listFiles(
            file -> {

                String name = file.getName().toLowerCase();

                return file.isFile()
                    && (name.endsWith(".png")
                        || name.endsWith(".jpg")
                        || name.endsWith(".jpeg")
                        || name.endsWith(".gif"));
            }
        );

        if (avatarFiles == null || avatarFiles.length == 0) {

            JOptionPane.showMessageDialog(
                this,
                "No built-in avatar images were found.",
                "No Avatars",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JPanel galleryPanel = new JPanel(
            new GridLayout(0, 5, 12, 12)
        );

        galleryPanel.setBackground(
            SparkXTheme.background()
        );

        galleryPanel.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        JDialog galleryDialog = new JDialog(
            this,
            "Select an Avatar",
            true
        );

        galleryDialog.setLayout(new BorderLayout());

        galleryDialog.getContentPane().setBackground(
            SparkXTheme.background()
        );

        for (File avatarFile : avatarFiles) {

            try {

                BufferedImage image = ImageIO.read(avatarFile);

                if (image == null) {
                    continue;
                }

                Image scaled = image.getScaledInstance(
                    90,
                    90,
                    Image.SCALE_SMOOTH
                );

                JButton avatarButton = new JButton(
                    new ImageIcon(scaled)
                );

                avatarButton.setPreferredSize(
                    new Dimension(105, 110)
                );

                avatarButton.setBackground(
                    SparkXTheme.panel()
                );

                avatarButton.setFocusPainted(false);

                avatarButton.setBorder(
                    BorderFactory.createLineBorder(
                        SparkXTheme.border(), 2
                    )
                );

                avatarButton.setCursor(
                    Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                    )
                );

                avatarButton.addActionListener(e -> {
                    galleryDialog.dispose();
                    cropAndSaveBuyerAvatar(image, previewLabel);
                });

                galleryPanel.add(avatarButton);

            } catch (IOException ex) {
                // Skip unreadable image files.
            }
        }

        JScrollPane scrollPane = new JScrollPane(galleryPanel);

        styleScrollPane(scrollPane);

        galleryDialog.add(scrollPane, BorderLayout.CENTER);
        galleryDialog.setSize(650, 420);
        galleryDialog.setLocationRelativeTo(this);
        galleryDialog.setVisible(true);
    }

    private void uploadBuyerAvatar(JLabel previewLabel) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
            "Choose Your Profile Picture"
        );

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "Image Files",
                "png", "jpg", "jpeg", "gif"
            )
        );

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {

            BufferedImage image = ImageIO.read(
                chooser.getSelectedFile()
            );

            if (image == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "The selected file is not a supported image.",
                    "Invalid Image",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            cropAndSaveBuyerAvatar(image, previewLabel);

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to open the selected image:\n"
                + ex.getMessage(),
                "Image Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // AVATAR CROPPING
    // =========================================================

    private void cropAndSaveBuyerAvatar(
            BufferedImage sourceImage,
            JLabel previewLabel) {

        JDialog cropDialog = new JDialog(
            this,
            "Crop Profile Picture",
            true
        );

        cropDialog.setLayout(
            new BorderLayout(10, 10)
        );

        cropDialog.getContentPane().setBackground(
            SparkXTheme.background()
        );

        CropPanel cropPanel = new CropPanel(sourceImage);

        JLabel previewHeading = new JLabel(
            "Preview",
            SwingConstants.CENTER
        );

        previewHeading.setForeground(
            SparkXTheme.green()
        );

        previewHeading.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        JLabel cropPreview = new JLabel(
            new ImageIcon(cropPanel.getCroppedImage(120)),
            SwingConstants.CENTER
        );

        cropPreview.setPreferredSize(
            new Dimension(140, 140)
        );

        JPanel previewPanel = new JPanel(
            new BorderLayout(5, 10)
        );

        previewPanel.setBackground(
            SparkXTheme.panel()
        );

        previewPanel.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        previewPanel.add(
            previewHeading,
            BorderLayout.NORTH
        );

        previewPanel.add(
            cropPreview,
            BorderLayout.CENTER
        );

        cropPanel.setPreviewLabel(cropPreview);

        JPanel centerPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 15)
        );

        centerPanel.setBackground(
            SparkXTheme.background()
        );

        centerPanel.add(cropPanel);
        centerPanel.add(previewPanel);

        JSlider zoomSlider = new JSlider(100, 300, 100);

        zoomSlider.setBackground(
            SparkXTheme.background()
        );

        zoomSlider.setForeground(
            SparkXTheme.text()
        );

        zoomSlider.setMajorTickSpacing(50);
        zoomSlider.setMinorTickSpacing(25);
        zoomSlider.setPaintTicks(true);
        zoomSlider.setPaintLabels(true);

        zoomSlider.addChangeListener(e ->
            cropPanel.setZoom(
                zoomSlider.getValue() / 100.0
            )
        );

        JPanel zoomPanel = new JPanel(
            new BorderLayout(10, 5)
        );

        zoomPanel.setBackground(
            SparkXTheme.background()
        );

        zoomPanel.setBorder(
            BorderFactory.createEmptyBorder(
                5, 25, 5, 25
            )
        );

        JLabel zoomLabel = new JLabel("Zoom");

        zoomLabel.setForeground(
            SparkXTheme.text()
        );

        zoomPanel.add(zoomLabel, BorderLayout.NORTH);
        zoomPanel.add(zoomSlider, BorderLayout.CENTER);

        JButton confirmButton = createPrimaryButton(
            "Use This Picture"
        );

        JButton cancelButton = createSecondaryButton(
            "Cancel"
        );

        confirmButton.addActionListener(e -> {

            BufferedImage croppedImage =
                cropPanel.getCroppedImage(256);

            if (croppedImage == null) {
                return;
            }

            if (saveBuyerAvatar(croppedImage, previewLabel)) {
                cropDialog.dispose();
            }
        });

        cancelButton.addActionListener(
            e -> cropDialog.dispose()
        );

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 12)
        );

        buttonPanel.setBackground(
            SparkXTheme.background()
        );

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        JPanel bottomPanel = new JPanel(
            new BorderLayout()
        );

        bottomPanel.setBackground(
            SparkXTheme.background()
        );

        bottomPanel.add(zoomPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        cropDialog.add(centerPanel, BorderLayout.CENTER);
        cropDialog.add(bottomPanel, BorderLayout.SOUTH);

        cropDialog.setSize(720, 570);
        cropDialog.setResizable(false);
        cropDialog.setLocationRelativeTo(this);
        cropDialog.setVisible(true);
    }

    private boolean saveBuyerAvatar(
            BufferedImage image,
            JLabel previewLabel) {

        try {

            File avatarDirectory = new File(
                "sparkx-data/avatars"
            );

            if (!avatarDirectory.exists()
                    && !avatarDirectory.mkdirs()) {

                throw new IOException(
                    "Could not create the avatar storage folder."
                );
            }

            String avatarFileName =
                buyer.getUserId() + ".jpg";

            File destination = new File(
                avatarDirectory,
                avatarFileName
            );

            BufferedImage rgbImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D graphics = rgbImage.createGraphics();

            graphics.setColor(Color.WHITE);

            graphics.fillRect(
                0,
                0,
                rgbImage.getWidth(),
                rgbImage.getHeight()
            );

            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();

            boolean written = ImageIO.write(
                rgbImage,
                "jpg",
                destination
            );

            if (!written) {

                throw new IOException(
                    "No JPEG image writer is available."
                );
            }

            buyer.setAvatar("CUSTOM", avatarFileName);

            marketplaceData.saveUsers();

            displayBuyerAvatar(previewLabel);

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
                "Unable to save your profile picture:\n"
                + ex.getMessage(),
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // =========================================================
    // PURCHASE PROCESSING
    // =========================================================

    private void purchaseSelectedOffer() {

        if (!buyer.isProfileConfigured()) {

            JOptionPane.showMessageDialog(
                this,
                "Please configure your buyer profile first.",
                "Profile Required",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (offersTable == null
                || offersTable.getSelectedRow() == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an energy offer first.",
                "No Offer Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int selectedRow = offersTable.getSelectedRow();

        EnergyOffer selectedOffer =
            displayedOffers[selectedRow];

        if (selectedOffer == null
                || !selectedOffer.isActive()
                || selectedOffer.getRemainingUnits() <= 0) {

            JOptionPane.showMessageDialog(
                this,
                "This offer is no longer available. "
                + "Please refresh the marketplace.",
                "Offer Unavailable",
                JOptionPane.WARNING_MESSAGE
            );

            refreshDashboard();
            return;
        }

        double demand = buyer.getRequiredUnits();

        if (demand <= 0) {

            JOptionPane.showMessageDialog(
                this,
                "Your energy demand has already been satisfied.",
                "Demand Satisfied",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        double maximumPurchase = Math.min(
            demand,
            selectedOffer.getRemainingUnits()
        );

        String input = JOptionPane.showInputDialog(
            this,
            "Selected Offer: " + selectedOffer.getOfferId()
            + "\nSeller: "
            + selectedOffer.getSeller().getFullName()
            + "\nAvailable Units: "
            + String.format(
                "%.2f",
                selectedOffer.getRemainingUnits()
            )
            + "\nYour Remaining Demand: "
            + String.format("%.2f", demand)
            + "\nPrice Per Unit: Rs. "
            + String.format(
                "%.2f",
                selectedOffer.getPricePerUnit()
            )
            + "\n\nMaximum units you can purchase: "
            + String.format("%.2f", maximumPurchase)
            + "\n\nEnter purchase quantity:",
            "Purchase Energy",
            JOptionPane.QUESTION_MESSAGE
        );

        if (input == null) {
            return;
        }

        try {

            double units = Double.parseDouble(input.trim());

            if (Double.isNaN(units)
                    || Double.isInfinite(units)
                    || units <= 0
                    || units > maximumPurchase) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a quantity greater than 0 and no more than "
                    + String.format("%.2f", maximumPurchase)
                    + " units.",
                    "Invalid Quantity",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            double totalCost =
                units * selectedOffer.getPricePerUnit();

            int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Confirm your purchase?\n\n"
                + "Offer ID: " + selectedOffer.getOfferId()
                + "\nUnits: " + String.format("%.2f", units)
                + "\nTotal Cost: Rs. "
                + String.format("%.2f", totalCost),
                "Confirm Purchase",
                JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            marketplaceData.getTradingService().buyUnits(
                buyer,
                selectedOffer,
                units
            );

            marketplaceData.saveUsers();

            refreshDashboard();

            JOptionPane.showMessageDialog(
                this,
                "Purchase completed successfully!\n\n"
                + "Energy Purchased: "
                + String.format("%.2f", units)
                + " units\nTotal Paid: Rs. "
                + String.format("%.2f", totalCost)
                + "\nRemaining Demand: "
                + String.format(
                    "%.2f",
                    buyer.getRequiredUnits()
                ),
                "Purchase Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric quantity.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Purchase Failed",
                JOptionPane.ERROR_MESSAGE
            );

            refreshDashboard();
        }
    }

    // =========================================================
    // SHARED UI COMPONENTS
    // =========================================================

    private JPanel createPagePanel() {

        JPanel panel = new JPanel(
            new BorderLayout()
        );

        panel.setBackground(
            SparkXTheme.background()
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                8, 32, 30, 32
            )
        );

        return panel;
    }

    private JPanel createSurfacePanel() {

        JPanel panel = new JPanel();

        panel.setBackground(
            SparkXTheme.panel()
        );

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    SparkXTheme.border()
                ),
                BorderFactory.createEmptyBorder(
                    20, 22, 20, 22
                )
            )
        );

        return panel;
    }

    private JLabel createSectionHeading(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        label.setForeground(
            SparkXTheme.text()
        );

        return label;
    }

    private JButton createPrimaryButton(String text) {

        JButton button = new RoundedButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setBackground(
            SparkXTheme.green()
        );

        button.setForeground(
            SparkXTheme.buttonText()
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(
                11, 19, 11, 19
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new RoundedButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setBackground(
            SparkXTheme.panelLight()
        );

        button.setForeground(
            SparkXTheme.text()
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(
                11, 19, 11, 19
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JPanel createInfoCard(
            String title,
            String value,
            String description) {

        JPanel card = new JPanel(
            new BorderLayout(0, 12)
        );

        card.setBackground(
            SparkXTheme.panel()
        );

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    SparkXTheme.border()
                ),
                BorderFactory.createEmptyBorder(
                    17, 19, 17, 19
                )
            )
        );

        JPanel top = new JPanel(
            new BorderLayout()
        );

        top.setBackground(
            SparkXTheme.panel()
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        titleLabel.setForeground(
            SparkXTheme.muted()
        );

        JLabel accent = new JLabel("●");

        accent.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        accent.setForeground(
            SparkXTheme.green()
        );

        top.add(titleLabel, BorderLayout.WEST);
        top.add(accent, BorderLayout.EAST);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        valueLabel.setForeground(
            SparkXTheme.text()
        );

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 9)
        );

        descriptionLabel.setForeground(
            SparkXTheme.green()
        );

        JPanel bottom = new JPanel();

        bottom.setBackground(
            SparkXTheme.panel()
        );

        bottom.setLayout(
            new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        bottom.add(valueLabel);
        bottom.add(Box.createVerticalStrut(5));
        bottom.add(descriptionLabel);

        card.add(top, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);

        return card;
    }

    private JPanel createEmptyState(
            String heading,
            String description) {

        JPanel panel = new JPanel(
            new GridBagLayout()
        );

        panel.setBackground(
            SparkXTheme.panel()
        );

        JPanel content = new JPanel();

        content.setBackground(
            SparkXTheme.panel()
        );

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel(heading);

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        title.setForeground(
            SparkXTheme.text()
        );

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel detail = new JLabel(description);

        detail.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        detail.setForeground(
            SparkXTheme.muted()
        );

        detail.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(detail);

        panel.add(content);

        return panel;
    }

    private void styleTable(JTable table) {

        table.setBackground(
            SparkXTheme.panel()
        );

        table.setForeground(
            SparkXTheme.text()
        );

        table.setGridColor(
            SparkXTheme.border()
        );

        table.setRowHeight(38);

        table.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        table.setSelectionBackground(
            SparkXTheme.selection()
        );

        table.setSelectionForeground(
            SparkXTheme.text()
        );

        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setIntercellSpacing(
            new Dimension(0, 1)
        );

        table.getTableHeader().setBackground(
            SparkXTheme.panelLight()
        );

        table.getTableHeader().setForeground(
            SparkXTheme.muted()
        );

        table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 42)
        );

        table.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0,
                SparkXTheme.border()
            )
        );
    }

    private void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                SparkXTheme.border()
            )
        );

        scrollPane.getViewport().setBackground(
            SparkXTheme.panel()
        );

        scrollPane.setBackground(
            SparkXTheme.panel()
        );
    }

    // =========================================================
    // IMAGE CROP COMPONENT
    // =========================================================

    private class CropPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final BufferedImage sourceImage;

        private double zoom = 1.0;
        private double imageX;
        private double imageY;
        private double drawWidth;
        private double drawHeight;

        private boolean initialized = false;

        private int previousMouseX;
        private int previousMouseY;

        private JLabel previewLabel;

        CropPanel(BufferedImage sourceImage) {

            this.sourceImage = sourceImage;

            setPreferredSize(
                new Dimension(340, 340)
            );

            setMinimumSize(
                new Dimension(340, 340)
            );

            setBackground(Color.BLACK);

            setBorder(
                BorderFactory.createLineBorder(
                    SparkXTheme.border(), 2
                )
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

                    imageX += e.getX() - previousMouseX;
                    imageY += e.getY() - previousMouseY;

                    previousMouseX = e.getX();
                    previousMouseY = e.getY();

                    clampImagePosition();

                    repaint();
                    updatePreview();
                }
            });
        }

        void setPreviewLabel(JLabel label) {

            previewLabel = label;
            updatePreview();
        }

        private void calculateImageSize() {

            if (getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            double baseScale = Math.max(
                getWidth() / (double) sourceImage.getWidth(),
                getHeight() / (double) sourceImage.getHeight()
            );

            double scale = baseScale * zoom;

            drawWidth = sourceImage.getWidth() * scale;
            drawHeight = sourceImage.getHeight() * scale;

            if (!initialized) {

                imageX = (getWidth() - drawWidth) / 2.0;
                imageY = (getHeight() - drawHeight) / 2.0;

                initialized = true;
            }
        }

        void setZoom(double newZoom) {

            calculateImageSize();

            double centerX = getWidth() / 2.0;
            double centerY = getHeight() / 2.0;

            double imagePointX =
                (centerX - imageX) / drawWidth;

            double imagePointY =
                (centerY - imageY) / drawHeight;

            zoom = newZoom;

            double baseScale = Math.max(
                getWidth() / (double) sourceImage.getWidth(),
                getHeight() / (double) sourceImage.getHeight()
            );

            double scale = baseScale * zoom;

            drawWidth = sourceImage.getWidth() * scale;
            drawHeight = sourceImage.getHeight() * scale;

            imageX = centerX - imagePointX * drawWidth;
            imageY = centerY - imagePointY * drawHeight;

            clampImagePosition();

            repaint();
            updatePreview();
        }

        private void clampImagePosition() {

            if (drawWidth <= 0 || drawHeight <= 0) {
                return;
            }

            imageX = Math.min(
                0,
                Math.max(getWidth() - drawWidth, imageX)
            );

            imageY = Math.min(
                0,
                Math.max(getHeight() - drawHeight, imageY)
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            if (sourceImage == null) {
                return;
            }

            calculateImageSize();
            clampImagePosition();

            Graphics2D g2 =
                (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.drawImage(
                sourceImage,
                (int) imageX,
                (int) imageY,
                (int) drawWidth,
                (int) drawHeight,
                null
            );

            g2.dispose();
        }

        BufferedImage getCroppedImage(int outputSize) {

            calculateImageSize();

            if (drawWidth <= 0 || drawHeight <= 0) {
                return null;
            }

            double scaleX =
                drawWidth / sourceImage.getWidth();

            double scaleY =
                drawHeight / sourceImage.getHeight();

            int sourceX = (int) Math.round(-imageX / scaleX);
            int sourceY = (int) Math.round(-imageY / scaleY);

            int sourceWidth = (int) Math.round(
                getWidth() / scaleX
            );

            int sourceHeight = (int) Math.round(
                getHeight() / scaleY
            );

            sourceX = Math.max(0, sourceX);
            sourceY = Math.max(0, sourceY);

            sourceWidth = Math.min(
                sourceWidth,
                sourceImage.getWidth() - sourceX
            );

            sourceHeight = Math.min(
                sourceHeight,
                sourceImage.getHeight() - sourceY
            );

            int cropSize = Math.min(
                sourceWidth,
                sourceHeight
            );

            if (cropSize <= 0) {
                return null;
            }

            BufferedImage cropped = sourceImage.getSubimage(
                sourceX,
                sourceY,
                cropSize,
                cropSize
            );

            BufferedImage output = new BufferedImage(
                outputSize,
                outputSize,
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g2 = output.createGraphics();

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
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

            if (previewLabel == null
                    || getWidth() <= 0
                    || getHeight() <= 0) {

                return;
            }

            BufferedImage preview = getCroppedImage(120);

            if (preview != null) {

                previewLabel.setIcon(
                    new ImageIcon(preview)
                );
            }
        }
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
                BorderFactory.createEmptyBorder(
                    10, 18, 10, 18
                )
            );

            setCursor(
                Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                )
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g2 =
                (Graphics2D) graphics.create();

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
                12,
                12
            );

            g2.dispose();

            super.paintComponent(graphics);
        }
    }
}
