package fun.justs.surveyor;

import fun.justs.CovensHexPatcher;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SurveyorGuard {
    public static final int MAX_WAYPOINTS_PER_DIMENSION = 100;
    public static final int MAX_PACKETS_PER_SECOND = 5;

    private static final Map<UUID, long[]> WINDOWS = new ConcurrentHashMap<>();

    private SurveyorGuard() {}

    public static boolean allowPacket(ServerPlayer player) {
        long second = System.currentTimeMillis() / 1000L;
        long[] w = WINDOWS.computeIfAbsent(player.getUUID(), k -> new long[]{second, 0});
        synchronized (w) {
            if (w[0] != second) {
                w[0] = second;
                w[1] = 0;
            }
            return ++w[1] <= MAX_PACKETS_PER_SECOND;
        }
    }

    public static void refuse(ServerPlayer player, String why) {
        CovensHexPatcher.LOGGER.warn("Surveyor landmark update from {} refused: {}", player.getGameProfile().getName(), why);
    }
}
