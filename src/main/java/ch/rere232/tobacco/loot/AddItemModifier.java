package ch.rere232.tobacco.loot;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Adds {@code min..max} of an item to a loot drop, optionally only inside a biome tag
 * (used for tobacco seeds from savanna/jungle grass and village chests).
 */
public class AddItemModifier extends LootModifier {
    public static final MapCodec<AddItemModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(inst.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
            Codec.intRange(1, 64).optionalFieldOf("min", 1).forGetter(m -> m.min),
            Codec.intRange(1, 64).optionalFieldOf("max", 1).forGetter(m -> m.max),
            TagKey.codec(Registries.BIOME).optionalFieldOf("biomes").forGetter(m -> m.biomes)
    )).apply(inst, AddItemModifier::new));

    private final Item item;
    private final int min;
    private final int max;
    private final Optional<TagKey<Biome>> biomes;

    public AddItemModifier(LootItemCondition[] conditions, Item item, int min, int max, Optional<TagKey<Biome>> biomes) {
        super(conditions);
        this.item = item;
        this.min = min;
        this.max = Math.max(min, max);
        this.biomes = biomes;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (biomes.isPresent()) {
            Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
            if (origin == null || !context.getLevel().getBiome(BlockPos.containing(origin)).is(biomes.get())) {
                return loot;
            }
        }
        int count = min + context.getRandom().nextInt(max - min + 1);
        loot.add(new ItemStack(item, count));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
