package ch.rere232.tobacco.item;

import java.util.List;

import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.machine.AgingRules;
import ch.rere232.tobacco.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Shared tooltip lines. */
public final class Tooltips {
    private Tooltips() {}

    public static void quality(ItemStack stack, List<Component> tooltip) {
        Quality q = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        tooltip.add(Component.translatable("tooltip.tobacco.quality",
                Component.translatable("quality.tobacco." + q.getSerializedName()).withStyle(q.color())).withStyle(ChatFormatting.GRAY));
    }

    public static void variety(ItemStack stack, List<Component> tooltip) {
        Variety v = stack.get(ModDataComponents.VARIETY.get());
        if (v != null) {
            tooltip.add(Component.translatable("tooltip.tobacco.variety",
                    Component.translatable("variety.tobacco." + v.getSerializedName())).withStyle(ChatFormatting.GRAY));
        }
    }

    /** Seed grades are only readable with a magnifier (section 3). */
    public static void genetics(ItemStack stack, List<Component> tooltip, boolean canSee) {
        Genetics g = stack.get(ModDataComponents.GENETICS.get());
        if (g == null) g = Genetics.DEFAULT;
        if (g.hybrid()) tooltip.add(Component.translatable("tooltip.tobacco.hybrid").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (canSee) {
            tooltip.add(Component.translatable("tooltip.tobacco.genetics", g.yield(), g.nicotine(), g.aroma()).withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.tobacco.genetics_hidden").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public static void aging(ItemStack stack, List<Component> tooltip) {
        if (!stack.has(ModDataComponents.AGING.get())) return;
        int days = AgingRules.days(stack);
        BarrelWood wood = stack.get(ModDataComponents.BARREL_WOOD.get());
        Component w = wood == null ? Component.empty() : Component.translatable("wood.tobacco." + wood.getSerializedName());
        tooltip.add(Component.translatable("tooltip.tobacco.aged", days, w).withStyle(ChatFormatting.GOLD));
    }
}
