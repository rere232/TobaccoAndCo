package ch.rere232.tobacco.machine;

import ch.rere232.tobacco.registry.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Menu shared by all machines; slot positions come from {@link #layout}. */
public class MachineMenu extends AbstractContainerMenu {
    public final MachineBlockEntity be;
    public final MachineSpec spec;
    private final ContainerData data;
    public final int machineSlots;
    public final int imageHeight;
    public final int inventoryY;

    public MachineMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, (MachineBlockEntity) inventory.player.level().getBlockEntity(pos), new SimpleContainerData(MachineBlockEntity.DATA_SIZE));
    }

    public MachineMenu(int id, Inventory inventory, MachineBlockEntity be) {
        this(id, inventory, be, be.data());
    }

    private MachineMenu(int id, Inventory inventory, MachineBlockEntity be, ContainerData data) {
        super(ModMenus.MACHINE.get(), id);
        this.be = be;
        this.spec = be.spec();
        this.data = data;
        ItemStackHandler handler = be.items();
        this.machineSlots = handler.getSlots();

        int[][] pos = layout(spec, machineSlots);
        for (int i = 0; i < machineSlots; i++) {
            final int slot = i;
            addSlot(new SlotItemHandler(handler, i, pos[i][0], pos[i][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return slot < spec.inputs() || slot >= spec.inputs() + spec.outputs() ? super.mayPlace(stack) : false;
                }
            });
        }

        if (spec.layout() == MachineSpec.Layout.STORAGE) {
            int rows = (machineSlots + 8) / 9;
            inventoryY = 18 + rows * 18 + 14;
        } else {
            inventoryY = 84;
        }
        imageHeight = inventoryY + 82;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, inventoryY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, inventoryY + 58));
        addDataSlots(data);
    }

    /** Slot positions (top-left of the 16x16 item area). */
    public static int[][] layout(MachineSpec spec, int total) {
        int[][] p = new int[total][2];
        if (spec.layout() == MachineSpec.Layout.STORAGE) {
            for (int i = 0; i < total; i++) {
                p[i][0] = 8 + (i % 9) * 18;
                p[i][1] = 18 + (i / 9) * 18;
            }
            return p;
        }
        int in = spec.inputs();
        int[][] inPos = switch (in) {
            case 0 -> new int[0][];
            case 1 -> new int[][]{{44, 35}};
            case 2 -> new int[][]{{44, 26}, {44, 44}};
            case 3 -> new int[][]{{35, 26}, {53, 26}, {44, 44}};
            default -> new int[][]{{35, 26}, {53, 26}, {35, 44}, {53, 44}};
        };
        for (int i = 0; i < in; i++) p[i] = inPos[Math.min(i, inPos.length - 1)];
        int out = spec.outputs();
        for (int i = 0; i < out; i++) {
            p[in + i] = out == 1 ? new int[]{116, 35} : new int[]{116 + (i / 2) * 18, 26 + (i % 2) * 18};
        }
        for (int i = 0; i < spec.upgradeSlots(); i++) p[in + out + i] = new int[]{152, 17 + i * 18};
        return p;
    }

    public int get(int i) {
        return data.get(i);
    }

    public float progress() {
        return data.get(0) / 1000f;
    }

    public int energy() {
        return (data.get(1) & 0xFFFF) | (data.get(2) << 16);
    }

    public int maxEnergy() {
        return (data.get(3) & 0xFFFF) | (data.get(4) << 16);
    }

    public int water() {
        return data.get(5);
    }

    public int maxWater() {
        return data.get(6);
    }

    public MachineBlockEntity.Redstone redstone() {
        return MachineBlockEntity.Redstone.values()[Math.clamp(data.get(7), 0, 2)];
    }

    public MachineBlockEntity.Face face(int i) {
        return MachineBlockEntity.Face.values()[(data.get(8) >> (i * 2)) & 3];
    }

    public int extra(int i) {
        return data.get(9 + i);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        be.handleButton(player, id);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int invStart = machineSlots;
        int invEnd = invStart + 36;
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, invStart, invEnd, true)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            int upStart = spec.inputs() + spec.outputs();
            if (spec.layout() == MachineSpec.Layout.STORAGE) {
                moved = moveItemStackTo(stack, 0, machineSlots, false);
            } else {
                if (upStart < machineSlots) moved = moveItemStackTo(stack, upStart, machineSlots, false);
                if (!moved && spec.inputs() > 0) moved = moveItemStackTo(stack, 0, spec.inputs(), false);
            }
            if (!moved) {
                if (index < invEnd - 9) {
                    if (!moveItemStackTo(stack, invEnd - 9, invEnd, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, invStart, invEnd - 9, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return !be.isRemoved() && player.distanceToSqr(be.getBlockPos().getCenter()) <= 64;
    }
}
