package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import com.google.common.collect.ImmutableSet;
import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Four professions (sections 8 and 17) and the no-smoking sign POI. */
public final class ModVillagers {
    private ModVillagers() {}

    public static final DeferredRegister<PoiType> POIS = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, TobaccoMod.MODID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, TobaccoMod.MODID);

    private static DeferredHolder<PoiType, PoiType> poi(String id, Supplier<? extends Block> block) {
        return POIS.register(id, () -> new PoiType(ImmutableSet.copyOf(block.get().getStateDefinition().getPossibleStates()), 1, 1));
    }

    public static final DeferredHolder<PoiType, PoiType> PLANTER_POI = poi("tobacco_planter", ModBlocks.DRYING_RACK);
    public static final DeferredHolder<PoiType, PoiType> TOBACCONIST_POI = poi("tobacconist", ModBlocks.TOBACCONIST_COUNTER);
    public static final DeferredHolder<PoiType, PoiType> WINEMAKER_POI = poi("winemaker", ModBlocks.SCREW_PRESS);
    public static final DeferredHolder<PoiType, PoiType> TAVERN_KEEPER_POI = poi("tavern_keeper", ModBlocks.BAR_COUNTER);
    public static final DeferredHolder<PoiType, PoiType> NO_SMOKING_POI = POIS.register("no_smoking",
            () -> new PoiType(ImmutableSet.copyOf(ModBlocks.NO_SMOKING_SIGN.get().getStateDefinition().getPossibleStates()), 0, 1));
    public static final DeferredHolder<PoiType, PoiType> ASHTRAY_POI = POIS.register("ashtray",
            () -> new PoiType(ImmutableSet.copyOf(ModBlocks.ASHTRAY.get().getStateDefinition().getPossibleStates()), 0, 1));

    private static DeferredHolder<VillagerProfession, VillagerProfession> profession(String id, DeferredHolder<PoiType, PoiType> poi,
                                                                                      net.minecraft.sounds.SoundEvent sound) {
        ResourceKey<PoiType> key = poi.getKey();
        return PROFESSIONS.register(id, () -> new VillagerProfession(TobaccoMod.MODID + "." + id,
                h -> h.is(key), h -> h.is(key), ImmutableSet.of(), ImmutableSet.of(), sound));
    }

    public static final DeferredHolder<VillagerProfession, VillagerProfession> TOBACCO_PLANTER =
            profession("tobacco_planter", PLANTER_POI, SoundEvents.VILLAGER_WORK_FARMER);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> TOBACCONIST =
            profession("tobacconist", TOBACCONIST_POI, SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> WINEMAKER =
            profession("winemaker", WINEMAKER_POI, SoundEvents.VILLAGER_WORK_FARMER);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> TAVERN_KEEPER =
            profession("tavern_keeper", TAVERN_KEEPER_POI, SoundEvents.VILLAGER_WORK_BUTCHER);
}
