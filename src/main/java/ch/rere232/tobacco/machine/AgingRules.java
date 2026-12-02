package ch.rere232.tobacco.machine;

import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTags;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Aging of drinks (barrels, wine cellar) and cigars (humidor). */
public final class AgingRules {
    private AgingRules() {}

    public static final long DAY = 24000L;

    public static int days(ItemStack stack) {
        return (int) (stack.getOrDefault(ModDataComponents.AGING.get(), 0L) / DAY);
    }

    /** Adds aging ticks to a drink and applies conversions (single malt, aged rum, grand cru). */
    public static ItemStack ageDrink(ItemStack stack, long ticks, BarrelWood wood) {
        if (!stack.is(ModTags.AGEABLE_DRINKS)) return stack;
        stack.set(ModDataComponents.AGING.get(), stack.getOrDefault(ModDataComponents.AGING.get(), 0L) + (long) (ticks * (wood == null ? 1f : wood.speed)));
        if (wood != null) stack.set(ModDataComponents.BARREL_WOOD.get(), wood);
        int d = days(stack);
        Quality q = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        if (stack.is(ModItems.drink("whisky")) && d >= 20) return convert(stack, ModItems.drink("single_malt"));
        if (stack.is(ModItems.drink("white_rum")) && d >= 10) return convert(stack, ModItems.drink("aged_rum"));
        if (stack.is(ModItems.drink("red_wine")) && q == Quality.S && d >= 30) return convert(stack, ModItems.drink("grand_cru"));
        return stack;
    }

    /** Adds humidor time to a cigar: unaged cigar → luxury after 3 days, luxury of quality S → vintage after 20 days. */
    public static ItemStack ageCigar(ItemStack stack, long ticks) {
        if (!stack.is(ModTags.CIGARS)) return stack;
        stack.set(ModDataComponents.AGING.get(), stack.getOrDefault(ModDataComponents.AGING.get(), 0L) + ticks);
        int d = days(stack);
        if (stack.is(ModItems.UNAGED_CIGAR.get()) && d >= 3) return convert(stack, ModItems.LUXURY_CIGAR.get());
        if (stack.is(ModItems.LUXURY_CIGAR.get()) && d >= 20
                && stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C) == Quality.S) {
            return convert(stack, ModItems.VINTAGE_CIGAR.get());
        }
        return stack;
    }

    private static ItemStack convert(ItemStack from, Item to) {
        ItemStack out = new ItemStack(to, from.getCount());
        ComponentCopy.copyAll(from, out);
        return out;
    }
}
