package fun.justs.accessories;

import io.wispforest.accessories.api.events.AllowEntityModificationCallback;
import io.wispforest.accessories.networking.holder.HolderProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

public final class AccessoriesGuard {
    public static final double REACH_MARGIN = 3.0;
    public static final double MENU_RANGE = 8.0;
    public static final int MAX_COLUMNS = 18;
    public static final int MAX_WIDGET_TYPE = 2;
    public static final int MAX_FILTERED_GROUPS = 64;
    public static final int MAX_GROUP_NAME = 64;

    private AccessoriesGuard() {}

    public static boolean mayTarget(Player player, LivingEntity target) {
        if (target == player) return true;
        if (target.level() != player.level() || !target.isAlive()) return false;
        if (!player.canInteractWithEntity(target, REACH_MARGIN)) return false;
        return AllowEntityModificationCallback.EVENT.invoker().allowModifications(target, player, null).orElse(false);
    }

    public static boolean menuStillValid(Player player, LivingEntity target) {
        if (target == null || target == player) return true;
        return target.isAlive() && !target.isRemoved() && target.level() == player.level()
                && player.distanceToSqr(target) <= MENU_RANGE * MENU_RANGE;
    }

    public static boolean validHolderValue(HolderProperty<?> property, Object data) {
        if (property == HolderProperty.COLUMN_AMOUNT_PROP) {
            return data instanceof Integer i && i >= 1 && i <= MAX_COLUMNS;
        }
        if (property == HolderProperty.WIDGET_TYPE_PROP) {
            return data instanceof Integer i && i >= 1 && i <= MAX_WIDGET_TYPE;
        }
        if (property == HolderProperty.FILTERED_GROUPS) {
            if (!(data instanceof Set<?> set) || set.size() > MAX_FILTERED_GROUPS) return false;
            for (Object o : set) {
                if (!(o instanceof String s) || s.length() > MAX_GROUP_NAME) return false;
            }
            return true;
        }
        return data != null;
    }
}
