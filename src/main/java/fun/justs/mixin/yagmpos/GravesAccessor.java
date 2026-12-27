package fun.justs.mixin.yagmpos;

import it.hurts.sskirillss.yagm.data.gravedata.GraveDataManager;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GraveDataManager.class)
public interface GravesAccessor {
    // Read only: copying the manager via save() would copy every inventory.
    @Accessor(value = "graves", remap = false)
    Map<UUID, CompoundTag> yagmpos$graves();
}
