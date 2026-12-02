package ch.rere232.tobacco.recipe;

import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.registry.ModDataComponents;

import net.minecraft.world.item.ItemStack;

/** Component inheritance rules shared by stations and machines. */
public final class ComponentCopy {
    private ComponentCopy() {}

    /** Quality, variety and genetics flow from an ingredient to the product. */
    public static void copyCraftingComponents(ItemStack from, ItemStack to) {
        copy(from, to, ModDataComponents.QUALITY.get());
        copy(from, to, ModDataComponents.VARIETY.get());
        copy(from, to, ModDataComponents.GENETICS.get());
    }

    /** Like {@link #copyCraftingComponents} but also keeps drink data (target, wood, aging). */
    public static void copyAll(ItemStack from, ItemStack to) {
        copyCraftingComponents(from, to);
        copy(from, to, ModDataComponents.TARGET.get());
        copy(from, to, ModDataComponents.BARREL_WOOD.get());
        copy(from, to, ModDataComponents.AGING.get());
    }

    public static void raiseQuality(ItemStack stack, int steps) {
        Quality q = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        for (int i = 0; i < steps; i++) q = q.up();
        setQuality(stack, q);
    }

    public static void lowerQuality(ItemStack stack) {
        Quality q = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        setQuality(stack, q == Quality.C ? Quality.C : Quality.values()[q.ordinal() - 1]);
    }

    public static void setQuality(ItemStack stack, Quality q) {
        if (q == Quality.C) stack.remove(ModDataComponents.QUALITY.get());
        else stack.set(ModDataComponents.QUALITY.get(), q);
    }

    private static <T> void copy(ItemStack from, ItemStack to, net.minecraft.core.component.DataComponentType<T> type) {
        T v = from.get(type);
        if (v != null) to.set(type, v);
    }
}
