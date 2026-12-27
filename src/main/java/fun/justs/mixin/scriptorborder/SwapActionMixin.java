package fun.justs.mixin.scriptorborder;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.ssblur.scriptor.helpers.ItemTargetableHelper;
import com.ssblur.scriptor.helpers.targetable.EntityTargetable;
import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.word.action.teleport.SwapAction;
import fun.justs.scriptorborder.BorderLanding;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = SwapAction.class, remap = false)
abstract class SwapActionMixin {
    @WrapMethod(method = "teleport")
    private void scriptorBorder$guardTeleport(Targetable from, Targetable to, Operation<Void> original) {
        if (!(from instanceof EntityTargetable entity)
                || !(entity.getTargetEntity() instanceof ServerPlayer player)
                || !(to.getLevel() instanceof ServerLevel destination)
                || !ItemTargetableHelper.INSTANCE.getTargetItemStack(from).isEmpty()) {
            original.call(from, to);
            return;
        }

        var requested = to.getTargetPos();
        var dimensions = player.getDimensions(Pose.STANDING);
        if (BorderLanding.isInside(destination.getWorldBorder(), dimensions, requested)) {
            original.call(from, to);
            return;
        }

        var landing = BorderLanding.find(destination, player, dimensions, requested);
        if (landing == null) {
            player.displayClientMessage(Component.literal("Телепортация отменена: у границы мира нет безопасного места."), true);
            return;
        }
        original.call(from, new Targetable(destination, landing));
    }
}
