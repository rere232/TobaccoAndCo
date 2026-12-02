package ch.rere232.tobacco.compat.jade;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.block.TobaccoCropBlock;
import ch.rere232.tobacco.block.TobaccoCropBlockEntity;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.machine.MachineBlock;
import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Jade: machine progress, energy and water; seed grades of planted tobacco (section 10). */
@WailaPlugin
public class TobaccoJadePlugin implements IWailaPlugin {
    private static final ResourceLocation MACHINE = TobaccoMod.id("machine");
    private static final ResourceLocation CROP = TobaccoMod.id("tobacco_grades");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MachineProvider.INSTANCE, MachineBlockEntity.class);
        registration.registerBlockDataProvider(CropProvider.INSTANCE, TobaccoCropBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MachineProvider.INSTANCE, MachineBlock.class);
        registration.registerBlockComponent(CropProvider.INSTANCE, TobaccoCropBlock.class);
    }

    enum MachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof MachineBlockEntity m)) return;
            data.putInt("progress", m.data().get(0));
            if (m.energy() != null) {
                data.putInt("energy", m.energy().getEnergyStored());
                data.putInt("max_energy", m.energy().getMaxEnergyStored());
            }
            if (m.water() != null) data.putInt("water", m.water().getFluidAmount());
            data.putBoolean("active", m.isActive());
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag d = accessor.getServerData();
            if (d.contains("progress") && d.getInt("progress") > 0) {
                tooltip.add(Component.translatable("jade.tobacco.progress", d.getInt("progress") / 10));
            }
            if (d.contains("energy")) tooltip.add(Component.translatable("gui.tobacco.energy", d.getInt("energy"), d.getInt("max_energy")).withStyle(ChatFormatting.RED));
            if (d.contains("water")) tooltip.add(Component.translatable("jei.tobacco.water", d.getInt("water")).withStyle(ChatFormatting.BLUE));
        }

        @Override
        public ResourceLocation getUid() {
            return MACHINE;
        }
    }

    enum CropProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof TobaccoCropBlockEntity crop) {
                Genetics g = crop.genetics();
                data.putIntArray("grades", new int[]{g.yield(), g.nicotine(), g.aroma()});
                data.putBoolean("magnifier", accessor.getPlayer().getInventory().contains(ModItems.MAGNIFIER.get().getDefaultInstance()));
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag d = accessor.getServerData();
            int[] g = d.getIntArray("grades");
            if (g.length == 3 && d.getBoolean("magnifier")) {
                tooltip.add(Component.translatable("tooltip.tobacco.genetics", g[0], g[1], g[2]).withStyle(ChatFormatting.DARK_AQUA));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return CROP;
        }
    }
}
