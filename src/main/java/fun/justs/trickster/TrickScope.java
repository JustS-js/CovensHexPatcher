package fun.justs.trickster;

import dev.enjarai.trickster.spell.SpellContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public final class TrickScope {
    public static final String SOURCE = "trickster";
    private static final ArrayDeque<TrickScope> STACK = new ArrayDeque<>();
    public static int setBlockDepth;

    public final ServerLevel level;
    public final ServerPlayer player;
    final Map<BlockPos, List<ItemStack>> containers = new HashMap<>();
    final Map<BlockPos, Container> containerRefs = new HashMap<>();
    public final Map<BlockPos, BlockEntity> removedBlockEntities = new HashMap<>();

    private TrickScope(ServerLevel level, ServerPlayer player) {
        this.level = level;
        this.player = player;
    }

    public static TrickScope current() {
        return STACK.peek();
    }

    public static boolean active() {
        return !STACK.isEmpty();
    }

    public static TrickScope begin(SpellContext ctx) {
        if (!TricksterGuard.LEDGER) return null;
        ServerLevel level = ctx.source().getWorld();
        if (level == null || !level.getServer().isSameThread()) return null;
        if (STACK.isEmpty()) setBlockDepth = 0;
        TrickScope scope = new TrickScope(level, ctx.source().getPlayer().orElse(null));
        STACK.push(scope);
        return scope;
    }

    public static void end(TrickScope scope) {
        if (scope == null) return;
        STACK.remove(scope);
        try {
            scope.flushContainers();
        } catch (Throwable e) {
            TricksterGuard.LOG.warn("Ledger logging of a trick failed: {}", e.toString());
        }
    }

    public void snapshot(BlockPos pos) {
        BlockPos key = pos.immutable();
        if (containers.containsKey(key)) return;
        Container c = HopperBlockEntity.getContainerAt(level, key);
        if (c == null) return;
        List<ItemStack> copy = new ArrayList<>(c.getContainerSize());
        for (int i = 0; i < c.getContainerSize(); i++) copy.add(c.getItem(i).copy());
        containers.put(key, copy);
        containerRefs.put(key, c);
    }

    private void flushContainers() {
        for (var e : containers.entrySet()) {
            Container c = containerRefs.get(e.getKey());
            List<ItemStack> after = new ArrayList<>(c.getContainerSize());
            for (int i = 0; i < c.getContainerSize(); i++) after.add(c.getItem(i));
            for (ItemStack[] d : diff(e.getValue(), after)) {
                if (d[0] != null) TricksterLedger.itemRemoved(this, e.getKey(), d[0]);
                if (d[1] != null) TricksterLedger.itemInserted(this, e.getKey(), d[1]);
            }
        }
    }

    private static List<ItemStack[]> diff(List<ItemStack> before, List<ItemStack> after) {
        List<ItemStack> kinds = new ArrayList<>();
        List<int[]> counts = new ArrayList<>();
        count(before, kinds, counts, 0);
        count(after, kinds, counts, 1);
        List<ItemStack[]> out = new ArrayList<>();
        for (int i = 0; i < kinds.size(); i++) {
            int delta = counts.get(i)[1] - counts.get(i)[0];
            if (delta == 0) continue;
            ItemStack s = kinds.get(i).copyWithCount(Math.abs(delta));
            out.add(delta < 0 ? new ItemStack[]{s, null} : new ItemStack[]{null, s});
        }
        return out;
    }

    private static void count(List<ItemStack> stacks, List<ItemStack> kinds, List<int[]> counts, int col) {
        for (ItemStack s : stacks) {
            if (s.isEmpty()) continue;
            int idx = -1;
            for (int i = 0; i < kinds.size(); i++) {
                if (ItemStack.isSameItemSameComponents(kinds.get(i), s)) { idx = i; break; }
            }
            if (idx < 0) { kinds.add(s.copyWithCount(1)); counts.add(new int[2]); idx = kinds.size() - 1; }
            counts.get(idx)[col] += s.getCount();
        }
    }
}
