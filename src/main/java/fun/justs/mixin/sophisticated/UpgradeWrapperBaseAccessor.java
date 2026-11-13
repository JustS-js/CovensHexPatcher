package fun.justs.mixin.sophisticated;

import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = UpgradeWrapperBase.class, remap = false)
public interface UpgradeWrapperBaseAccessor {
    @Accessor("upgradeItem")
    UpgradeItemBase<?> covenshexpatcher$getUpgradeItem();
}
