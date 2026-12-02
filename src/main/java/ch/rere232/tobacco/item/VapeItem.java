package ch.rere232.tobacco.item;

import java.util.List;

import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Electronic cigarette (50 puffs per e-liquid refill, battery recharged on a vape charger) and disposable puff
 * (30 puffs, then becomes recyclable waste). One puff = one dose.
 */
public class VapeItem extends ch.rere232.tobacco.item.anim.AnimatedItem {
    private final boolean rechargeable;
    private final int maxPuffs;

    public VapeItem(Properties properties, boolean rechargeable, int maxPuffs) {
        super(properties.stacksTo(1));
        this.rechargeable = rechargeable;
        this.maxPuffs = maxPuffs;
    }

    public boolean rechargeable() { return rechargeable; }
    public int maxPuffs() { return maxPuffs; }

    public static int liquid(ItemStack s, VapeItem v) {
        return s.getOrDefault(ModDataComponents.USES.get(), v.rechargeable ? 0 : v.maxPuffs);
    }

    public static int charge(ItemStack s, VapeItem v) {
        return v.rechargeable ? s.getOrDefault(ModDataComponents.CHARGE.get(), v.maxPuffs) : v.maxPuffs;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (rechargeable) {
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (other.is(ModItems.E_LIQUID.get()) && liquid(stack, this) < maxPuffs) {
                if (!level.isClientSide) {
                    stack.set(ModDataComponents.USES.get(), maxPuffs);
                    other.consume(1, player);
                    player.displayClientMessage(Component.translatable("message.tobacco.vape_refilled"), true);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        }
        String refusal = Consumption.refusal(player, stack, true);
        if (refusal != null) return ProductItem.fail(player, stack, refusal);
        if (liquid(stack, this) <= 0) return ProductItem.fail(player, stack, "message.tobacco.vape_empty");
        if (charge(stack, this) <= 0) return ProductItem.fail(player, stack, "message.tobacco.vape_flat");
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer sp)) return stack;
        Consumption.consumeProduct(sp, stack, 1f, 1f);
        if (level instanceof ServerLevel sl) {
            Vec3 m = sp.getEyePosition().add(sp.getLookAngle().scale(0.6));
            sl.sendParticles(ParticleTypes.CLOUD, m.x, m.y, m.z, 10, 0.15, 0.08, 0.15, 0.005);
        }
        if (sp.getAbilities().instabuild) return stack;
        int liquid = liquid(stack, this) - 1;
        stack.set(ModDataComponents.USES.get(), liquid);
        if (rechargeable) stack.set(ModDataComponents.CHARGE.get(), charge(stack, this) - 1);
        if (!rechargeable && liquid <= 0) return new ItemStack(ModItems.EMPTY_PUFF.get());
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 20;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * Math.min(liquid(stack, this), charge(stack, this)) / maxPuffs);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x6FB3E0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.tobacco.vape_liquid", liquid(stack, this), maxPuffs).withStyle(ChatFormatting.GRAY));
        if (rechargeable) {
            tooltip.add(Component.translatable("tooltip.tobacco.vape_charge", charge(stack, this), maxPuffs).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.tobacco.vape_refill").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
