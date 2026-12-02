package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.item.CaseItem;
import ch.rere232.tobacco.machine.MachineMenu;
import ch.rere232.tobacco.menu.StationMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private ModMenus() {}

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TobaccoMod.MODID);

    public static final Supplier<MenuType<StationMenu>> STATION = MENUS.register("station",
            () -> IMenuTypeExtension.create(StationMenu::fromNetwork));
    public static final Supplier<MenuType<MachineMenu>> MACHINE = MENUS.register("machine",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new MachineMenu(id, inv, buf.readBlockPos())));
    public static final Supplier<MenuType<CaseItem.Menu>> CASE = MENUS.register("case",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new CaseItem.Menu(id, inv, buf.readVarInt())));
}
