package fun.justs.mixin.trickster;

import dev.enjarai.trickster.cca.SharedManaComponent;
import dev.enjarai.trickster.spell.mana.SimpleManaPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

@Mixin(SharedManaComponent.class)
public interface SharedManaComponentAccessor {
    @Accessor(value = "subscribers", remap = false)
    Map<UUID, Map<UUID, Integer>> covenshexpatcher$subscribers();

    @Accessor(value = "pools", remap = false)
    Map<UUID, SimpleManaPool> covenshexpatcher$pools();
}
