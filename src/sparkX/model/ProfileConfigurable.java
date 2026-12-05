package sparkX.model;

/** Common contract for participant profile configuration. */
public interface ProfileConfigurable {
    String UNCONFIGURED_PROFILE = "Not configured";

    boolean isProfileConfigured();
}
