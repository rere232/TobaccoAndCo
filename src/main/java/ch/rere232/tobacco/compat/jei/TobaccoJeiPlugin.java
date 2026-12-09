package ch.rere232.tobacco.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.client.MachineScreen;
import ch.rere232.tobacco.client.SimpleScreens;
import ch.rere232.tobacco.machine.MachineBlock;
import ch.rere232.tobacco.recipe.ProcessingRecipe;
import ch.rere232.tobacco.recipe.StationRecipe;
import ch.rere232.tobacco.registry.ModBlocks;
import ch.rere232.tobacco.registry.ModRecipes;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.registries.DeferredBlock;

/** JEI: every workstation and machine recipe (section 10). Loaded by JEI only. */
@JeiPlugin
public class TobaccoJeiPlugin implements IModPlugin {
    public record Station(RecipeHolder<StationRecipe> holder) {}

    public record Machine(String machine, RecipeHolder<ProcessingRecipe> holder) {}

    private static final Map<String, RecipeType<Station>> STATION_TYPES = new LinkedHashMap<>();
    private static final Map<String, RecipeType<Machine>> MACHINE_TYPES = new LinkedHashMap<>();
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    private static void collectBlocks() {
        if (!BLOCKS.isEmpty()) return;
        for (DeferredBlock<? extends Block> b : ModBlocks.WITH_ITEM) {
            Block block = b.get();
            String id = b.getId().getPath();
            if (block instanceof ch.rere232.tobacco.block.StationBlock s) {
                BLOCKS.put("station:" + s.station(), block);
                STATION_TYPES.put(s.station(), RecipeType.create(TobaccoMod.MODID, "station/" + s.station(), Station.class));
            } else if (block instanceof MachineBlock m && (m.spec().inputs() > 0 || m.spec().id().equals("salt_pan"))
                    && m.spec().layout() == ch.rere232.tobacco.machine.MachineSpec.Layout.PROCESS && m.spec().outputs() > 0) {
                BLOCKS.put(id, block);
                MACHINE_TYPES.put(id, RecipeType.create(TobaccoMod.MODID, "machine/" + id, Machine.class));
            }
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return TobaccoMod.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        collectBlocks();
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        STATION_TYPES.forEach((id, type) -> registration.addRecipeCategories(new StationCategory(gui, type, BLOCKS.get("station:" + id))));
        MACHINE_TYPES.forEach((id, type) -> registration.addRecipeCategories(new MachineCategory(gui, type, BLOCKS.get(id))));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        collectBlocks();
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var manager = level.getRecipeManager();
        Map<String, List<Station>> stations = new LinkedHashMap<>();
        for (var h : manager.getAllRecipesFor(ModRecipes.STATION.get())) {
            stations.computeIfAbsent(h.value().station(), k -> new ArrayList<>()).add(new Station(h));
        }
        stations.forEach((id, list) -> {
            if (STATION_TYPES.containsKey(id)) registration.addRecipes(STATION_TYPES.get(id), list);
        });
        Map<String, List<Machine>> machines = new LinkedHashMap<>();
        for (var h : manager.getAllRecipesFor(ModRecipes.PROCESSING.get())) {
            for (String m : h.value().machines()) machines.computeIfAbsent(m, k -> new ArrayList<>()).add(new Machine(m, h));
        }
        machines.forEach((id, list) -> {
            if (MACHINE_TYPES.containsKey(id)) registration.addRecipes(MACHINE_TYPES.get(id), list);
        });
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        collectBlocks();
        STATION_TYPES.forEach((id, type) -> registration.addRecipeCatalyst(BLOCKS.get("station:" + id), type));
        MACHINE_TYPES.forEach((id, type) -> registration.addRecipeCatalyst(BLOCKS.get(id), type));
    }

    /** Click the progress arrow to see the recipes of that machine; keep the side panel clear of JEI. */
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(MachineScreen screen) {
                return screen.extraAreas();
            }

            @Override
            public java.util.Collection<IGuiClickableArea> getGuiClickableAreas(MachineScreen screen, double mouseX, double mouseY) {
                collectBlocks();
                RecipeType<Machine> type = MACHINE_TYPES.get(screen.machineId());
                Rect2i a = screen.arrowArea();
                if (type == null || a == null) return List.of();
                return List.of(IGuiClickableArea.createBasic(a.getX(), a.getY(), a.getWidth(), a.getHeight(), type));
            }
        });
        registration.addGuiContainerHandler(SimpleScreens.Station.class, new IGuiContainerHandler<>() {
            @Override
            public java.util.Collection<IGuiClickableArea> getGuiClickableAreas(SimpleScreens.Station screen, double mouseX, double mouseY) {
                collectBlocks();
                RecipeType<Station> type = STATION_TYPES.get(screen.station());
                if (type == null) return List.of();
                Rect2i a = SimpleScreens.Station.ARROW;
                return List.of(IGuiClickableArea.createBasic(a.getX(), a.getY(), a.getWidth(), a.getHeight(), type));
            }
        });
    }

    private static List<ItemStack> stacks(SizedIngredient s) {
        return Arrays.asList(s.getItems());
    }

    abstract static class Base<T> implements IRecipeCategory<T> {
        final RecipeType<T> type;
        final IDrawable icon;
        final IDrawableStatic arrow;
        final Component title;

        Base(IGuiHelper gui, RecipeType<T> type, Block block) {
            this.type = type;
            this.icon = gui.createDrawableItemLike(block);
            this.arrow = gui.getRecipeArrow();
            this.title = block.getName();
        }

        @Override
        public RecipeType<T> getRecipeType() {
            return type;
        }

        @Override
        public Component getTitle() {
            return title;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return 150;
        }

        @Override
        public int getHeight() {
            return 58;
        }
    }

    static class StationCategory extends Base<Station> {
        StationCategory(IGuiHelper gui, RecipeType<Station> type, Block block) {
            super(gui, type, block);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, Station s, IFocusGroup focuses) {
            StationRecipe r = s.holder().value();
            int i = 0;
            for (SizedIngredient in : r.inputs()) {
                b.addSlot(RecipeIngredientRole.INPUT, 1 + (i % 3) * 18, 1 + (i / 3) * 18).addItemStacks(stacks(in));
                i++;
            }
            for (var tool : r.tools()) {
                b.addSlot(RecipeIngredientRole.CATALYST, 1 + (i % 3) * 18, 1 + (i / 3) * 18).addIngredients(tool);
                i++;
            }
            b.addSlot(RecipeIngredientRole.OUTPUT, 110, 10).addItemStack(r.getResultItem(Minecraft.getInstance().level.registryAccess()));
        }

        @Override
        public void draw(Station s, IRecipeSlotsView view, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 72, 10);
            var font = Minecraft.getInstance().font;
            if (!s.holder().value().tools().isEmpty()) g.drawString(font, Component.translatable("jei.tobacco.tool_kept"), 1, 42, 0x606060, false);
            if (s.holder().value().acceptsFilter()) g.drawString(font, Component.translatable("jei.tobacco.filter_ok"), 1, 50, 0x606060, false);
        }
    }

    static class MachineCategory extends Base<Machine> {
        MachineCategory(IGuiHelper gui, RecipeType<Machine> type, Block block) {
            super(gui, type, block);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, Machine m, IFocusGroup focuses) {
            ProcessingRecipe r = m.holder().value();
            int i = 0;
            for (SizedIngredient in : r.inputs()) {
                b.addSlot(RecipeIngredientRole.INPUT, 1 + (i % 2) * 18, 1 + (i / 2) * 18).addItemStacks(stacks(in));
                i++;
            }
            int o = 0;
            for (ProcessingRecipe.Output out : r.outputs()) {
                b.addSlot(RecipeIngredientRole.OUTPUT, 96 + (o % 3) * 18, 1 + (o / 3) * 18).addItemStack(out.stack());
                o++;
            }
        }

        @Override
        public void draw(Machine m, IRecipeSlotsView view, GuiGraphics g, double mx, double my) {
            ProcessingRecipe r = m.holder().value();
            arrow.draw(g, 60, 10);
            var font = Minecraft.getInstance().font;
            int y = 40;
            String time = r.time() >= 24000 ? String.format("%.1f", r.time() / 24000.0) + " d" : (r.time() / 20) + " s";
            g.drawString(font, Component.translatable("jei.tobacco.time", time), 1, y, 0x606060, false);
            if (r.water() > 0) g.drawString(font, Component.translatable("jei.tobacco.water", r.water()), 70, y, 0x3B6FD9, false);
            if (r.resultFromTarget()) g.drawString(font, Component.translatable("jei.tobacco.from_target"), 1, y + 9, 0x606060, false);
            for (int k = 0; k < r.outputs().size(); k++) {
                float c = r.outputs().get(k).chance();
                if (c < 1) g.drawString(font, Math.round(c * 100) + "%", 98 + (k % 3) * 18, 19 + (k / 3) * 18, 0x606060, false);
            }
        }
    }
}
