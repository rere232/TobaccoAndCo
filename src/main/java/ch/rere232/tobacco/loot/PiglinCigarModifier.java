package ch.rere232.tobacco.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.world.MobEvents;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Replaces a piglin barter with {@code tobacco:gameplay/piglin_cigar_bartering} when it was paid with a gold-banded cigar. */
public class PiglinCigarModifier extends LootModifier {
    public static final MapCodec<PiglinCigarModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, PiglinCigarModifier::new));
    private static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE, TobaccoMod.id("gameplay/piglin_cigar_bartering"));

    public PiglinCigarModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        Entity e = ctx.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(e instanceof Piglin piglin) || !piglin.getPersistentData().getBoolean(MobEvents.PIGLIN_CIGAR)) return loot;
        piglin.getPersistentData().remove(MobEvents.PIGLIN_CIGAR);
        LootTable table = ctx.getLevel().getServer().reloadableRegistries().getLootTable(TABLE);
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>();
        table.getRandomItemsRaw(ctx, out::add);
        return out;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
