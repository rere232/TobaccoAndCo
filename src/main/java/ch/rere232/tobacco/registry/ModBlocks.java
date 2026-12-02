package ch.rere232.tobacco.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.block.DryingRackBlock;
import ch.rere232.tobacco.block.Furniture;
import ch.rere232.tobacco.block.Plants;
import ch.rere232.tobacco.block.StationBlock;
import ch.rere232.tobacco.block.TobaccoCropBlock;
import ch.rere232.tobacco.block.TrellisBlock;
import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.machine.CableBlock;
import ch.rere232.tobacco.machine.MachineBlock;
import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.machine.MachineSpec;
import ch.rere232.tobacco.machine.MachineSpec.Power;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TobaccoMod.MODID);

    /** Machine blocks grouped by block-entity type, for {@link ModBlockEntities}. */
    public enum Group { MACHINE, GENERATOR, BATTERY, POT_STILL, STORAGE, SERVICE }

    public static final Map<Group, List<DeferredBlock<MachineBlock>>> MACHINES = new EnumMap<>(Group.class);
    /** Every block that gets a block item, in creative-tab order. */
    public static final List<DeferredBlock<? extends Block>> WITH_ITEM = new ArrayList<>();

    // ------------------------------------------------------------------ properties

    static BlockBehaviour.Properties crop() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak()
                .sound(SoundType.CROP).pushReaction(PushReaction.DESTROY);
    }

    static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS)
                .strength(2.0f).sound(SoundType.WOOD).ignitedByLava().noOcclusion();
    }

    static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f)
                .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion();
    }

    static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f).sound(SoundType.STONE).noOcclusion();
    }

    private static <T extends Block> DeferredBlock<T> withItem(DeferredBlock<T> b) {
        WITH_ITEM.add(b);
        return b;
    }

    // ------------------------------------------------------------------ crops & plants

    public static final Map<Variety, DeferredBlock<TobaccoCropBlock>> TOBACCO = new EnumMap<>(Variety.class);

    static {
        for (Variety v : Variety.values()) {
            TOBACCO.put(v, BLOCKS.register(v.getSerializedName() + "_tobacco",
                    () -> new TobaccoCropBlock(crop(), v, () -> ModItems.SEEDS.get(v).get())));
        }
    }

    public static final DeferredBlock<Plants.SimpleCrop> BARLEY = BLOCKS.register("barley",
            () -> new Plants.SimpleCrop(crop(), () -> ModItems.BARLEY_SEEDS.get()));
    public static final DeferredBlock<Plants.SimpleCrop> WORMWOOD = BLOCKS.register("wormwood",
            () -> new Plants.SimpleCrop(crop(), () -> ModItems.WORMWOOD_SEEDS.get()));
    public static final DeferredBlock<Plants.SimpleCrop> ANISE = BLOCKS.register("anise",
            () -> new Plants.SimpleCrop(crop(), () -> ModItems.ANISE_SEEDS.get()));
    public static final DeferredBlock<Plants.Rice> RICE = BLOCKS.register("rice",
            () -> new Plants.Rice(crop(), () -> ModItems.RICE.get()));
    public static final DeferredBlock<Plants.Agave> AGAVE = BLOCKS.register("agave",
            () -> new Plants.Agave(crop(), () -> ModItems.AGAVE_PUP.get()));
    public static final DeferredBlock<Plants.HarvestBush> JUNIPER_BUSH = BLOCKS.register("juniper_bush",
            () -> new Plants.HarvestBush(crop().noCollission(), () -> ModItems.JUNIPER_BERRIES.get(), false));
    public static final DeferredBlock<Plants.HarvestBush> MINT = BLOCKS.register("mint",
            () -> new Plants.HarvestBush(crop(), () -> ModItems.MINT.get(), true));
    public static final DeferredBlock<TrellisBlock> TRELLIS = withItem(BLOCKS.register("trellis",
            () -> new TrellisBlock(wood().strength(0.8f).randomTicks())));

    public static final Map<String, DeferredBlock<Plants.Wild>> WILD = new LinkedHashMap<>();

    static {
        for (String w : List.of("wild_barley", "wild_hops", "wild_grapevine", "wild_wormwood", "wild_anise", "wild_tobacco")) {
            WILD.put(w, BLOCKS.register(w, () -> new Plants.Wild(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                    .noCollission().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY).replaceable())));
        }
    }

    // ------------------------------------------------------------------ simple & stations

    public static final DeferredBlock<DryingRackBlock> DRYING_RACK = withItem(BLOCKS.register("drying_rack",
            () -> new DryingRackBlock(wood().strength(1.5f))));

    private static final VoxelShape TABLE = Shapes.or(Block.box(0, 13, 0, 16, 16, 16), Block.box(2, 8, 1.5, 14, 13, 14),
            Block.box(1, 0, 1, 3, 13, 3), Block.box(13, 0, 1, 15, 13, 3), Block.box(1, 0, 13, 3, 13, 15), Block.box(13, 0, 13, 15, 13, 15));

    public static final DeferredBlock<StationBlock> ROLLING_TABLE = station("rolling_table", wood().strength(2.5f), TABLE);
    public static final DeferredBlock<StationBlock> CIGAR_TABLE = station("cigar_table", wood().strength(2.5f), TABLE);
    public static final DeferredBlock<StationBlock> PIPE_WORKSHOP = station("pipe_workshop", wood().strength(2.5f), Shapes.block());
    public static final DeferredBlock<StationBlock> ELECTRONICS_BENCH = station("electronics_bench", metal(), Shapes.block());
    public static final DeferredBlock<StationBlock> BAR_COUNTER = station("bar_counter", wood().strength(2.5f), Shapes.block());

    private static DeferredBlock<StationBlock> station(String id, BlockBehaviour.Properties p, VoxelShape shape) {
        return withItem(BLOCKS.register(id, () -> new StationBlock(p, id, shape)));
    }

    public static final DeferredBlock<Furniture.Ashtray> ASHTRAY = withItem(BLOCKS.register("ashtray",
            () -> new Furniture.Ashtray(stone().strength(0.8f))));
    public static final DeferredBlock<Furniture.Hookah> HOOKAH = withItem(BLOCKS.register("hookah",
            () -> new Furniture.Hookah(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 3))));
    public static final DeferredBlock<Furniture.Facing> TOBACCONIST_COUNTER = withItem(BLOCKS.register("tobacconist_counter",
            () -> new Furniture.Facing(wood().strength(2.5f), Shapes.block())));
    public static final DeferredBlock<Furniture.Facing> NO_SMOKING_SIGN = withItem(BLOCKS.register("no_smoking_sign",
            () -> new Furniture.Facing(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0f).noCollission().noOcclusion(),
                    Block.box(2, 0, 7, 14, 16, 9))));
    public static final DeferredBlock<Furniture.Keg> KEG = BLOCKS.register("keg", () -> new Furniture.Keg(wood()));
    public static final DeferredBlock<Furniture.Tank> LIQUID_TANK = withItem(BLOCKS.register("liquid_tank",
            () -> new Furniture.Tank(metal().noOcclusion())));
    public static final DeferredBlock<CableBlock> COPPER_CABLE = withItem(BLOCKS.register("copper_cable",
            () -> new CableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5f).sound(SoundType.COPPER).noOcclusion())));

    // ------------------------------------------------------------------ machines (sections 4 and 14)

    private static DeferredBlock<MachineBlock> machine(Group group, MachineSpec spec, BlockBehaviour.Properties p, VoxelShape shape) {
        Supplier<BlockEntityType<? extends MachineBlockEntity>> type = () -> ModBlockEntities.machineType(group);
        DeferredBlock<MachineBlock> b = withItem(BLOCKS.register(spec.id(), () -> new MachineBlock(p, spec, type, shape)));
        MACHINES.computeIfAbsent(group, g -> new ArrayList<>()).add(b);
        return b;
    }

    private static DeferredBlock<MachineBlock> machine(MachineSpec spec, BlockBehaviour.Properties p) {
        return machine(Group.MACHINE, spec, p, Shapes.block());
    }

    // tobacco
    public static final DeferredBlock<MachineBlock> DRYING_SHED = machine(
            MachineSpec.process("drying_shed", 1, 1, Power.SUN_OR_POWER, 20, 10000).withQualityBonus(1), wood());
    public static final DeferredBlock<MachineBlock> MORTAR = machine(Group.MACHINE,
            MachineSpec.process("mortar", 1, 1, Power.MANUAL, 0, 0).noUpgrades(), stone(), Block.box(4, 0, 4, 12, 7, 12));
    public static final DeferredBlock<MachineBlock> FERMENTATION_BARREL = machine(
            MachineSpec.process("fermentation_barrel", 1, 1, Power.PASSIVE, 0, 0).withBiomeBonus(), wood());
    public static final DeferredBlock<MachineBlock> CHOPPER = machine(
            MachineSpec.process("chopper", 1, 1, Power.MANUAL_OR_POWER, 20, 10000), metal());
    public static final DeferredBlock<MachineBlock> COMBUSTION_GENERATOR = machine(Group.GENERATOR,
            new MachineSpec("combustion_generator", 1, 0, Power.POWERED, 0, 20000, 0, false, 1f, false, MachineSpec.Layout.PROCESS, 0),
            metal().lightLevel(s -> s.getValue(MachineBlock.ACTIVE) ? 12 : 0), Shapes.block());
    public static final DeferredBlock<MachineBlock> BATTERY = machine(Group.BATTERY,
            new MachineSpec("battery", 0, 0, Power.POWERED, 0, 500000, 0, false, 1f, false, MachineSpec.Layout.PROCESS, 0), metal(), Shapes.block());
    public static final DeferredBlock<MachineBlock> SNUS_PRESS = machine(
            MachineSpec.process("snus_press", 3, 1, Power.POWERED, 30, 10000).withWater(4000), metal());
    public static final DeferredBlock<MachineBlock> FLAVOR_INFUSER = machine(
            MachineSpec.process("flavor_infuser", 3, 1, Power.POWERED, 40, 10000), metal());
    public static final DeferredBlock<MachineBlock> CIGARETTE_MACHINE = machine(
            MachineSpec.process("cigarette_machine", 4, 1, Power.POWERED, 60, 50000), metal());
    public static final DeferredBlock<MachineBlock> PACKAGER = machine(
            MachineSpec.process("packager", 2, 1, Power.POWERED, 30, 10000), metal());
    public static final DeferredBlock<MachineBlock> EXTRACTION_STILL = machine(
            MachineSpec.process("extraction_still", 2, 1, Power.POWERED, 80, 50000).withWater(8000), metal());
    public static final DeferredBlock<MachineBlock> FILLER = machine(
            MachineSpec.process("filler", 4, 1, Power.POWERED, 50, 20000), metal());
    public static final DeferredBlock<MachineBlock> VAPE_CHARGER = machine(Group.SERVICE,
            MachineSpec.process("vape_charger", 1, 0, Power.POWERED, 20, 5000).noUpgrades(), metal(), Block.box(3, 0, 3, 13, 6, 13));
    public static final DeferredBlock<MachineBlock> VENDING_MACHINE = machine(Group.SERVICE,
            MachineSpec.process("vending_machine", 19, 0, Power.POWERED, 2, 1000).storage(), metal(), Shapes.block());
    public static final DeferredBlock<MachineBlock> HUMIDOR = machine(Group.STORAGE,
            MachineSpec.process("humidor", 28, 0, Power.POWERED, 5, 5000).storage(), wood(), Shapes.block());
    /** Salt pan: evaporates water in the sun into salt (stand-in for the spec's sun-baked cauldron). */
    public static final DeferredBlock<MachineBlock> SALT_PAN = machine(Group.MACHINE,
            MachineSpec.process("salt_pan", 0, 1, Power.SUN, 0, 0).withWater(4000), stone(), Block.box(0, 0, 0, 16, 4, 16));

    // alcohol
    public static final DeferredBlock<MachineBlock> SCREW_PRESS = machine(
            MachineSpec.process("screw_press", 2, 2, Power.MANUAL, 0, 0), wood());
    public static final DeferredBlock<MachineBlock> WOODEN_VAT = machine(
            MachineSpec.process("wooden_vat", 3, 1, Power.PASSIVE, 0, 0).withBiomeBonus(), wood());
    public static final DeferredBlock<MachineBlock> GERMINATOR = machine(
            MachineSpec.process("germinator", 3, 1, Power.PASSIVE, 0, 0).withWater(4000), wood());
    public static final DeferredBlock<MachineBlock> BREW_KETTLE = machine(
            MachineSpec.process("brew_kettle", 4, 2, Power.FIRE_OR_POWER, 40, 10000).withWater(8000), metal());
    public static final DeferredBlock<MachineBlock> POT_STILL = machine(Group.POT_STILL,
            MachineSpec.process("pot_still", 2, 2, Power.FIRE_OR_POWER, 0, 0).noUpgrades(), metal(), Shapes.block());
    public static final DeferredBlock<MachineBlock> HYDRAULIC_PRESS = machine(
            MachineSpec.process("hydraulic_press", 2, 2, Power.POWERED, 40, 10000).withSpeed(4), metal());
    public static final DeferredBlock<MachineBlock> STEEL_VAT = machine(
            MachineSpec.process("steel_vat", 3, 1, Power.POWERED, 20, 10000).withSpeed(2).withQualityBonus(1), metal());
    public static final DeferredBlock<MachineBlock> DISTILLATION_COLUMN = machine(Group.POT_STILL,
            MachineSpec.process("distillation_column", 2, 2, Power.POWERED, 80, 50000), metal(), Shapes.block());
    public static final DeferredBlock<MachineBlock> BOTTLER = machine(
            MachineSpec.process("bottler", 4, 1, Power.POWERED, 30, 10000).withWater(4000), metal());
    public static final DeferredBlock<MachineBlock> BEER_TAP = machine(Group.SERVICE,
            MachineSpec.process("beer_tap", 1, 0, Power.POWERED, 10, 5000).noUpgrades(), metal(), Shapes.block());
    public static final DeferredBlock<MachineBlock> WINE_CELLAR = machine(Group.STORAGE,
            MachineSpec.process("wine_cellar", 27, 0, Power.POWERED, 5, 5000).storage(), wood(), Shapes.block());

    public static final Map<BarrelWood, DeferredBlock<MachineBlock>> AGING_BARRELS = new EnumMap<>(BarrelWood.class);

    static {
        for (BarrelWood w : BarrelWood.values()) {
            AGING_BARRELS.put(w, machine(Group.STORAGE,
                    MachineSpec.process(w.getSerializedName() + "_aging_barrel", 9, 0, Power.PASSIVE, 0, 0).storage(), wood(), Shapes.block()));
        }
    }

    public static final DeferredBlock<Furniture.Broken> BROKEN_CIGARETTE_MACHINE = withItem(BLOCKS.register("broken_cigarette_machine",
            () -> new Furniture.Broken(metal(), CIGARETTE_MACHINE)));
}
