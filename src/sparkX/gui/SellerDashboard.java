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

    private MarketplaceData marketplaceData;
    private Seller seller;

    private final Color backgroundColor = new Color(16, 28, 41);
    private final Color panelColor = new Color(23, 43, 56);
    private final Color greenColor = new Color(0, 201, 141);
    private final Color blueColor = new Color(53, 184, 197);
    private final Color textColor = new Color(234, 241, 245);
    private final Color mutedColor = new Color(166, 184, 194);

    private JPanel mainPanel;
    private JLabel avatarPreviewLabel;

    public SellerDashboard(
            MarketplaceData marketplaceData,
            Seller seller) {

        this.marketplaceData = marketplaceData;
        this.seller = seller;

        setTitle("SparkX - Seller Dashboard");
        setJMenuBar(SparkXMenuBar.create(this, marketplaceData));
        setSize(1350, 900);
        setMinimumSize(new Dimension(1050, 700));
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

        JLabel titleLabel = new JLabel("SparkX | Seller Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(greenColor);

        JLabel welcomeLabel = new JLabel(
            "Welcome, " + seller.getFullName()
        );
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        welcomeLabel.setForeground(textColor);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(welcomeLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // MAIN CONTENT
        mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 30, 10, 30)
        );

        add(mainPanel, BorderLayout.CENTER);

        // FOOTER BUTTONS
        JPanel footerPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 12)
        );
        footerPanel.setBackground(backgroundColor);

        JButton generateButton =
            new RoundedButton("Generate Daily Energy");
        styleButton(generateButton, greenColor, Color.BLACK);
        generateButton.addActionListener(e -> generateEnergy());

        JButton publishButton =
            new RoundedButton("Publish Offer");
        styleButton(publishButton, blueColor, Color.WHITE);
        publishButton.addActionListener(e -> publishOffer());

        JButton configureButton =
            new RoundedButton("Configure Profile");
        styleButton(configureButton, panelColor, textColor);
        configureButton.addActionListener(e -> openProfileScreen());

        JButton refreshButton =
            new RoundedButton("Refresh Dashboard");
        styleButton(refreshButton, panelColor, textColor);
        refreshButton.addActionListener(e -> refreshDashboard());

        JButton logoutButton = new RoundedButton("Logout");
        styleButton(logoutButton, panelColor, textColor);

        logoutButton.addActionListener(e -> {
            new WelcomeScreen(marketplaceData);
            dispose();
        });

        footerPanel.add(generateButton);
        footerPanel.add(publishButton);
        footerPanel.add(configureButton);
        footerPanel.add(refreshButton);
        footerPanel.add(logoutButton);

        add(footerPanel, BorderLayout.SOUTH);

        SparkXTheme.apply(this);
        refreshDashboard();

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // COMMON BUTTON STYLING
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

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }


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

            // Check whether this seller still exists.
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

    // GENERATES DAILY ENERGY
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

    // PUBLISHES AVAILABLE ENERGY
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


private void refreshDashboard() {

    mainPanel.removeAll();

    JPanel contentPanel = new JPanel(
        new BorderLayout(0, 10)
    );

    contentPanel.setBackground(backgroundColor);

    CardLayout sectionLayout = new CardLayout();

    JPanel sectionCards = new JPanel(sectionLayout);
    sectionCards.setBackground(panelColor);

    // Existing seller sections
    sectionCards.add(
        createSellerMarketplacePanel(),
        "offers"
    );

    sectionCards.add(
        createMarketplaceBrowsePanel(),
        "marketplace"
    );

    sectionCards.add(
        createSalesHistoryPanel(),
        "sales"
    );

    sectionCards.add(
        createSellerAdvisorPanel(),
        "advisor"
    );

    sectionCards.add(
        new PlatformSupportPanel("Seller"),
        "support"
    );

    sectionCards.add(
        createProfilePanel(),
        "profile"
    );

    // Navigation buttons
    JButton offersButton =
        createSectionButton("My Offers", true);

    JButton marketplaceButton =
        createSectionButton("Marketplace", false);

    JButton salesButton =
        createSectionButton("Sales History", false);

    JButton advisorButton =
        createSectionButton("Seller AI Advisor", false);

    JButton supportButton =
        createSectionButton("Platform Support", false);

    JButton profileButton =
        createSectionButton("Profile", false);

    JPanel navigationPanel = new JPanel(
        new FlowLayout(FlowLayout.CENTER, 8, 8)
    );

    navigationPanel.setBackground(backgroundColor);

    navigationPanel.setBorder(
        BorderFactory.createEmptyBorder(2, 0, 8, 0)
    );

    navigationPanel.add(offersButton);
    navigationPanel.add(marketplaceButton);
    navigationPanel.add(salesButton);
    navigationPanel.add(advisorButton);
    navigationPanel.add(supportButton);
    navigationPanel.add(profileButton);

    JButton[] sectionButtons = {
        offersButton,
        marketplaceButton,
        salesButton,
        advisorButton,
        supportButton,
        profileButton
    };

    offersButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "offers");
        updateSectionButtons(sectionButtons, 0);
    });

    marketplaceButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "marketplace");
        updateSectionButtons(sectionButtons, 1);
    });

    salesButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "sales");
        updateSectionButtons(sectionButtons, 2);
    });

    advisorButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "advisor");
        updateSectionButtons(sectionButtons, 3);
    });

    supportButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "support");
        updateSectionButtons(sectionButtons, 4);
    });

    profileButton.addActionListener(e -> {
        sectionLayout.show(sectionCards, "profile");
        updateSectionButtons(sectionButtons, 5);
    });

    contentPanel.add(
        navigationPanel,
        BorderLayout.NORTH
    );

    contentPanel.add(
        sectionCards,
        BorderLayout.CENTER
    );

    mainPanel.add(
        contentPanel,
        BorderLayout.CENTER
    );

    mainPanel.revalidate();
    mainPanel.repaint();
}


    // SELLER MARKETPLACE TAB: OVERVIEW + PUBLISHED OFFERS
    private JPanel createSellerMarketplacePanel() {

        JPanel marketplaceTab = new JPanel(
            new BorderLayout(0, 15)
        );

        marketplaceTab.setBackground(panelColor);

        marketplaceTab.setBorder(
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        marketplaceTab.add(
            createSellerOverviewPanel(),
            BorderLayout.NORTH
        );

        marketplaceTab.add(
            createOffersPanel(),
            BorderLayout.CENTER
        );

        return marketplaceTab;
    }
    

private JPanel createMarketplaceBrowsePanel() {

    JPanel marketplacePanel = new JPanel(
        new BorderLayout(10, 12)
    );

    marketplacePanel.setBackground(panelColor);

    marketplacePanel.setBorder(
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    );

    // Heading
    JPanel headingPanel = new JPanel(
        new BorderLayout(0, 6)
    );

    headingPanel.setBackground(panelColor);

    JLabel titleLabel = new JLabel(
        "Energy Marketplace"
    );

    titleLabel.setFont(
        new Font("Segoe UI", Font.BOLD, 21)
    );

    titleLabel.setForeground(greenColor);

    JLabel descriptionLabel = new JLabel(
        "Browse available energy offers published by platform participants."
    );

    descriptionLabel.setFont(
        new Font("Segoe UI", Font.PLAIN, 13)
    );

    descriptionLabel.setForeground(mutedColor);

    headingPanel.add(
        titleLabel,
        BorderLayout.NORTH
    );

    headingPanel.add(
        descriptionLabel,
        BorderLayout.CENTER
    );

    marketplacePanel.add(
        headingPanel,
        BorderLayout.NORTH
    );

    // Marketplace table
    String[] columns = {
        "Offer ID",
        "Seller",
        "Energy Source",
        "Available Units",
        "Price / Unit",
        "Offer Value"
    };

    DefaultTableModel model = new DefaultTableModel(
        columns,
        0
    ) {
        @Override
        public boolean isCellEditable(
                int row,
                int column) {
            return false;
        }
    };

    int offerCount =
        marketplaceData.getTradingService().getOfferCount();

    int activeOfferCount = 0;

    for (int i = 0; i < offerCount; i++) {

        EnergyOffer offer =
            marketplaceData.getTradingService().getOffer(i);

        // Only display offers that are active
        // and still have units available.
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

        double remainingUnits =
            offer.getRemainingUnits();

        double price =
            offer.getPricePerUnit();

        double offerValue =
            remainingUnits * price;

        model.addRow(new Object[] {
            offer.getOfferId(),
            sellerName,
            energySource,
            String.format("%.2f", remainingUnits),
            "Rs. " + String.format("%.2f", price),
            "Rs. " + String.format("%.2f", offerValue)
        });

        activeOfferCount++;
    }

    if (activeOfferCount == 0) {

        JLabel emptyLabel = new JLabel(
            "There are currently no active marketplace offers.",
            SwingConstants.CENTER
        );

        emptyLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        emptyLabel.setForeground(mutedColor);

        marketplacePanel.add(
            emptyLabel,
            BorderLayout.CENTER
        );

    } else {

        JTable marketplaceTable = new JTable(model);

        styleTable(marketplaceTable);

        marketplaceTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JScrollPane scrollPane = new JScrollPane(
            marketplaceTable
        );

        scrollPane.getViewport().setBackground(panelColor);

        marketplacePanel.add(
            scrollPane,
            BorderLayout.CENTER
        );
    }

    // Read-only notice
    JLabel noticeLabel = new JLabel(
        "Seller access: You can browse offers here, "
        + "but purchasing is available only through buyer accounts."
    );

    noticeLabel.setFont(
        new Font("Segoe UI", Font.PLAIN, 12)
    );

    noticeLabel.setForeground(mutedColor);

    marketplacePanel.add(
        noticeLabel,
        BorderLayout.SOUTH
    );

    return marketplacePanel;
}

    // SELLER OVERVIEW
    private JPanel createSellerOverviewPanel() {

        JPanel overviewPanel = new JPanel(
            new BorderLayout(0, 14)
        );

        overviewPanel.setBackground(panelColor);

        JLabel headingLabel = new JLabel("Seller Overview");

        headingLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        headingLabel.setForeground(greenColor);

        JLabel descriptionLabel = new JLabel(
            "A summary of your energy generation and marketplace performance."
        );

        descriptionLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(mutedColor);

        JPanel headingPanel = new JPanel(
            new BorderLayout(0, 5)
        );

        headingPanel.setBackground(panelColor);
        headingPanel.add(headingLabel, BorderLayout.NORTH);
        headingPanel.add(descriptionLabel, BorderLayout.CENTER);

        JPanel cardsPanel = new JPanel(
            new GridLayout(1, 4, 14, 0)
        );

        cardsPanel.setBackground(panelColor);

        cardsPanel.add(createInfoCard(
            "Generated Energy",
            String.format("%.2f units", seller.getGeneratedUnits())
        ));

        cardsPanel.add(createInfoCard(
            "Available Energy",
            String.format("%.2f units", seller.getAvailableUnits())
        ));

        cardsPanel.add(createInfoCard(
            "Reserved Energy",
            String.format("%.2f units", seller.getReservedUnits())
        ));

        cardsPanel.add(createInfoCard(
            "Total Earnings",
            "Rs. " + String.format("%.2f", seller.getTotalEarnings())
        ));

        overviewPanel.add(headingPanel, BorderLayout.NORTH);
        overviewPanel.add(cardsPanel, BorderLayout.CENTER);

        overviewPanel.setPreferredSize(
            new Dimension(900, 185)
        );

        return overviewPanel;
    }

    // CREATES A CENTERED NAVIGATION BUTTON
    private JButton createSectionButton(
            String text,
            boolean selected) {

        JButton button = new RoundedButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setPreferredSize(
            new Dimension(205, 44)
        );

        button.setBackground(
            selected
                ? greenColor
                : new Color(31, 56, 70)
        );

        Color foreground = selected
            ? new Color(8, 28, 35)
            : textColor;

        button.setForeground(foreground);

        button.putClientProperty(
            "sparkx.customForeground",
            foreground
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // UPDATES NAVIGATION BUTTON COLORS
    private void updateSectionButtons(
            JButton[] buttons,
            int selectedIndex) {

        for (int i = 0; i < buttons.length; i++) {

            boolean selected = i == selectedIndex;

            Color foreground = selected
                ? new Color(8, 28, 35)
                : textColor;

            buttons[i].setBackground(
                selected
                    ? greenColor
                    : new Color(31, 56, 70)
            );

            buttons[i].setForeground(foreground);

            buttons[i].putClientProperty(
                "sparkx.customForeground",
                foreground
            );

            buttons[i].repaint();
        }
    }

    // SELLER AI ADVISOR
    private JPanel createSellerAdvisorPanel() {

        JPanel advisorPanel = new JPanel(
            new BorderLayout(12, 12)
        );

        advisorPanel.setBackground(panelColor);

        advisorPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel(
            "SparkX Seller AI Advisor"
        );

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        titleLabel.setForeground(greenColor);

        JLabel descriptionLabel = new JLabel(
            "Get a recommended quantity and selling price "
            + "based on your energy and marketplace competition."
        );

        descriptionLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        descriptionLabel.setForeground(mutedColor);

        JPanel topPanel = new JPanel();

        topPanel.setBackground(panelColor);

        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(descriptionLabel);

        advisorPanel.add(topPanel, BorderLayout.NORTH);

        JTextArea recommendationOutput = new JTextArea();

        recommendationOutput.setEditable(false);
        recommendationOutput.setLineWrap(true);
        recommendationOutput.setWrapStyleWord(true);

        recommendationOutput.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        recommendationOutput.setForeground(textColor);
        recommendationOutput.setBackground(backgroundColor);

        recommendationOutput.setBorder(
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        recommendationOutput.setText(
            "Click the button below to get a recommended "
            + "energy offer based on your available units "
            + "and current marketplace prices."
        );

        JScrollPane outputScrollPane =
            new JScrollPane(recommendationOutput);

        outputScrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(57, 79, 91)
            )
        );

        outputScrollPane.getViewport().setBackground(backgroundColor);

        advisorPanel.add(
            outputScrollPane,
            BorderLayout.CENTER
        );

        JLabel statusLabel = new JLabel(
            "Your AI recommendation will appear here."
        );

        statusLabel.setForeground(mutedColor);

        statusLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        JButton generateAdviceButton = new RoundedButton(
            "Get Offer Recommendation"
        );

        generateAdviceButton.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        generateAdviceButton.setForeground(
            new Color(8, 28, 35)
        );

        generateAdviceButton.setBackground(greenColor);
        generateAdviceButton.setFocusPainted(false);
        generateAdviceButton.setBorderPainted(false);

        generateAdviceButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        generateAdviceButton.setPreferredSize(
            new Dimension(230, 44)
        );

        generateAdviceButton.addActionListener(e -> {

            if (!seller.isProfileConfigured()) {
                statusLabel.setText(
                    "Please configure your seller profile first."
                );
                return;
            }

            final double availableUnits =
                seller.getAvailableUnits();

            if (availableUnits <= 0) {

                recommendationOutput.setText(
                    "No energy is currently available to publish. "
                    + "Generate daily energy first."
                );

                statusLabel.setText("No available energy.");
                return;
            }

            String prompt = buildSellerAdvisorPrompt();

            statusLabel.setText(
                "Analysing your energy and marketplace offers..."
            );

            recommendationOutput.setText(
                "Analysing your available energy and competing offers..."
            );

            generateAdviceButton.setEnabled(false);
            generateAdviceButton.setText("Analysing...");

            SwingWorker<String, Void> worker =
                new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() throws Exception {
                    GroqService advisor = new GroqService();
                    return advisor.generateResponse(prompt);
                }

                @Override
                protected void done() {

                    generateAdviceButton.setEnabled(true);

                    generateAdviceButton.setText(
                        "Get Offer Recommendation"
                    );

                    try {
                        String response = get();

                        double recommendedUnits =
                            extractAIValue(
                                response,
                                "RECOMMENDED_QUANTITY"
                            );

                        double recommendedPrice =
                            extractAIValue(
                                response,
                                "RECOMMENDED_PRICE"
                            );

                        if (Double.isNaN(recommendedUnits)
                                || Double.isInfinite(recommendedUnits)
                                || recommendedUnits <= 0
                                || recommendedUnits > availableUnits) {

                            throw new IllegalStateException(
                                "AI returned an invalid recommended quantity."
                            );
                        }

                        if (Double.isNaN(recommendedPrice)
                                || Double.isInfinite(recommendedPrice)
                                || recommendedPrice <= 0) {

                            throw new IllegalStateException(
                                "AI returned an invalid recommended price."
                            );
                        }

                        double potentialRevenue =
                            recommendedUnits * recommendedPrice;

                        String recommendation =
                            "Publish "
                            + String.format("%.2f", recommendedUnits)
                            + " units of "
                            + seller.getEnergySource()
                            + " energy at Rs. "
                            + String.format("%.2f", recommendedPrice)
                            + " per unit, giving you a potential gross "
                            + "revenue of Rs. "
                            + String.format("%.2f", potentialRevenue)
                            + ".";

                        recommendationOutput.setText(recommendation);
                        recommendationOutput.setCaretPosition(0);

                        statusLabel.setText(
                            "Recommendation generated successfully."
                        );

                    } catch (Exception ex) {

                        Throwable cause = ex.getCause();

                        String error = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                        recommendationOutput.setText(
                            "Unable to generate a valid recommendation."
                        );

                        statusLabel.setText(
                            "Please try again. " + error
                        );
                    }
                }
            };

            worker.execute();
        });

        JPanel bottomPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        bottomPanel.setBackground(panelColor);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        buttonPanel.setBackground(panelColor);
        buttonPanel.add(generateAdviceButton);

        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        advisorPanel.add(bottomPanel, BorderLayout.SOUTH);

        return advisorPanel;
    }

    // BUILDS THE AI ADVISOR PROMPT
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

            if (offer.isActive()
                    && offer.getRemainingUnits() > 0
                    && !offer.getSeller().getUserId()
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

    // EXTRACTS A NUMERIC VALUE FROM THE AI RESPONSE
    private double extractAIValue(
            String response,
            String key) {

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

    // SELLER SALES HISTORY
    private JPanel createSalesHistoryPanel() {

        JPanel historyPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        historyPanel.setBackground(panelColor);

        historyPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel titleLabel = new JLabel("Your Completed Sales");

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 19)
        );

        titleLabel.setForeground(greenColor);

        historyPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {
            "Transaction ID",
            "Offer ID",
            "Buyer",
            "Units Sold",
            "Price / Unit",
            "Total Earnings",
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

        int sellerTransactionCount = 0;
        double totalSales = 0;

        DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                "dd MMM yyyy, hh:mm a"
            );

        for (int i = 0; i < transactionCount; i++) {

            Transaction transaction =
                marketplaceData.getTradingService()
                    .getTransaction(i);

            if (transaction.getSeller().getUserId()
                    .equalsIgnoreCase(seller.getUserId())) {

                sellerTransactionCount++;
                totalSales += transaction.getTotalAmount();

                model.addRow(new Object[] {
                    transaction.getTransactionId(),
                    transaction.getOfferId(),
                    transaction.getBuyer().getFullName(),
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

        historyTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] columnWidths = {
            125, 100, 160, 115, 125, 145, 210
        };

        for (int i = 0; i < columnWidths.length; i++) {
            historyTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(columnWidths[i]);
        }

        JLabel summaryLabel = new JLabel(
            "Total Sales: " + sellerTransactionCount
            + "     |     Earnings from Recorded Transactions: Rs. "
            + String.format("%.2f", totalSales)
        );

        summaryLabel.setForeground(mutedColor);
        summaryLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        historyPanel.add(summaryLabel, BorderLayout.SOUTH);

        if (sellerTransactionCount == 0) {

            JLabel emptyLabel = new JLabel(
                "You haven't completed any sales yet."
            );

            emptyLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
            );

            emptyLabel.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            emptyLabel.setForeground(mutedColor);

            historyPanel.add(emptyLabel, BorderLayout.CENTER);

        } else {

            JScrollPane scrollPane = new JScrollPane(
                historyTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            scrollPane.getViewport().setBackground(panelColor);
            historyPanel.add(scrollPane, BorderLayout.CENTER);
        }

        return historyPanel;
    }


private JPanel createProfilePanel() {

    JPanel profilePanel = new JPanel(
        new BorderLayout(15, 15)
    );

    profilePanel.setBackground(panelColor);

    profilePanel.setBorder(
        BorderFactory.createEmptyBorder(25, 30, 25, 30)
    );

    JLabel titleLabel = new JLabel("Seller Profile");

    titleLabel.setFont(
        new Font("Segoe UI", Font.BOLD, 22)
    );

    titleLabel.setForeground(greenColor);

    profilePanel.add(titleLabel, BorderLayout.NORTH);

    JPanel contentPanel = new JPanel();

    contentPanel.setBackground(panelColor);

    contentPanel.setLayout(
        new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
    );

    JPanel avatarSection = createAvatarSection();

    avatarSection.setAlignmentX(Component.CENTER_ALIGNMENT);

    contentPanel.add(avatarSection);
    contentPanel.add(Box.createVerticalStrut(25));

    JPanel informationPanel = new JPanel(
        new GridLayout(0, 2, 20, 18)
    );

    informationPanel.setBackground(panelColor);

    informationPanel.add(createSellerProfileInfo(
        "Full Name",
        seller.getFullName()
    ));

    informationPanel.add(createSellerProfileInfo(
        "Participant ID",
        seller.getUserId()
    ));

    informationPanel.add(createSellerProfileInfo(
        "Email Address",
        seller.getEmail()
    ));

    informationPanel.add(createSellerProfileInfo(
        "Seller Type",
        seller.getSellerType()
    ));

    informationPanel.add(createSellerProfileInfo(
        "Energy Source",
        seller.getEnergySource()
    ));

    informationPanel.add(createSellerProfileInfo(
        "Generation Capacity",
        String.format(
            "%.2f kW",
            seller.getGenerationCapacityKw()
        )
    ));

    informationPanel.add(createSellerProfileInfo(
        "Operating Hours",
        String.format(
            "%.2f hours",
            seller.getOperatingHours()
        )
    ));

    informationPanel.add(createSellerProfileInfo(
        "Performance Ratio",
        String.format(
            "%.2f%%",
            seller.getPerformanceRatio() * 100
        )
    ));

    informationPanel.add(createSellerProfileInfo(
        "Own Consumption",
        String.format(
            "%.2f units",
            seller.getOwnConsumptionUnits()
        )
    ));

    informationPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

    contentPanel.add(informationPanel);

    JScrollPane scrollPane = new JScrollPane(contentPanel);

    scrollPane.setBorder(null);
    scrollPane.setBackground(panelColor);
    scrollPane.getViewport().setBackground(panelColor);

    scrollPane.getVerticalScrollBar().setUnitIncrement(18);

    profilePanel.add(scrollPane, BorderLayout.CENTER);

    // ACCOUNT MANAGEMENT SECTION
    JPanel accountPanel = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );

    accountPanel.setBackground(panelColor);

    JButton deleteAccountButton = new JButton(
        "Delete Account"
    );

    deleteAccountButton.setFont(
        new Font("Segoe UI", Font.BOLD, 13)
    );

    deleteAccountButton.setBackground(
        new Color(190, 65, 65)
    );

    deleteAccountButton.setForeground(Color.WHITE);
    deleteAccountButton.setFocusPainted(false);
    deleteAccountButton.setBorderPainted(false);
    deleteAccountButton.setPreferredSize(
        new Dimension(155, 40)
    );

    deleteAccountButton.addActionListener(
        e -> deleteSellerAccount()
    );

    accountPanel.add(deleteAccountButton);

    profilePanel.add(accountPanel, BorderLayout.SOUTH);

    return profilePanel;
}


private void deleteSellerAccount() {

    JPasswordField passwordField = new JPasswordField(18);

    JPanel passwordPanel = new JPanel(
        new GridLayout(0, 1, 5, 5)
    );

    passwordPanel.add(
        new JLabel("Enter your account password:")
    );

    passwordPanel.add(passwordField);

    int passwordResult =
        JOptionPane.showConfirmDialog(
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

        java.util.Arrays.fill(enteredPassword, '\0');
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

    int confirmation =
        JOptionPane.showConfirmDialog(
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


    // MODERN AVATAR SECTION
    private JPanel createAvatarSection() {

        JPanel avatarSection = new JPanel(
            new BorderLayout(18, 10)
        );

        avatarSection.setBackground(panelColor);

        avatarSection.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(48, 76, 91),
                    1
                ),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
            )
        );

        avatarSection.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 170)
        );

        avatarPreviewLabel = new JLabel("No Picture");

        avatarPreviewLabel.setPreferredSize(
            new Dimension(120, 120)
        );

        avatarPreviewLabel.setMinimumSize(
            new Dimension(120, 120)
        );

        avatarPreviewLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        avatarPreviewLabel.setVerticalAlignment(
            SwingConstants.CENTER
        );

        avatarPreviewLabel.setOpaque(true);
        avatarPreviewLabel.setBackground(new Color(31, 56, 70));
        avatarPreviewLabel.setForeground(mutedColor);

        avatarPreviewLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        avatarPreviewLabel.setBorder(
            BorderFactory.createLineBorder(
                new Color(57, 79, 91),
                2
            )
        );

        loadSellerAvatarPreview();

        avatarSection.add(
            avatarPreviewLabel,
            BorderLayout.WEST
        );

        JPanel avatarInfo = new JPanel();

        avatarInfo.setBackground(panelColor);

        avatarInfo.setLayout(
            new BoxLayout(avatarInfo, BoxLayout.Y_AXIS)
        );

        JLabel headingLabel = new JLabel("Profile Picture");

        headingLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        headingLabel.setForeground(blueColor);

        JLabel descriptionLabel = new JLabel(
            "Choose a built-in avatar or upload your own picture."
        );

        descriptionLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(mutedColor);

        JButton selectButton =
            new RoundedButton("Select Avatar");

        styleButton(selectButton, blueColor, Color.WHITE);

        selectButton.addActionListener(
            e -> showAvatarGallery()
        );

        JButton uploadButton =
            new RoundedButton("Upload Picture");

        styleButton(
            uploadButton,
            new Color(31, 56, 70),
            textColor
        );

        uploadButton.addActionListener(
            e -> chooseCustomAvatar()
        );

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttonPanel.setBackground(panelColor);
        buttonPanel.add(selectButton);
        buttonPanel.add(uploadButton);

        avatarInfo.add(headingLabel);
        avatarInfo.add(Box.createVerticalStrut(7));
        avatarInfo.add(descriptionLabel);
        avatarInfo.add(Box.createVerticalStrut(15));
        avatarInfo.add(buttonPanel);

        avatarSection.add(avatarInfo, BorderLayout.CENTER);

        return avatarSection;
    }

    // LOADS THE SELLER'S SAVED AVATAR
    private void loadSellerAvatarPreview() {

        if (avatarPreviewLabel == null) {
            return;
        }

        BufferedImage avatar = getSavedAvatarImage();

        if (avatar != null) {

            Image scaled = avatar.getScaledInstance(
                110,
                110,
                Image.SCALE_SMOOTH
            );

            avatarPreviewLabel.setText("");
            avatarPreviewLabel.setIcon(new ImageIcon(scaled));

        } else {

            avatarPreviewLabel.setIcon(null);
            avatarPreviewLabel.setText("No Picture");
            avatarPreviewLabel.setForeground(mutedColor);

            avatarPreviewLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
            );
        }

        avatarPreviewLabel.revalidate();
        avatarPreviewLabel.repaint();
    }

    // RETRIEVES THE SAVED AVATAR IMAGE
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

                java.net.URL resource =
                    getClass().getResource(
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

    // CHOOSES A CUSTOM PROFILE PICTURE
    private void chooseCustomAvatar() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose Your Profile Picture");

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "Image Files (JPG, PNG, JPEG, GIF)",
                "jpg",
                "jpeg",
                "png",
                "gif"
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
                "Unable to open the selected image:\n"
                + ex.getMessage(),
                "Image Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // BUILT-IN AVATAR GALLERY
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

        JPanel galleryPanel = new JPanel(
            new GridLayout(0, 5, 12, 12)
        );

        galleryPanel.setBackground(panelColor);

        galleryPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        for (File avatarFile : avatarFiles) {

            try {

                BufferedImage image = ImageIO.read(avatarFile);

                if (image == null) {
                    continue;
                }

                JButton avatarButton = new JButton();

                Image thumbnail = image.getScaledInstance(
                    90,
                    90,
                    Image.SCALE_SMOOTH
                );

                avatarButton.setIcon(new ImageIcon(thumbnail));

                avatarButton.setPreferredSize(
                    new Dimension(105, 110)
                );

                avatarButton.setBackground(panelColor);
                avatarButton.setFocusPainted(false);

                avatarButton.setBorder(
                    BorderFactory.createLineBorder(
                        new Color(57, 79, 91),
                        1
                    )
                );

                avatarButton.setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                );

                avatarButton.setToolTipText(avatarFile.getName());

                avatarButton.addActionListener(e -> {
                    dialog.dispose();
                    openCropEditor(image);
                });

                galleryPanel.add(avatarButton);

            } catch (IOException ex) {

                System.err.println(
                    "Could not load avatar " + avatarFile.getName()
                );
            }
        }

        JScrollPane scrollPane = new JScrollPane(galleryPanel);
        scrollPane.getViewport().setBackground(panelColor);

        JLabel instructionLabel = new JLabel(
            "Select an avatar to crop and adjust it."
        );

        instructionLabel.setForeground(mutedColor);

        instructionLabel.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 5, 15)
        );

        dialog.add(instructionLabel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);

        dialog.setVisible(true);
    }

    // OPENS THE CROP EDITOR
    private void openCropEditor(BufferedImage sourceImage) {

        if (sourceImage == null) {
            return;
        }

        JDialog dialog = new JDialog(
            this,
            "Crop Profile Picture",
            true
        );

        dialog.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(panelColor);

        CropPanel cropPanel = new CropPanel(sourceImage);

        JPanel previewContainer = new JPanel(
            new BorderLayout(5, 10)
        );

        previewContainer.setBackground(panelColor);

        previewContainer.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 15)
        );

        JLabel previewHeading = new JLabel("Preview");

        previewHeading.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        previewHeading.setForeground(textColor);

        JLabel livePreview = new JLabel();

        livePreview.setPreferredSize(
            new Dimension(140, 140)
        );

        livePreview.setHorizontalAlignment(SwingConstants.CENTER);
        livePreview.setVerticalAlignment(SwingConstants.CENTER);

        livePreview.setOpaque(true);
        livePreview.setBackground(backgroundColor);

        livePreview.setBorder(
            BorderFactory.createLineBorder(
                new Color(57, 79, 91),
                2
            )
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

        JPanel controlPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        controlPanel.setBackground(panelColor);

        controlPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        JLabel zoomLabel = new JLabel("Zoom");
        zoomLabel.setForeground(textColor);

        JSlider zoomSlider = new JSlider(100, 300, 100);

        zoomSlider.setBackground(panelColor);
        zoomSlider.setForeground(blueColor);
        zoomSlider.setMajorTickSpacing(50);
        zoomSlider.setMinorTickSpacing(25);
        zoomSlider.setPaintTicks(true);
        zoomSlider.setPaintLabels(true);

        zoomSlider.addChangeListener(e ->
            cropPanel.setZoom(zoomSlider.getValue() / 100.0)
        );

        JPanel zoomPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        zoomPanel.setBackground(panelColor);
        zoomPanel.add(zoomLabel, BorderLayout.WEST);
        zoomPanel.add(zoomSlider, BorderLayout.CENTER);

        controlPanel.add(zoomPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        buttonPanel.setBackground(panelColor);

        JButton cancelButton = new RoundedButton("Cancel");

        styleButton(
            cancelButton,
            new Color(48, 65, 77),
            textColor
        );

        cancelButton.addActionListener(e -> dialog.dispose());

        JButton confirmButton =
            new RoundedButton("Use This Picture");

        styleButton(
            confirmButton,
            blueColor,
            Color.WHITE
        );

        confirmButton.addActionListener(e -> {

            BufferedImage croppedImage =
                cropPanel.getCroppedImage(256);

            if (croppedImage == null) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Unable to crop this image. Please try again.",
                    "Crop Error",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (saveSellerAvatar(croppedImage)) {
                dialog.dispose();
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);

        controlPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(imageArea, BorderLayout.CENTER);
        dialog.add(controlPanel, BorderLayout.SOUTH);

        dialog.setSize(720, 570);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // SAVES THE SELLER'S AVATAR
    private boolean saveSellerAvatar(BufferedImage croppedImage) {

        try {

            File avatarDirectory =
                new File("sparkx-data/avatars");

            if (!avatarDirectory.exists()
                    && !avatarDirectory.mkdirs()) {

                throw new IOException(
                    "Could not create the avatar directory."
                );
            }

            String safeUserId = seller.getUserId().replaceAll(
                "[^a-zA-Z0-9_-]",
                "_"
            );

            String fileName = safeUserId + ".jpg";

            File destination = new File(
                avatarDirectory,
                fileName
            );

            BufferedImage rgbImage = new BufferedImage(
                croppedImage.getWidth(),
                croppedImage.getHeight(),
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
                "Unable to save your profile picture:\n"
                + ex.getMessage(),
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // IMAGE CROP PANEL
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
                BorderFactory.createLineBorder(
                    new Color(57, 79, 91),
                    1
                )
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

            double relativeX =
                (centerX - imageX) / drawWidth;

            double relativeY =
                (centerY - imageY) / drawHeight;

            zoom = newZoom;

            calculateImageSize();

            imageX = (int) (
                centerX - relativeX * drawWidth
            );

            imageY = (int) (
                centerY - relativeY * drawHeight
            );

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
                1,
                (int) (sourceImage.getWidth() * scale)
            );

            drawHeight = Math.max(
                1,
                (int) (sourceImage.getHeight() * scale)
            );
        }

        private void keepImageInsideCrop() {

            int cropSize = Math.min(
                getWidth(),
                getHeight()
            );

            imageX = Math.min(
                0,
                Math.max(imageX, cropSize - drawWidth)
            );

            imageY = Math.min(
                0,
                Math.max(imageY, cropSize - drawHeight)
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

            int cropSize = Math.min(
                getWidth(),
                getHeight()
            );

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
                0,
                0,
                cropSize - 1,
                cropSize - 1
            );

            g2.setColor(new Color(255, 255, 255, 110));
            g2.setStroke(new BasicStroke(1));

            int third = cropSize / 3;

            for (int i = 1; i <= 2; i++) {

                g2.drawLine(
                    third * i,
                    0,
                    third * i,
                    cropSize
                );

                g2.drawLine(
                    0,
                    third * i,
                    cropSize,
                    third * i
                );
            }

            g2.dispose();
        }

        // RETURNS THE CROPPED IMAGE
        BufferedImage getCroppedImage(int outputSize) {

            if (!initialized) {
                initializeImage();
            }

            int cropSize = Math.min(
                getWidth(),
                getHeight()
            );

            if (drawWidth <= 0 || drawHeight <= 0) {
                return null;
            }

            double scaleX =
                (double) sourceImage.getWidth() / drawWidth;

            double scaleY =
                (double) sourceImage.getHeight() / drawHeight;

            int sourceX = (int) Math.round(-imageX * scaleX);
            int sourceY = (int) Math.round(-imageY * scaleY);

            int sourceWidth = (int) Math.round(cropSize * scaleX);
            int sourceHeight = (int) Math.round(cropSize * scaleY);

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

        // UPDATES THE LIVE PREVIEW
        private void updatePreview() {

            if (previewLabel == null || !initialized) {
                return;
            }

            BufferedImage cropped = getCroppedImage(120);

            if (cropped != null) {

                Image preview = cropped.getScaledInstance(
                    120,
                    120,
                    Image.SCALE_SMOOTH
                );

                previewLabel.setIcon(new ImageIcon(preview));
                previewLabel.setText("");
            }
        }
    }

    // CREATES SELLER PROFILE INFORMATION CARDS
    private JPanel createSellerProfileInfo(
            String title,
            String value) {

        JPanel infoPanel = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        infoPanel.setBackground(new Color(31, 56, 70));

        infoPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 18, 15, 18)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        titleLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        valueLabel.setForeground(textColor);

        infoPanel.add(titleLabel);
        infoPanel.add(valueLabel);

        return infoPanel;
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
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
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

    // PUBLISHED OFFERS PANEL
    private JPanel createOffersPanel() {

        JPanel offersPanel = new JPanel(
            new BorderLayout(5, 8)
        );

        offersPanel.setBackground(panelColor);

        offersPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel titleLabel = new JLabel("My Published Offers");

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        titleLabel.setForeground(greenColor);

        offersPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {
            "Offer ID",
            "Units",
            "Remaining",
            "Price / Unit",
            "Status"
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

        int offerCount =
            marketplaceData.getTradingService().getOfferCount();

        for (int i = 0; i < offerCount; i++) {

            EnergyOffer offer =
                marketplaceData.getTradingService().getOffer(i);

            if (offer.getSeller().getUserId().equals(
                    seller.getUserId())) {

                String status = offer.isActive()
                    ? "Active"
                    : "Closed";

                model.addRow(new Object[] {
                    offer.getOfferId(),
                    String.format(
                        "%.2f",
                        offer.getOfferedUnits()
                    ),
                    String.format(
                        "%.2f",
                        offer.getRemainingUnits()
                    ),
                    "Rs. " + String.format(
                        "%.2f",
                        offer.getPricePerUnit()
                    ),
                    status
                });
            }
        }

        if (model.getRowCount() == 0) {

            JLabel emptyLabel = new JLabel(
                "No offers published yet.",
                SwingConstants.CENTER
            );

            emptyLabel.setForeground(mutedColor);

            emptyLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
            );

            emptyLabel.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            emptyLabel.setVerticalAlignment(
                SwingConstants.CENTER
            );

            offersPanel.add(emptyLabel, BorderLayout.CENTER);

        } else {

            JTable offersTable = new JTable(model);
            styleTable(offersTable);

            JScrollPane scrollPane =
                new JScrollPane(offersTable);

            scrollPane.getViewport().setBackground(panelColor);

            offersPanel.add(scrollPane, BorderLayout.CENTER);
        }

        return offersPanel;
    }

    // COMMON TABLE STYLING
    private void styleTable(JTable table) {

        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(new Color(57, 79, 91));
        table.setRowHeight(29);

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

    // DASHBOARD METRIC CARD
    private JPanel createInfoCard(
            String title,
            String value) {

        JPanel card = new JPanel(
            new BorderLayout()
        );

        card.setBackground(panelColor);
        card.setOpaque(true);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(48, 76, 91),
                    1
                ),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)
            )
        );

        JPanel content = new JPanel(
            new GridLayout(2, 1, 0, 12)
        );

        content.setBackground(panelColor);
        content.setOpaque(true);

        JLabel titleLabel = new JLabel(
            title,
            SwingConstants.CENTER
        );

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        titleLabel.setForeground(mutedColor);

        JLabel valueLabel = new JLabel(
            value,
            SwingConstants.CENTER
        );

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        valueLabel.setForeground(greenColor);

        content.add(titleLabel);
        content.add(valueLabel);

        card.add(content, BorderLayout.CENTER);

        card.setPreferredSize(
            new Dimension(220, 105)
        );

        return card;
    }

    // STYLES SELLER INFORMATION LABELS
    private void styleProfileLabel(JLabel label) {

        label.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        label.setForeground(textColor);
    }

    // ROUNDED SWING BUTTON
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
                22,
                22
            );

            g2.dispose();

            super.paintComponent(graphics);
        }
    }
}