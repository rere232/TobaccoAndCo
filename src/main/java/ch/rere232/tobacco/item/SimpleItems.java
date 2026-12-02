package ch.rere232.tobacco.item;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.block.TobaccoCropBlockEntity;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModGameRules;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.world.PlayerStats;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Small item classes. */
public final class SimpleItems {
    private SimpleItems() {}

    /** Set by the client to tell tooltips whether the local player carries a magnifier. */
    public static BooleanSupplier hasMagnifier = () -> false;

    /** Leaves, chopped tobacco, powder: show quality, variety and grades. */
    public static class Material extends Item {
        private final boolean showQuality;

        public Material(Properties p, boolean showQuality) {
            super(p);
            this.showQuality = showQuality;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            if (showQuality) Tooltips.quality(stack, tooltip);
            Tooltips.variety(stack, tooltip);
            if (stack.has(ModDataComponents.GENETICS.get())) Tooltips.genetics(stack, tooltip, hasMagnifier.getAsBoolean());
            Tooltips.aging(stack, tooltip);
        }
    }

    /** Seeds of a tobacco variety; they carry genetics to the plant. */
    public static class Seed extends ItemNameBlockItem {
        public Seed(Block block, Properties p) {
            super(block, p);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            Tooltips.genetics(stack, tooltip, hasMagnifier.getAsBoolean());
        }
    }

    /** Loupe: read the grades of a planted tobacco. */
    public static class Magnifier extends Item {
        public Magnifier(Properties p) {
            super(p.stacksTo(1));
        }

        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            if (ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof TobaccoCropBlockEntity crop) {
                if (!ctx.getLevel().isClientSide && ctx.getPlayer() != null) {
                    Genetics g = crop.genetics();
                    ctx.getPlayer().displayClientMessage(Component.translatable("message.tobacco.magnifier",
                            g.yield(), g.nicotine(), g.aroma()).withStyle(ChatFormatting.DARK_AQUA), false);
                }
                return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
            }
            return InteractionResult.PASS;
        }
    }

    /** Ash: weak fertiliser (1 chance in 3 to act as bone meal). */
    public static class Ash extends Item {
        public Ash(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            Level level = ctx.getLevel();
            BlockPos pos = ctx.getClickedPos();
            ItemStack stack = ctx.getItemInHand();
            if (level.random.nextInt(3) == 0) {
                ItemStack copy = stack.copy();
                if (BoneMealItem.growCrop(copy, level, pos)) {
                    if (!level.isClientSide) level.levelEvent(1505, pos, 15);
                }
            }
            if (!level.isClientSide) stack.shrink(1);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /**
     * Cigarette butt: thrown on the ground, 10% chance to set fire to grass or leaves around it
     * (game rule {@code doCigaretteFire}, config {@code cigarette_fire}).
     */
    public static class Butt extends Item {
        public Butt(Properties p) {
            super(p);
        }

        @Override
        public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
            Level level = entity.level();
            if (level.isClientSide || !entity.onGround()) return false;
            var tag = entity.getPersistentData();
            if (tag.getBoolean("tobacco_checked")) return false;
            tag.putBoolean("tobacco_checked", true);
            if (!TobaccoConfig.CIGARETTE_FIRE.getAsBoolean() || !level.getGameRules().getBoolean(ModGameRules.DO_CIGARETTE_FIRE)) return false;
            if (level.random.nextFloat() >= 0.1f) return false;
            BlockPos base = entity.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(base.offset(-1, -1, -1), base.offset(1, 1, 1))) {
                BlockState s = level.getBlockState(p);
                if (s.isFlammable(level, p, Direction.UP) && level.getBlockState(p.above()).isAir()) {
                    level.setBlockAndUpdate(p.above(), BaseFireBlock.getState(level, p.above()));
                    Entity thrower = entity.getOwner();
                    if (thrower instanceof ServerPlayer sp) {
                        PlayerStats stats = sp.getData(ModAttachments.STATS);
                        if (stats.addButtFire() >= 50) ModTriggers.fire(sp, "arsonist");
                    }
                    break;
                }
            }
            return false;
        }
    }

    /** Smoker (enfumoir): use on a beehive to harvest it within 30 s without angering the bees. */
    public static class Smoker extends Item {
        public Smoker(Properties p) {
            super(p.durability(64));
        }

        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            BlockState state = ctx.getLevel().getBlockState(ctx.getClickedPos());
            if (!(state.getBlock() instanceof net.minecraft.world.level.block.BeehiveBlock) || ctx.getPlayer() == null) return InteractionResult.PASS;
            Level level = ctx.getLevel();
            if (!level.isClientSide && ctx.getPlayer() instanceof ServerPlayer sp) {
                sp.getData(ModAttachments.STATS).smokedHive(ctx.getClickedPos(), level.getGameTime());
                ctx.getItemInHand().hurtAndBreak(1, sp, net.minecraft.world.entity.LivingEntity.getSlotForHand(ctx.getHand()));
                level.playSound(null, ctx.getClickedPos(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 1f, 1f);
                ((net.minecraft.server.level.ServerLevel) level).sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        ctx.getClickedPos().getX() + 0.5, ctx.getClickedPos().getY() + 1, ctx.getClickedPos().getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.01);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** Withdrawal / sobriety notebook (sold by clerics): shows stage, counter and organ health. */
    public static class Notebook extends Item {
        private final boolean alcohol;

        public Notebook(Properties p, boolean alcohol) {
            super(p.stacksTo(1));
            this.alcohol = alcohol;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer sp) {
                if (alcohol) {
                    AlcoholData d = sp.getData(ModAttachments.ALCOHOL);
                    sp.displayClientMessage(Component.translatable("message.tobacco.notebook.alcohol",
                            Component.translatable("stage.tobacco.alcohol." + d.stage()), String.format("%.1f", d.cleanDays()),
                            String.format("%.0f", d.liverHealth()), String.format("%.0f", d.bac())), false);
                } else {
                    NicotineData d = sp.getData(ModAttachments.NICOTINE);
                    sp.displayClientMessage(Component.translatable("message.tobacco.notebook.nicotine",
                            Component.translatable("stage.tobacco." + d.stage()), String.format("%.1f", d.cleanDays()),
                            String.format("%.0f", d.lungHealth()), String.format("%.0f", d.nicotine())), false);
                }
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
    }

    /** Wort, mash and wash: intermediate liquids carrying their target drink. */
    public static class Liquid extends Item {
        public Liquid(Properties p) {
            super(p.stacksTo(16));
        }

        @Override
        public Component getName(ItemStack stack) {
            ResourceLocation t = stack.get(ModDataComponents.TARGET.get());
            Item target = t == null ? null : BuiltInRegistries.ITEM.getOptional(t).orElse(null);
            if (target == null) return super.getName(stack);
            return Component.translatable(getDescriptionId() + ".of", target.getDescription());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            Tooltips.quality(stack, tooltip);
        }
    }

    /** Cigarette pack: right-click to take one out. */
    public static class Pack extends Item {
        private final Supplier<? extends Item> content;

        public Pack(Properties p, Supplier<? extends Item> content) {
            super(p.stacksTo(1));
            this.content = content;
        }

        public static int count(ItemStack s) {
            return s.getOrDefault(ModDataComponents.PACK_COUNT.get(), 20);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack pack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                ItemStack cig = new ItemStack(content.get());
                ch.rere232.tobacco.recipe.ComponentCopy.copyCraftingComponents(pack, cig);
                if (!player.getInventory().add(cig)) player.drop(cig, false);
                int left = count(pack) - 1;
                if (left <= 0) {
                    pack.shrink(1);
                    ItemStack paper = new ItemStack(net.minecraft.world.item.Items.PAPER);
                    if (!player.getInventory().add(paper)) player.drop(paper, false);
                } else {
                    pack.set(ModDataComponents.PACK_COUNT.get(), left);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.5f, 1.6f);
            }
            return InteractionResultHolder.sidedSuccess(pack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("tooltip.tobacco.pack", count(stack)).withStyle(ChatFormatting.GRAY));
            Tooltips.quality(stack, tooltip);
        }
    }

    /** Canteen: carries up to 3 servings of one drink. Fill it with a bottle in the other hand. */
    public static class Canteen extends Item {
        public static final int MAX = 3;

        public Canteen(Properties p) {
            super(p.stacksTo(1));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack canteen = player.getItemInHand(hand);
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            int servings = canteen.getOrDefault(ModDataComponents.USES.get(), 0);
            ResourceLocation stored = canteen.get(ModDataComponents.STORED_DRINK.get());
            if (other.getItem() instanceof DrinkItem && servings < MAX) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(other.getItem());
                if (stored == null || stored.equals(id)) {
                    if (!level.isClientSide) {
                        int take = Math.min(MAX - servings, DrinkItem.servings(other));
                        ch.rere232.tobacco.recipe.ComponentCopy.copyAll(other, canteen);
                        canteen.set(ModDataComponents.STORED_DRINK.get(), id);
                        canteen.set(ModDataComponents.USES.get(), servings + take);
                        int left = DrinkItem.servings(other) - take;
                        if (left <= 0) {
                            ItemStack empty = DrinkItem.vessel(other).empty();
                            other.shrink(1);
                            if (!player.getInventory().add(empty)) player.drop(empty, false);
                        } else {
                            other.set(ModDataComponents.USES.get(), left);
                        }
                        level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8f, 1f);
                    }
                    return InteractionResultHolder.sidedSuccess(canteen, level.isClientSide);
                }
            }
            if (servings <= 0 || stored == null) return InteractionResultHolder.pass(canteen);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(canteen);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
            ResourceLocation stored = stack.get(ModDataComponents.STORED_DRINK.get());
            Item drink = stored == null ? null : BuiltInRegistries.ITEM.getOptional(stored).orElse(null);
            if (entity instanceof ServerPlayer sp && drink != null) {
                ch.rere232.tobacco.product.Consumption.consumeDrink(sp, stack, drink);
                int left = stack.getOrDefault(ModDataComponents.USES.get(), 0) - 1;
                if (left <= 0) {
                    stack.remove(ModDataComponents.USES.get());
                    stack.remove(ModDataComponents.STORED_DRINK.get());
                } else {
                    stack.set(ModDataComponents.USES.get(), left);
                }
            }
            return stack;
        }

        @Override
        public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
            return 32;
        }

        @Override
        public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack stack) {
            return net.minecraft.world.item.UseAnim.DRINK;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            ResourceLocation stored = stack.get(ModDataComponents.STORED_DRINK.get());
            if (stored == null) {
                tooltip.add(Component.translatable("tooltip.tobacco.empty").withStyle(ChatFormatting.GRAY));
            } else {
                Item drink = BuiltInRegistries.ITEM.get(stored);
                tooltip.add(Component.translatable("tooltip.tobacco.contains", drink.getDescription(),
                        stack.getOrDefault(ModDataComponents.USES.get(), 0), MAX).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** Keg (block item): carries its drink when broken. */
    public static class Keg extends BlockItem {
        public Keg(Block block, Properties p) {
            super(block, p.stacksTo(1));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            ResourceLocation stored = stack.get(ModDataComponents.STORED_DRINK.get());
            if (stored == null) {
                tooltip.add(Component.translatable("tooltip.tobacco.empty").withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(Component.translatable("tooltip.tobacco.contains", BuiltInRegistries.ITEM.get(stored).getDescription(),
                        stack.getOrDefault(ModDataComponents.USES.get(), 0), ch.rere232.tobacco.block.KegBlockEntity.CAPACITY).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** Piglin currency: the gold-banded cigar. */
    public static class GoldBandedCigar extends Item {
        public GoldBandedCigar(Properties p) {
            super(p);
        }

        @Override
        public boolean isPiglinCurrency(ItemStack stack) {
            return true;
        }
    }
}
