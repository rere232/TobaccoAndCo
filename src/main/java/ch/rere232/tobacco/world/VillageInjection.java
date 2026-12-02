package ch.rere232.tobacco.world;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Adds the mod's village buildings to vanilla village house pools (sections 8 and 17):
 * tobacco farm (plains, savanna), hookah lounge (desert), tavern (all villages), vineyard (plains).
 */
public final class VillageInjection {
    private VillageInjection() {}

    private record Entry(String pool, String piece, int weight) {}

    private static final List<Entry> ENTRIES = List.of(
            new Entry("plains", "tobacco_farm", 3),
            new Entry("savanna", "tobacco_farm", 3),
            new Entry("desert", "hookah_lounge", 3),
            new Entry("plains", "tavern", 2),
            new Entry("savanna", "tavern", 2),
            new Entry("desert", "tavern", 2),
            new Entry("taiga", "tavern", 2),
            new Entry("snowy", "tavern", 2),
            new Entry("plains", "vineyard", 2));

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Registry<StructureTemplatePool> pools = event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (Entry e : ENTRIES) {
            StructureTemplatePool pool = pools.get(ResourceLocation.withDefaultNamespace("village/" + e.pool + "/houses"));
            if (pool == null) continue;
            StructurePoolElement element = StructurePoolElement.single(TobaccoMod.MODID + ":village/" + e.piece)
                    .apply(StructureTemplatePool.Projection.RIGID);
            for (int i = 0; i < e.weight; i++) pool.templates.add(element);
            List<Pair<StructurePoolElement, Integer>> raw = new ArrayList<>(pool.rawTemplates);
            raw.add(Pair.of(element, e.weight));
            pool.rawTemplates = raw;
        }
    }
}
