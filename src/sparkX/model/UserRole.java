package sparkX.model;

/** Supported account roles in the SparkX marketplace. */
public enum UserRole {
    BUYER("Buyer"),
    SELLER("Seller");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static UserRole fromDisplayName(String value) {
        for (UserRole role : values()) {
            if (role.displayName.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown participant role: " + value);
    }
}
