package ch.rere232.tobacco.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Item access through one face, honouring the face configuration (input / output / both / none). */
final class SidedItemHandler implements IItemHandler {
    private final MachineBlockEntity be;
    private final Direction side;

    SidedItemHandler(MachineBlockEntity be, Direction side) {
        this.be = be;
        this.side = side;
    }

    private boolean isInput(int slot) {
        return slot < be.spec().inputs();
    }

    private boolean isOutput(int slot) {
        return slot >= be.spec().inputs() && slot < be.spec().inputs() + be.spec().outputs();
    }

    @Override
    public int getSlots() {
        return be.items().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return be.items().getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!be.face(side).in() || !isInput(slot)) return stack;
        return be.items().insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!be.face(side).out() || !isOutput(slot)) return ItemStack.EMPTY;
        return be.items().extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return be.items().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return be.face(side).in() && isInput(slot) && be.items().isItemValid(slot, stack);
    }
}
