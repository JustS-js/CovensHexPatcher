package fun.justs.trickster;

import com.github.quiltservertools.ledger.callbacks.BlockBreakCallback;
import com.github.quiltservertools.ledger.callbacks.BlockChangeCallback;
import com.github.quiltservertools.ledger.callbacks.BlockPlaceCallback;
import com.github.quiltservertools.ledger.callbacks.ItemInsertCallback;
import com.github.quiltservertools.ledger.callbacks.ItemRemoveCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TricksterLedger {
    private TricksterLedger() {}

    static void itemRemoved(TrickScope scope, BlockPos pos, ItemStack stack) {
        ItemRemoveCallback.EVENT.invoker().remove(stack, pos, scope.level, TrickScope.SOURCE, scope.player);
    }

    static void itemInserted(TrickScope scope, BlockPos pos, ItemStack stack) {
        ItemInsertCallback.EVENT.invoker().insert(stack, pos, scope.level, TrickScope.SOURCE, scope.player);
    }

    public static void blockChanged(TrickScope scope, BlockPos pos, BlockState oldState, BlockEntity oldBe, BlockState newState) {
        ServerLevel level = scope.level;
        BlockPos p = pos.immutable();
        BlockEntity newBe = level.getBlockEntity(p);
        if (oldState.isAir()) {
            BlockPlaceCallback.EVENT.invoker().place(level, p, newState, newBe, TrickScope.SOURCE, scope.player);
        } else if (newState.isAir() || !newState.getFluidState().isEmpty() && newState.getBlock() != oldState.getBlock()) {
            BlockBreakCallback.EVENT.invoker().breakBlock(level, p, oldState, oldBe, TrickScope.SOURCE, scope.player);
        } else {
            BlockChangeCallback.EVENT.invoker().changeBlock(level, p, oldState, newState, oldBe, newBe, TrickScope.SOURCE, scope.player);
        }
    }

    public static void levitatingPlaced(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer owner) {
        BlockPlaceCallback.EVENT.invoker().place(level, pos.immutable(), state, level.getBlockEntity(pos), TrickScope.SOURCE, owner);
    }
}
