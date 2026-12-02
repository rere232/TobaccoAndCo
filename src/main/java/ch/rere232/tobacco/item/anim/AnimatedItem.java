package ch.rere232.tobacco.item.anim;

import java.util.function.Consumer;

import net.minecraft.world.item.Item;
import net.neoforged.fml.loading.FMLEnvironment;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Base of every consumable with a GeckoLib model (products, pipes, vapes, drinks). */
public abstract class AnimatedItem extends Item implements AnimatedConsumable {
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    protected AnimatedItem(Properties properties) {
        super(properties);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimatedConsumable.registerUse(this, controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        if (FMLEnvironment.dist.isClient()) consumer.accept(ch.rere232.tobacco.client.ConsumableRenderer.provider());
    }
}
