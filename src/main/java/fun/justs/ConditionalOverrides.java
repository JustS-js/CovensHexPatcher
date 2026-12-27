package fun.justs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Filters resources before pack precedence is applied, so a skipped override leaves the original visible. */
public final class ConditionalOverrides implements PackResources {
    private final PackResources delegate;
    private final Map<ResourceLocation, Boolean> enabled = new ConcurrentHashMap<>();

    public ConditionalOverrides(PackResources delegate) {
        this.delegate = delegate;
    }

    private boolean allows(PackType type, ResourceLocation id, IoSupplier<InputStream> input) {
        if (type != PackType.SERVER_DATA || !id.getPath().endsWith(".json") && !id.getPath().endsWith(".mcfunction")) {
            return true;
        }
        return enabled.computeIfAbsent(id, key -> {
            try (InputStream stream = input.get()) {
                return PatchDataDependencies.allows(key, new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException error) {
                CovensHexPatcher.LOGGER.error("Cannot inspect Patcher override {}", key, error);
                return false;
            }
        });
    }

    @Override public IoSupplier<InputStream> getRootResource(String... elements) {
        return delegate.getRootResource(elements);
    }

    @Override public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        IoSupplier<InputStream> input = delegate.getResource(type, location);
        return input != null && allows(type, location, input) ? input : null;
    }

    @Override public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        delegate.listResources(type, namespace, path, (id, input) -> {
            if (allows(type, id, input)) output.accept(id, input);
        });
    }

    @Override public Set<String> getNamespaces(PackType type) { return delegate.getNamespaces(type); }
    @Override public <T> T getMetadataSection(MetadataSectionSerializer<T> section) throws IOException {
        return delegate.getMetadataSection(section);
    }
    @Override public PackLocationInfo location() { return delegate.location(); }
    @Override public void close() { delegate.close(); }
}
