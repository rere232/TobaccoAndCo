package ch.rere232.tobacco.block;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keg (tonnelet): 8 servings of one drink. Fill it with bottles; serve with an empty mug, glass, shot glass or bottle.
 * Keeps its contents when broken (data components).
 */
public class KegBlockEntity extends BlockEntity {
    public static final int CAPACITY = 8;
    @Nullable private ResourceLocation drink;
    private int servings;
    private Quality quality = Quality.C;

    public KegBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KEG.get(), pos, state);
    }

    @Nullable
    private Item drinkItem() {
        return drink == null ? null : BuiltInRegistries.ITEM.getOptional(drink).orElse(null);
    }

    public boolean interact(Player player, ItemStack held) {
        if (level == null) return false;
        if (held.getItem() instanceof DrinkItem && DrinkItem.vessel(held) == DrinkItem.Vessel.BOTTLE) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(held.getItem());
            if ((drink != null && !drink.equals(id)) || servings >= CAPACITY) return false;
            if (!level.isClientSide) {
                int take = Math.min(CAPACITY - servings, DrinkItem.servings(held));
                drink = id;
                quality = held.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
                servings += take;
                int left = DrinkItem.servings(held) - take;
                if (left <= 0) {
                    held.shrink(1);
                    ItemStack empty = DrinkItem.Vessel.BOTTLE.empty();
                    if (!player.getInventory().add(empty)) player.drop(empty, false);
                } else {
                    held.set(ModDataComponents.USES.get(), left);
                }
                level.playSound(null, worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 0.8f);
                setChanged();
            }
            return true;
        }
        DrinkItem.Vessel vessel = DrinkItem.Vessel.ofEmpty(held);
        Item item = drinkItem();
        if (vessel != null && item != null && servings > 0) {
            if (!level.isClientSide) {
                int amount = Math.min(servings, vessel.servings);
                ItemStack template = new ItemStack(item);
                ComponentCopy.setQuality(template, quality);
                ItemStack served = DrinkItem.serve(item, vessel, template);
                served.set(ModDataComponents.USES.get(), amount);
                servings -= amount;
                if (servings <= 0) drink = null;
                held.consume(1, player);
                if (!player.getInventory().add(served)) player.drop(served, false);
                level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1f);
                setChanged();
            }
            return true;
        }
        return false;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (drink != null && servings > 0) {
            components.set(ModDataComponents.STORED_DRINK.get(), drink);
            components.set(ModDataComponents.USES.get(), servings);
            if (quality != Quality.C) components.set(ModDataComponents.QUALITY.get(), quality);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        drink = input.get(ModDataComponents.STORED_DRINK.get());
        Integer n = input.get(ModDataComponents.USES.get());
        servings = n == null ? 0 : n;
        Quality q = input.get(ModDataComponents.QUALITY.get());
        quality = q == null ? Quality.C : q;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (drink != null) tag.putString("Drink", drink.toString());
        tag.putInt("Servings", servings);
        tag.putString("Quality", quality.getSerializedName());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        drink = tag.contains("Drink") ? ResourceLocation.tryParse(tag.getString("Drink")) : null;
        servings = tag.getInt("Servings");
        quality = Quality.CODEC.byName(tag.getString("Quality"), Quality.C);
    }
}
