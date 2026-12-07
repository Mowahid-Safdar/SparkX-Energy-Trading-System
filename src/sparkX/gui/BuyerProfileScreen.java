
package sparkX.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

import sparkX.model.Buyer;
import sparkX.data.MarketplaceData;

public class BuyerProfileScreen extends JFrame {

    private Buyer buyer;
    private MarketplaceData marketplaceData;

    private JComboBox<String> consumerTypeComboBox;
    private JTextField requiredUnitsField;
    private JTextField maxPriceField;

    private Color backgroundColor = new Color(16, 28, 41);
    private Color panelColor = new Color(23, 43, 56);
    private Color blueColor = new Color(53, 184, 197);
    private Color textColor = new Color(234, 241, 245);
    private Color mutedColor = new Color(166, 184, 194);
    private Color dangerColor = new Color(190, 65, 65);

    public BuyerProfileScreen(
            Buyer buyer,
            MarketplaceData marketplaceData) {

        this.buyer = buyer;
        this.marketplaceData = marketplaceData;

        setTitle("SparkX - Buyer Profile Setup");
        setSize(640, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        getContentPane().setBackground(backgroundColor);
        setLayout(new GridBagLayout());

        // Main form panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(panelColor);
        formPanel.setPreferredSize(new Dimension(460, 590));

        formPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        formPanel.setLayout(
            new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        // TITLE
        JLabel titleLabel = new JLabel("Buyer Profile");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(textColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            "Configure your energy requirements"
        );

        subtitleLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitleLabel.setForeground(mutedColor);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(subtitleLabel);
        formPanel.add(Box.createVerticalStrut(35));

        // CONSUMER TYPE
        formPanel.add(createLabel("Consumer Type"));

        String[] consumerTypes = {
            "Household",
            "Business",
            "Factory",
            "School / University",
            "Hospital",
            "Commercial Building",
            "Industrial Facility",
            "Other"
        };

        consumerTypeComboBox =
            new JComboBox<String>(consumerTypes);

        styleComboBox(consumerTypeComboBox);

        formPanel.add(consumerTypeComboBox);
        formPanel.add(Box.createVerticalStrut(22));

        // REQUIRED UNITS
        formPanel.add(createLabel("Required Units"));

        requiredUnitsField = createTextField();
        formPanel.add(requiredUnitsField);
        formPanel.add(Box.createVerticalStrut(22));

        // MAXIMUM PRICE
        formPanel.add(
            createLabel("Maximum Price Per Unit (Rs.)")
        );

        maxPriceField = createTextField();
        formPanel.add(maxPriceField);
        formPanel.add(Box.createVerticalStrut(30));

        // SAVE BUTTON
        JButton saveButton = new JButton("SAVE PROFILE");

        saveButton.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        saveButton.setBackground(blueColor);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveButton.setMaximumSize(new Dimension(300, 45));
        saveButton.setPreferredSize(new Dimension(300, 45));

        saveButton.addActionListener(e -> saveProfile());

        formPanel.add(saveButton);
        formPanel.add(Box.createVerticalStrut(12));

        // DELETE ACCOUNT BUTTON
        JButton deleteAccountButton =
            new JButton("DELETE ACCOUNT");

        deleteAccountButton.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        deleteAccountButton.setBackground(dangerColor);
        deleteAccountButton.setForeground(Color.WHITE);
        deleteAccountButton.setFocusPainted(false);
        deleteAccountButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        deleteAccountButton.setMaximumSize(
            new Dimension(300, 42)
        );

        deleteAccountButton.setPreferredSize(
            new Dimension(300, 42)
        );

        deleteAccountButton.addActionListener(
            e -> deleteAccount()
        );

        formPanel.add(deleteAccountButton);
        formPanel.add(Box.createVerticalStrut(8));

        // CANCEL BUTTON
        JButton cancelButton = new JButton("Cancel");

        cancelButton.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        cancelButton.setForeground(mutedColor);
        cancelButton.setBackground(panelColor);
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        cancelButton.addActionListener(e -> dispose());

        formPanel.add(cancelButton);

        // Center the complete form panel
        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;

        add(formPanel, constraints);

        loadExistingProfile();

        SparkXTheme.apply(this);

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // Creates centered form labels
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(textColor);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    // Creates centered text fields
    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(backgroundColor);
        field.setForeground(textColor);
        field.setCaretColor(textColor);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mutedColor),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            )
        );

        field.setPreferredSize(new Dimension(300, 42));
        field.setMaximumSize(new Dimension(300, 42));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);

        return field;
    }

    // Styles and centers consumer type selection
    private void styleComboBox(JComboBox<String> comboBox) {

        comboBox.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        comboBox.setBackground(backgroundColor);
        comboBox.setForeground(textColor);

        comboBox.setPreferredSize(new Dimension(300, 42));
        comboBox.setMaximumSize(new Dimension(300, 42));
        comboBox.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    // Loads existing buyer profile information
    private void loadExistingProfile() {

        if (!buyer.isProfileConfigured()) {
            return;
        }

        consumerTypeComboBox.setSelectedItem(
            buyer.getConsumerType()
        );

        requiredUnitsField.setText(
            String.valueOf(buyer.getRequiredUnits())
        );

        maxPriceField.setText(
            String.valueOf(buyer.getMaxPricePerUnit())
        );
    }

    // Saves buyer profile
    private void saveProfile() {

        try {

            String consumerType =
                (String) consumerTypeComboBox.getSelectedItem();

            double requiredUnits =
                Double.parseDouble(
                    requiredUnitsField.getText().trim()
                );

            double maxPrice =
                Double.parseDouble(
                    maxPriceField.getText().trim()
                );

            buyer.configureProfile(
                consumerType,
                requiredUnits,
                maxPrice
            );

            marketplaceData.saveUsers();

            JOptionPane.showMessageDialog(
                this,
                "Buyer profile configured successfully!",
                "Profile Saved",
                JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Profile",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalStateException e) {

            JOptionPane.showMessageDialog(
                this,
                "Profile was updated, but could not be saved to the file.\n"
                + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Permanently deletes the buyer's account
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

            passwordCorrect = buyer.verifyPassword(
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
                + "Your account and associated marketplace records "
                + "will be removed. This action cannot be undone.",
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
