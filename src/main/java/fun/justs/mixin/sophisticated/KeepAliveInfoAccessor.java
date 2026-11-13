package fun.justs.mixin.sophisticated;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.ServerStorageSoundHandler$KeepAliveInfo", remap = false)
public interface KeepAliveInfoAccessor {
    @Accessor("lastPosition")
    Vec3 covenshexpatcher$getLastPosition();
}
