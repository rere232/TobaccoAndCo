package ch.rere232.tobacco.item;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A drink (section 12). One item per drink; the vessel is a component (bottle = 4 servings, mug / glass / shot = 1).
 * Effects come from {@code data/tobacco/drinks/*.json}. Sneak-use a bottle with an empty mug or glass in the other
 * hand to pour one serving.
 */
public class DrinkItem extends ch.rere232.tobacco.item.anim.AnimatedItem {
    public enum Vessel implements StringRepresentable {
        BOTTLE("bottle", 4), MUG("mug", 1), WINE_GLASS("wine_glass", 1), SHOT_GLASS("shot_glass", 1);

        public static final Codec<Vessel> CODEC = StringRepresentable.fromEnum(Vessel::values);
        public static final StreamCodec<ByteBuf, Vessel> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(i -> values()[Math.clamp(i, 0, values().length - 1)], Vessel::ordinal);

        private final String name;
        public final int servings;

        Vessel(String name, int servings) {
            this.name = name;
            this.servings = servings;
        }

        public ItemStack empty() {
            return switch (this) {
                case BOTTLE -> new ItemStack(Items.GLASS_BOTTLE);
                case MUG -> new ItemStack(ModItems.MUG.get());
                case WINE_GLASS -> new ItemStack(ModItems.WINE_GLASS.get());
                case SHOT_GLASS -> new ItemStack(ModItems.SHOT_GLASS.get());
            };
        }

        public static Vessel ofEmpty(ItemStack stack) {
            if (stack.is(ModItems.MUG.get())) return MUG;
            if (stack.is(ModItems.WINE_GLASS.get())) return WINE_GLASS;
            if (stack.is(ModItems.SHOT_GLASS.get())) return SHOT_GLASS;
            if (stack.is(Items.GLASS_BOTTLE)) return BOTTLE;
            return null;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final int color;
    private final boolean alcoholic;
    private final Vessel defaultVessel;

    public DrinkItem(Properties properties, int color, boolean alcoholic, Vessel defaultVessel) {
        super(properties.stacksTo(defaultVessel == Vessel.BOTTLE ? 16 : 16));
        this.color = color;
        this.alcoholic = alcoholic;
        this.defaultVessel = defaultVessel;
    }

    public int color() { return color; }
    public boolean alcoholic() { return alcoholic; }

    public static Vessel vessel(ItemStack stack) {
        Vessel v = stack.get(ModDataComponents.VESSEL.get());
        return v != null ? v : stack.getItem() instanceof DrinkItem d ? d.defaultVessel : Vessel.BOTTLE;
    }

    public static int servings(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.USES.get(), vessel(stack).servings);
    }

    /** Creates one serving of {@code drink} in {@code vessel}, inheriting quality / aging from {@code source}. */
    public static ItemStack serve(Item drink, Vessel vessel, ItemStack source) {
        ItemStack out = new ItemStack(drink);
        ComponentCopy.copyAll(source, out);
        out.remove(ModDataComponents.STORED_DRINK.get());
        out.set(ModDataComponents.VESSEL.get(), vessel);
        out.set(ModDataComponents.USES.get(), vessel.servings);
        if (Boolean.TRUE.equals(source.get(ModDataComponents.FLAWED.get()))) out.set(ModDataComponents.FLAWED.get(), true);
        return out;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        Vessel target = Vessel.ofEmpty(other);
        if (player.isShiftKeyDown() && vessel(stack) == Vessel.BOTTLE && target != null && target != Vessel.BOTTLE) {
            if (!level.isClientSide) {
                ItemStack poured = serve(this, target, stack);
                other.consume(1, player);
                if (!player.getInventory().add(poured)) player.drop(poured, false);
                useServing(stack, player);
                level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.2f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        String refusal = Consumption.refusal(player, stack, false);
        if (refusal != null) return ProductItem.fail(player, stack, refusal);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    /** Removes one serving; returns the empty vessel when finished. */
    private static ItemStack useServing(ItemStack stack, Player player) {
        int left = servings(stack) - 1;
        Vessel v = vessel(stack);
        if (player.getAbilities().instabuild) return stack;
        if (left > 0 && stack.getCount() == 1) {
            stack.set(ModDataComponents.USES.get(), left);
            return stack;
        }
        if (left > 0) {
            ItemStack rest = stack.copyWithCount(1);
            rest.set(ModDataComponents.USES.get(), left);
            stack.shrink(1);
            if (!player.getInventory().add(rest)) player.drop(rest, false);
            return stack;
        }
        stack.shrink(1);
        ItemStack empty = v.empty();
        if (stack.isEmpty()) return empty;
        if (!player.getInventory().add(empty)) player.drop(empty, false);
        return stack;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) return stack;
        if (player instanceof ServerPlayer sp) Consumption.consumeDrink(sp, stack, stack.getItem());
        return useServing(stack, player);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return vessel(stack) == Vessel.SHOT_GLASS ? 12 : 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public Component getName(ItemStack stack) {
        Vessel v = vessel(stack);
        Component base = super.getName(stack);
        return v == Vessel.BOTTLE ? base : Component.translatable("item.tobacco.vessel." + v.getSerializedName(), base);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (alcoholic) Tooltips.quality(stack, tooltip);
        tooltip.add(Component.translatable("tooltip.tobacco.servings", servings(stack), vessel(stack).servings).withStyle(ChatFormatting.GRAY));
        Tooltips.aging(stack, tooltip);
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FLAWED.get()))) tooltip.add(Component.translatable("tooltip.tobacco.flawed").withStyle(ChatFormatting.RED));
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FRESH.get()))) tooltip.add(Component.translatable("tooltip.tobacco.fresh").withStyle(ChatFormatting.AQUA));
        if (!alcoholic) tooltip.add(Component.translatable("tooltip.tobacco.alcohol_free").withStyle(ChatFormatting.DARK_GREEN));
    }

    /** For DeferredRegister lambdas. */
    public static Supplier<DrinkItem> of(int color, boolean alcoholic, Vessel vessel) {
        return () -> new DrinkItem(new Properties(), color, alcoholic, vessel);
    }
}
