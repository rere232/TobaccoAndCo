package ch.rere232.tobacco.client;

import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.anim.AnimatedConsumable;
import ch.rere232.tobacco.item.anim.AnimatedItem;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Renders the animated consumables: the model follows the stack's family (drinks: its vessel), the texture is the
 * item's own, embers and LEDs glow (texture_glowmask.png), glass is translucent.
 */
public class ConsumableRenderer extends GeoItemRenderer<AnimatedItem> {
    public ConsumableRenderer() {
        super(new Model());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    /** One shared renderer instance, created on first use (client only). */
    public static software.bernie.geckolib.animatable.client.GeoRenderProvider provider() {
        return new software.bernie.geckolib.animatable.client.GeoRenderProvider() {
            private ConsumableRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (renderer == null) renderer = new ConsumableRenderer();
                return renderer;
            }
        };
    }

    static final class Model extends GeoModel<AnimatedItem> {
        private static ItemStack stack(GeoRenderer<AnimatedItem> renderer, AnimatedItem animatable) {
            if (renderer instanceof GeoItemRenderer<AnimatedItem> r && r.getCurrentItemStack() != null) return r.getCurrentItemStack();
            return new ItemStack(animatable);
        }

        @Override
        public ResourceLocation getModelResource(AnimatedItem animatable, GeoRenderer<AnimatedItem> renderer) {
            return AnimatedConsumable.model(stack(renderer, animatable));
        }

        @Override
        public ResourceLocation getModelResource(AnimatedItem animatable) {
            return AnimatedConsumable.model(new ItemStack(animatable));
        }

        @Override
        public ResourceLocation getTextureResource(AnimatedItem animatable) {
            return AnimatedConsumable.texture(animatable);
        }

        @Override
        public ResourceLocation getAnimationResource(AnimatedItem animatable) {
            return AnimatedConsumable.animations(animatable, new ItemStack(animatable));
        }

        @Override
        public RenderType getRenderType(AnimatedItem animatable, ResourceLocation texture) {
            return animatable instanceof DrinkItem ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
        }
    }
}
