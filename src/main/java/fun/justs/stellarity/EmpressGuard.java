package fun.justs.stellarity;

import fun.justs.CovensHexPatcher;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

import java.util.List;
import java.util.Set;

/**
 * Stellarity starts the Empress of Light's death animation, which also drops her loot, on the tick after her health
 * falls to 10 or less. Her totem saves her from one killing hit, but a stronger one in the same tick skips it all: no loot, the boss bar and wings stay, and the altar
 * refuses to summon her again because the fight never ended.
 */
public final class EmpressGuard {
    private static final String EMPRESS = "stellarity.eol";
    private static final String TRACKER = "stellarity.eol.tracker";
    private static final String SPAWNING = "stellarity.eol.spawn_animation";
    private static final Set<String> PARTS = Set.of(TRACKER, "stellarity.eol.as", "stellarity.eol.wing",
            "stellarity.eol.ethereal_lance", "stellarity.eol.prismatic_bolt");
    private static final ScoreHolder IS_ALIVE = ScoreHolder.forNameOnly("#eol.is_alive");
    private static final ResourceLocation BOSS_BAR = ResourceLocation.fromNamespaceAndPath("stellarity", "eol");
    private static final int CHECK_INTERVAL = 100;
    private static final int CHECKS_BEFORE_CLEANUP = 3;
    private static final int CLEANUP_RADIUS = 96;
    private static final int LOADED_RADIUS = 48;

    private static int missingChecks;

    private EmpressGuard() {}

    public static void register() {
        // Left at 1 health, she plays the animation on the next tick. /kill and the void, used by the pack itself, still work
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity.getType() != EntityType.VINDICATOR || !entity.getTags().contains(EMPRESS)
                    || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
            entity.setHealth(1.0F);
            return false;
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> missingChecks = 0);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CHECK_INTERVAL == 0) endAbandonedFight(server);
        });
    }

    /** Ends a fight whose Empress is already gone, including those left in worlds from before this patch. */
    private static void endAbandonedFight(MinecraftServer server) {
        Scoreboard scoreboard = server.getScoreboard();
        Objective misc = scoreboard.getObjective("stellarity.misc");
        ReadOnlyScoreInfo alive = misc == null ? null : scoreboard.getPlayerScoreInfo(IS_ALIVE, misc);
        Entity tracker = alive == null || alive.value() != 1 ? null : findTrackerWithoutEmpress(server);
        if (tracker == null) {
            missingChecks = 0;
            return;
        }
        if (++missingChecks < CHECKS_BEFORE_CLEANUP) return;
        missingChecks = 0;

        ServerLevel level = (ServerLevel) tracker.level();
        BlockPos pos = tracker.blockPosition();
        for (Entity part : level.getEntities((Entity) null, new AABB(pos).inflate(CLEANUP_RADIUS), EmpressGuard::isPart)) {
            List.copyOf(part.getPassengers()).forEach(Entity::discard);
            part.discard();
        }
        scoreboard.getOrCreatePlayerScore(IS_ALIVE, misc).set(0);
        CustomBossEvent bossBar = server.getCustomBossEvents().get(BOSS_BAR);
        if (bossBar != null) bossBar.removeAllPlayers();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "execute as @a run function stellarity:mobs/eol/music/reset");
        CovensHexPatcher.LOGGER.info("Ended an Empress of Light fight without the Empress at {} in {}", pos.toShortString(), level.dimension().location());
    }

    private static Entity findTrackerWithoutEmpress(MinecraftServer server) {
        Entity tracker = null;
        for (ServerLevel level : server.getAllLevels()) {
            if (!level.getEntities(EntityType.VINDICATOR, e -> e.getTags().contains(EMPRESS)).isEmpty()) return null;
            for (Entity marker : level.getEntities(EntityType.MARKER, e -> e.getTags().contains(TRACKER) || e.getTags().contains(SPAWNING))) {
                if (marker.getTags().contains(SPAWNING)) return null;
                tracker = marker;
            }
        }
        // She may simply be in a chunk that is not loaded
        if (tracker == null) return null;
        BlockPos pos = tracker.blockPosition();
        return tracker.level().hasChunksAt(pos.offset(-LOADED_RADIUS, 0, -LOADED_RADIUS), pos.offset(LOADED_RADIUS, 0, LOADED_RADIUS)) ? tracker : null;
    }

    private static boolean isPart(Entity entity) {
        return entity.getTags().stream().anyMatch(PARTS::contains);
    }
}
