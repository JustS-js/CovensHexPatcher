package fun.justs.mixin.partytrick;

import com.ashaxolotl.partytrick.misc.ServerSoundStorage;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(ServerSoundStorage.class)
public interface ServerSoundStorageAccessor {
    @Accessor(value = "playerSounds", remap = false)
    Map<UUID, List<ResourceLocation>> covenshexpatcher$sounds();
}
