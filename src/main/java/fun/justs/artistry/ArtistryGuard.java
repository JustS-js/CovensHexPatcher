package fun.justs.artistry;

import fun.justs.CovensHexPatcher;
import io.netty.handler.codec.DecoderException;
import iliiasik.artistry.server.ImageStorage;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ArtistryGuard {
    public static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;
    public static final double REACH_MARGIN = 4.0;
    public static final long MAX_TOTAL_IMAGE_BYTES = 1024L * 1024 * 1024 * 4;
    public static final long MAX_PLAYER_IMAGE_BYTES_PER_RUN = 16L * 1024 * 1024;

    private static final Map<UUID, Long> PLAYER_BYTES = new ConcurrentHashMap<>();
    private static long totalBytes = -1;

    private ArtistryGuard() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            PLAYER_BYTES.clear();
            synchronized (ArtistryGuard.class) {
                totalBytes = -1;
            }
        });
    }

    public static int checkImageLength(int len, int readable) {
        if (len < 0 || len > MAX_IMAGE_BYTES || len > readable) {
            throw new DecoderException("Artistry image upload of " + len + " bytes refused (limit " + MAX_IMAGE_BYTES + ", sent " + readable + ")");
        }
        return len;
    }

    public static boolean canReach(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.canInteractWithBlock(pos, REACH_MARGIN);
    }

    public static boolean canModify(ServerPlayer player, BlockPos pos) {
        return canReach(player, pos) && player.level().mayInteract(player, pos);
    }

    public static boolean mayStore(ServerPlayer player, byte[] bytes) {
        if (ImageStorage.exists(ImageStorage.idOf(bytes))) return true; // already stored, costs nothing
        long total = total();
        long mine = PLAYER_BYTES.getOrDefault(player.getUUID(), 0L);
        if (mine + bytes.length > MAX_PLAYER_IMAGE_BYTES_PER_RUN) {
            player.displayClientMessage(Component.translatableWithFallback("message.covenshexpatcher.artistry_player_quota",
                    "Image limit reached, try again after the server restarts"), true);
            return false;
        }
        if (total + bytes.length > MAX_TOTAL_IMAGE_BYTES) {
            player.displayClientMessage(Component.translatableWithFallback("message.covenshexpatcher.artistry_server_quota",
                    "The server image storage is full"), true);
            CovensHexPatcher.LOGGER.warn("Artistry image storage is full ({} bytes), upload from {} refused", total, player.getGameProfile().getName());
            return false;
        }
        return true;
    }

    public static void stored(ServerPlayer player, int length, boolean wasNew) {
        if (!wasNew) return;
        PLAYER_BYTES.merge(player.getUUID(), (long) length, Long::sum);
        synchronized (ArtistryGuard.class) {
            if (totalBytes >= 0) totalBytes += length;
        }
    }

    private static synchronized long total() {
        if (totalBytes < 0) {
            try {
                totalBytes = ImageStorage.usage().bytes();
            } catch (IOException e) {
                CovensHexPatcher.LOGGER.error("Cannot measure Artistry image storage", e);
                return 0;
            }
        }
        return totalBytes;
    }
}
