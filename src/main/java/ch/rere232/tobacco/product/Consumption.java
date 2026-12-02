package ch.rere232.tobacco.product;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.alcohol.AlcoholSystem;
import ch.rere232.tobacco.block.Furniture;
import ch.rere232.tobacco.block.SmallBlockEntities;
import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.machine.AgingRules;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.nicotine.NicotineSystem;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModBlocks;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTags;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.world.PlayerStats;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Applies a product or a drink to a player: effects (scaled by quality, tolerance, aging, cutter...), nicotine /
 * alcohol through the systems, special flags and advancements.
 */
public final class Consumption {
    private Consumption() {}

    private static final int NO_SMOKING_RADIUS = 16;
    private static final long COMBO_WINDOW = 3600; // 3 minutes, cigar + whisky/rum

    // ------------------------------------------------------------------ checks

    /** Translation key explaining why the item can't be used now, or null. Runs on both sides. */
    @Nullable
    public static String refusal(Player player, ItemStack stack, boolean smoked) {
        Level level = player.level();
        if (smoked && inNoSmokingZone(level, player.blockPosition())) return "message.tobacco.no_smoking_zone";
        if (level.isClientSide) return null;
        ProductDefinition def = ProductManager.lookup(stack.getItem());
        if (def != null && TobaccoConfig.familyDisabled(def.family())) return "message.tobacco.disabled";
        if (def != null && def.alcohol() > 0 && !TobaccoConfig.ALCOHOL_ENABLED.getAsBoolean()) return "message.tobacco.disabled";
        if (player instanceof ServerPlayer sp && limitReached(sp)) return "message.tobacco.daily_limit";
        return null;
    }

    public static boolean inNoSmokingZone(Level level, BlockPos pos) {
        int r = NO_SMOKING_RADIUS;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r / 2, -r), pos.offset(r, r / 2, r))) {
            if (level.isLoaded(p) && level.getBlockState(p).is(ModBlocks.NO_SMOKING_SIGN.get())) return true;
        }
        return false;
    }

    /** With health and dependency disabled, products keep their bonuses but get a daily limit (section 9). */
    private static boolean limitReached(ServerPlayer sp) {
        int limit = TobaccoConfig.DAILY_LIMIT.getAsInt();
        if (limit <= 0 || TobaccoConfig.HEALTH_ENABLED.getAsBoolean() || TobaccoConfig.ADDICTION_ENABLED.getAsBoolean()) return false;
        return NicotineSystem.dosesToday(sp) >= limit;
    }

    // ------------------------------------------------------------------ tobacco

    public static void consumeProduct(ServerPlayer sp, ItemStack stack, float durationFactor, float amountFactor) {
        ProductDefinition def = ProductManager.SMOKABLES.get(stack.getItem());
        if (def == null) return;
        apply(sp, stack, def, durationFactor, amountFactor, null);
    }

    public static void consumePipe(ServerPlayer sp, ItemStack pipe, ItemStack tobacco) {
        ProductDefinition def = ProductManager.SMOKABLES.get(pipe.getItem());
        if (def == null) return;
        ProductDefinition flavor = tobacco.isEmpty() ? null : ProductManager.SMOKABLES.get(tobacco.getItem());
        apply(sp, tobacco.isEmpty() ? pipe : tobacco, def, 1f, 1f, flavor);
        if (flavor != null) addProduct(sp, "flavored_pipe_tobacco");
        addProduct(sp, BuiltInRegistries.ITEM.getKey(pipe.getItem()).getPath());
        if (pipe.is(ModItems.MEERSCHAUM_PIPE.get())) ModTriggers.fire(sp, "sherlock");
    }

    public static void consumeHookahPuff(ServerPlayer sp, ItemStack bowl) {
        ProductDefinition def = ProductManager.SMOKABLES.get(bowl.getItem());
        if (def == null) return;
        apply(sp, bowl, def, 1f, 1f, null);
        addProduct(sp, "hookah");
        addProduct(sp, "molasses");
    }

    private static void apply(ServerPlayer sp, ItemStack stack, ProductDefinition def, float durationFactor, float amountFactor,
                              @Nullable ProductDefinition extra) {
        Quality quality = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        NicotineData data = sp.getData(ModAttachments.NICOTINE);
        float tolerance = 1f - 0.6f * data.tolerance() / 100f;
        float duration = durationFactor * quality.durationMultiplier() * tolerance;

        applyEffects(sp, def.effects(), duration);
        if (extra != null) applyEffects(sp, extra.effects(), duration);

        float nicotine = def.nicotine() * amountFactor;
        Variety variety = stack.get(ModDataComponents.VARIETY.get());
        if (variety != null) nicotine *= variety.nicotineMultiplier;
        Genetics g = stack.get(ModDataComponents.GENETICS.get());
        if (g != null) nicotine *= g.nicotineMultiplier();

        float harm = def.harm() * amountFactor * quality.harmMultiplier();
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FILTERED.get()))) harm -= 1f;
        if (sp.getOffhandItem().is(ModTags.CIGARETTE_HOLDERS) || ch.rere232.tobacco.compat.CuriosCompat.wears(sp, ModTags.CIGARETTE_HOLDERS)) harm *= 0.8f;

        NicotineSystem.dose(sp, nicotine, Math.max(0, harm), def.smoked(), def.cleanAid(), def.relief());
        flags(sp, stack, def);
        if (extra != null) flags(sp, stack, extra);

        Item item = stack.getItem();
        String id = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (stack.is(ModTags.PRODUCTS)) addProduct(sp, id);
        CriteriaTriggers.CONSUME_ITEM.trigger(sp, stack);
        sp.awardStat(Stats.ITEM_USED.get(item));

        if (item == ModItems.CLASSIC_CIGAR.get()) ModTriggers.fire(sp, "gentleman");
        if (def.family().equals("snus") || def.family().equals("pouch")) {
            ModTriggers.fire(sp, "swedish");
            if (sp.isEyeInFluid(FluidTags.WATER)) ModTriggers.fire(sp, "beneath_surface");
        }
        if (item == ModItems.CRIMSON_CIGARETTE.get() && sp.level().dimension() == Level.NETHER) ModTriggers.fire(sp, "hellfire");
        if (item == ModItems.CHORUS_CIGAR.get() && sp.level().dimension() == Level.END) ModTriggers.fire(sp, "beyond");
    }

    private static void addProduct(ServerPlayer sp, String id) {
        PlayerStats stats = sp.getData(ModAttachments.STATS);
        if (stats.addProduct(id) >= 30) ModTriggers.fire(sp, "collector");
    }

    static void applyEffects(ServerPlayer sp, List<ProductDefinition.Effect> effects, float durationMultiplier) {
        for (ProductDefinition.Effect e : effects) {
            int ticks = Math.max(20, Math.round(e.durationSeconds() * 20 * durationMultiplier));
            MobEffectInstance current = sp.getEffect(e.effect());
            if (current != null && current.getAmplifier() > e.amplifier() && current.getDuration() > ticks) continue;
            sp.addEffect(new MobEffectInstance(e.effect(), ticks, e.amplifier()));
        }
    }

    private static void flags(ServerPlayer sp, ItemStack stack, ProductDefinition def) {
        ServerLevel level = sp.serverLevel();
        long now = level.getGameTime();
        if (def.has(ProductDefinition.Flags.SNEEZE) && level.random.nextFloat() < 0.4f) {
            level.playSound(null, sp.blockPosition(), ModSounds.SNEEZE.value(), SoundSource.PLAYERS, 1.5f, 0.9f + level.random.nextFloat() * 0.2f);
            level.gameEvent(sp, net.minecraft.world.level.gameevent.GameEvent.ENTITY_ACTION, sp.position());
            ModTriggers.fire(sp, "sneeze");
        }
        if (def.has(ProductDefinition.Flags.SPIT)) {
            Vec3 m = sp.getEyePosition().add(sp.getLookAngle().scale(0.6));
            level.sendParticles(new DustParticleOptions(new Vector3f(0.35f, 0.28f, 0.12f), 0.8f), m.x, m.y - 0.1, m.z, 6, 0.05, 0.05, 0.05, 0.1);
            level.playSound(null, sp.blockPosition(), ModSounds.SPIT.value(), SoundSource.PLAYERS, 0.8f, 1f);
            for (AbstractVillager v : level.getEntitiesOfClass(AbstractVillager.class, new AABB(sp.blockPosition()).inflate(8))) {
                Vec3 away = v.position().subtract(sp.position()).normalize().scale(6).add(v.position());
                v.getNavigation().moveTo(away.x, away.y, away.z, 0.7);
            }
        }
        if (def.has(ProductDefinition.Flags.BAD_BREATH)) {
            sp.addEffect(new MobEffectInstance(ModEffects.BAD_BREATH, 6000, 0, false, false, true));
        }
        if (def.has(ProductDefinition.Flags.IGNITE) && level.random.nextFloat() < 0.25f) {
            BlockPos base = sp.blockPosition();
            for (int i = 0; i < 6; i++) {
                BlockPos p = base.offset(level.random.nextInt(5) - 2, level.random.nextInt(2), level.random.nextInt(5) - 2);
                if (level.isEmptyBlock(p) && level.getBlockState(p.below()).isFlammable(level, p.below(), Direction.UP)) {
                    level.setBlockAndUpdate(p, BaseFireBlock.getState(level, p));
                    break;
                }
            }
        }
        if (def.has(ProductDefinition.Flags.CIGAR)) {
            PlayerStats stats = sp.getData(ModAttachments.STATS);
            stats.setLastCigar(now);
            if (now - stats.lastWhiskyRum() <= COMBO_WINDOW && stats.lastWhiskyRum() >= 0) gentleman(sp);
        }
    }

    private static void gentleman(ServerPlayer sp) {
        sp.addEffect(new MobEffectInstance(ModEffects.GENTLEMAN, 3600, 0));
        sp.addEffect(new MobEffectInstance(ModEffects.CONCENTRATION, 3600, 0));
        sp.addEffect(new MobEffectInstance(ModEffects.COURAGE, 3600, 0));
        ModTriggers.fire(sp, "gentleman_complete");
    }

    /** After a cigarette: the butt goes into an ashtray within 4 blocks, otherwise into the inventory. */
    public static void dropButt(Player player) {
        Level level = player.level();
        if (level.isClientSide) return;
        BlockPos pos = player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -2, -4), pos.offset(4, 2, 4))) {
            if (level.getBlockEntity(p) instanceof SmallBlockEntities.Ashtray a && a.add(1) == 1) {
                if (player instanceof ServerPlayer sp) Furniture.Ashtray.recordUse(sp);
                return;
            }
        }
        ItemStack butt = new ItemStack(ModItems.CIGARETTE_BUTT.get());
        if (!player.getInventory().add(butt)) player.drop(butt, false);
    }

    // ------------------------------------------------------------------ drinks

    public static void consumeDrink(ServerPlayer sp, ItemStack stack, Item drink) {
        ProductDefinition def = ProductManager.DRINKS.get(drink);
        if (def == null) return;
        Quality quality = stack.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
        float tol = 1f - 0.3f * sp.getData(ModAttachments.ALCOHOL).tolerance() / 100f;
        float duration = quality.durationMultiplier() * tol;
        BarrelWood wood = stack.get(ModDataComponents.BARREL_WOOD.get());
        int days = AgingRules.days(stack);
        if (days > 0) duration *= 1f + (wood == null ? BarrelWood.OAK : wood).durationBonus(days);
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FRESH.get()))) duration *= 1.1f;
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FLAWED.get()))) duration *= 0.5f;

        applyEffects(sp, def.effects(), duration);
        if (days > 0 && wood != null) {
            int t = Math.round(60 * 20 * duration);
            switch (wood) {
                case DARK_OAK -> { if (def.has(ProductDefinition.Flags.SPIRIT)) sp.addEffect(new MobEffectInstance(ModEffects.COURAGE, t, 1)); }
                case CHERRY -> sp.addEffect(new MobEffectInstance(MobEffects.LUCK, t, 0));
                case NETHER -> sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, t, 0));
                default -> {}
            }
        }

        if (def.alcohol() > 0) AlcoholSystem.drink(sp, def.alcohol(), def.cleanAid());
        if (def.relief() > 0) {
            NicotineSystem.relieve(sp, def.relief());
            AlcoholSystem.relieve(sp, def.relief());
        }
        drinkFlags(sp, drink, def);
        CriteriaTriggers.CONSUME_ITEM.trigger(sp, new ItemStack(drink));
    }

    private static void drinkFlags(ServerPlayer sp, Item drink, ProductDefinition def) {
        PlayerStats stats = sp.getData(ModAttachments.STATS);
        String id = BuiltInRegistries.ITEM.getKey(drink).getPath();
        long now = sp.level().getGameTime();
        if (def.alcohol() > 0) {
            ModTriggers.fire(sp, "cheers");
            if (stats.addDrink(id) >= ModItems.ALCOHOLIC.size()) ModTriggers.fire(sp, "connoisseur");
        }
        if (drink instanceof DrinkItem && new ItemStack(drink).is(ModTags.WINES) && stats.addWine(id) >= 5) ModTriggers.fire(sp, "sommelier");
        if (new ItemStack(drink).is(ModTags.COCKTAILS) && stats.addCocktail(id) >= 10) ModTriggers.fire(sp, "mixologist");
        if (def.has(ProductDefinition.Flags.FIRE_WATER)) {
            if (!sp.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                sp.igniteForSeconds(3);
                ModTriggers.fire(sp, "fire_and_flame");
            }
            if (sp.level().dimension() == Level.NETHER) ModTriggers.fire(sp, "fire_water_nether");
        }
        if (def.has(ProductDefinition.Flags.ROTGUT)) ModTriggers.fire(sp, "rotgut");
        if (def.has(ProductDefinition.Flags.HALLUCINATE)) ModTriggers.fire(sp, "green_fairy");
        if (def.has(ProductDefinition.Flags.WHISKY_OR_RUM)) {
            stats.setLastWhiskyRum(now);
            if (stats.lastCigar() >= 0 && now - stats.lastCigar() <= COMBO_WINDOW) gentleman(sp);
        }
    }
}
