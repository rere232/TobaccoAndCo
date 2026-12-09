package ch.rere232.tobacco.item;

import java.util.List;

import ch.rere232.tobacco.registry.ModMenus;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/** Cigarette case (20), cigar case (5), snuff box (10), snus box (20): small filtered inventories. */
public class CaseItem extends Item {
    private final int capacity;
    private final TagKey<Item> accepts;

    public CaseItem(Properties properties, int capacity, TagKey<Item> accepts) {
        super(properties.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
        this.capacity = capacity;
        this.accepts = accepts;
    }

    public int capacity() { return capacity; }
    public TagKey<Item> accepts() { return accepts; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            int slot = hand == InteractionHand.MAIN_HAND ? sp.getInventory().selected : Inventory.SLOT_OFFHAND;
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new Menu(id, inv, slot), stack.getHoverName()), buf -> buf.writeVarInt(slot));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        int n = 0;
        for (ItemStack s : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) n += s.getCount();
        tooltip.add(Component.translatable("tooltip.tobacco.case", n, capacity).withStyle(ChatFormatting.GRAY));
    }

    /** Menu of a case held at {@code slot} in the player inventory. Slots hold one item each. */
    public static class Menu extends AbstractContainerMenu {
        private final int invSlot;
        private final Player player;
        private final SimpleContainer container;
        private final CaseItem item;
        public final int rows;

        public Menu(int id, Inventory inv, int invSlot) {
            super(ModMenus.CASE.get(), id);
            this.invSlot = invSlot;
            this.player = inv.player;
            ItemStack stack = inv.getItem(invSlot);
            this.item = stack.getItem() instanceof CaseItem c ? c : null;
            int cap = item == null ? 0 : item.capacity;
            this.container = new SimpleContainer(cap) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            };
            NonNullList<ItemStack> list = NonNullList.withSize(cap, ItemStack.EMPTY);
            stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(list);
            for (int i = 0; i < cap; i++) container.setItem(i, list.get(i));
            this.rows = (cap + 8) / 9;
            for (int i = 0; i < cap; i++) {
                // 9 per row, each row centred
                int inRow = Math.min(9, cap - (i / 9) * 9);
                int rowStart = 88 - inRow * 9 + 1;
                addSlot(new Slot(container, i, rowStart + (i % 9) * 18, 18 + (i / 9) * 18) {
                    @Override
                    public boolean mayPlace(ItemStack s) {
                        return item != null && s.is(item.accepts);
                    }
                });
            }
            int y = 18 + rows * 18 + 14;
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, y + r * 18));
            for (int c = 0; c < 9; c++) {
                final int idx = c;
                addSlot(new Slot(inv, c, 8 + c * 18, y + 58) {
                    @Override
                    public boolean mayPickup(Player p) {
                        return idx != invSlot && super.mayPickup(p);
                    }
                });
            }
            container.addListener(c -> save());
        }

        public int inventoryY() {
            return 18 + rows * 18 + 14;
        }

        private void save() {
            ItemStack stack = player.getInventory().getItem(invSlot);
            if (!(stack.getItem() instanceof CaseItem)) return;
            NonNullList<ItemStack> list = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
            for (int i = 0; i < list.size(); i++) list.set(i, container.getItem(i));
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
        }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            Slot slot = slots.get(index);
            if (!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem();
            ItemStack original = stack.copy();
            int cap = container.getContainerSize();
            if (index < cap) {
                if (!moveItemStackTo(stack, cap, cap + 36, true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, cap, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            return original;
        }

        @Override
        public boolean stillValid(Player p) {
            return p.getInventory().getItem(invSlot).getItem() instanceof CaseItem;
        }

        @Override
        public void removed(Player p) {
            super.removed(p);
            save();
        }
    }
}
