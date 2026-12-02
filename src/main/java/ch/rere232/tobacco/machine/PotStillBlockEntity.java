package ch.rere232.tobacco.machine;

import java.util.List;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Alembic (pot still) and its cut mini-game (section 14). The run is split in heads (0-20%), heart (20-80%)
 * and tails (80-100%); the player chooses when to start and stop collecting by watching the thermometer.
 * <ul>
 *   <li>heads collected → rotgut (if {@code methanol_enabled})</li>
 *   <li>tails collected → flawed spirit, effects halved</li>
 *   <li>start within 20-27% and stop within 73-80% → perfect cut, quality +1</li>
 * </ul>
 * The FE distillation column cuts automatically but never goes above quality A.
 */
public class PotStillBlockEntity extends MachineBlockEntity {
    public static final int BUTTON_START = 20;
    public static final int BUTTON_STOP = 21;
    public static final float HEADS_END = 0.2f;
    public static final float TAILS_START = 0.8f;
    public static final float WINDOW = 0.07f;

    private float cutStart = -1;
    private float cutEnd = -1;
    private java.util.UUID cutter;

    public PotStillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POT_STILL.get(), pos, state);
    }

    private boolean automatic() {
        return spec.id().equals("distillation_column");
    }

    private float fraction() {
        return maxProgress <= 0 ? 0 : progress / maxProgress;
    }

    /** Thermometer: 78 °C at start, 100 °C at the end. Heads below 82 °C, tails above 96 °C. */
    public static int temperature(float fraction) {
        return Math.round(78 + fraction * 22);
    }

    @Override
    protected float autoRate() {
        if (automatic()) return super.autoRate();
        // the alembic works over fire only
        return hasHeat(level, worldPosition) ? spec.speed() : 0;
    }

    @Override
    protected int extraData(int index) {
        if (index == 0) return temperature(fraction());
        return (cutStart >= 0 ? 1 : 0) | (cutEnd >= 0 ? 2 : 0) | (automatic() ? 4 : 0);
    }

    @Override
    public void handleButton(Player player, int id) {
        if (!automatic() && maxProgress > 0 && progress > 0) {
            if (id == BUTTON_START && cutStart < 0) {
                cutStart = fraction();
                cutter = player.getUUID();
            } else if (id == BUTTON_STOP && cutStart >= 0 && cutEnd < 0) {
                cutEnd = fraction();
            }
        }
        super.handleButton(player, id);
    }

    @Override
    protected void postProcess(List<ItemStack> outputs) {
        if (outputs.isEmpty()) return;
        ItemStack spirit = outputs.getFirst();
        if (automatic()) {
            Quality q = spirit.getOrDefault(ModDataComponents.QUALITY.get(), Quality.C);
            if (q == Quality.S) ComponentCopy.setQuality(spirit, Quality.A);
            return;
        }
        float start = cutStart < 0 ? 0 : cutStart;
        float end = cutEnd < 0 ? 1 : cutEnd;
        boolean heads = start < HEADS_END - 0.01f;
        boolean tails = end > TAILS_START + 0.01f;
        if (heads && TobaccoConfig.METHANOL_ENABLED.getAsBoolean()) {
            outputs.set(0, new ItemStack(ModItems.drink("rotgut"), spirit.getCount()));
        } else if (heads) {
            ComponentCopy.lowerQuality(spirit);
        } else if (tails) {
            spirit.set(ModDataComponents.FLAWED.get(), true);
        } else if (start <= HEADS_END + WINDOW && end >= TAILS_START - WINDOW) {
            ComponentCopy.raiseQuality(spirit, 1);
            if (cutter != null && level.getServer() != null) {
                ServerPlayer p = level.getServer().getPlayerList().getPlayer(cutter);
                if (p != null) ModTriggers.fire(p, "perfect_cut");
            }
        }
        cutStart = cutEnd = -1;
        cutter = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("CutStart", cutStart);
        tag.putFloat("CutEnd", cutEnd);
        if (cutter != null) tag.putUUID("Cutter", cutter);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cutStart = tag.contains("CutStart") ? tag.getFloat("CutStart") : -1;
        cutEnd = tag.contains("CutEnd") ? tag.getFloat("CutEnd") : -1;
        cutter = tag.hasUUID("Cutter") ? tag.getUUID("Cutter") : null;
    }
}
