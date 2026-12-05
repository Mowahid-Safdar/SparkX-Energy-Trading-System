package sparkX.model;

/**
 * Intermediate abstraction shared by buyers and sellers.
 * Inheritance chain: User -> MarketplaceParticipant -> Buyer/Seller.
 */
public abstract class MarketplaceParticipant extends User
        implements ProfileConfigurable, Identifiable {

    protected MarketplaceParticipant(String userId, String fullName, String email) {
        super(userId, fullName, email);
    }

    protected MarketplaceParticipant(String userId, String fullName,
                                     String email, String password) {
        super(userId, fullName, email, password);
    }

    protected MarketplaceParticipant(String userId, String fullName,
                                     String email, String storedPassword,
                                     boolean alreadyHashed) {
        super(userId, fullName, email, storedPassword, alreadyHashed);
    }

    public abstract UserRole getUserRole();
}
