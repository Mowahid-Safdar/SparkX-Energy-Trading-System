package sparkX.model;

/** Shared identity contract for persisted marketplace accounts. */
public interface Identifiable {
    String getUserId();
    String getEmail();
}
