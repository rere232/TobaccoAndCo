package ch.rere232.tobacco.machine;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.VapeItem;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Vape charger, vending machine and beer tap: small FE blocks used by right-clicking. */
public class ServiceBlockEntity extends MachineBlockEntity {
    public static final int STOCK = 9;
    public static final int PRICE_SLOT = 9;
    public static final int CASH_START = 10;

    private boolean powered;
    private final Deque<Object[]> pours = new ArrayDeque<>();

    public ServiceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SERVICE.get(), pos, state);
    }

    private String kind() {
        return spec.id();
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return switch (kind()) {
            case "vape_charger" -> stack.getItem() instanceof VapeItem v && v.rechargeable();
            case "beer_tap" -> stack.is(ModItems.KEG.get());
            default -> slot < CASH_START;
        };
    }

    @Override
    protected void tickServer() {
        powered = energy != null && energy.consume(energyCost());
        active = powered;
        status = powered ? Status.NONE : Status.NO_POWER;
        if (!powered || !kind().equals("vape_charger")) return;
        ItemStack vape = items.getStackInSlot(0);
        status = Status.IDLE;
        if (!(vape.getItem() instanceof VapeItem v) || !v.rechargeable()) return;
        int charge = vape.getOrDefault(ModDataComponents.CHARGE.get(), 0);
        status = charge < v.maxPuffs() ? Status.WORKING : Status.NONE;
        if (charge < v.maxPuffs()) {
            if (level.getGameTime() % 4 == 0) {
                ItemStack copy = vape.copy();
                copy.set(ModDataComponents.CHARGE.get(), charge + 1);
                items.setStackInSlot(0, copy);
            }
        } else if (TobaccoConfig.VAPE_OVERCHARGE_EXPLOSION.getAsBoolean() && level.random.nextInt(12000) == 0) {
            items.setStackInSlot(0, ItemStack.EMPTY);
            level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 1.5f, Level.ExplosionInteraction.NONE);
        }
    }

    @Override
    public boolean use(Player player, InteractionHand hand, ItemStack held) {
        return switch (kind()) {
            case "vending_machine" -> useVending(player);
            case "beer_tap" -> useTap(player, hand, held);
            default -> false;
        };
    }

    // --------------------------------------------------------------- vending machine

    private boolean useVending(Player player) {
        if (owner == null || owner.equals(player.getUUID())) return false; // owner opens the GUI
        if (level.isClientSide) return true;
        if (!powered) {
            player.displayClientMessage(Component.translatable("message.tobacco.vending.offline"), true);
            return true;
        }
        ItemStack price = items.getStackInSlot(PRICE_SLOT);
        int stockSlot = -1;
        for (int i = 0; i < STOCK; i++) if (!items.getStackInSlot(i).isEmpty()) { stockSlot = i; break; }
        if (price.isEmpty() || stockSlot < 0) {
            player.displayClientMessage(Component.translatable("message.tobacco.vending.empty"), true);
            return true;
        }
        int have = player.getInventory().countItem(price.getItem());
        if (have < price.getCount()) {
            player.displayClientMessage(Component.translatable("message.tobacco.vending.price", price.getCount(), price.getHoverName()), true);
            return true;
        }
        ItemStack pay = price.copy();
        ItemStack left = pay.copy();
        for (int i = CASH_START; i < CASH_START + STOCK && !left.isEmpty(); i++) left = items.insertItem(i, left, true);
        if (!left.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.tobacco.vending.full"), true);
            return true;
        }
        int toRemove = price.getCount();
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && toRemove > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(price.getItem())) {
                int r = Math.min(toRemove, s.getCount());
                s.shrink(r);
                toRemove -= r;
            }
        }
        ItemStack rest = pay;
        for (int i = CASH_START; i < CASH_START + STOCK && !rest.isEmpty(); i++) rest = items.insertItem(i, rest, false);
        ItemStack bought = items.extractItem(stockSlot, 1, false);
        if (!player.getInventory().add(bought)) player.drop(bought, false);
        level.playSound(null, worldPosition, SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 0.6f, 1.4f);
        return true;
    }

    // --------------------------------------------------------------- beer tap

    private boolean useTap(Player player, InteractionHand hand, ItemStack held) {
        if (!held.is(ModItems.MUG.get())) return false;
        if (level.isClientSide) return true;
        ItemStack keg = items.getStackInSlot(0);
        int servings = keg.getOrDefault(ModDataComponents.USES.get(), 0);
        ResourceLocation id = keg.get(ModDataComponents.STORED_DRINK.get());
        Item drink = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (!powered || servings <= 0 || !(drink instanceof DrinkItem)) {
            player.displayClientMessage(Component.translatable("message.tobacco.tap.empty"), true);
            return true;
        }
        ItemStack mug = DrinkItem.serve(drink, DrinkItem.Vessel.MUG, keg);
        mug.set(ModDataComponents.FRESH.get(), true);
        ItemStack kegCopy = keg.copy();
        if (servings - 1 <= 0) {
            kegCopy.remove(ModDataComponents.USES.get());
            kegCopy.remove(ModDataComponents.STORED_DRINK.get());
        } else {
            kegCopy.set(ModDataComponents.USES.get(), servings - 1);
        }
        items.setStackInSlot(0, kegCopy);
        held.consume(1, player);
        if (!player.getInventory().add(mug)) player.drop(mug, false);
        level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 0.9f);
        trackPour(player);
        return true;
    }

    private void trackPour(Player player) {
        long now = level.getGameTime();
        pours.addLast(new Object[]{player.getUUID(), now});
        while (!pours.isEmpty() && now - (long) pours.peekFirst()[1] > 1200) pours.removeFirst();
        Set<UUID> distinct = new HashSet<>();
        for (Object[] p : pours) distinct.add((UUID) p[0]);
        if (distinct.size() >= 4 && player instanceof ServerPlayer sp) {
            ModTriggers.fire(sp, "round_for_everyone");
            if (owner != null && level.getServer() != null) {
                ServerPlayer o = level.getServer().getPlayerList().getPlayer(owner);
                if (o != null) ModTriggers.fire(o, "round_for_everyone");
            }
        }
    }
}
