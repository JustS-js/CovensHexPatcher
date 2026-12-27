package fun.justs.scriptorbalance;

import fun.justs.CovensHexPatcher;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class BalanceSettings {
    private static final Properties SETTINGS = load();
    public static final int DESCRIPTOR_LIMIT = (int) number("descriptorLimit", 10, Integer.MAX_VALUE, true);
    public static final long COOLDOWN_TICKS = (long) number("worldMagicCooldownSeconds", 600, 31536000, true) * 20;
    public static final double EXCESS_MIN_COST = number("excessDescriptorMinCost", 1, 1000000, false);
    public static final double EXCESS_MULTIPLIER = number("excessDescriptorCostMultiplier", 1, 1000000, false);

    private BalanceSettings() {}

    private static Properties load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("scriptor-balance.properties");
        Properties settings = new Properties();
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                Files.writeString(path, """
                    # Changes take effect after restart. A zero descriptor limit disables the limit.
                    descriptorLimit=10
                    # Shared weather/time cooldown, in seconds.
                    worldMagicCooldownSeconds=600
                    # Additional cost for each descriptor above the limit.
                    excessDescriptorMinCost=1.0
                    excessDescriptorCostMultiplier=1.0
                    """);
            }
            try (var reader = Files.newBufferedReader(path)) {
                settings.load(reader);
            }
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read Scriptor balance settings " + path, error);
        }
        return settings;
    }

    private static double number(String key, double fallback, double maximum, boolean integer) {
        String raw = SETTINGS.getProperty(key);
        if (raw == null) return fallback;
        try {
            double value = Double.parseDouble(raw);
            if (Double.isFinite(value) && value >= 0 && value <= maximum && (!integer || value == Math.rint(value))) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Report the invalid setting below.
        }
        CovensHexPatcher.LOGGER.warn("Invalid Scriptor balance setting {}={}, using {}", key, raw, fallback);
        return fallback;
    }
}
