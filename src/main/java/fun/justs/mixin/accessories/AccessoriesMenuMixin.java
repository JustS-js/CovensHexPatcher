package fun.justs.mixin.accessories;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fun.justs.accessories.AccessoriesGuard;
import io.wispforest.accessories.menu.variants.AccessoriesExperimentalMenu;
import io.wispforest.accessories.menu.variants.AccessoriesMenu;
import io.wispforest.accessories.menu.variants.AccessoriesMenuBase;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({AccessoriesMenu.class, AccessoriesExperimentalMenu.class})
public abstract class AccessoriesMenuMixin {
    @ModifyReturnValue(method = "stillValid", at = @At("RETURN"))
    private boolean covenshexpatcher$targetNear(boolean valid, Player player) {
        return valid && AccessoriesGuard.menuStillValid(player, ((AccessoriesMenuBase) (Object) this).targetEntity());
    }
}
