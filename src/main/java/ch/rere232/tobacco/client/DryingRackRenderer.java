package ch.rere232.tobacco.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import ch.rere232.tobacco.block.DryingRackBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the 4 leaves lying flat on the rack. */
public class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
    private static final float[][] OFFSETS = {{0.28f, 0.28f}, {0.72f, 0.28f}, {0.28f, 0.72f}, {0.72f, 0.72f}};

    public DryingRackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DryingRackBlockEntity rack, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var renderer = Minecraft.getInstance().getItemRenderer();
        for (int i = 0; i < DryingRackBlockEntity.SLOTS; i++) {
            ItemStack stack = rack.getItems().get(i);
            if (stack.isEmpty()) continue;
            pose.pushPose();
            pose.translate(OFFSETS[i][0], 12.6f / 16f, OFFSETS[i][1]);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(i * 90 + 20));
            pose.scale(0.42f, 0.42f, 0.42f);
            renderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, rack.getLevel(), (int) rack.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }
}
