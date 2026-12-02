package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.block.DryingRackBlockEntity;
import ch.rere232.tobacco.block.HookahBlockEntity;
import ch.rere232.tobacco.block.KegBlockEntity;
import ch.rere232.tobacco.block.SmallBlockEntities;
import ch.rere232.tobacco.block.TobaccoCropBlockEntity;
import ch.rere232.tobacco.machine.BatteryBlockEntity;
import ch.rere232.tobacco.machine.CableBlockEntity;
import ch.rere232.tobacco.machine.GeneratorBlockEntity;
import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.machine.PotStillBlockEntity;
import ch.rere232.tobacco.machine.ServiceBlockEntity;
import ch.rere232.tobacco.machine.StorageBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("DataFlowIssue")
public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TobaccoMod.MODID);

    private static Block[] blocks(ModBlocks.Group group) {
        return ModBlocks.MACHINES.get(group).stream().map(DeferredBlock::get).toArray(Block[]::new);
    }

    public static final Supplier<BlockEntityType<DryingRackBlockEntity>> DRYING_RACK = BLOCK_ENTITIES.register("drying_rack",
            () -> BlockEntityType.Builder.of(DryingRackBlockEntity::new, ModBlocks.DRYING_RACK.get()).build(null));
    public static final Supplier<BlockEntityType<TobaccoCropBlockEntity>> TOBACCO_CROP = BLOCK_ENTITIES.register("tobacco_crop",
            () -> BlockEntityType.Builder.of(TobaccoCropBlockEntity::new,
                    ModBlocks.TOBACCO.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final Supplier<BlockEntityType<MachineBlockEntity>> MACHINE = BLOCK_ENTITIES.register("machine",
            () -> BlockEntityType.Builder.<MachineBlockEntity>of((pos, state) -> new MachineBlockEntity(ModBlockEntities.MACHINE.get(), pos, state),
                    blocks(ModBlocks.Group.MACHINE)).build(null));
    public static final Supplier<BlockEntityType<GeneratorBlockEntity>> GENERATOR = BLOCK_ENTITIES.register("generator",
            () -> BlockEntityType.Builder.of(GeneratorBlockEntity::new, blocks(ModBlocks.Group.GENERATOR)).build(null));
    public static final Supplier<BlockEntityType<BatteryBlockEntity>> BATTERY = BLOCK_ENTITIES.register("battery",
            () -> BlockEntityType.Builder.of(BatteryBlockEntity::new, blocks(ModBlocks.Group.BATTERY)).build(null));
    public static final Supplier<BlockEntityType<PotStillBlockEntity>> POT_STILL = BLOCK_ENTITIES.register("pot_still",
            () -> BlockEntityType.Builder.of(PotStillBlockEntity::new, blocks(ModBlocks.Group.POT_STILL)).build(null));
    public static final Supplier<BlockEntityType<StorageBlockEntity>> STORAGE = BLOCK_ENTITIES.register("storage",
            () -> BlockEntityType.Builder.of(StorageBlockEntity::new, blocks(ModBlocks.Group.STORAGE)).build(null));
    public static final Supplier<BlockEntityType<ServiceBlockEntity>> SERVICE = BLOCK_ENTITIES.register("service",
            () -> BlockEntityType.Builder.of(ServiceBlockEntity::new, blocks(ModBlocks.Group.SERVICE)).build(null));
    public static final Supplier<BlockEntityType<CableBlockEntity>> CABLE = BLOCK_ENTITIES.register("cable",
            () -> BlockEntityType.Builder.of(CableBlockEntity::new, ModBlocks.COPPER_CABLE.get()).build(null));

    public static final Supplier<BlockEntityType<HookahBlockEntity>> HOOKAH = BLOCK_ENTITIES.register("hookah",
            () -> BlockEntityType.Builder.of(HookahBlockEntity::new, ModBlocks.HOOKAH.get()).build(null));
    public static final Supplier<BlockEntityType<SmallBlockEntities.Ashtray>> ASHTRAY = BLOCK_ENTITIES.register("ashtray",
            () -> BlockEntityType.Builder.of(SmallBlockEntities.Ashtray::new, ModBlocks.ASHTRAY.get()).build(null));
    public static final Supplier<BlockEntityType<KegBlockEntity>> KEG = BLOCK_ENTITIES.register("keg",
            () -> BlockEntityType.Builder.of(KegBlockEntity::new, ModBlocks.KEG.get()).build(null));
    public static final Supplier<BlockEntityType<SmallBlockEntities.Tank>> TANK = BLOCK_ENTITIES.register("liquid_tank",
            () -> BlockEntityType.Builder.of(SmallBlockEntities.Tank::new, ModBlocks.LIQUID_TANK.get()).build(null));

    public static BlockEntityType<? extends MachineBlockEntity> machineType(ModBlocks.Group group) {
        return switch (group) {
            case MACHINE -> MACHINE.get();
            case GENERATOR -> GENERATOR.get();
            case BATTERY -> BATTERY.get();
            case POT_STILL -> POT_STILL.get();
            case STORAGE -> STORAGE.get();
            case SERVICE -> SERVICE.get();
        };
    }

    /** Item, energy and fluid capabilities: compatible with every NeoForge mod (hoppers, pipes, cables). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (ModBlocks.Group g : ModBlocks.Group.values()) {
            BlockEntityType<? extends MachineBlockEntity> type = machineType(g);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, MachineBlockEntity::sidedItems);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, MachineBlockEntity::energyCap);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, MachineBlockEntity::fluidCap);
        }
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CABLE.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TANK.get(), (be, side) -> be.tank());
    }
}
