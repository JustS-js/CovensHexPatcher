package fun.justs.brewin;

import com.mojang.datafixers.util.Pair;
import fun.justs.CovensHexPatcher;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import umpaz.brewinandchewin.common.block.entity.container.KegMenu;

import java.util.List;

public final class BrewinGuard {
    public static final int GRID_FIRST = 0, GRID_LAST = 3, PLAYER_FIRST = 6;

    private BrewinGuard() {}

    public static boolean validJeiTransfer(ServerPlayer player,
                                           List<Pair<Integer, Integer>> resultSlots,
                                           List<Pair<Integer, Long>> fluidSlots,
                                           List<Pair<Integer, Long>> emptyingSlots,
                                           List<Integer> craftingSlots,
                                           List<Integer> inventorySlots) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!(menu instanceof KegMenu)) return refuse(player, "no keg menu open");
        int last = menu.slots.size() - 1;
        for (Integer i : craftingSlots) if (!grid(i)) return refuse(player, "crafting slot " + i);
        for (Integer i : inventorySlots) if (!inv(menu, player, i, last)) return refuse(player, "inventory slot " + i);
        for (Pair<Integer, Integer> p : resultSlots) {
            if (!inv(menu, player, p.getFirst(), last) || !grid(p.getSecond())) return refuse(player, "result pair " + p);
        }
        for (Pair<Integer, Long> p : fluidSlots) if (!inv(menu, player, p.getFirst(), last)) return refuse(player, "fluid slot " + p.getFirst());
        for (Pair<Integer, Long> p : emptyingSlots) if (!inv(menu, player, p.getFirst(), last)) return refuse(player, "emptying slot " + p.getFirst());
        return true;
    }

    private static boolean grid(Integer i) {
        return i != null && i >= GRID_FIRST && i <= GRID_LAST;
    }

    private static boolean inv(AbstractContainerMenu menu, ServerPlayer player, Integer i, int last) {
        return i != null && i >= PLAYER_FIRST && i <= last && menu.getSlot(i).container == player.getInventory();
    }

    private static boolean refuse(ServerPlayer player, String why) {
        CovensHexPatcher.LOGGER.warn("Brewin' and Chewin' JEI keg transfer from {} refused: {}", player.getGameProfile().getName(), why);
        return false;
    }

    public static List<ItemStack> orGiveBack(List<ItemStack> result, ItemStack passed) {
        return result.isEmpty() && !passed.isEmpty() ? List.of(passed) : result;
    }
}
