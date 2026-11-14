package fun.justs.mixin.yagm;

import it.hurts.sskirillss.yagm.item.RestoreKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RestoreKey.class)
public interface RestoreKeyInvoker {
    @Invoker(value = "cleanupSourceGrave", remap = false)
    static void covenshexpatcher$cleanupSourceGrave(ServerPlayer player, CompoundTag saveData) {
        throw new AssertionError();
    }
}
