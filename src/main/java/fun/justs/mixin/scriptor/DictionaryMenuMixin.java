package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.screen.menu.DictionaryMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;


@Mixin(DictionaryMenu.class)
public abstract class DictionaryMenuMixin extends AbstractContainerMenu {
    protected DictionaryMenuMixin(@Nullable MenuType<?> type, int id) {
        super(type, id);
    }

    @Override
    public void clicked(int slot, int button, ClickType clickType, Player player) {
    }
}
