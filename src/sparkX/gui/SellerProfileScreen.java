
package sparkX.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

import sparkX.model.Seller;
import sparkX.data.MarketplaceData;

public class SellerProfileScreen extends JFrame {

    private Seller seller;
    private MarketplaceData marketplaceData;

    private JComboBox<String> sellerTypeBox;
    private JComboBox<String> energySourceBox;

    private JTextField capacityField;
    private JTextField hoursField;
    private JTextField performanceField;
    private JTextField consumptionField;

    private Color backgroundColor = new Color(16, 28, 41);
    private Color panelColor = new Color(23, 43, 56);
    private Color greenColor = new Color(0, 201, 141);
    private Color textColor = new Color(234, 241, 245);
    private Color mutedColor = new Color(166, 184, 194);
    private Color dangerColor = new Color(190, 65, 65);

    public SellerProfileScreen(
            Seller seller,
            MarketplaceData marketplaceData) {

        this.seller = seller;
        this.marketplaceData = marketplaceData;

        setTitle("SparkX - Configure Seller Profile");
        setSize(740, 780);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        getContentPane().setBackground(backgroundColor);
        setLayout(new BorderLayout(15, 15));

        // HEADER
        JPanel headerPanel = new JPanel();

        headerPanel.setBackground(backgroundColor);
        headerPanel.setLayout(
            new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 10, 30)
        );

        JLabel titleLabel = new JLabel("Seller Profile");

        titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        titleLabel.setForeground(greenColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            "Configure your energy generation details"
        );

        subtitleLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        subtitleLabel.setForeground(mutedColor);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // FORM
        JPanel formPanel = new JPanel(
            new GridLayout(6, 2, 15, 18)
        );

        formPanel.setBackground(panelColor);

        formPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        sellerTypeBox = new JComboBox<>(new String[] {
            "Household",
            "Business",
            "Solar Farm",
            "Power Generation Company",
            "Other"
        });

        energySourceBox = new JComboBox<>(new String[] {
            "Solar",
            "Wind",
            "Hydro",
            "Biomass",
            "Conventional",
            "Other"
        });

        capacityField = new JTextField();
        hoursField = new JTextField();
        performanceField = new JTextField();
        consumptionField = new JTextField();

        addFormRow(
            formPanel,
            "Seller Type",
            sellerTypeBox
        );

        addFormRow(
            formPanel,
            "Energy Source",
            energySourceBox
        );

        addFormRow(
            formPanel,
            "Generation Capacity (kW)",
            capacityField
        );

        addFormRow(
            formPanel,
            "Operating Hours (per day)",
            hoursField
        );

        addFormRow(
            formPanel,
            "Performance Ratio (0–1)",
            performanceField
        );

        addFormRow(
            formPanel,
            "Own Consumption (units)",
            consumptionField
        );

        add(formPanel, BorderLayout.CENTER);

        // FOOTER
        JPanel footerPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 15)
        );

        footerPanel.setBackground(backgroundColor);

        JButton saveButton = new JButton("Save Profile");

        saveButton.setBackground(greenColor);
        saveButton.setForeground(Color.BLACK);
        saveButton.setFocusPainted(false);

        JButton cancelButton = new JButton("Cancel");

        cancelButton.setBackground(panelColor);
        cancelButton.setForeground(textColor);
        cancelButton.setFocusPainted(false);

        JButton deleteButton = new JButton("Delete Account");

        deleteButton.setBackground(dangerColor);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);

        saveButton.addActionListener(
            e -> saveProfile()
        );

        cancelButton.addActionListener(
            e -> dispose()
        );

        deleteButton.addActionListener(
            e -> deleteAccount()
        );

        footerPanel.add(saveButton);
        footerPanel.add(cancelButton);
        footerPanel.add(deleteButton);

        add(footerPanel, BorderLayout.SOUTH);

        loadExistingProfile();

        SparkXTheme.apply(this);

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    private void addFormRow(
            JPanel panel,
            String labelText,
            JComponent field) {

        JLabel label = new JLabel(labelText);

        label.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        label.setForeground(textColor);

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        panel.add(label);
        panel.add(field);
    }

    private void loadExistingProfile() {

        if (!seller.isProfileConfigured()) {
            return;
        }

        sellerTypeBox.setSelectedItem(
            seller.getSellerType()
        );

        energySourceBox.setSelectedItem(
            seller.getEnergySource()
        );

        capacityField.setText(
            String.valueOf(
                seller.getGenerationCapacityKw()
            )
        );

        hoursField.setText(
            String.valueOf(
                seller.getOperatingHours()
            )
        );

        performanceField.setText(
            String.valueOf(
                seller.getPerformanceRatio()
            )
        );

        consumptionField.setText(
            String.valueOf(
                seller.getOwnConsumptionUnits()
            )
        );
    }

    private void saveProfile() {

        try {

            String sellerType =
                (String) sellerTypeBox.getSelectedItem();

            String energySource =
                (String) energySourceBox.getSelectedItem();

            double capacity =
                Double.parseDouble(
                    capacityField.getText().trim()
                );

            double hours =
                Double.parseDouble(
                    hoursField.getText().trim()
                );

            double performance =
                Double.parseDouble(
                    performanceField.getText().trim()
                );

            double consumption =
                Double.parseDouble(
                    consumptionField.getText().trim()
                );

            seller.configureProfile(
                sellerType,
                energySource,
                capacity,
                hours,
                performance,
                consumption
            );

            marketplaceData.saveUsers();

            JOptionPane.showMessageDialog(
                this,
                "Seller profile saved successfully!",
                "Profile Saved",
                JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values in all fields.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Invalid Profile",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Profile was updated, but could not be saved to file.\n"
                + ex.getMessage(),
                "Storage Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ACCOUNT DELETION
    private void deleteAccount() {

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

        char[] enteredPassword =
            passwordField.getPassword();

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
                "Password Verification Failed",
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
                this,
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
                "Account deletion could not be completed.\n"
                + ex.getMessage(),
                "Deletion Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
