package ch.rere232.tobacco.client;

import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import ch.rere232.tobacco.block.HookahBlockEntity;
import ch.rere232.tobacco.item.PipeItem;
import ch.rere232.tobacco.item.ProductItem;
import ch.rere232.tobacco.item.VapeItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Hookah hoses and products rendered on the player's face (section 11). */
final class Renderers {
    private Renderers() {}

    /** Draws a hose from the hookah to each player currently holding one. */
    static class Hookah implements BlockEntityRenderer<HookahBlockEntity> {
        Hookah(BlockEntityRendererProvider.Context ctx) {}

        @Override
        public void render(HookahBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (!be.lit() || be.getLevel() == null) return;
            VertexConsumer lines = buffers.getBuffer(RenderType.lines());
            Vec3 origin = Vec3.atLowerCornerOf(be.getBlockPos());
            for (UUID id : be.hoses()) {
                Player p = be.getLevel().getPlayerByUUID(id);
                if (p == null || p.distanceToSqr(Vec3.atCenterOf(be.getBlockPos())) > 64) continue;
                Vec3 mouth = p.getPosition(partialTick).add(0, p.getEyeHeight() - 0.2, 0).subtract(origin);
                Vec3 start = new Vec3(0.5, 0.7, 0.5);
                int segments = 12;
                Vec3 prev = start;
                for (int i = 1; i <= segments; i++) {
                    float t = i / (float) segments;
                    Vec3 next = start.lerp(mouth, t).add(0, -Math.sin(Math.PI * t) * 0.5, 0);
                    Vec3 n = next.subtract(prev).normalize();
                    var m = pose.last();
                    lines.addVertex(m, (float) prev.x, (float) prev.y, (float) prev.z).setColor(0.25f, 0.18f, 0.35f, 1f).setNormal(m, (float) n.x, (float) n.y, (float) n.z);
                    lines.addVertex(m, (float) next.x, (float) next.y, (float) next.z).setColor(0.25f, 0.18f, 0.35f, 1f).setNormal(m, (float) n.x, (float) n.y, (float) n.z);
                    prev = next;
                }
            }
        }

        @Override
        public AABB getRenderBoundingBox(HookahBlockEntity be) {
            return new AABB(be.getBlockPos()).inflate(8);
        }
    }

    /** Third person: a cigarette, cigar, pipe or vape in the mouth while it is being smoked, with a glowing ember. */
    static class Smoking extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Smoking(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        private static boolean smoking(ItemStack s) {
            return s.getItem() instanceof PipeItem || s.getItem() instanceof VapeItem
                    || s.getItem() instanceof ProductItem pi && pi.kind().smoked;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!player.isUsingItem() || !smoking(player.getUseItem())) return;
            if (player == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pose.translate(0.06, -0.08, -0.3);
            pose.mulPose(Axis.YP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(-15));
            pose.scale(0.35f, 0.35f, 0.35f);
            // the ember glows on each puff
            int glow = (player.getTicksUsingItem() / 6) % 2 == 0 ? 0xF000F0 : light;
            Minecraft.getInstance().getItemRenderer().renderStatic(player, player.getUseItem(), ItemDisplayContext.FIXED, false,
                    pose, buffers, player.level(), glow, OverlayTexture.NO_OVERLAY, player.getId());
            pose.popPose();
        }
    }
}
