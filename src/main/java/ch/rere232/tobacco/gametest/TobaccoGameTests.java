package ch.rere232.tobacco.gametest;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.alcohol.AlcoholSystem;
import ch.rere232.tobacco.block.DryingRackBlockEntity;
import ch.rere232.tobacco.block.TobaccoCropBlock;
import ch.rere232.tobacco.block.TobaccoCropBlockEntity;
import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.machine.AgingRules;
import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.machine.PotStillBlockEntity;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.nicotine.NicotineSystem;
import ch.rere232.tobacco.product.Consumption;
import ch.rere232.tobacco.product.ProductManager;
import ch.rere232.tobacco.recipe.StationRecipe;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModBlocks;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Automated checks of every system (cahier des charges, section 10: "GameTests pour les recettes, les jauges et la fermentation"). */
@GameTestHolder(TobaccoMod.MODID)
@PrefixGameTestTemplate(false)
public class TobaccoGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos CROP = new BlockPos(1, 2, 1);
    private static final BlockPos M = new BlockPos(1, 1, 1);

    // ------------------------------------------------------------------ content completeness

    @SuppressWarnings("unchecked")
    private static Map<String, String> lang(String code) {
        try (InputStream in = TobaccoMod.class.getResourceAsStream("/assets/tobacco/lang/" + code + ".json")) {
            return in == null ? Map.of() : new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() {}.getType());
        } catch (Exception e) {
            return Map.of();
        }
    }

    @GameTest(template = EMPTY)
    public static void assetsComplete(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        Map<String, Map<String, String>> langs = Map.of("en_us", lang("en_us"), "fr_fr", lang("fr_fr"), "de_de", lang("de_de"));
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(TobaccoMod.MODID)) continue;
            if (TobaccoMod.class.getResource("/assets/tobacco/models/item/" + id.getPath() + ".json") == null) problems.add("model " + id);
            langs.forEach((code, l) -> {
                if (!l.containsKey(item.getDescriptionId())) problems.add(code + " " + item.getDescriptionId());
            });
            if (item instanceof BlockItem bi) {
                ResourceLocation block = BuiltInRegistries.BLOCK.getKey(bi.getBlock());
                if (block.getNamespace().equals(TobaccoMod.MODID)
                        && TobaccoMod.class.getResource("/data/tobacco/loot_table/blocks/" + block.getPath() + ".json") == null) {
                    problems.add("loot " + block);
                }
            }
        }
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id.getNamespace().equals(TobaccoMod.MODID) && TobaccoMod.class.getResource("/assets/tobacco/blockstates/" + id.getPath() + ".json") == null) {
                problems.add("blockstate " + id);
            }
        }
        helper.assertTrue(problems.isEmpty(), "Missing assets: " + problems);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everyProductHasBalanceData(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (new ItemStack(item).is(ModTags.PRODUCTS) && ProductManager.SMOKABLES.get(item) == null) missing.add(item.toString());
            if (item instanceof DrinkItem && ProductManager.DRINKS.get(item) == null) missing.add(item.toString());
        }
        helper.assertTrue(missing.isEmpty(), "No definition for " + missing);
        helper.assertTrue(ProductManager.DRINKS.all().size() == ModItems.DRINKS.size(), "Drink definitions: " + ProductManager.DRINKS.all().size());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void structuresAndAdvancementsLoad(GameTestHelper helper) {
        var manager = helper.getLevel().getStructureManager();
        for (String s : List.of("village/tobacco_farm", "village/hookah_lounge", "village/tavern", "village/vineyard", "abandoned_smokehouse",
                "ruined_factory", "smugglers_boat", "crimson_plantation", "distillery", "vaulted_cellar", "pirate_wreck")) {
            var t = manager.get(TobaccoMod.id(s));
            helper.assertTrue(t.isPresent() && t.get().getSize().getX() > 0, "Structure template missing: " + s);
        }
        long advancements = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .filter(a -> a.id().getNamespace().equals(TobaccoMod.MODID)).count();
        helper.assertTrue(advancements == 78, "Expected 78 advancements, got " + advancements);
        helper.succeed();
    }

    // ------------------------------------------------------------------ agriculture

    private static List<ItemStack> harvest(GameTestHelper helper, Variety v, boolean topped, Genetics g) {
        helper.setBlock(CROP.below(), v == Variety.CRIMSON ? Blocks.CRIMSON_NYLIUM : Blocks.FARMLAND);
        BlockState state = ModBlocks.TOBACCO.get(v).get().defaultBlockState().setValue(CropBlock.AGE, 7).setValue(TobaccoCropBlock.TOPPED, topped);
        helper.setBlock(CROP, state);
        TobaccoCropBlockEntity be = helper.getBlockEntity(CROP);
        be.setGenetics(g);
        return Block.getDrops(state, helper.getLevel(), helper.absolutePos(CROP), be);
    }

    private static List<ItemStack> leaves(List<ItemStack> drops) {
        return drops.stream().filter(s -> s.is(ModItems.GREEN_TOBACCO_LEAF.get())).toList();
    }

    @GameTest(template = EMPTY)
    public static void harvestCarriesVarietyGradesAndQuality(GameTestHelper helper) {
        for (int i = 0; i < 10; i++) {
            List<ItemStack> l = leaves(harvest(helper, Variety.VIRGINIA, false, Genetics.DEFAULT));
            int n = l.stream().mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(n >= 1 && n <= 3, "Virginia: 1-3 leaves, got " + n);
            helper.assertTrue(l.stream().allMatch(s -> s.get(ModDataComponents.VARIETY.get()) == Variety.VIRGINIA), "Variety lost");
            helper.assertTrue(l.stream().allMatch(s -> !s.has(ModDataComponents.QUALITY.get())), "Virginia leaves are quality C");
        }
        // Criollo +1 quality, topping +1 leaf and +1 quality, yield 5 gives 2 more leaves
        List<ItemStack> l = leaves(harvest(helper, Variety.CRIOLLO, true, new Genetics(5, 3, 3, false)));
        int n = l.stream().mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(n >= 4 && n <= 6, "Topped criollo with yield 5: 4-6 leaves, got " + n);
        helper.assertTrue(l.getFirst().get(ModDataComponents.QUALITY.get()) == Quality.A, "Topped criollo should be quality A");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dryingRackDriesKeepsComponentsAndMakesMalt(GameTestHelper helper) {
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        helper.setBlock(M, ModBlocks.DRYING_RACK.get());
        DryingRackBlockEntity rack = helper.getBlockEntity(M);
        ItemStack leaf = new ItemStack(ModItems.GREEN_TOBACCO_LEAF.get(), 3);
        leaf.set(ModDataComponents.QUALITY.get(), Quality.B);
        leaf.set(ModDataComponents.VARIETY.get(), Variety.BURLEY);
        for (int i = 0; i < 3; i++) rack.insert(leaf);
        rack.insert(new ItemStack(ModItems.SPROUTED_BARLEY.get()));
        rack.work(helper.getLevel(), helper.absolutePos(M), 24000);
        for (int i = 0; i < 3; i++) {
            ItemStack s = rack.getItems().get(i);
            helper.assertTrue(s.is(ModItems.DRIED_TOBACCO_LEAF.get()) && s.get(ModDataComponents.QUALITY.get()) == Quality.B
                    && s.get(ModDataComponents.VARIETY.get()) == Variety.BURLEY, "Bad dried leaf " + s);
        }
        helper.assertTrue(rack.getItems().get(3).is(ModItems.MALT.get()), "Sprouted barley should become malt");
        helper.succeed();
    }

    // ------------------------------------------------------------------ recipes

    @GameTest(template = EMPTY)
    public static void stationRecipesPreferSpecificAndInherit(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack burley = new ItemStack(ModItems.CHOPPED_TOBACCO.get());
        burley.set(ModDataComponents.VARIETY.get(), Variety.BURLEY);
        var r = StationRecipe.find(level, "rolling_table", List.of(burley, new ItemStack(ModItems.ROLLING_PAPER.get())));
        helper.assertTrue(r.isPresent() && r.get().value().getResultItem(level.registryAccess()).is(ModItems.UNFILTERED_CIGARETTE.get()),
                "Burley + paper should give unfiltered cigarettes");

        ItemStack chopped = new ItemStack(ModItems.CHOPPED_TOBACCO.get());
        chopped.set(ModDataComponents.QUALITY.get(), Quality.S);
        List<ItemStack> in = List.of(chopped, new ItemStack(ModItems.ROLLING_PAPER.get()), new ItemStack(ModItems.FILTER.get()));
        var r2 = StationRecipe.find(level, "rolling_table", in);
        helper.assertTrue(r2.isPresent(), "Rolled cigarette recipe not found");
        ItemStack out = r2.get().value().assemble(new StationRecipe.Input(in), level.registryAccess());
        helper.assertTrue(out.is(ModItems.ROLLED_CIGARETTE.get()) && out.get(ModDataComponents.QUALITY.get()) == Quality.S
                && Boolean.TRUE.equals(out.get(ModDataComponents.FILTERED.get())), "Bad cigarette " + out);

        List<ItemStack> cigar = List.of(new ItemStack(ModItems.FERMENTED_TOBACCO_LEAF.get(), 2), new ItemStack(ModItems.DRIED_TOBACCO_LEAF.get()));
        helper.assertTrue(StationRecipe.find(level, "cigar_table", cigar).isEmpty(), "Cigarillo needs the cigar mold");
        helper.succeed();
    }

    private static MachineBlockEntity machine(GameTestHelper helper, Block block) {
        helper.setBlock(M, block);
        return helper.getBlockEntity(M);
    }

    private static void tick(MachineBlockEntity be) {
        MachineBlockEntity.serverTick(be.getLevel(), be.getBlockPos(), be.getBlockState(), be);
    }

    @GameTest(template = EMPTY)
    public static void fermentationBarrelFerments(GameTestHelper helper) {
        MachineBlockEntity be = machine(helper, ModBlocks.FERMENTATION_BARREL.get());
        ItemStack dried = new ItemStack(ModItems.DRIED_TOBACCO_LEAF.get(), 16);
        dried.set(ModDataComponents.VARIETY.get(), Variety.CRIOLLO);
        be.items().setStackInSlot(0, dried);
        for (int i = 0; i < 3 * 24000 + 20; i++) tick(be);
        ItemStack out = be.items().getStackInSlot(1);
        helper.assertTrue(out.is(ModItems.FERMENTED_TOBACCO_LEAF.get()) && out.getCount() == 16
                && out.get(ModDataComponents.VARIETY.get()) == Variety.CRIOLLO, "Expected 16 fermented criollo leaves, got " + out + " " + be.debugState());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void poweredMachineNeedsEnergyAndUsesUpgrades(GameTestHelper helper) {
        MachineBlockEntity be = machine(helper, ModBlocks.CIGARETTE_MACHINE.get());
        be.items().setStackInSlot(0, new ItemStack(ModItems.CHOPPED_TOBACCO.get(), 4));
        be.items().setStackInSlot(1, new ItemStack(ModItems.ROLLING_PAPER.get(), 4));
        be.items().setStackInSlot(2, new ItemStack(ModItems.FILTER.get(), 4));
        for (int i = 0; i < 400; i++) tick(be);
        helper.assertTrue(be.items().getStackInSlot(4).isEmpty(), "No energy: nothing should be produced");
        be.energy().set(50000);
        be.items().setStackInSlot(5, new ItemStack(ModItems.SPEED_MODULE.get()));
        for (int i = 0; i < 101; i++) tick(be);
        ItemStack out = be.items().getStackInSlot(4);
        helper.assertTrue(out.is(ModItems.FACTORY_CIGARETTE.get()) && out.getCount() == 20, "Speed module: 20 cigarettes in 100 ticks, got " + out + " " + be.debugState());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void potStillPerfectCutRaisesQuality(GameTestHelper helper) {
        helper.setBlock(M.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        MachineBlockEntity be = machine(helper, ModBlocks.POT_STILL.get());
        ItemStack wash = new ItemStack(ModItems.WASH.get());
        wash.set(ModDataComponents.TARGET.get(), BuiltInRegistries.ITEM.getKey(ModItems.drink("whisky")));
        be.items().setStackInSlot(0, wash);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        int total = 1200;
        for (int i = 0; i < total; i++) {
            if (i == (int) (total * 0.23)) be.handleButton(player, PotStillBlockEntity.BUTTON_START);
            if (i == (int) (total * 0.77)) be.handleButton(player, PotStillBlockEntity.BUTTON_STOP);
            tick(be);
        }
        ItemStack out = be.items().getStackInSlot(2);
        helper.assertTrue(out.is(ModItems.drink("whisky")) && out.get(ModDataComponents.QUALITY.get()) == Quality.B, "Perfect cut: whisky B, got " + out + " " + be.debugState());

        // no cut at all keeps the heads: rotgut
        be.items().setStackInSlot(2, ItemStack.EMPTY);
        be.items().setStackInSlot(0, wash.copy());
        for (int i = 0; i < total + 1; i++) tick(be);
        helper.assertTrue(be.items().getStackInSlot(2).is(ModItems.drink("rotgut")), "No cut should give rotgut, got " + be.items().getStackInSlot(2));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brewingChainWortToBeer(GameTestHelper helper) {
        MachineBlockEntity kettle = machine(helper, ModBlocks.BREW_KETTLE.get());
        helper.setBlock(M.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        kettle.items().setStackInSlot(0, new ItemStack(ModItems.MALT.get(), 3));
        kettle.items().setStackInSlot(1, new ItemStack(ModItems.HOPS.get(), 2));
        kettle.items().setStackInSlot(2, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
        kettle.water().fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 601; i++) tick(kettle);
        ItemStack wort = kettle.items().getStackInSlot(4).copy();
        helper.assertTrue(wort.is(ModItems.WORT.get()), "Expected wort, got " + wort + " " + kettle.debugState());
        helper.assertTrue(ModItems.drink("ipa").builtInRegistryHolder().key().location().equals(wort.get(ModDataComponents.TARGET.get())),
                "3 malt + 2 hops should be an IPA wort, got " + wort.get(ModDataComponents.TARGET.get()));

        helper.setBlock(M.below(), Blocks.STONE);
        MachineBlockEntity vat = machine(helper, ModBlocks.WOODEN_VAT.get());
        vat.items().setStackInSlot(0, wort);
        vat.items().setStackInSlot(1, new ItemStack(ModItems.YEAST.get()));
        for (int i = 0; i < 2 * 24000 + 20; i++) tick(vat);
        helper.assertTrue(vat.items().getStackInSlot(3).is(ModItems.drink("ipa")), "Wort + yeast should ferment into IPA, got " + vat.items().getStackInSlot(3));
        helper.succeed();
    }

    // ------------------------------------------------------------------ nicotine & alcohol

    @GameTest(template = EMPTY)
    public static void cigaretteDoseOverdoseAndStages(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        NicotineData data = player.getData(ModAttachments.NICOTINE);
        ItemStack cig = new ItemStack(ModItems.ROLLED_CIGARETTE.get());
        Consumption.consumeProduct(player, cig, 1f, 1f);
        helper.assertTrue(data.nicotine() == 8f, "One cigarette = +8 nicotine, got " + data.nicotine());
        helper.assertTrue(data.lungHealth() == 98f, "One cigarette = -2 lung health, got " + data.lungHealth());
        var haste = player.getEffect(MobEffects.DIG_SPEED);
        helper.assertTrue(haste != null && haste.getDuration() == 1200, "Expected Haste I for 60 s, got " + haste);
        for (int i = 0; i < 12; i++) Consumption.consumeProduct(player, cig, 1f, 1f);
        helper.assertTrue(player.hasEffect(MobEffects.POISON), "Overdose must poison the player");
        helper.assertTrue(data.stage() == 1, "104 cumulative nicotine = stage 1, got " + data.stage());
        helper.assertTrue(data.tolerance() > 0, "Doses close together must raise tolerance");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void withdrawalAndPatchRelief(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        NicotineData data = player.getData(ModAttachments.NICOTINE);
        data.setStage(3);
        data.setCumulative(1000);
        Consumption.consumeProduct(player, new ItemStack(ModItems.ROLLED_CIGARETTE.get()), 1f, 1f);
        helper.assertTrue(!NicotineSystem.inWithdrawal(player), "Right after a dose: no withdrawal");
        // a dependent smoker (stage 3) is in withdrawal after half a day
        long t = helper.getLevel().getGameTime();
        helper.getLevel().getServer().getWorldData().overworldData().setGameTime(t + 13000);
        var tag = data.toTag();
        tag.putLong("last_dose", t);
        NicotineData shifted = NicotineData.fromTag(tag);
        player.setData(ModAttachments.NICOTINE, shifted);
        helper.assertTrue(NicotineSystem.inWithdrawal(player), "Stage 3 should be in withdrawal after half a day");
        Consumption.consumeProduct(player, new ItemStack(ModItems.NICOTINE_PATCH.get()), 1f, 1f);
        helper.assertTrue(!NicotineSystem.inWithdrawal(player), "A patch suppresses withdrawal");
        helper.assertTrue(player.getData(ModAttachments.NICOTINE).lastDose() == t, "A patch counts as 'without a dose'");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void drinkingDrunkennessAndComa(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        AlcoholData d = player.getData(ModAttachments.ALCOHOL);
        ItemStack whisky = DrinkItem.serve(ModItems.drink("whisky"), DrinkItem.Vessel.SHOT_GLASS, new ItemStack(ModItems.drink("whisky")));
        Consumption.consumeDrink(player, whisky, ModItems.drink("whisky"));
        helper.assertTrue(d.bac() == 18, "Whisky = 18 alcohol points, got " + d.bac());
        helper.assertTrue(player.hasEffect(ModEffects.COURAGE), "Whisky gives Courage");
        // cigar + whisky within 3 minutes: Gentleman
        Consumption.consumeProduct(player, new ItemStack(ModItems.CLASSIC_CIGAR.get()), 0.5f, 0.5f);
        helper.assertTrue(player.hasEffect(ModEffects.GENTLEMAN), "Cigar after whisky gives the Gentleman bonus");
        for (int i = 0; i < 5; i++) Consumption.consumeDrink(player, whisky, ModItems.drink("whisky"));
        helper.assertTrue(d.bac() >= 100, "6 whiskies should reach 100, got " + d.bac());
        player.tickCount = 20;
        AlcoholSystem.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(d.inComa(helper.getLevel().getGameTime()), "Blood alcohol 100: coma");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void agingTurnsWhiskyIntoSingleMalt(GameTestHelper helper) {
        ItemStack whisky = new ItemStack(ModItems.drink("whisky"));
        ItemStack aged = AgingRules.ageDrink(whisky, 19 * AgingRules.DAY, BarrelWood.OAK);
        helper.assertTrue(aged.is(ModItems.drink("whisky")), "19 days: still whisky");
        aged = AgingRules.ageDrink(aged, AgingRules.DAY, BarrelWood.OAK);
        helper.assertTrue(aged.is(ModItems.drink("single_malt")) && aged.get(ModDataComponents.BARREL_WOOD.get()) == BarrelWood.OAK, "20 days: single malt, got " + aged);
        ItemStack cigar = AgingRules.ageCigar(new ItemStack(ModItems.UNAGED_CIGAR.get()), 3 * AgingRules.DAY);
        helper.assertTrue(cigar.is(ModItems.LUXURY_CIGAR.get()), "3 days of humidor: luxury cigar, got " + cigar);
        helper.succeed();
    }

    // ------------------------------------------------------------------ quest book & advancements

    private static void award(ServerPlayer player, String advancement) {
        var holder = player.server.getAdvancements().get(TobaccoMod.id(advancement));
        if (holder == null) throw new IllegalStateException("Missing advancement " + advancement);
        for (String c : holder.value().criteria().keySet()) player.getAdvancements().award(holder, c);
    }

    @GameTest(template = EMPTY)
    public static void questsAndAdvancementsLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        long advancements = server.getAdvancements().getAllAdvancements().stream()
                .filter(h -> h.id().getNamespace().equals(TobaccoMod.MODID)).count();
        helper.assertTrue(advancements == 78, "Expected 78 advancements, got " + advancements);
        var quests = ch.rere232.tobacco.quest.QuestManager.INSTANCE.all();
        helper.assertTrue(quests.size() == 47, "Expected 47 quests, got " + quests.size());
        helper.assertTrue(ch.rere232.tobacco.quest.QuestManager.INSTANCE.chapters().equals(List.of("tobacco", "cellar", "wellbeing")),
                "Unexpected chapters " + ch.rere232.tobacco.quest.QuestManager.INSTANCE.chapters());
        for (var e : quests.entrySet()) {
            for (ResourceLocation r : e.getValue().requires())
                helper.assertTrue(quests.containsKey(r), e.getKey() + " requires unknown quest " + r);
            for (var t : e.getValue().tasks())
                t.advancement().ifPresent(a -> helper.assertTrue(server.getAdvancements().get(a) != null, e.getKey() + " uses unknown advancement " + a));
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void questHandInAndClaim(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        var qs = ch.rere232.tobacco.quest.QuestManager.INSTANCE;
        ResourceLocation id = TobaccoMod.id("out_to_dry");
        var quest = qs.get(id);
        helper.assertTrue(ch.rere232.tobacco.quest.QuestSystem.state(player, id, quest) == ch.rere232.tobacco.network.QuestBookPayload.State.LOCKED,
                "out_to_dry must be locked before the first harvest");
        award(player, "root");
        award(player, "green_thumb");
        helper.assertTrue(ch.rere232.tobacco.quest.QuestSystem.state(player, id, quest) == ch.rere232.tobacco.network.QuestBookPayload.State.ACTIVE,
                "out_to_dry should be active once first_harvest is done");
        player.getInventory().add(new ItemStack(ModItems.DRIED_TOBACCO_LEAF.get(), 10));
        helper.assertTrue(ch.rere232.tobacco.quest.QuestSystem.state(player, id, quest) == ch.rere232.tobacco.network.QuestBookPayload.State.READY,
                "out_to_dry should be ready with 10 dried leaves");
        ch.rere232.tobacco.quest.QuestSystem.claim(player, id);
        helper.assertTrue(player.getInventory().countItem(ModItems.DRIED_TOBACCO_LEAF.get()) == 2, "8 leaves must be handed in, 2 kept");
        helper.assertTrue(player.getInventory().countItem(ModItems.MATCHES.get()) == 8, "Reward: 8 matches");
        helper.assertTrue(player.getData(ModAttachments.STATS).questClaimed(id.toString()), "Quest must be marked claimed");
        ch.rere232.tobacco.quest.QuestSystem.claim(player, id);
        helper.assertTrue(player.getInventory().countItem(ModItems.MATCHES.get()) == 8, "A quest can only be claimed once");
        helper.succeed();
    }
}
