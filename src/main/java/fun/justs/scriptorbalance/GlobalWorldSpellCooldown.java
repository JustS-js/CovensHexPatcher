package fun.justs.scriptorbalance;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.WeakHashMap;

public final class GlobalWorldSpellCooldown {
    private static final Map<MinecraftServer, Long> NEXT_CAST = new WeakHashMap<>();

    private GlobalWorldSpellCooldown() {}

    public static synchronized long remaining(ServerLevel level) {
        MinecraftServer server = level.getServer();
        return Math.max(0, NEXT_CAST.getOrDefault(server, 0L) - server.getTickCount());
    }

    public static synchronized long tryAcquire(ServerLevel level) {
        long remaining = remaining(level);
        if (remaining > 0) return remaining;
        MinecraftServer server = level.getServer();
        NEXT_CAST.put(server, (long) server.getTickCount() + BalanceSettings.COOLDOWN_TICKS);
        return 0;
    }
}
