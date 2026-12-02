package ch.rere232.tobacco.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ch.rere232.tobacco.block.StationBlock;
import ch.rere232.tobacco.recipe.StationRecipe;
import ch.rere232.tobacco.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

/**
 * Manual workstation menu: 6 shapeless input slots and a result (rolling table, cigar table, pipe workshop,
 * electronics bench, bar counter). Tools in the grid are kept (damaged by 1 if they have durability).
 */
public class StationMenu extends AbstractContainerMenu {
    public static final int RESULT = StationRecipe.SLOTS;
    private static final int INV_START = RESULT + 1;
    private static final int INV_END = INV_START + 36;

    public final String station;
    private final ContainerLevelAccess access;
    private final Level level;
    private final SimpleContainer inputs = new SimpleContainer(StationRecipe.SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();

    public static StationMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new StationMenu(id, inv, ContainerLevelAccess.NULL, buf.readUtf());
    }

    public StationMenu(int id, Inventory inventory, ContainerLevelAccess access, String station) {
        super(ModMenus.STATION.get(), id);
        this.access = access;
        this.station = station;
        this.level = inventory.player.level();
        for (int i = 0; i < StationRecipe.SLOTS; i++) {
            addSlot(new Slot(inputs, i, 30 + (i % 3) * 18, 17 + (i / 3) * 18 + 9));
        }
        addSlot(new Slot(result, 0, 124, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player taker, ItemStack stack) {
                stack.onCraftedBy(taker.level(), taker, stack.getCount());
                consume(taker);
                access.execute((lvl, pos) -> lvl.playSound(null, pos, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.BLOCKS, 0.8f, 1.2f));
                super.onTake(taker, stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 142));
    }

    private List<ItemStack> items() {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < StationRecipe.SLOTS; i++) list.add(inputs.getItem(i));
        return list;
    }

    private Optional<RecipeHolder<StationRecipe>> recipe() {
        return StationRecipe.find(level, station, items());
    }

    private void consume(Player player) {
        recipe().ifPresent(r -> {
            StationRecipe.Allocation a = r.value().allocate(new StationRecipe.Input(items()));
            if (a == null) return;
            for (int i = 0; i < StationRecipe.SLOTS; i++) {
                if (a.consume()[i] > 0) {
                    ItemStack in = inputs.getItem(i);
                    ItemStack remainder = in.getCraftingRemainingItem();
                    inputs.removeItem(i, a.consume()[i]);
                    if (!remainder.isEmpty() && !player.getInventory().add(remainder)) player.drop(remainder, false);
                }
                if (a.tool()[i]) {
                    ItemStack tool = inputs.getItem(i);
                    if (tool.isDamageableItem() && player instanceof ServerPlayer sp) {
                        tool.hurtAndBreak(1, sp.serverLevel(), sp, item -> {});
                        inputs.setChanged();
                    }
                }
            }
            if (a.filterSlot() >= 0) inputs.removeItem(a.filterSlot(), 1);
        });
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container != inputs) return;
        Optional<RecipeHolder<StationRecipe>> r = recipe();
        result.setRecipeUsed(r.orElse(null));
        result.setItem(0, r.map(h -> h.value().assemble(new StationRecipe.Input(items()), level.registryAccess())).orElse(ItemStack.EMPTY));
        broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == RESULT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, original);
        } else if (index < RESULT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, RESULT, false)) {
            if (index < INV_END - 9) {
                if (!moveItemStackTo(stack, INV_END - 9, INV_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, INV_START, INV_END - 9, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        if (index == RESULT) player.drop(stack, false);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((lvl, pos) -> lvl.getBlockState(pos).getBlock() instanceof StationBlock
                && player.distanceToSqr(pos.getCenter()) <= 64, true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        result.removeItemNoUpdate(0);
        access.execute((lvl, pos) -> clearContainer(player, inputs));
    }
}
