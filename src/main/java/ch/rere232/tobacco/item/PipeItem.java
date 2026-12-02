package ch.rere232.tobacco.item;

import java.util.List;

import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTags;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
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
import org.joml.Vector3f;

/**
 * Pipe (section 2): durability counts "bourrées" (fillings). Each smoke uses one pipe tobacco from the inventory
 * (chopped tobacco or a flavoured blend, whose own definition adds its bonus). Slow to fill, no sprinting.
 */
public class PipeItem extends ch.rere232.tobacco.item.anim.AnimatedItem {
    private static final DustParticleOptions SMOKE = new DustParticleOptions(new Vector3f(0.6f, 0.66f, 0.8f), 1.4f);

    public PipeItem(Properties properties) {
        super(properties);
    }

    private static ItemStack findTobacco(Player player) {
        if (player.getOffhandItem().is(ModTags.PIPE_TOBACCO)) return player.getOffhandItem();
        for (ItemStack s : player.getInventory().items) if (s.is(ModTags.PIPE_TOBACCO)) return s;
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pipe = player.getItemInHand(hand);
        String refusal = Consumption.refusal(player, pipe, true);
        if (refusal != null) return ProductItem.fail(player, pipe, refusal);
        if (player.isEyeInFluid(FluidTags.WATER)) return ProductItem.fail(player, pipe, "message.tobacco.underwater");
        if (findTobacco(player).isEmpty()) return ProductItem.fail(player, pipe, "message.tobacco.no_pipe_tobacco");
        boolean rain = level.isRainingAt(player.blockPosition().above());
        if (!FireSources.light(level, player, rain)) return ProductItem.fail(player, pipe, "message.tobacco.no_fire");
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(pipe);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide && remaining % 5 == 0) {
            Vec3 look = entity.getLookAngle();
            Vec3 p = entity.getEyePosition().add(look.scale(0.45)).add(0, -0.15, 0);
            level.addParticle(SMOKE, p.x, p.y, p.z, 0, 0.04, 0);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer sp) {
            ItemStack tobacco = findTobacco(sp);
            Consumption.consumePipe(sp, stack, tobacco);
            if (!sp.getAbilities().instabuild) tobacco.shrink(1);
            stack.hurtAndBreak(1, sp, LivingEntity.getSlotForHand(sp.getUsedItemHand()));
            level.playSound(null, sp.blockPosition(), ModSounds.EXHALE.value(), SoundSource.PLAYERS, 0.4f, 0.8f);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 80;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.tobacco.pipe", stack.getMaxDamage() - stack.getDamageValue()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.tobacco.needs_fire").withStyle(ChatFormatting.DARK_GRAY));
    }
}
