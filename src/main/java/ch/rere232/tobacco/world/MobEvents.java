package ch.rere232.tobacco.world;

import ch.rere232.tobacco.item.PipeItem;
import ch.rere232.tobacco.item.ProductItem;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Mob reactions (section 8): smoke scares wolves and foxes, calm bees, piglin cigar barter. */
public final class MobEvents {
    private MobEvents() {}

    public static final String PIGLIN_CIGAR = "tobacco_cigar_barter";

    /** Thick smoke: someone currently smoking a cigar or a pipe. */
    public static boolean thickSmoke(Player p) {
        if (!p.isUsingItem()) return false;
        var item = p.getUseItem().getItem();
        return item instanceof PipeItem || item instanceof ProductItem pi && pi.kind() == ProductItem.Kind.CIGAR;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (event.getEntity() instanceof Wolf || event.getEntity() instanceof Fox) {
            PathfinderMob mob = (PathfinderMob) event.getEntity();
            mob.goalSelector.addGoal(1, new AvoidEntityGoal<>(mob, Player.class, 8f, 1.1, 1.4, e -> e instanceof Player p && thickSmoke(p)));
        }
    }

    /** Piglins admiring a gold-banded cigar remember it for the dedicated barter table. */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Piglin piglin && !piglin.level().isClientSide && piglin.tickCount % 10 == 0
                && piglin.getOffhandItem().is(ModItems.GOLD_BANDED_CIGAR.get())) {
            piglin.getPersistentData().putBoolean(PIGLIN_CIGAR, true);
        }
    }

    /**
     * Harvesting a full beehive while Calm (pipe) or within 30 s of using the smoker on it: the bees stay calm.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        if (!(state.getBlock() instanceof BeehiveBlock) || state.getValue(BeehiveBlock.HONEY_LEVEL) < BeehiveBlock.MAX_HONEY_LEVELS) return;
        ItemStack held = event.getItemStack();
        boolean shears = held.is(Items.SHEARS);
        boolean bottle = held.is(Items.GLASS_BOTTLE);
        if (!shears && !bottle) return;
        boolean calm = player.hasEffect(ModEffects.CALM);
        boolean smoked = player instanceof ServerPlayer sp && sp.getData(ModAttachments.STATS).hiveSmoked(pos, sp.level().getGameTime());
        if (!calm && !smoked && !event.getLevel().isClientSide) return;
        if (event.getLevel().isClientSide) return;

        var level = event.getLevel();
        if (shears) {
            BeehiveBlock.dropHoneycomb(level, pos);
            held.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(event.getHand()));
            level.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1f, 1f);
        } else {
            held.consume(1, player);
            ItemStack honey = new ItemStack(Items.HONEY_BOTTLE);
            if (!player.getInventory().add(honey)) player.drop(honey, false);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
        }
        level.setBlock(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
        if (player instanceof ServerPlayer sp) ModTriggers.fire(sp, "zen_beekeeper");
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        player.swing(event.getHand() == null ? InteractionHand.MAIN_HAND : event.getHand(), true);
    }
}
