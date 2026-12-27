package fun.justs.naturalistperf;

import com.crispytwig.naturalist.world.entity.MobPart;
import net.minecraft.world.phys.AABB;

public interface PartIndexAccess {
    SpatialIndex<MobPart> naturalistperf$index();

    static SpatialIndex.Bounds bounds(AABB b) {
        return new SpatialIndex.Bounds(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
    }
}
