package ch.rere232.tobacco.machine;

import java.util.List;

import ch.rere232.tobacco.registry.ModTags;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Advancement hooks fired by machines. */
final class MachineEvents {
    private MachineEvents() {}

    static void onCrafted(MachineBlockEntity be, List<ItemStack> outputs, boolean automated) {
        if (be.getLevel() == null || be.getLevel().getServer() == null || be.owner() == null) return;
        ServerPlayer owner = be.getLevel().getServer().getPlayerList().getPlayer(be.owner());
        if (owner == null) return;
        // "Chaîne de production": a pack made by a packager nobody touched, fed by automation
        if (automated && be.spec().id().equals("packager") && outputs.stream().anyMatch(s -> s.is(ModTags.CIGARETTE_PACKS))) {
            ModTriggers.fire(owner, "production_chain");
        }
    }
}
