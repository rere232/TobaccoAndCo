package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.Quality;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private ModDataComponents() {}

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TobaccoMod.MODID);

    /** Quality grade of leaves and products. Absent = C. */
    public static final Supplier<DataComponentType<Quality>> QUALITY = COMPONENTS.registerComponentType("quality",
            b -> b.persistent(Quality.CODEC).networkSynchronized(Quality.STREAM_CODEC));
    /** Set on cigarettes rolled with a filter (-1 harm). */
    public static final Supplier<DataComponentType<Boolean>> FILTERED = bool("filtered");
    /** Tobacco variety of leaves (and products made from them). */
    public static final Supplier<DataComponentType<Variety>> VARIETY = COMPONENTS.registerComponentType("variety",
            b -> b.persistent(Variety.CODEC).networkSynchronized(Variety.STREAM_CODEC));
    /** Seed / leaf grades. */
    public static final Supplier<DataComponentType<Genetics>> GENETICS = COMPONENTS.registerComponentType("genetics",
            b -> b.persistent(Genetics.CODEC).networkSynchronized(Genetics.STREAM_CODEC));
    /** Remaining uses of a multi-use product (cigars, vape liquid, puffs, servings). */
    public static final Supplier<DataComponentType<Integer>> USES = integer("uses");
    /** Vape battery charge, in puffs. */
    public static final Supplier<DataComponentType<Integer>> CHARGE = integer("charge");
    /** Cigar opened with a cutter. */
    public static final Supplier<DataComponentType<Boolean>> CUT = bool("cut");
    /** Accumulated aging in ticks (humidor, aging barrel, wine cellar). */
    public static final Supplier<DataComponentType<Long>> AGING = COMPONENTS.registerComponentType("aging",
            b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** Wood of the barrel a drink was aged in. */
    public static final Supplier<DataComponentType<BarrelWood>> BARREL_WOOD = COMPONENTS.registerComponentType("barrel_wood",
            b -> b.persistent(BarrelWood.CODEC).networkSynchronized(BarrelWood.STREAM_CODEC));
    /** Target drink of a wort / mash / wash (item id). */
    public static final Supplier<DataComponentType<ResourceLocation>> TARGET = COMPONENTS.registerComponentType("target",
            b -> b.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));
    /** Spirit with tails left in (badly cut): effects halved. */
    public static final Supplier<DataComponentType<Boolean>> FLAWED = bool("flawed");
    /** Beer served from a tap (+10% effects). */
    public static final Supplier<DataComponentType<Boolean>> FRESH = bool("fresh");
    /** Stored drink id for kegs and canteens. */
    public static final Supplier<DataComponentType<ResourceLocation>> STORED_DRINK = COMPONENTS.registerComponentType("stored_drink",
            b -> b.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));
    /** Number of items left in a cigarette pack. */
    public static final Supplier<DataComponentType<Integer>> PACK_COUNT = integer("pack_count");

    /** Vessel a drink is served in (bottle, mug, wine glass, shot glass). */
    public static final Supplier<DataComponentType<ch.rere232.tobacco.item.DrinkItem.Vessel>> VESSEL = COMPONENTS.registerComponentType("vessel",
            b -> b.persistent(ch.rere232.tobacco.item.DrinkItem.Vessel.CODEC).networkSynchronized(ch.rere232.tobacco.item.DrinkItem.Vessel.STREAM_CODEC));

    private static Supplier<DataComponentType<Boolean>> bool(String name) {
        return COMPONENTS.registerComponentType(name, b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    }

    private static Supplier<DataComponentType<Integer>> integer(String name) {
        return COMPONENTS.registerComponentType(name, b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    }
}
