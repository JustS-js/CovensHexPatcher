package fun.justs.client.mixin.vanillabackport;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The bar is drawn inside the HUD layers, each 200 units above the previous one, and the player dots after them at
 * zero depth. With the depth test on, the bar covers the dots, so they are lifted above all layers.
 */
@Mixin(targets = "com.blackgear.vanillabackport.client.api.modules.waypoints.LocatorBarRenderer", remap = false)
public class LocatorBarRendererMixin {
    @Unique private static final float covenshexpatcher$ABOVE_HUD = 8000.0F;

    @WrapMethod(method = "renderWaypoints")
    private void covenshexpatcher$drawAboveBar(GuiGraphics graphics, Operation<Void> original) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, covenshexpatcher$ABOVE_HUD);
        original.call(graphics);
        graphics.pose().popPose();
    }
}
