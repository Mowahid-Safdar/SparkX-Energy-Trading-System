
package sparkX.gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import java.io.File;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import sparkX.data.MarketplaceData;
import sparkX.model.User;
import sparkX.model.Seller;
import sparkX.model.Buyer;

public class RegistrationScreen extends JFrame {

    private MarketplaceData marketplaceData;

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;

    private JRadioButton sellerRoleButton;
    private JRadioButton buyerRoleButton;

    private Color backgroundColor = new Color(16, 28, 41);
    private Color panelColor = new Color(23, 43, 56);
    private Color greenColor = new Color(0, 201, 141);
    private Color blueColor = new Color(53, 184, 197);
    private Color textColor = new Color(234, 241, 245);
    private Color mutedColor = new Color(166, 184, 194);

    private final int fieldWidth = 260;

    // Selected avatar information
    private String selectedAvatarReference = null;
    private JLabel avatarPreviewLabel;

    private static final String AVATAR_DIRECTORY =
        "sparkx-data/avatars";

    private static final String BUILT_IN_DIRECTORY =
        "src/sparkX/resources/avatars";

    public RegistrationScreen(MarketplaceData marketplaceData) {

        this.marketplaceData = marketplaceData;

        setTitle("SparkX - Create Account");
        setSize(640, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        getContentPane().setBackground(backgroundColor);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(backgroundColor);
        mainPanel.setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel();
        formPanel.setBackground(panelColor);
        formPanel.setPreferredSize(new Dimension(440, 750));

        formPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        formPanel.setLayout(
            new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        JLabel titleLabel = new JLabel("Create Your Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titleLabel.setForeground(textColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            "Join the SparkX energy marketplace"
        );

        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(mutedColor);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(subtitleLabel);
        formPanel.add(Box.createVerticalStrut(22));

        // Full name
        formPanel.add(createLabel("Full Name"));

        nameField = createTextField();
        formPanel.add(nameField);

        formPanel.add(Box.createVerticalStrut(14));

        // Email
        formPanel.add(createLabel("Email Address"));

        emailField = createTextField();
        formPanel.add(emailField);

        formPanel.add(Box.createVerticalStrut(14));

        // Password
        formPanel.add(createLabel("Password"));

        passwordField = new JPasswordField();
        styleTextField(passwordField);
        formPanel.add(passwordField);

        formPanel.add(Box.createVerticalStrut(16));

        // Avatar selection
        formPanel.add(createLabel("Profile Picture"));

        avatarPreviewLabel = new JLabel("No picture selected");
        avatarPreviewLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );
        avatarPreviewLabel.setForeground(mutedColor);
        avatarPreviewLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );
        avatarPreviewLabel.setVerticalAlignment(
            SwingConstants.CENTER
        );
        avatarPreviewLabel.setPreferredSize(
            new Dimension(90, 90)
        );
        avatarPreviewLabel.setMinimumSize(
            new Dimension(90, 90)
        );
        avatarPreviewLabel.setMaximumSize(
            new Dimension(90, 90)
        );
        avatarPreviewLabel.setBorder(
            BorderFactory.createLineBorder(mutedColor)
        );
        avatarPreviewLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        formPanel.add(avatarPreviewLabel);
        formPanel.add(Box.createVerticalStrut(10));

        JPanel avatarButtonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 8, 0)
        );

        avatarButtonPanel.setBackground(panelColor);

        JButton selectAvatarButton =
            new JButton("Select Avatar");

        JButton uploadPictureButton =
            new JButton("Upload Picture");

        styleSmallButton(selectAvatarButton, blueColor);
        styleSmallButton(uploadPictureButton, greenColor);

        selectAvatarButton.addActionListener(
            e -> showBuiltInAvatars()
        );

        uploadPictureButton.addActionListener(
            e -> choosePersonalPicture()
        );

        avatarButtonPanel.add(selectAvatarButton);
        avatarButtonPanel.add(uploadPictureButton);

        avatarButtonPanel.setMaximumSize(
            new Dimension(fieldWidth + 40, 40)
        );

        avatarButtonPanel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        formPanel.add(avatarButtonPanel);

        formPanel.add(Box.createVerticalStrut(16));

        // Account role
        formPanel.add(createLabel("Account Type"));

        JPanel rolePanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 24, 0)
        );

        rolePanel.setBackground(panelColor);

        sellerRoleButton = new JRadioButton("Seller");
        buyerRoleButton = new JRadioButton("Buyer");

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(sellerRoleButton);
        roleGroup.add(buyerRoleButton);

        for (JRadioButton roleButton :
                new JRadioButton[] {
                    sellerRoleButton,
                    buyerRoleButton
                }) {

            roleButton.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
            );

            roleButton.setBackground(panelColor);
            roleButton.setForeground(textColor);
            roleButton.setFocusPainted(false);

            rolePanel.add(roleButton);
        }

        rolePanel.setMaximumSize(
            new Dimension(fieldWidth, 35)
        );

        rolePanel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        formPanel.add(rolePanel);
        formPanel.add(Box.createVerticalStrut(22));

        // Register button
        JButton registerButton =
            new JButton("CREATE ACCOUNT");

        registerButton.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        registerButton.setBackground(greenColor);
        registerButton.setForeground(Color.BLACK);
        registerButton.setFocusPainted(false);

        registerButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        registerButton.addActionListener(
            e -> registerAccount()
        );

        formPanel.add(registerButton);
        formPanel.add(Box.createVerticalStrut(12));

        // Back button
        JButton backButton =
            new JButton("← BACK TO HOME");

        backButton.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        backButton.setForeground(blueColor);
        backButton.setBackground(panelColor);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);

        backButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        backButton.addActionListener(e -> {
            new WelcomeScreen(marketplaceData);
            dispose();
        });

        formPanel.add(backButton);

        mainPanel.add(formPanel);
        add(mainPanel);

        SparkXTheme.apply(this);

        setVisible(true);
        SparkXTheme.maximize(this);
    }

    // Creates form labels
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        label.setForeground(textColor);

        label.setPreferredSize(
            new Dimension(fieldWidth, 20)
        );

        label.setMinimumSize(
            new Dimension(fieldWidth, 20)
        );

        label.setMaximumSize(
            new Dimension(fieldWidth, 20)
        );

        label.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        return label;
    }

    // Creates standard text fields
    private JTextField createTextField() {

        JTextField field = new JTextField();

        styleTextField(field);

        return field;
    }

    // Applies consistent text field styling
    private void styleTextField(JTextField field) {

        field.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        field.setBackground(backgroundColor);
        field.setForeground(textColor);
        field.setCaretColor(textColor);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mutedColor),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            )
        );

        field.setPreferredSize(
            new Dimension(fieldWidth, 42)
        );

        field.setMinimumSize(
            new Dimension(fieldWidth, 42)
        );

        field.setMaximumSize(
            new Dimension(fieldWidth, 42)
        );

        field.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );
    }

    // Styles avatar buttons
    private void styleSmallButton(
            JButton button,
            Color color) {

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    // Displays the available built-in avatars
    private void showBuiltInAvatars() {

        File directory = new File(BUILT_IN_DIRECTORY);

        if (!directory.exists() || !directory.isDirectory()) {

            JOptionPane.showMessageDialog(
                this,
                "Avatar folder was not found:\n"
                + directory.getAbsolutePath(),
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        File[] files = directory.listFiles(file -> {

            String name = file.getName().toLowerCase();

            return file.isFile()
                && (name.endsWith(".png")
                || name.endsWith(".jpg")
                || name.endsWith(".jpeg")
                || name.endsWith(".gif"));
        });

        if (files == null || files.length == 0) {

            JOptionPane.showMessageDialog(
                this,
                "No built-in avatars were found.",
                "Avatar Selection",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JPanel avatarGrid = new JPanel(
            new GridLayout(0, 3, 12, 12)
        );

        avatarGrid.setBackground(panelColor);
        avatarGrid.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        for (File file : files) {

            try {

                BufferedImage image = ImageIO.read(file);

                if (image == null) {
                    continue;
                }

                JButton avatarButton = new JButton();

                avatarButton.setPreferredSize(
                    new Dimension(110, 110)
                );

                avatarButton.setBackground(backgroundColor);
                avatarButton.setFocusPainted(false);

                avatarButton.setIcon(
                    new ImageIcon(
                        image.getScaledInstance(
                            85,
                            85,
                            Image.SCALE_SMOOTH
                        )
                    )
                );

                avatarButton.addActionListener(e -> {

                    cropAndSaveAvatar(image);
                });

                avatarGrid.add(avatarButton);

            } catch (IOException ex) {

                System.err.println(
                    "Could not load avatar: " + file.getName()
                );
            }
        }

        if (avatarGrid.getComponentCount() == 0) {

            JOptionPane.showMessageDialog(
                this,
                "The avatar files could not be loaded.",
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JScrollPane scrollPane = new JScrollPane(avatarGrid);

        scrollPane.setPreferredSize(
            new Dimension(400, 350)
        );

        scrollPane.getViewport().setBackground(panelColor);

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Choose Your Avatar",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // Opens Windows file selection for personal pictures
    private void choosePersonalPicture() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose Your Profile Picture");

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "Image Files",
                "jpg",
                "jpeg",
                "png",
                "gif",
                "bmp"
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
                    "Image Error",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            cropAndSaveAvatar(image);

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Could not open the selected image:\n"
                + ex.getMessage(),
                "Image Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Opens the shared crop interface and saves the result
    private void cropAndSaveAvatar(BufferedImage sourceImage) {

        CropPanel cropPanel = new CropPanel(sourceImage);

        JDialog dialog = new JDialog(
            this,
            "Crop Profile Picture",
            true
        );

        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(panelColor);

        cropPanel.setPreferredSize(
            new Dimension(430, 360)
        );

        dialog.add(cropPanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(
            new BorderLayout(10, 5)
        );

        controls.setBackground(panelColor);

        JLabel zoomLabel = new JLabel("Zoom");
        zoomLabel.setForeground(textColor);

        JSlider zoomSlider = new JSlider(100, 300, 100);

        zoomSlider.setBackground(panelColor);
        zoomSlider.setForeground(textColor);

        zoomSlider.addChangeListener(e -> {
            cropPanel.setZoom(zoomSlider.getValue() / 100.0);
        });

        JPanel zoomPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        zoomPanel.setBackground(panelColor);
        zoomPanel.add(zoomLabel, BorderLayout.WEST);
        zoomPanel.add(zoomSlider, BorderLayout.CENTER);

        JButton cancelButton = new JButton("Cancel");
        JButton confirmButton = new JButton("Use Picture");

        styleSmallButton(cancelButton, mutedColor);
        styleSmallButton(confirmButton, greenColor);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 8)
        );

        buttonPanel.setBackground(panelColor);

        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);

        controls.add(zoomPanel, BorderLayout.NORTH);
        controls.add(buttonPanel, BorderLayout.SOUTH);

        controls.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 10, 15)
        );

        dialog.add(controls, BorderLayout.SOUTH);

        final boolean[] confirmed = {false};

        cancelButton.addActionListener(e -> dialog.dispose());

        confirmButton.addActionListener(e -> {

            BufferedImage cropped = cropPanel.getCroppedImage();

            if (cropped == null) {
                return;
            }

            try {

                File directory = new File(AVATAR_DIRECTORY);

                if (!directory.exists() && !directory.mkdirs()) {
                    throw new IOException(
                        "Could not create avatar directory."
                    );
                }

                // Temporary registration filename.
                // Replaced with the participant ID after registration.
                File output = new File(
                    directory,
                    "registration-avatar.jpg"
                );

                BufferedImage rgbImage = new BufferedImage(
                    cropped.getWidth(),
                    cropped.getHeight(),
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

                graphics.drawImage(cropped, 0, 0, null);
                graphics.dispose();

                ImageIO.write(rgbImage, "jpg", output);

                selectedAvatarReference = output.getName();

                avatarPreviewLabel.setText("");
                avatarPreviewLabel.setIcon(
                    new ImageIcon(
                        rgbImage.getScaledInstance(
                            86,
                            86,
                            Image.SCALE_SMOOTH
                        )
                    )
                );

                confirmed[0] = true;

                dialog.dispose();

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Could not save profile picture:\n"
                    + ex.getMessage(),
                    "Image Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Image crop panel implemented inside this class
    private class CropPanel extends JPanel {

        private BufferedImage image;

        private double zoom = 1.0;

        private int cropX;
        private int cropY;

        private final int cropSize = 180;

        private int imageX;
        private int imageY;

        private double imageScale;

        private int dragOffsetX;
        private int dragOffsetY;

        private boolean dragging;

        CropPanel(BufferedImage image) {

            this.image = image;

            setBackground(backgroundColor);
            setPreferredSize(new Dimension(430, 360));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    if (insideCropArea(e.getX(), e.getY())) {

                        dragging = true;

                        dragOffsetX = e.getX() - cropX;
                        dragOffsetY = e.getY() - cropY;
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    dragging = false;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {

                @Override
                public void mouseDragged(MouseEvent e) {

                    if (!dragging) {
                        return;
                    }

                    cropX = e.getX() - dragOffsetX;
                    cropY = e.getY() - dragOffsetY;

                    clampCropPosition();

                    repaint();
                }
            });
        }

        void setZoom(double zoom) {

            this.zoom = zoom;

            repaint();
        }

        private boolean insideCropArea(int x, int y) {

            return x >= cropX
                && x <= cropX + cropSize
                && y >= cropY
                && y <= cropY + cropSize;
        }

        private void calculateImagePosition() {

            double fitScale = Math.min(
                (double) (getWidth() - 30) / image.getWidth(),
                (double) (getHeight() - 30) / image.getHeight()
            );

            imageScale = fitScale * zoom;

            int renderedWidth =
                (int) (image.getWidth() * imageScale);

            int renderedHeight =
                (int) (image.getHeight() * imageScale);

            imageX = (getWidth() - renderedWidth) / 2;
            imageY = (getHeight() - renderedHeight) / 2;

            if (cropX == 0 && cropY == 0) {

                cropX = imageX
                    + (renderedWidth - cropSize) / 2;

                cropY = imageY
                    + (renderedHeight - cropSize) / 2;
            }

            clampCropPosition();
        }

        private void clampCropPosition() {

            int renderedWidth =
                (int) (image.getWidth() * imageScale);

            int renderedHeight =
                (int) (image.getHeight() * imageScale);

            int minX = imageX;
            int minY = imageY;

            int maxX = imageX + renderedWidth - cropSize;
            int maxY = imageY + renderedHeight - cropSize;

            if (maxX < minX) {
                maxX = minX;
            }

            if (maxY < minY) {
                maxY = minY;
            }

            cropX = Math.max(minX, Math.min(cropX, maxX));
            cropY = Math.max(minY, Math.min(cropY, maxY));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            calculateImagePosition();

            Graphics2D g2 = (Graphics2D) g.create();

            int renderedWidth =
                (int) (image.getWidth() * imageScale);

            int renderedHeight =
                (int) (image.getHeight() * imageScale);

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.drawImage(
                image,
                imageX,
                imageY,
                renderedWidth,
                renderedHeight,
                null
            );

            // Dark overlay outside the crop square
            g2.setColor(new Color(0, 0, 0, 145));

            g2.fillRect(
                0,
                0,
                getWidth(),
                Math.max(0, cropY)
            );

            g2.fillRect(
                0,
                cropY,
                Math.max(0, cropX),
                cropSize
            );

            g2.fillRect(
                cropX + cropSize,
                cropY,
                Math.max(0, getWidth() - cropX - cropSize),
                cropSize
            );

            g2.fillRect(
                0,
                cropY + cropSize,
                getWidth(),
                Math.max(0, getHeight() - cropY - cropSize)
            );

            // Crop boundary
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));

            g2.drawRect(
                cropX,
                cropY,
                cropSize,
                cropSize
            );

            g2.dispose();
        }

        BufferedImage getCroppedImage() {

            calculateImagePosition();

            int sourceX = (int) ((cropX - imageX) / imageScale);
            int sourceY = (int) ((cropY - imageY) / imageScale);

            int sourceSize = (int) (cropSize / imageScale);

            sourceX = Math.max(0, sourceX);
            sourceY = Math.max(0, sourceY);

            sourceSize = Math.min(
                sourceSize,
                Math.min(
                    image.getWidth() - sourceX,
                    image.getHeight() - sourceY
                )
            );

            if (sourceSize <= 0) {
                return null;
            }

            BufferedImage cropped = new BufferedImage(
                400,
                400,
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D graphics = cropped.createGraphics();

            graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            graphics.drawImage(
                image,
                0,
                0,
                400,
                400,
                sourceX,
                sourceY,
                sourceX + sourceSize,
                sourceY + sourceSize,
                null
            );

            graphics.dispose();

            return cropped;
        }
    }

    // Handles account registration
    private void registerAccount() {

        String fullName = nameField.getText().trim();
        String email = emailField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        String selectedRole =
            sellerRoleButton.isSelected() ? "Seller"
            : buyerRoleButton.isSelected() ? "Buyer"
            : null;

        // Validate name
        if (fullName.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your full name."
            );

            return;
        }

        // Validate email
        if (email.isEmpty()
                || !email.contains("@")
                || !email.contains(".")) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid email address."
            );

            return;
        }

        // Validate password
        if (password.length() < 6) {

            JOptionPane.showMessageDialog(
                this,
                "Password must contain at least 6 characters."
            );

            return;
        }

        // Validate role
        if (selectedRole == null) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an account type."
            );

            return;
        }

        try {

            String userId =
                "USR-" + (marketplaceData.getUserCount() + 1);

            User newUser;

            if (selectedRole.equals("Seller")) {

                newUser = new Seller(
                    userId,
                    fullName,
                    email,
                    password
                );

            } else {

                newUser = new Buyer(
                    userId,
                    fullName,
                    email,
                    password
                );
            }

            // Attach the selected avatar before saving the account
            if (selectedAvatarReference != null) {

                newUser.setAvatar(
                    "CUSTOM",
                    selectedAvatarReference
                );
            }

            marketplaceData.registerUser(newUser);

            // Give the registration image a permanent user-specific name
            if (selectedAvatarReference != null) {

                File oldAvatar = new File(
                    AVATAR_DIRECTORY,
                    selectedAvatarReference
                );

                File permanentAvatar = new File(
                    AVATAR_DIRECTORY,
                    userId + ".jpg"
                );

                if (oldAvatar.exists()) {

                    if (!oldAvatar.renameTo(permanentAvatar)) {

                        java.nio.file.Files.copy(
                            oldAvatar.toPath(),
                            permanentAvatar.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING
                        );

                        oldAvatar.delete();
                    }

                    newUser.setAvatar(
                        "CUSTOM",
                        permanentAvatar.getName()
                    );

                    marketplaceData.saveUsers();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Account created successfully!"
            );

            new WelcomeScreen(marketplaceData);

            dispose();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Could not finalize the profile picture:\n"
                + ex.getMessage(),
                "Avatar Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
