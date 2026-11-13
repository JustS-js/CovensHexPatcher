package fun.justs.mixin.sophisticated;

import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BackpackSettingsContainerMenu.class, remap = false)
public interface BackpackSettingsContainerMenuAccessor {
    @Accessor("backpackContext")
    BackpackContext covenshexpatcher$getBackpackContext();
}
