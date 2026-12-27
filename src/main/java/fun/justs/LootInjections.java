package fun.justs;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;


public final class LootInjections {
	private static final String DIR = "resourcepacks/overrides/data/" + CovensHexPatcher.MOD_ID + "/loot_table/inject";
	// Runs after the default phase: other mods (Vanilla Backport) add entries to the FIRST pool of a table.
	// When a table is empty (Stellarity replaces minecraft:chests/end_city_treasure with {}), our pool was that
	// first pool, got their items mixed in and the trinket chance dropped from 15 % to 3 %.
	private static final ResourceLocation PHASE = ResourceLocation.fromNamespaceAndPath(CovensHexPatcher.MOD_ID, "trinket_injections");

	private LootInjections() {}

	public static void register() {
		Set<ResourceLocation> targets = findTargets();
		CovensHexPatcher.LOGGER.info("Loot injections: {}", targets.size());
		LootTableEvents.MODIFY.addPhaseOrdering(Event.DEFAULT_PHASE, PHASE);
		LootTableEvents.MODIFY.register(PHASE, (key, tableBuilder, source, registries) -> {
			ResourceLocation id = key.location();
			if (targets.contains(id)) {
				ResourceKey<LootTable> inject = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(
						CovensHexPatcher.MOD_ID, "inject/" + id.getNamespace() + "/" + id.getPath()));
				tableBuilder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(inject)));
			}
		});
	}

	private static Set<ResourceLocation> findTargets() {
		Set<ResourceLocation> targets = new HashSet<>();
		Path root = FabricLoader.getInstance().getModContainer(CovensHexPatcher.MOD_ID)
				.flatMap(mod -> mod.findPath(DIR)).orElse(null);
		if (root == null) {
			return targets;
		}
		try (Stream<Path> files = Files.walk(root)) {
			files.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
				String rel = root.relativize(p).toString().replace('\\', '/');
				int slash = rel.indexOf('/');
				ResourceLocation resource = ResourceLocation.fromNamespaceAndPath(CovensHexPatcher.MOD_ID,
						"loot_table/inject/" + rel);
				try {
					if (PatchDataDependencies.allows(resource, Files.readString(p))) {
						targets.add(ResourceLocation.fromNamespaceAndPath(rel.substring(0, slash),
								rel.substring(slash + 1, rel.length() - ".json".length())));
					}
				} catch (IOException error) {
					CovensHexPatcher.LOGGER.error("Can't read loot injection {}", rel, error);
				}
			});
		} catch (IOException e) {
			CovensHexPatcher.LOGGER.error("Can't read loot injections", e);
		}
		return targets;
	}
}
