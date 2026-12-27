package fun.justs.mixin.yagmpos;

import it.hurts.sskirillss.yagm.entity.FallingGraveEntity;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FallingGraveEntity.class)
public interface FallingGraveAccessor {
    @Accessor(value = "graveData", remap = false)
    CompoundTag yagmpos$data();
    @Accessor(value = "ownerUUID", remap = false)
    UUID yagmpos$owner();
}
