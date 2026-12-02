package ch.rere232.tobacco.item.anim;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.PipeItem;
import ch.rere232.tobacco.item.ProductItem;
import ch.rere232.tobacco.item.VapeItem;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;

/**
 * A consumable with an animated GeckoLib model made in Blockbench (tools/models/geo/*.bbmodel).
 * One model + "use" animation per family; each item has its own texture (textures/item/geo/&lt;item&gt;.png).
 * The animation plays, client side, while the holder is using the item: no per-stack id, so stacks still merge.
 */
public interface AnimatedConsumable extends GeoItem {

    /** Model family of a stack: geo/item/&lt;family&gt;.geo.json and animation "animation.&lt;family&gt;.use". */
    static String family(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof DrinkItem) return DrinkItem.vessel(stack).getSerializedName();
        if (item instanceof PipeItem) return "pipe";
        if (item instanceof VapeItem v) return v.rechargeable() ? "vape" : "puff";
        if (item == ModItems.PORTION_SNUS.get()) return "snus_pouch";
        if (item instanceof ProductItem p) {
            return switch (p.kind()) {
                case CIGARETTE -> "cigarette";
                case CIGAR -> "cigar";
                case SNUS, POUCH -> "tin";
                case SNUFF -> "snuff_box";
                case CHEW -> "chew";
                case PATCH -> "patch";
                case GUM -> "gum";
            };
        }
        return "cigarette";
    }

    static ResourceLocation model(ItemStack stack) {
        return TobaccoMod.id("geo/item/" + family(stack) + ".geo.json");
    }

    static ResourceLocation texture(Item item) {
        return TobaccoMod.id("textures/item/geo/" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".png");
    }

    /** Drinks share one animation file holding the four vessel animations. */
    static ResourceLocation animations(Item item, ItemStack sample) {
        String file = item instanceof DrinkItem ? "drink" : family(sample);
        return TobaccoMod.id("animations/item/" + file + ".animation.json");
    }

    /** The "use" controller: loops the family animation while the rendering entity is using this stack. */
    static <T extends AnimatedConsumable> void registerUse(T animatable, AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(animatable, "use", 3, state -> {
            ItemStack stack = state.getData(DataTickets.ITEMSTACK);
            Entity entity = state.getData(DataTickets.ENTITY);
            if (stack != null && entity instanceof LivingEntity living && living.isUsingItem()
                    && ItemStack.isSameItem(living.getUseItem(), stack)) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + family(stack) + ".use"));
            }
            state.resetCurrentAnimation();
            return PlayState.STOP;
        }));
    }
}
