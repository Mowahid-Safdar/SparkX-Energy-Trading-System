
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

    private MarketplaceData marketplaceData;
    private Buyer buyer;

    private final Color backgroundColor = new Color(16, 28, 41);
    private final Color panelColor = new Color(23, 43, 56);
    private final Color blueColor = new Color(53, 184, 197);
    private final Color textColor = new Color(234, 241, 245);
    private final Color mutedColor = new Color(166, 184, 194);

    private JPanel mainPanel;
    private JTable offersTable;
    private EnergyOffer[] displayedOffers;
    private int displayedOfferCount;

    private JTextArea advisorOutput;
    private JButton advisorButton;
    private GroqService groqService;

    public BuyerDashboard(
            MarketplaceData marketplaceData,
            Buyer buyer) {

        this.marketplaceData = marketplaceData;
        this.buyer = buyer;

        groqService = new GroqService();

        setTitle("SparkX - Buyer Dashboard");
        setJMenuBar(SparkXMenuBar.create(this, marketplaceData));
        setSize(1350, 900);
        setMinimumSize(new Dimension(1100, 750));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        getContentPane().setBackground(backgroundColor);
        setLayout(new BorderLayout(15, 15));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(panelColor);
        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel titleLabel = new JLabel("SparkX | Buyer Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(blueColor);

        JLabel welcomeLabel = new JLabel(
            "Welcome, " + buyer.getFullName()
        );
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        welcomeLabel.setForeground(textColor);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(welcomeLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // MAIN CONTENT
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        );

        add(mainPanel, BorderLayout.CENTER);

        // FOOTER
        JPanel footerPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 12)
        );
        footerPanel.setBackground(backgroundColor);

        JButton purchaseButton =
            new RoundedButton("Purchase Selected Offer");
        styleButton(purchaseButton, blueColor, Color.WHITE);
        purchaseButton.addActionListener(
            e -> purchaseSelectedOffer()
        );

        JButton refreshButton =
            new RoundedButton("Refresh Marketplace");
        styleButton(refreshButton, panelColor, textColor);
        refreshButton.addActionListener(
            e -> refreshDashboard()
        );

        JButton configureButton =
            new RoundedButton("Configure Profile");
        styleButton(configureButton, panelColor, textColor);
        configureButton.addActionListener(
            e -> openProfileScreen()
        );

        JButton logoutButton = new RoundedButton("Logout");
        styleButton(logoutButton, panelColor, textColor);
        logoutButton.addActionListener(e -> {
            new WelcomeScreen(marketplaceData);
            dispose();
        });

        footerPanel.add(purchaseButton);
        footerPanel.add(refreshButton);
        footerPanel.add(configureButton);
        footerPanel.add(logoutButton);

        add(footerPanel, BorderLayout.SOUTH);

        SparkXTheme.apply(this);

        refreshDashboard();

        setVisible(true);

        SparkXTheme.maximize(this);
    }

    private void styleButton(
            JButton button,
            Color background,
            Color foreground) {

        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    private void openProfileScreen() {

        setEnabled(false);

        BuyerProfileScreen profileScreen =
            new BuyerProfileScreen(buyer, marketplaceData);

        profileScreen.addWindowListener(
            new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(
                        java.awt.event.WindowEvent e) {

                    refreshDashboard();
                    setEnabled(true);
                    toFront();
                }
            }
        );
    }

    // REFRESH DASHBOARD
    private void refreshDashboard() {

        mainPanel.removeAll();

        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(backgroundColor);
        contentPanel.setLayout(
            new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );

        // DASHBOARD SECTIONS
        CardLayout sectionLayout = new CardLayout();
        JPanel sectionCards = new JPanel(sectionLayout);
        sectionCards.setBackground(panelColor);

        // MARKETPLACE
        sectionCards.add(
            createBuyerMarketplacePanel(),
            "marketplace"
        );

        // TRANSACTION HISTORY
        sectionCards.add(
            createTransactionHistoryPanel(),
            "history"
        );

        // AI ENERGY ADVISOR
        sectionCards.add(
            createAdvisorPanel(),
            "advisor"
        );

        // PLATFORM SUPPORT
        sectionCards.add(
            new PlatformSupportPanel("Buyer"),
            "support"
        );

        // PROFILE PAGE
        JPanel buyerProfilePage = new JPanel(
            new BorderLayout(0, 12)
        );

        buyerProfilePage.setBackground(backgroundColor);

        buyerProfilePage.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        buyerProfilePage.add(
            createProfilePanel(),
            BorderLayout.CENTER
        );

        JScrollPane buyerProfileScroll = new JScrollPane(
            buyerProfilePage,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        buyerProfileScroll.setBorder(null);

        buyerProfileScroll.getViewport().setBackground(
            backgroundColor
        );

        sectionCards.add(
            buyerProfileScroll,
            "profile"
        );

        // NAVIGATION BUTTONS
        JButton marketplaceButton =
            createSectionButton("Marketplace", true);

        JButton historyButton =
            createSectionButton("Transaction History", false);

        JButton advisorSectionButton =
            createSectionButton("AI Energy Advisor", false);

        JButton supportButton =
            createSectionButton("Platform Support", false);

        JButton profileButton =
            createSectionButton("Profile", false);

        JPanel navigationPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 8)
        );

        navigationPanel.setBackground(backgroundColor);

        navigationPanel.setBorder(
            BorderFactory.createEmptyBorder(2, 0, 8, 0)
        );

        navigationPanel.add(marketplaceButton);
        navigationPanel.add(historyButton);
        navigationPanel.add(advisorSectionButton);
        navigationPanel.add(supportButton);
        navigationPanel.add(profileButton);

        JButton[] sectionButtons = {
            marketplaceButton,
            historyButton,
            advisorSectionButton,
            supportButton,
            profileButton
        };

        marketplaceButton.addActionListener(e -> {
            sectionLayout.show(sectionCards, "marketplace");
            updateSectionButtons(sectionButtons, 0);
        });

        historyButton.addActionListener(e -> {
            sectionLayout.show(sectionCards, "history");
            updateSectionButtons(sectionButtons, 1);
        });

        advisorSectionButton.addActionListener(e -> {
            sectionLayout.show(sectionCards, "advisor");
            updateSectionButtons(sectionButtons, 2);
        });

        supportButton.addActionListener(e -> {
            sectionLayout.show(sectionCards, "support");
            updateSectionButtons(sectionButtons, 3);
        });

        profileButton.addActionListener(e -> {
            sectionLayout.show(sectionCards, "profile");
            updateSectionButtons(sectionButtons, 4);
        });

        sectionCards.setPreferredSize(
            new Dimension(1150, 440)
        );

        sectionCards.setMinimumSize(
            new Dimension(900, 350)
        );

        contentPanel.add(navigationPanel);
        contentPanel.add(sectionCards);

        mainPanel.add(
            contentPanel,
            BorderLayout.CENTER
        );

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // BUYER MARKETPLACE WITH OVERVIEW
    private JPanel createBuyerMarketplacePanel() {

        JPanel marketplaceTab = new JPanel(
            new BorderLayout(0, 15)
        );

        marketplaceTab.setBackground(backgroundColor);

        marketplaceTab.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        marketplaceTab.add(
            createBuyerOverviewPanel(),
            BorderLayout.NORTH
        );

        marketplaceTab.add(
            createMarketplacePanel(),
            BorderLayout.CENTER
        );

        return marketplaceTab;
    }

    // BUYER OVERVIEW
    private JPanel createBuyerOverviewPanel() {

        JPanel overviewPanel = new JPanel(
            new BorderLayout(0, 12)
        );

        overviewPanel.setBackground(backgroundColor);

        JLabel heading = new JLabel("Buyer Overview");

        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 19)
        );

        heading.setForeground(blueColor);

        overviewPanel.add(
            heading,
            BorderLayout.NORTH
        );

        JPanel cardsPanel = new JPanel(
            new GridLayout(1, 3, 14, 0)
        );

        cardsPanel.setBackground(backgroundColor);

        cardsPanel.add(createInfoCard(
            "Remaining Demand",
            String.format("%.2f units", buyer.getRequiredUnits())
        ));

        cardsPanel.add(createInfoCard(
            "Maximum Price / Unit",
            "Rs. " + String.format(
                "%.2f",
                buyer.getMaxPricePerUnit()
            )
        ));

        cardsPanel.add(createInfoCard(
            "Total Spent",
            "Rs. " + String.format(
                "%.2f",
                buyer.getTotalSpent()
            )
        ));

        overviewPanel.add(
            cardsPanel,
            BorderLayout.CENTER
        );

        overviewPanel.setPreferredSize(
            new Dimension(100, 150)
        );

        return overviewPanel;
    }

    // NAVIGATION BUTTONS
    private JButton createSectionButton(
            String text,
            boolean selected) {

        JButton button = new RoundedButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setPreferredSize(
            new Dimension(215, 46)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );

        setSectionButtonState(button, selected);

        return button;
    }

    private void updateSectionButtons(
            JButton[] buttons,
            int selectedIndex) {

        for (int i = 0; i < buttons.length; i++) {
            setSectionButtonState(
                buttons[i],
                i == selectedIndex
            );
        }
    }

    private void setSectionButtonState(
            JButton button,
            boolean selected) {

        Color foreground = selected
            ? new Color(8, 28, 35)
            : textColor;

        button.setBackground(
            selected
                ? blueColor
                : new Color(31, 56, 70)
        );

        button.setForeground(foreground);

        button.putClientProperty(
            "sparkx.customForeground",
            foreground
        );

        button.repaint();
    }

    // MARKETPLACE
    private JPanel createMarketplacePanel() {

        JPanel marketplacePanel = new JPanel(
            new BorderLayout(10, 10)
        );

        marketplacePanel.setBackground(panelColor);

        marketplacePanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel titleLabel = new JLabel(
            "Available Energy Offers"
        );

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        titleLabel.setForeground(blueColor);

        marketplacePanel.add(
            titleLabel,
            BorderLayout.NORTH
        );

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

        if (displayedOfferCount == 0) {

            JLabel emptyLabel = new JLabel(
                "No active energy offers are currently available."
            );

            emptyLabel.setForeground(mutedColor);

            emptyLabel.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            marketplacePanel.add(
                emptyLabel,
                BorderLayout.CENTER
            );

        } else {

            JScrollPane scrollPane =
                new JScrollPane(offersTable);

            scrollPane.getViewport().setBackground(panelColor);

            marketplacePanel.add(
                scrollPane,
                BorderLayout.CENTER
            );
        }

        return marketplacePanel;
    }

    // TRANSACTION HISTORY
    private JPanel createTransactionHistoryPanel() {

        JPanel historyPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        historyPanel.setBackground(panelColor);

        historyPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel titleLabel = new JLabel(
            "Your Purchase History"
        );

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        titleLabel.setForeground(blueColor);

        historyPanel.add(
            titleLabel,
            BorderLayout.NORTH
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

        countLabel.setForeground(mutedColor);

        countLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        historyPanel.add(countLabel, BorderLayout.SOUTH);

        if (buyerTransactionCount == 0) {

            JLabel emptyLabel = new JLabel(
                "You haven't made any purchases yet."
            );

            emptyLabel.setForeground(mutedColor);

            emptyLabel.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            historyPanel.add(
                emptyLabel,
                BorderLayout.CENTER
            );

        } else {

            JScrollPane scrollPane = new JScrollPane(
                historyTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            scrollPane.getViewport().setBackground(panelColor);

            historyPanel.add(
                scrollPane,
                BorderLayout.CENTER
            );
        }

        return historyPanel;
    }

    // AI ENERGY ADVISOR
    private JPanel createAdvisorPanel() {

        JPanel advisorPanel = new JPanel(
            new BorderLayout(12, 12)
        );

        advisorPanel.setBackground(panelColor);

        advisorPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "Your Personal Energy Advisor"
        );

        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        heading.setForeground(blueColor);

        JLabel description = new JLabel(
            "<html>Get a practical offer recommendation based on "
            + "your remaining demand, price limit and marketplace.</html>"
        );

        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        description.setForeground(mutedColor);

        JPanel topPanel = new JPanel(
            new BorderLayout(5, 8)
        );

        topPanel.setBackground(panelColor);
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(description, BorderLayout.CENTER);

        advisorOutput = new JTextArea();
        advisorOutput.setEditable(false);
        advisorOutput.setLineWrap(true);
        advisorOutput.setWrapStyleWord(true);

        advisorOutput.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        advisorOutput.setBackground(backgroundColor);
        advisorOutput.setForeground(textColor);

        advisorOutput.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        advisorOutput.setText(
            "Click the button below to find the most suitable "
            + "energy offer for your remaining demand."
        );

        JScrollPane outputScrollPane =
            new JScrollPane(advisorOutput);

        outputScrollPane.getViewport().setBackground(
            backgroundColor
        );

        advisorButton = new RoundedButton(
            "Get Offer Recommendation"
        );

        styleButton(advisorButton, blueColor, Color.WHITE);

        advisorButton.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        advisorButton.setPreferredSize(
            new Dimension(230, 42)
        );

        advisorButton.addActionListener(
            e -> generateBuyerAdvice()
        );

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        bottomPanel.setBackground(panelColor);
        bottomPanel.add(advisorButton);

        advisorPanel.add(topPanel, BorderLayout.NORTH);
        advisorPanel.add(
            outputScrollPane,
            BorderLayout.CENTER
        );
        advisorPanel.add(bottomPanel, BorderLayout.SOUTH);

        return advisorPanel;
    }

    // GENERATE BUYER ADVICE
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
                            "Purchase "
                            + String.format("%.2f", recommendedUnits)
                            + " units of "
                            + recommendedOffer.getSeller().getEnergySource()
                            + " energy from Offer #"
                            + recommendedOffer.getOfferId()
                            + " at Rs. "
                            + String.format("%.2f", price)
                            + " per unit, for a total payment of Rs. "
                            + String.format("%.2f", totalPayment)
                            + ".";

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

    // BUILD BUYER PROMPT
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

    // EXTRACT AI FIELD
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

    // TABLE STYLING
    private void styleTable(JTable table) {

        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(new Color(57, 79, 91));
        table.setRowHeight(30);

        table.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        table.setSelectionBackground(
            new Color(35, 125, 139)
        );

        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(
            new Color(23, 43, 56)
        );

        table.getTableHeader().setForeground(textColor);

        table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );
    }

    // BUYER PROFILE
    private JPanel createProfilePanel() {

        JPanel outerPanel = new JPanel(
            new BorderLayout(0, 18)
        );

        outerPanel.setBackground(backgroundColor);

        // AVATAR SECTION
        JPanel avatarPanel = new JPanel(
            new BorderLayout(18, 10)
        );

        avatarPanel.setBackground(panelColor);

        avatarPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(48, 76, 91)
                ),
                BorderFactory.createEmptyBorder(
                    18, 22, 18, 22
                )
            )
        );

        JLabel avatarLabel = new JLabel();

        avatarLabel.setPreferredSize(
            new Dimension(120, 120)
        );

        avatarLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        avatarLabel.setVerticalAlignment(
            SwingConstants.CENTER
        );

        avatarLabel.setOpaque(true);

        avatarLabel.setBackground(
            new Color(31, 56, 70)
        );

        avatarLabel.setBorder(
            BorderFactory.createLineBorder(
                new Color(57, 79, 91), 2
            )
        );

        displayBuyerAvatar(avatarLabel);

        JPanel avatarInfo = new JPanel();

        avatarInfo.setBackground(panelColor);

        avatarInfo.setLayout(
            new BoxLayout(avatarInfo, BoxLayout.Y_AXIS)
        );

        JLabel avatarHeading = new JLabel("Profile Picture");

        avatarHeading.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        avatarHeading.setForeground(blueColor);

        JLabel avatarDescription = new JLabel(
            "Choose a built-in avatar or upload your own picture."
        );

        avatarDescription.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        avatarDescription.setForeground(mutedColor);

        JButton selectAvatarButton =
            new RoundedButton("Select Avatar");

        styleButton(
            selectAvatarButton,
            blueColor,
            Color.WHITE
        );

        selectAvatarButton.addActionListener(
            e -> openAvatarGallery(avatarLabel)
        );

        JButton uploadPictureButton =
            new RoundedButton("Upload Picture");

        styleButton(
            uploadPictureButton,
            new Color(31, 56, 70),
            textColor
        );

        uploadPictureButton.addActionListener(
            e -> uploadBuyerAvatar(avatarLabel)
        );

        JPanel avatarButtons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        avatarButtons.setBackground(panelColor);
        avatarButtons.add(selectAvatarButton);
        avatarButtons.add(uploadPictureButton);

        avatarInfo.add(avatarHeading);
        avatarInfo.add(Box.createVerticalStrut(7));
        avatarInfo.add(avatarDescription);
        avatarInfo.add(Box.createVerticalStrut(12));
        avatarInfo.add(avatarButtons);

        avatarPanel.add(avatarLabel, BorderLayout.WEST);
        avatarPanel.add(avatarInfo, BorderLayout.CENTER);

        // BUYER INFORMATION
        JPanel detailsPanel = new JPanel(
            new GridLayout(0, 2, 18, 14)
        );

        detailsPanel.setBackground(panelColor);

        detailsPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(48, 76, 91)
                ),
                BorderFactory.createEmptyBorder(
                    24, 28, 24, 28
                )
            )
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

        outerPanel.add(avatarPanel, BorderLayout.NORTH);
        outerPanel.add(detailsPanel, BorderLayout.CENTER);

        // ACCOUNT DELETION SECTION
        JPanel accountActionsPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 15)
        );

        accountActionsPanel.setBackground(backgroundColor);

        JButton deleteAccountButton =
            new RoundedButton("Delete Account");

        styleButton(
            deleteAccountButton,
            new Color(180, 55, 65),
            Color.WHITE
        );

        deleteAccountButton.addActionListener(
            e -> deleteBuyerAccount()
        );

        accountActionsPanel.add(deleteAccountButton);

        outerPanel.add(
            accountActionsPanel,
            BorderLayout.SOUTH
        );

        return outerPanel;
    }

    // PERMANENTLY DELETE BUYER ACCOUNT
    private void deleteBuyerAccount() {

        // STEP 1: PASSWORD VERIFICATION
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

        // STEP 2: CHECK PASSWORD
        if (!passwordCorrect) {

            JOptionPane.showMessageDialog(
                this,
                "Incorrect password. Your account has not been deleted.",
                "Authentication Failed",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // STEP 3: FINAL CONFIRMATION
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

        // STEP 4: REMOVE ACCOUNT AND RELATED RECORDS
        try {

            marketplaceData.removeUser(buyer);

            JOptionPane.showMessageDialog(
                this,
                "Your SparkX buyer account has been permanently deleted.",
                "Account Deleted",
                JOptionPane.INFORMATION_MESSAGE
            );

            // STEP 5: CLOSE DASHBOARD AND RETURN TO WELCOME SCREEN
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

    private void addProfileDetail(
            JPanel panel,
            String heading,
            String value) {

        JPanel detail = new JPanel();

        detail.setBackground(new Color(31, 56, 70));

        detail.setLayout(
            new BoxLayout(detail, BoxLayout.Y_AXIS)
        );

        detail.setBorder(
            BorderFactory.createEmptyBorder(
                12, 15, 12, 15
            )
        );

        JLabel headingLabel = new JLabel(heading);

        headingLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        headingLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(
            value == null || value.trim().isEmpty()
                ? "Not configured"
                : value
        );

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 15)
        );

        valueLabel.setForeground(textColor);

        detail.add(headingLabel);
        detail.add(Box.createVerticalStrut(6));
        detail.add(valueLabel);

        panel.add(detail);
    }

    // DISPLAY SAVED AVATAR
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
                label.setForeground(mutedColor);
                return;
            }

            File avatarFile = new File(
                "sparkx-data/avatars",
                avatarReference
            );

            if (!avatarFile.exists()) {

                label.setText("No Picture");
                label.setIcon(null);
                label.setForeground(mutedColor);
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

    // BUILT-IN AVATAR GALLERY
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

        galleryPanel.setBackground(backgroundColor);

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
            backgroundColor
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

                avatarButton.setBackground(panelColor);
                avatarButton.setFocusPainted(false);

                avatarButton.setBorder(
                    BorderFactory.createLineBorder(
                        new Color(57, 79, 91), 2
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

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(backgroundColor);

        galleryDialog.add(scrollPane, BorderLayout.CENTER);
        galleryDialog.setSize(650, 420);
        galleryDialog.setLocationRelativeTo(this);
        galleryDialog.setVisible(true);
    }

    // UPLOAD PERSONAL PICTURE
    private void uploadBuyerAvatar(JLabel previewLabel) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose Your Profile Picture");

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

    // AVATAR CROP DIALOG
    private void cropAndSaveBuyerAvatar(
            BufferedImage sourceImage,
            JLabel previewLabel) {

        JDialog cropDialog = new JDialog(
            this,
            "Crop Profile Picture",
            true
        );

        cropDialog.setLayout(new BorderLayout(10, 10));

        cropDialog.getContentPane().setBackground(
            backgroundColor
        );

        CropPanel cropPanel = new CropPanel(sourceImage);

        JLabel previewHeading = new JLabel(
            "Preview",
            SwingConstants.CENTER
        );

        previewHeading.setForeground(blueColor);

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

        previewPanel.setBackground(panelColor);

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

        centerPanel.setBackground(backgroundColor);
        centerPanel.add(cropPanel);
        centerPanel.add(previewPanel);

        JSlider zoomSlider = new JSlider(100, 300, 100);

        zoomSlider.setBackground(backgroundColor);
        zoomSlider.setForeground(textColor);
        zoomSlider.setMajorTickSpacing(50);
        zoomSlider.setMinorTickSpacing(25);
        zoomSlider.setPaintTicks(true);
        zoomSlider.setPaintLabels(true);

        zoomSlider.addChangeListener(e ->
            cropPanel.setZoom(zoomSlider.getValue() / 100.0)
        );

        JPanel zoomPanel = new JPanel(
            new BorderLayout(10, 5)
        );

        zoomPanel.setBackground(backgroundColor);

        zoomPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 25, 5, 25)
        );

        JLabel zoomLabel = new JLabel("Zoom");
        zoomLabel.setForeground(textColor);

        zoomPanel.add(zoomLabel, BorderLayout.NORTH);
        zoomPanel.add(zoomSlider, BorderLayout.CENTER);

        JButton confirmButton =
            new RoundedButton("Use This Picture");

        styleButton(confirmButton, blueColor, Color.WHITE);

        JButton cancelButton =
            new RoundedButton("Cancel");

        styleButton(
            cancelButton,
            new Color(31, 56, 70),
            textColor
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

        buttonPanel.setBackground(backgroundColor);
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(backgroundColor);

        bottomPanel.add(zoomPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        cropDialog.add(centerPanel, BorderLayout.CENTER);
        cropDialog.add(bottomPanel, BorderLayout.SOUTH);

        cropDialog.setSize(720, 570);
        cropDialog.setResizable(false);
        cropDialog.setLocationRelativeTo(this);
        cropDialog.setVisible(true);
    }

    // SAVE AVATAR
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

    // PURCHASE SELECTED OFFER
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

    // INFORMATION CARD
    private JPanel createInfoCard(
            String title,
            String value) {

        JPanel card = new JPanel(
            new BorderLayout(0, 0)
        );

        card.setBackground(panelColor);
        card.setOpaque(true);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(48, 76, 91), 1
                ),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
            )
        );

        JPanel accentBar = new JPanel();

        accentBar.setBackground(blueColor);

        accentBar.setPreferredSize(
            new Dimension(5, 1)
        );

        accentBar.setOpaque(true);

        card.add(accentBar, BorderLayout.WEST);

        JPanel content = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        content.setBackground(panelColor);
        content.setOpaque(true);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                14, 8, 14, 8
            )
        );

        JLabel titleLabel = new JLabel(
            title,
            SwingConstants.CENTER
        );

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        titleLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(
            value,
            SwingConstants.CENTER
        );

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 23)
        );

        valueLabel.setForeground(blueColor);

        content.add(titleLabel);
        content.add(valueLabel);

        card.add(content, BorderLayout.CENTER);

        card.setPreferredSize(
            new Dimension(300, 105)
        );

        card.setMinimumSize(
            new Dimension(180, 105)
        );

        return card;
    }

    // PROFILE LABEL STYLING
    private void styleProfileLabel(JLabel label) {

        label.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        label.setForeground(textColor);
    }

    // IMAGE CROP COMPONENT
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

            setPreferredSize(new Dimension(340, 340));
            setMinimumSize(new Dimension(340, 340));
            setBackground(Color.BLACK);

            setBorder(
                BorderFactory.createLineBorder(
                    new Color(57, 79, 91), 2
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

    // ROUNDED BUTTON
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
                22,
                22
            );

            g2.dispose();

            super.paintComponent(graphics);
        }
    }
}
