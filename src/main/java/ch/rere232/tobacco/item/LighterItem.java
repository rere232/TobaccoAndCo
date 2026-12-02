package ch.rere232.tobacco.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Briquet — 64 lightings. Refill: sneak + use while holding a fire charge in the other hand.
 */
public class LighterItem extends Item {
    public LighterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack lighter = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack charge = player.getItemInHand(other);
        if (player.isShiftKeyDown() && charge.is(Items.FIRE_CHARGE) && lighter.isDamaged()) {
            if (!level.isClientSide) {
                lighter.setDamageValue(0);
                charge.consume(1, player);
                level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.5f, 1.5f);
                player.displayClientMessage(Component.translatable("message.tobacco.lighter_refilled"), true);
            }
            return InteractionResultHolder.sidedSuccess(lighter, level.isClientSide);
        }
        return InteractionResultHolder.pass(lighter);
    }
}
