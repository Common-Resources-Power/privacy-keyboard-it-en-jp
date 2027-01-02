package app.privacy.keyboard;

/**
 * Language choice persistence policy.
 * English is the default on first installation. An existing
 * choice is preserved across updates; upgrades from versions
 * before persistence (no saved choice, but not a first install)
 * keep the previous Italian default instead of switching.
 */
public final class LanguagePreference {
    private LanguagePreference() { }

    public static String decide(String saved, long firstInstallTime,
            long lastUpdateTime) {
        if (saved != null && !saved.isEmpty()) return saved;
        if (firstInstallTime == lastUpdateTime) return "ENGLISH";
        return "ITALIAN";
    }
}
