package fun.justs.mixin.sophisticated;

import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.ServerStorageSoundHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = ServerStorageSoundHandler.class, remap = false)
public interface ServerStorageSoundHandlerAccessor {
    @Accessor("worldStorageSoundKeepAlive")
    static Map<?, ?> covenshexpatcher$getKeepAlive() {
        throw new AssertionError();
    }
}
