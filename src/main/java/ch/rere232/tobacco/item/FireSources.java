package ch.rere232.tobacco.item;

import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModSounds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lighting rules: lighter first (64 uses), then matches (single use, they fizzle in the rain). */
public final class FireSources {
    private FireSources() {}

    public static boolean light(Level level, Player player, boolean rain) {
        ItemStack lighter = find(player, ModItems.LIGHTER.get());
        if (!lighter.isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                lighter.hurtAndBreak(1, (ServerLevel) level, sp, i -> {});
                level.playSound(null, player.blockPosition(), ModSounds.LIGHTER_FLICK.value(), SoundSource.PLAYERS, 0.6f, 1.0f);
            }
            return true;
        }
        ItemStack matches = find(player, ModItems.MATCHES.get());
        if (matches.isEmpty()) return false;
        if (!level.isClientSide) {
            matches.consume(1, player);
            level.playSound(null, player.blockPosition(), ModSounds.MATCH_STRIKE.value(), SoundSource.PLAYERS, 0.6f, 1.0f);
        }
        return !rain;
    }

    /** Off-hand first, then the main inventory. */
    public static ItemStack find(Player player, Item... wanted) {
        for (Item w : wanted) if (player.getOffhandItem().is(w)) return player.getOffhandItem();
        for (ItemStack s : player.getInventory().items) {
            for (Item w : wanted) if (s.is(w)) return s;
        }
        return ItemStack.EMPTY;
    }
}
