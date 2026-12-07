
package sparkX.data;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import sparkX.model.EnergyOffer;
import sparkX.model.User;
import sparkX.model.Buyer;
import sparkX.model.Seller;
import sparkX.model.Transaction;
import sparkX.model.UserRole;
import sparkX.model.OfferStatus;

import sparkX.service.TradingService;
import sparkX.util.ActivityLogger;

public class MarketplaceData {

    private final List<User> users;
    private final Map<String, User> usersById;
    private final Map<String, User> usersByEmail;

    private TradingService tradingService;

    // Persistent participant ID sequence
    private int nextUserNumber = 1;

    private static final String DATA_DIRECTORY = "sparkx-data";
    private static final String DATA_FILE = "users.dat";

    private static final int FILE_MAGIC = 0x53504B58;
    private static final int FILE_VERSION = 6;

    public MarketplaceData() {

        users = new ArrayList<>();
        usersById = new HashMap<>();
        usersByEmail = new HashMap<>();

        tradingService = new TradingService();

        loadUsers();
    }

    // Generates the next unique participant ID.
    public String generateNextUserId() {
        return "USR-" + nextUserNumber;
    }

    // Updates the sequence based on an existing participant ID.
    private void updateNextUserNumber(String userId) {

        if (userId == null || !userId.startsWith("USR-")) {
            return;
        }

        try {

            int number = Integer.parseInt(
                userId.substring(4)
            );

            if (number >= nextUserNumber) {
                nextUserNumber = number + 1;
            }

        } catch (NumberFormatException e) {

            // Ignore IDs that do not have a numeric suffix.
        }
    }

    // Registers a new user.
    public void registerUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                "User cannot be null."
            );
        }

        String normalizedId =
            user.getUserId().toLowerCase(Locale.ROOT);

        String normalizedEmail =
            user.getEmail().toLowerCase(Locale.ROOT);

        if (usersById.containsKey(normalizedId)) {

            throw new IllegalArgumentException(
                "User ID already exists."
            );
        }

        if (usersByEmail.containsKey(normalizedEmail)) {

            throw new IllegalArgumentException(
                "Email is already registered."
            );
        }

        int previousNextUserNumber = nextUserNumber;

        users.add(user);

        usersById.put(normalizedId, user);
        usersByEmail.put(normalizedEmail, user);

        // Advance the sequence when a numeric USR-ID is registered.
        updateNextUserNumber(user.getUserId());

        try {

            saveUsers();

            ActivityLogger.log(
                "Registered " + user.getRole()
                + " account: " + user.getUserId()
            );

        } catch (RuntimeException e) {

            users.remove(user);

            usersById.remove(normalizedId);
            usersByEmail.remove(normalizedEmail);

            nextUserNumber = previousNextUserNumber;

            throw e;
        }
    }

    // Permanently deletes a participant and their marketplace records.
    public void removeUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                "User cannot be null."
            );
        }

        String userId = user.getUserId();
        String email = user.getEmail();

        String normalizedId =
            userId.toLowerCase(Locale.ROOT);

        String normalizedEmail =
            email.toLowerCase(Locale.ROOT);

        User existingUser = usersById.get(normalizedId);

        if (existingUser == null || existingUser != user) {

            throw new IllegalArgumentException(
                "This account does not exist in the platform."
            );
        }

        /*
         * Remove marketplace records first.
         * This removes offers published by the seller
         * and transactions involving this participant.
         */
        tradingService.removeUserRecords(existingUser);

        // Remove participant from the ArrayList.
        users.remove(existingUser);

        // Remove participant from both lookup HashMaps.
        usersById.remove(normalizedId);
        usersByEmail.remove(normalizedEmail);

        // Persist the updated platform data.
        try {

            saveUsers();

            ActivityLogger.log(
                "Permanently deleted participant account: "
                + userId
            );

        } catch (RuntimeException e) {

            throw new IllegalStateException(
                "The account was removed from memory, but the updated "
                + "platform data could not be saved. Restart SparkX "
                + "and check the saved data.",
                e
            );
        }
    }

    // Finds a user using their email.
    public User findUserByEmail(String email) {

        if (email == null) {
            return null;
        }

        return usersByEmail.get(
            email.toLowerCase(Locale.ROOT)
        );
    }

    // Finds a user using their ID.
    public User findUserById(String userId) {

        if (userId == null) {
            return null;
        }

        return usersById.get(
            userId.toLowerCase(Locale.ROOT)
        );
    }

    public User getUser(int index) {

        if (index < 0 || index >= users.size()) {
            throw new IndexOutOfBoundsException(
                "Invalid user index."
            );
        }

        return users.get(index);
    }

    public int getUserCount() {
        return users.size();
    }

    public TradingService getTradingService() {
        return tradingService;
    }

    public List<String> getActivityLog() {
        return ActivityLogger.readAll();
    }

    // Saves accounts, offers, transactions, and the next participant ID.
    public void saveUsers() {

        File directory = new File(DATA_DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException(
                "Could not create data directory."
            );
        }

        File file = new File(directory, DATA_FILE);

        try (DataOutputStream output = new DataOutputStream(
                new FileOutputStream(file))) {

            output.writeInt(FILE_MAGIC);
            output.writeInt(FILE_VERSION);
            output.writeInt(users.size());

            // Save accounts and their profile information.
            for (int i = 0; i < users.size(); i++) {

                User user = users.get(i);

                output.writeUTF(user.getRole());
                output.writeUTF(user.getUserId());
                output.writeUTF(user.getFullName());
                output.writeUTF(user.getEmail());
                output.writeUTF(user.getStoredPassword());

                // Save avatar information.
                output.writeUTF(user.getAvatarType());
                output.writeUTF(user.getAvatarReference());

                if (user instanceof Seller) {

                    Seller seller = (Seller) user;

                    output.writeUTF(seller.getSellerType());
                    output.writeUTF(seller.getEnergySource());

                    output.writeDouble(
                        seller.getGenerationCapacityKw()
                    );

                    output.writeDouble(
                        seller.getOperatingHours()
                    );

                    output.writeDouble(
                        seller.getPerformanceRatio()
                    );

                    output.writeDouble(
                        seller.getOwnConsumptionUnits()
                    );

                    output.writeDouble(
                        seller.getGeneratedUnits()
                    );

                    output.writeDouble(
                        seller.getAvailableUnits()
                    );

                    output.writeDouble(
                        seller.getReservedUnits()
                    );

                    output.writeDouble(
                        seller.getPricePerUnit()
                    );

                    output.writeDouble(
                        seller.getTotalEarnings()
                    );

                } else if (user instanceof Buyer) {

                    Buyer buyer = (Buyer) user;

                    output.writeUTF(buyer.getConsumerType());

                    output.writeDouble(
                        buyer.getRequiredUnits()
                    );

                    output.writeDouble(
                        buyer.getMaxPricePerUnit()
                    );

                    output.writeDouble(
                        buyer.getTotalSpent()
                    );
                }
            }

            // Save marketplace offers.
            output.writeInt(tradingService.getOfferCount());

            for (int i = 0;
                    i < tradingService.getOfferCount();
                    i++) {

                EnergyOffer offer = tradingService.getOffer(i);

                output.writeUTF(offer.getOfferId());

                output.writeUTF(
                    offer.getSeller().getUserId()
                );

                output.writeDouble(offer.getOfferedUnits());
                output.writeDouble(offer.getRemainingUnits());
                output.writeDouble(offer.getPricePerUnit());

                output.writeUTF(
                    offer.getCreatedAt().toString()
                );

                output.writeBoolean(offer.isActive());

                output.writeUTF(
                    offer.getStatus().name()
                );
            }

            // Save completed transactions.
            output.writeInt(
                tradingService.getTransactionCount()
            );

            for (int i = 0;
                    i < tradingService.getTransactionCount();
                    i++) {

                Transaction transaction =
                    tradingService.getTransaction(i);

                output.writeUTF(
                    transaction.getTransactionId()
                );

                output.writeUTF(
                    transaction.getBuyer().getUserId()
                );

                output.writeUTF(
                    transaction.getSeller().getUserId()
                );

                output.writeUTF(
                    transaction.getOfferId()
                );

                output.writeDouble(
                    transaction.getPurchasedUnits()
                );

                output.writeDouble(
                    transaction.getPricePerUnit()
                );

                output.writeUTF(
                    transaction.getTransactionDate().toString()
                );
            }

            // Version 6: persist the next participant ID.
            output.writeInt(nextUserNumber);

        } catch (IOException e) {

            throw new IllegalStateException(
                "Could not save accounts, offers, and transactions.",
                e
            );
        }
    }

    // Loads accounts, offers, transactions, and the participant ID sequence.
    private void loadUsers() {

        File file = new File(DATA_DIRECTORY, DATA_FILE);

        if (!file.exists()) {
            return;
        }

        try (DataInputStream input = new DataInputStream(
                new FileInputStream(file))) {

            int magic = input.readInt();
            int version = input.readInt();

            if (magic != FILE_MAGIC
                    || version < 1
                    || version > FILE_VERSION) {

                throw new IllegalStateException(
                    "Unsupported or invalid account file."
                );
            }

            int savedUserCount = input.readInt();

            if (savedUserCount < 0
                    || savedUserCount > 100000) {

                throw new IllegalStateException(
                    "Invalid saved account count."
                );
            }

            // Restore accounts first.
            for (int i = 0; i < savedUserCount; i++) {

                String role = input.readUTF();
                String userId = input.readUTF();
                String fullName = input.readUTF();
                String email = input.readUTF();
                String storedPassword = input.readUTF();

                // Older versions did not contain avatar information.
                String avatarType = "NONE";
                String avatarReference = "";

                if (version >= 5) {
                    avatarType = input.readUTF();
                    avatarReference = input.readUTF();
                }

                User user;

                UserRole savedRole =
                    UserRole.fromDisplayName(role);

                if (savedRole == UserRole.SELLER) {

                    user = new Seller(
                        userId,
                        fullName,
                        email,
                        storedPassword,
                        true,
                        input.readUTF(),
                        input.readUTF(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble()
                    );

                } else if (savedRole == UserRole.BUYER) {

                    user = new Buyer(
                        userId,
                        fullName,
                        email,
                        storedPassword,
                        true,
                        input.readUTF(),
                        input.readDouble(),
                        input.readDouble(),
                        input.readDouble()
                    );
                } else {

                    throw new IllegalStateException(
                        "Unknown saved account role."
                    );
                }

                // Restore avatar information.
                user.setAvatar(
                    avatarType,
                    avatarReference
                );

                users.add(user);

                usersById.put(
                    user.getUserId().toLowerCase(Locale.ROOT),
                    user
                );

                usersByEmail.put(
                    user.getEmail().toLowerCase(Locale.ROOT),
                    user
                );

                // Rebuild the sequence from existing participant IDs.
                updateNextUserNumber(user.getUserId());
            }

            // Version 1 contains accounts only.
            // Versions 2+ contain offers.
            // Versions 3+ contain transactions.
            // Versions 4+ contain the exact offer lifecycle enum.
            if (version >= 2) {

                int savedOfferCount = input.readInt();

                if (savedOfferCount < 0
                        || savedOfferCount > 1000000) {

                    throw new IllegalStateException(
                        "Invalid saved offer count."
                    );
                }

                // Restore offers.
                for (int i = 0; i < savedOfferCount; i++) {

                    String offerId = input.readUTF();
                    String sellerId = input.readUTF();

                    double offeredUnits = input.readDouble();
                    double remainingUnits = input.readDouble();
                    double pricePerUnit = input.readDouble();

                    LocalDateTime createdAt =
                        LocalDateTime.parse(input.readUTF());

                    boolean active = input.readBoolean();

                    OfferStatus savedStatus = version >= 4
                        ? OfferStatus.valueOf(input.readUTF())
                        : (active
                            ? (remainingUnits < offeredUnits
                                ? OfferStatus.PARTIALLY_FILLED
                                : OfferStatus.ACTIVE)
                            : OfferStatus.FILLED);

                    User savedSeller = findUserById(sellerId);

                    if (!(savedSeller instanceof Seller)) {

                        throw new IllegalStateException(
                            "Saved offer refers to an unknown seller."
                        );
                    }

                    EnergyOffer offer = new EnergyOffer(
                        offerId,
                        (Seller) savedSeller,
                        offeredUnits,
                        remainingUnits,
                        pricePerUnit,
                        createdAt,
                        savedStatus,
                        true
                    );

                    tradingService.restoreOffer(offer);
                }
            }

            // Version 3+ contains completed transactions.
            if (version >= 3) {

                int savedTransactionCount =
                    input.readInt();

                if (savedTransactionCount < 0
                        || savedTransactionCount > 1000000) {

                    throw new IllegalStateException(
                        "Invalid saved transaction count."
                    );
                }

                // Restore transactions after accounts and offers.
                for (int i = 0;
                        i < savedTransactionCount;
                        i++) {

                    String transactionId = input.readUTF();
                    String buyerId = input.readUTF();
                    String sellerId = input.readUTF();
                    String offerId = input.readUTF();

                    double purchasedUnits = input.readDouble();
                    double pricePerUnit = input.readDouble();

                    LocalDateTime transactionDate =
                        LocalDateTime.parse(input.readUTF());

                    User savedBuyer = findUserById(buyerId);
                    User savedSeller = findUserById(sellerId);

                    if (!(savedBuyer instanceof Buyer)) {

                        throw new IllegalStateException(
                            "Saved transaction refers to an unknown buyer."
                        );
                    }

                    if (!(savedSeller instanceof Seller)) {

                        throw new IllegalStateException(
                            "Saved transaction refers to an unknown seller."
                        );
                    }

                    Transaction transaction = new Transaction(
                        transactionId,
                        (Buyer) savedBuyer,
                        (Seller) savedSeller,
                        offerId,
                        purchasedUnits,
                        pricePerUnit,
                        transactionDate
                    );

                    tradingService.restoreTransaction(transaction);
                }
            }

            // Version 6 stores the next ID sequence.
            // Older files rebuild it from the IDs of existing users.
            if (version >= 6) {

                int savedNextUserNumber = input.readInt();

                if (savedNextUserNumber <= 0) {

                    throw new IllegalStateException(
                        "Invalid participant ID sequence."
                    );
                }

                nextUserNumber = Math.max(
                    nextUserNumber,
                    savedNextUserNumber
                );
            }

            if (input.available() > 0) {

                throw new IllegalStateException(
                    "Unexpected data found in account file."
                );
            }

        } catch (IOException | IllegalArgumentException e) {

            throw new IllegalStateException(
                "Could not load saved accounts, offers, and transactions. "
                + "The account file may be damaged.",
                e
            );
        }
    }
}
