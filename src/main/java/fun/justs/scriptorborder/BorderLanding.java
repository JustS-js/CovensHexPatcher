package fun.justs.scriptorborder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

public final class BorderLanding {
    private static final double BORDER_MARGIN = 0.05;
    private static final int VERTICAL_SEARCH_RADIUS = 16;

    private BorderLanding() {}

    public static boolean isInside(WorldBorder border, EntityDimensions dimensions, Vec3 point) {
        var box = dimensions.makeBoundingBox(point);
        return Double.isFinite(point.y) && box.minX > border.getMinX() && box.maxX < border.getMaxX()
                && box.minZ > border.getMinZ() && box.maxZ < border.getMaxZ();
    }

    public static Vec3 find(ServerLevel level, ServerPlayer player, EntityDimensions dimensions, Vec3 requested) {
        if (!Double.isFinite(requested.x) || !Double.isFinite(requested.y) || !Double.isFinite(requested.z)) {
            return null;
        }
        WorldBorder border = level.getWorldBorder();
        double inset = dimensions.width() / 2.0 + BORDER_MARGIN;
        int minX = Mth.ceil(border.getMinX() + inset - 0.5);
        int maxX = Mth.floor(border.getMaxX() - inset - 0.5);
        int minZ = Mth.ceil(border.getMinZ() + inset - 0.5);
        int maxZ = Mth.floor(border.getMaxZ() - inset - 0.5);
        if (minX > maxX || minZ > maxZ) {
            return null;
        }

        int x = Mth.floor(Mth.clamp(requested.x, minX, maxX));
        int z = Mth.floor(Mth.clamp(requested.z, minZ, maxZ));
        int minY = level.getMinBuildHeight() + 1;
        int maxY = level.getMaxBuildHeight() - Mth.ceil(dimensions.height());
        int y = Mth.floor(Mth.clamp(requested.y, minY, maxY));
        for (int offset = 0; offset <= VERTICAL_SEARCH_RADIUS; offset++) {
            Vec3 above = safeLanding(level, player, dimensions, x, y + offset, z, minY, maxY);
            if (above != null) {
                return above;
            }
            if (offset > 0) {
                Vec3 below = safeLanding(level, player, dimensions, x, y - offset, z, minY, maxY);
                if (below != null) {
                    return below;
                }
            }
        }
        return null;
    }

    private static Vec3 safeLanding(ServerLevel level, ServerPlayer player, EntityDimensions dimensions,
                                    int x, int y, int z, int minY, int maxY) {
        if (y < minY || y > maxY) {
            return null;
        }

        BlockPos floor = new BlockPos(x, y - 1, z);
        var support = level.getBlockState(floor);
        if (!support.isFaceSturdy(level, floor, Direction.UP) || !support.getFluidState().isEmpty()
                || support.is(Blocks.MAGMA_BLOCK) || support.is(Blocks.CACTUS) || support.is(BlockTags.CAMPFIRES)) {
            return null;
        }

        Vec3 feet = new Vec3(x + 0.5, y, z + 0.5);
        var body = dimensions.makeBoundingBox(feet);
        return isInside(level.getWorldBorder(), dimensions, feet) && level.noCollision(player, body)
                && !level.containsAnyLiquid(body)
                && level.getBlockStates(body.deflate(1.0e-7)).noneMatch(state ->
                        state.is(BlockTags.FIRE) || state.is(Blocks.POWDER_SNOW)
                                || state.is(Blocks.WITHER_ROSE) || state.is(Blocks.SWEET_BERRY_BUSH))
                ? feet : null;
    }
}
