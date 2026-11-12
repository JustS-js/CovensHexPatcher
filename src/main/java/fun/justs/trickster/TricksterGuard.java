package fun.justs.trickster;

import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.SpellPart;
import dev.enjarai.trickster.spell.exception.blunder.CannotEditBlockBlunder;
import dev.enjarai.trickster.spell.exception.blunder.NotLoadedBlunder;
import dev.enjarai.trickster.spell.fragment.ListFragment;
import dev.enjarai.trickster.spell.fragment.MapFragment;
import dev.enjarai.trickster.spell.fragment.StringFragment;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TricksterGuard {
    public static final Logger LOG = LoggerFactory.getLogger("CovensHexPatcher/TricksterGuard");

    public static final int MAX_DEPTH = 128;
    public static final int MAX_UNPACKED_BYTES = 2 << 20;
    public static final int MAX_STRING = 16000;
    public static final int MAX_SCROLL_NAME = 64;
    public static final int MAX_SUBSCRIPTIONS_PER_PACKET = 128;
    public static final int MAX_SUBSCRIPTIONS_PER_PLAYER = 256;
    public static final int MAX_PINS_PER_WORLD = 64;
    public static final int MAX_BARS = 32;
    public static final int MAX_DELAY = 24000;
    public static final int CHUNK_OPERATION_BUDGET = 512;
    public static final int MAX_SOUNDS = 256;
    public static final int MAX_PENDING_CLIPBOARD = 16;
    public static final float MAX_SOUND_VOLUME = 2.0f;

    public static final boolean LEDGER = FabricLoader.getInstance().isModLoaded("ledger");

    private TricksterGuard() {}

    public static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            PENDING_CLIPBOARD.remove(id);
            ((fun.justs.mixin.partytrick.ServerSoundStorageAccessor) com.ashaxolotl.partytrick.misc.ServerSoundStorage.INSTANCE)
                    .covenshexpatcher$sounds().remove(id);
        });
    }

    public static boolean tooDeep(Fragment root, int max) {
        ArrayDeque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[]{root, 0});
        while (!stack.isEmpty()) {
            Object[] e = stack.pop();
            Fragment f = (Fragment) e[0];
            int d = (Integer) e[1];
            if (f instanceof ListFragment list) {
                if (list.fragments().isEmpty()) continue;
                if (d + 1 > max) return true;
                for (Fragment c : list.fragments()) stack.push(new Object[]{c, d + 1});
            } else if (f instanceof MapFragment map) {
                if (map.map().isEmpty()) continue;
                if (d + 1 > max) return true;
                for (var t : map.map()) {
                    stack.push(new Object[]{t._1(), d + 1});
                    stack.push(new Object[]{t._2(), d + 1});
                }
            } else if (f instanceof SpellPart part) {
                if (d + 1 > max) return true;
                if (part.getGlyph() != null) stack.push(new Object[]{part.getGlyph(), d + 1});
                for (SpellPart c : part.getSubParts()) stack.push(new Object[]{c, d + 1});
            }
        }
        return false;
    }

    public static String checkClientFragment(Fragment root) {
        if (root == null) return "empty fragment";
        if (tooDeep(root, MAX_DEPTH)) return "fragment nested deeper than " + MAX_DEPTH;
        ArrayDeque<Fragment> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            Fragment f = stack.pop();
            if (f == null || f.type() == null) return "fragment of unknown type";
            if (f instanceof StringFragment s && s.value().length() > MAX_STRING) return "string longer than " + MAX_STRING;
            if (f instanceof ListFragment list) list.fragments().forEach(stack::push);
            else if (f instanceof MapFragment map) for (var t : map.map()) { stack.push(t._1()); stack.push(t._2()); }
            else if (f instanceof SpellPart part) { stack.push(part.getGlyph()); part.getSubParts().forEach(stack::push); }
        }
        if (root.getWeight() > Fragment.MAX_WEIGHT) return "fragment weight above " + Fragment.MAX_WEIGHT;
        return null;
    }

    public static byte[] readLimited(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0, n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > MAX_UNPACKED_BYTES) throw new IOException("unpacked fragment larger than " + MAX_UNPACKED_BYTES + " bytes");
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    public static void checkContainer(SpellContext ctx, BlockPos pos) {
        ServerLevel level = ctx.source().getWorld();
        if (!level.isLoaded(pos)) throw new NotLoadedBlunder(pos);
        if (!level.getWorldBorder().isWithinBounds(pos)) throw new CannotEditBlockBlunder(pos);
        var player = ctx.source().getPlayer();
        if (player.isPresent() && !player.get().mayInteract(level, pos)) throw new CannotEditBlockBlunder(pos);
    }

    public static void checkBuild(SpellContext ctx, BlockPos pos) {
        checkContainer(ctx, pos);
        var player = ctx.source().getPlayer();
        if (player.isPresent() && player.get().gameMode.getGameModeForPlayer().isBlockPlacingRestricted()) {
            throw new CannotEditBlockBlunder(pos);
        }
    }

    public static void checkBlockSource(SpellContext ctx, BlockPos... positions) {
        ServerLevel level = ctx.source().getWorld();
        for (BlockPos pos : positions) {
            if (!level.isLoaded(pos)) throw new NotLoadedBlunder(pos);
            if (!level.getWorldBorder().isWithinBounds(pos)) throw new CannotEditBlockBlunder(pos);
        }
    }

    private static final Map<UUID, Set<UUID>> PENDING_CLIPBOARD = new HashMap<>();

    public static void clipboardRequested(ServerPlayer player, UUID channel) {
        Set<UUID> set = PENDING_CLIPBOARD.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
        if (set.size() >= MAX_PENDING_CLIPBOARD) set.clear();
        set.add(channel);
    }

    public static boolean clipboardAnswer(ServerPlayer player, UUID channel) {
        Set<UUID> set = PENDING_CLIPBOARD.get(player.getUUID());
        return set != null && set.remove(channel);
    }

    private static final Map<Long, int[]> BUDGET = new HashMap<>();
    private static long budgetTick = Long.MIN_VALUE;
    private static ServerLevel budgetLevel;

    private static int[] budget(ServerLevel level, BlockPos pos) {
        long tick = level.getGameTime();
        if (tick != budgetTick || level != budgetLevel) {
            BUDGET.clear();
            budgetTick = tick;
            budgetLevel = level;
        }
        return BUDGET.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(pos), k -> new int[]{CHUNK_OPERATION_BUDGET});
    }

    public static int budgetLeft(ServerLevel level, BlockPos pos) {
        return budget(level, pos)[0];
    }

    public static void budgetUse(ServerLevel level, BlockPos pos, int used) {
        int[] b = budget(level, pos);
        b[0] = Math.max(0, b[0] - Math.max(0, used));
    }
}
