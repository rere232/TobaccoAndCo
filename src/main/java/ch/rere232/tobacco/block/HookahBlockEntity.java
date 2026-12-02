package ch.rere232.tobacco.block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTags;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/**
 * Hookah (section 2): a bowl of flavoured molasses + hookah charcoal = a 10-minute session.
 * Up to 4 hoses (4 different players); everyone within 4 blocks gets Regeneration I while it burns.
 */
public class HookahBlockEntity extends BlockEntity {
    public static final int SESSION_TICKS = 12000;
    public static final int MAX_HOSES = 4;

    private ItemStack bowl = ItemStack.EMPTY;
    private int sessionLeft;
    private final Map<UUID, Long> smokers = new LinkedHashMap<>();
    /** Client: ids of entities currently holding a hose, for rendering. */
    private final List<UUID> hoses = new ArrayList<>();

    public HookahBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOOKAH.get(), pos, state);
    }

    public boolean lit() {
        return sessionLeft > 0;
    }

    public ItemStack bowl() {
        return bowl;
    }

    public List<UUID> hoses() {
        return hoses;
    }

    /** Returns true when the click was handled. */
    public boolean interact(Player player, ItemStack held) {
        if (level == null) return false;
        if (bowl.isEmpty() && held.is(ModTags.MOLASSES)) {
            if (!level.isClientSide) {
                bowl = held.copyWithCount(1);
                held.consume(1, player);
                sync();
            }
            return true;
        }
        if (!lit() && !bowl.isEmpty() && held.is(ModItems.HOOKAH_CHARCOAL.get())) {
            if (!level.isClientSide) {
                held.consume(1, player);
                sessionLeft = SESSION_TICKS;
                smokers.clear();
                level.playSound(null, worldPosition, ModSounds.EMBER_SIZZLE.value(), SoundSource.BLOCKS, 0.8f, 1f);
                sync();
            }
            return true;
        }
        if (held.isEmpty() && lit()) {
            if (level.isClientSide) return true;
            if (!smokers.containsKey(player.getUUID()) && smokers.size() >= MAX_HOSES) {
                player.displayClientMessage(Component.translatable("message.tobacco.hookah.full"), true);
                return true;
            }
            smokers.put(player.getUUID(), level.getGameTime());
            if (player instanceof ServerPlayer sp) {
                Consumption.consumeHookahPuff(sp, bowl);
                if (smokers.size() >= MAX_HOSES) {
                    for (UUID id : smokers.keySet()) {
                        ServerPlayer p = sp.server.getPlayerList().getPlayer(id);
                        if (p != null) ModTriggers.fire(p, "hookah_party");
                    }
                }
            }
            level.playSound(null, worldPosition, ModSounds.HOOKAH_BUBBLE.value(), SoundSource.BLOCKS, 0.9f, 1f);
            sync();
            return true;
        }
        if (held.isEmpty() && !lit() && !bowl.isEmpty() && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!player.getInventory().add(bowl)) player.drop(bowl, false);
                bowl = ItemStack.EMPTY;
                sync();
            }
            return true;
        }
        return false;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HookahBlockEntity be) {
        if (be.sessionLeft <= 0) return;
        if (level.isClientSide) {
            if (level.random.nextInt(4) == 0) {
                int color = HookahColors.color(be.bowl);
                Vector3f c = new Vector3f(((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f);
                level.addParticle(new DustParticleOptions(c, 1.2f), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0, 0.03, 0);
            }
            if (level.random.nextInt(10) == 0) {
                level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, 0, 0.02, 0);
            }
            return;
        }
        be.sessionLeft--;
        if (be.sessionLeft % 100 == 0) {
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(4))) {
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, true));
            }
            // hoses are dropped after 30 s without a puff
            long now = level.getGameTime();
            boolean changed = be.smokers.values().removeIf(t -> now - t > 600);
            if (level.random.nextInt(3) == 0) {
                level.playSound(null, pos, ModSounds.HOOKAH_BUBBLE.value(), SoundSource.BLOCKS, 0.4f, 1f);
            }
            if (changed) be.sync();
        }
        if (be.sessionLeft == 0) {
            be.bowl = ItemStack.EMPTY;
            be.smokers.clear();
            be.sync();
            ((ServerLevel) level).sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 5, 0.1, 0.1, 0.1, 0.01);
        }
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!bowl.isEmpty()) tag.put("Bowl", bowl.save(registries));
        tag.putInt("Session", sessionLeft);
        ListTag list = new ListTag();
        smokers.keySet().forEach(id -> list.add(NbtUtils.createUUID(id)));
        tag.put("Smokers", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bowl = tag.contains("Bowl") ? ItemStack.parseOptional(registries, tag.getCompound("Bowl")) : ItemStack.EMPTY;
        sessionLeft = tag.getInt("Session");
        hoses.clear();
        smokers.clear();
        for (Tag t : tag.getList("Smokers", Tag.TAG_INT_ARRAY)) {
            UUID id = NbtUtils.loadUUID(t);
            hoses.add(id);
            smokers.put(id, 0L);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Smoke colour of each molasses flavour. */
    public static final class HookahColors {
        private HookahColors() {}

        public static int color(ItemStack bowl) {
            if (bowl.is(ModItems.APPLE_MOLASSES.get())) return 0xD94A3A;
            if (bowl.is(ModItems.MINT_MOLASSES.get())) return 0x7FD6A0;
            if (bowl.is(ModItems.WATERMELON_MOLASSES.get())) return 0xF2667A;
            if (bowl.is(ModItems.GLOW_BERRY_MOLASSES.get())) return 0xF5C542;
            if (bowl.is(ModItems.CHORUS_MOLASSES.get())) return 0xB07CC6;
            return 0xDDDDDD;
        }
    }
}
