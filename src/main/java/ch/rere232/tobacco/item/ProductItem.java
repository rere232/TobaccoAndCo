package ch.rere232.tobacco.item;

import java.util.List;

import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * A consumable nicotine product (section 2). Gameplay numbers come from {@code data/tobacco/smokables/*.json};
 * this class handles lighting, rain and water rules, multi-session products and particles.
 */
public class ProductItem extends ch.rere232.tobacco.item.anim.AnimatedItem {
    public enum Kind {
        CIGARETTE(true, UseAnim.TOOT_HORN, ParticleTypes.WHITE_SMOKE),
        CIGAR(true, UseAnim.TOOT_HORN, new DustParticleOptions(new Vector3f(0.62f, 0.68f, 0.78f), 1.6f)),
        SNUS(false, UseAnim.EAT, null),
        POUCH(false, UseAnim.EAT, null),
        SNUFF(false, UseAnim.TOOT_HORN, new DustParticleOptions(new Vector3f(0.45f, 0.3f, 0.15f), 0.6f)),
        CHEW(false, UseAnim.EAT, null),
        PATCH(false, UseAnim.BOW, null),
        GUM(false, UseAnim.EAT, null);

        public final boolean smoked;
        final UseAnim anim;
        final ParticleOptions particle;

        Kind(boolean smoked, UseAnim anim, ParticleOptions particle) {
            this.smoked = smoked;
            this.anim = anim;
            this.particle = particle;
        }
    }

    private final Kind kind;
    private final int useTicks;
    private final boolean rainSensitive;
    private final int sessions;
    private final boolean needsCutter;

    public ProductItem(Properties properties, Kind kind, int useTicks, boolean rainSensitive, int sessions, boolean needsCutter) {
        super(properties);
        this.kind = kind;
        this.useTicks = useTicks;
        this.rainSensitive = rainSensitive;
        this.sessions = sessions;
        this.needsCutter = needsCutter;
    }

    public static ProductItem cigarette(Properties p) {
        return new ProductItem(p.stacksTo(64), Kind.CIGARETTE, 40, true, 1, false);
    }

    public static ProductItem cigar(Properties p, int sessions, boolean rainSensitive) {
        return new ProductItem(p.stacksTo(8), Kind.CIGAR, 70, rainSensitive, sessions, sessions > 1);
    }

    public Kind kind() { return kind; }
    public int sessions() { return sessions; }
    public boolean needsCutter() { return needsCutter; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String refusal = Consumption.refusal(player, stack, kind.smoked);
        if (refusal != null) return fail(player, stack, refusal);
        if (kind.smoked) {
            if (player.isEyeInFluid(FluidTags.WATER)) return fail(player, stack, "message.tobacco.underwater");
            boolean rain = level.isRainingAt(player.blockPosition().above());
            if (rain && rainSensitive) return fail(player, stack, "message.tobacco.rain");
            if (!isLit(stack) && !FireSources.light(level, player, rain)) return fail(player, stack, "message.tobacco.no_fire");
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    /** A cigar already started (sessions left) does not need lighting again. */
    private boolean isLit(ItemStack stack) {
        return sessions > 1 && stack.has(ModDataComponents.USES.get());
    }

    static InteractionResultHolder<ItemStack> fail(Player player, ItemStack stack, String key) {
        player.displayClientMessage(Component.translatable(key), true);
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!level.isClientSide || kind.particle == null || remaining % 4 != 0) return;
        Vec3 look = entity.getLookAngle();
        Vec3 mouth = entity.getEyePosition().add(look.scale(0.35)).add(0, -0.12, 0);
        level.addParticle(kind.particle, mouth.x, mouth.y, mouth.z, look.x * 0.02, 0.03, look.z * 0.02);
        if (kind.smoked && remaining % 12 == 0) {
            level.addParticle(ParticleTypes.ASH, mouth.x, mouth.y - 0.05, mouth.z, 0, -0.02, 0);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) return stack;
        float duration = 1f / sessions;
        if (needsCutter && !Boolean.TRUE.equals(stack.get(ModDataComponents.CUT.get()))) {
            ItemStack cutter = FireSources.find(player, ModItems.CIGAR_CUTTER.get(), ModItems.GOLDEN_CIGAR_CUTTER.get());
            if (!cutter.isEmpty()) {
                if (player instanceof ServerPlayer sp) cutter.hurtAndBreak(1, sp.serverLevel(), sp, i -> {});
                stack.set(ModDataComponents.CUT.get(), true);
            } else {
                duration *= 0.7f; // draws badly without a cutter
            }
        }
        if (player instanceof ServerPlayer sp) {
            Consumption.consumeProduct(sp, stack, duration, 1f / sessions);
            if (kind.smoked) {
                level.playSound(null, sp.blockPosition(), ModSounds.EXHALE.value(), SoundSource.PLAYERS, 0.4f, 1.0f);
                if (level instanceof ServerLevel sl && kind.particle != null) {
                    Vec3 m = sp.getEyePosition().add(sp.getLookAngle().scale(0.5));
                    sl.sendParticles(kind.particle, m.x, m.y, m.z, 8, 0.1, 0.05, 0.1, 0.01);
                }
            }
        }
        if (sessions > 1) {
            int left = stack.getOrDefault(ModDataComponents.USES.get(), sessions) - 1;
            if (left > 0) {
                if (!player.getAbilities().instabuild) stack.set(ModDataComponents.USES.get(), left);
                return stack;
            }
            stack.remove(ModDataComponents.USES.get());
        }
        if (kind == Kind.CIGARETTE && !player.getAbilities().instabuild) {
            Consumption.dropButt(player);
        }
        stack.consume(1, player);
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return kind.anim;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return sessions > 1 && stack.has(ModDataComponents.USES.get());
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * stack.getOrDefault(ModDataComponents.USES.get(), sessions) / sessions);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xC9863A;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Tooltips.quality(stack, tooltip);
        Tooltips.variety(stack, tooltip);
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.FILTERED.get()))) {
            tooltip.add(Component.translatable("tooltip.tobacco.filtered").withStyle(ChatFormatting.GRAY));
        }
        Tooltips.aging(stack, tooltip);
        if (kind.smoked) tooltip.add(Component.translatable("tooltip.tobacco.needs_fire").withStyle(ChatFormatting.DARK_GRAY));
        if (needsCutter && !Boolean.TRUE.equals(stack.get(ModDataComponents.CUT.get()))) {
            tooltip.add(Component.translatable("tooltip.tobacco.needs_cutter").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!kind.smoked) tooltip.add(Component.translatable("tooltip.tobacco.smokeless").withStyle(ChatFormatting.DARK_GRAY));
    }
}
