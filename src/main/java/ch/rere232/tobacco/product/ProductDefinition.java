package ch.rere232.tobacco.product;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;

/**
 * Data-driven consumable, loaded from {@code data/<ns>/smokables/*.json} (tobacco) and {@code data/<ns>/drinks/*.json}
 * (alcohol). Modpacks can rebalance every product without code (section 10).
 *
 * @param family   family used by the {@code disabled_families} option and the collector advancements
 * @param nicotine nicotine points per dose
 * @param alcohol  alcohol points per serving
 * @param harm     lung-health damage per dose (before quality / filter / holder modifiers)
 * @param smoked   counts as smoking (relapse rules, no-smoking zones, rain)
 * @param relief   seconds during which withdrawal is suppressed (patch, gum, mint tea...)
 * @param cleanAid counts as "without a dose" for quitting (patch, gum, 4 mg pouch, mint tea)
 * @param flags    special behaviours, see {@link Flags}
 */
public record ProductDefinition(Item item, String family, float nicotine, float alcohol, float harm, boolean smoked,
                                List<Effect> effects, int relief, boolean cleanAid, List<String> flags) {

    public record Effect(Holder<MobEffect> effect, int durationSeconds, int amplifier) {
        public static final Codec<Effect> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(Effect::effect),
                Codec.intRange(1, 1_000_000).fieldOf("duration").forGetter(Effect::durationSeconds),
                Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier)
        ).apply(i, Effect::new));
    }

    public static final Codec<ProductDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(ProductDefinition::item),
            Codec.STRING.optionalFieldOf("family", "misc").forGetter(ProductDefinition::family),
            Codec.floatRange(0, 1000).optionalFieldOf("nicotine", 0f).forGetter(ProductDefinition::nicotine),
            Codec.floatRange(0, 1000).optionalFieldOf("alcohol", 0f).forGetter(ProductDefinition::alcohol),
            Codec.floatRange(0, 100).optionalFieldOf("harm", 0f).forGetter(ProductDefinition::harm),
            Codec.BOOL.optionalFieldOf("smoked", false).forGetter(ProductDefinition::smoked),
            Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(ProductDefinition::effects),
            Codec.intRange(0, 1_000_000).optionalFieldOf("relief", 0).forGetter(ProductDefinition::relief),
            Codec.BOOL.optionalFieldOf("clean_aid", false).forGetter(ProductDefinition::cleanAid),
            Codec.STRING.listOf().optionalFieldOf("flags", List.of()).forGetter(ProductDefinition::flags)
    ).apply(i, ProductDefinition::new));

    public boolean has(String flag) {
        return flags.contains(flag);
    }

    /** Known flags. */
    public static final class Flags {
        private Flags() {}
        public static final String SNEEZE = "sneeze";
        public static final String SPIT = "spit";
        public static final String BAD_BREATH = "bad_breath";
        public static final String IGNITE = "ignite";
        public static final String FIRE_WATER = "fire_water";
        public static final String ROTGUT = "rotgut";
        public static final String HALLUCINATE = "hallucinate";
        public static final String CIGAR = "cigar";
        public static final String WHISKY_OR_RUM = "whisky_or_rum";
        public static final String WINE = "wine";
        public static final String COCKTAIL = "cocktail";
        public static final String SPIRIT = "spirit";
        public static final String WATER_OK = "water_ok";
    }
}
