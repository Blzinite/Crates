package net.blzinite.crate.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.blzinite.crate.block.entity.CrateBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class CrateBlockEntityRenderer implements BlockEntityRenderer<CrateBlockEntity> {
    public CrateBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CrateBlockEntity crate, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (crate.isEmpty()) return;
        CrateFillRenderer.render(crate.getOutput(), crate.getCount(), poseStack, bufferSource, packedLight, packedOverlay);
        renderOutputItem(crate, poseStack, bufferSource, packedLight, packedOverlay);
    }

    private static void renderOutputItem(CrateBlockEntity crate, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !hit.getBlockPos().equals(crate.getBlockPos())) return;

        poseStack.pushPose();
        poseStack.translate(0.5f, 1.25f, 0.5f);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
        minecraft.getItemRenderer().renderStatic(crate.getOutput().getDefaultInstance(), ItemDisplayContext.FIXED,
                combinedLight, combinedOverlay, poseStack, bufferSource, minecraft.level, 0);
        renderCount(crate.getCount(), poseStack, bufferSource, combinedLight);
        poseStack.popPose();
    }

    private static void renderCount(int count, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        String text = Integer.toString(count);
        poseStack.pushPose();
        poseStack.translate(0.25F, -0.25F, 0.125F);
        poseStack.scale(0.025F, -0.025F, 0.025F);

        font.drawInBatch(text, -font.width(text) / 2.0F, 0.0F,
                0xFFFFFFFF, false,
                poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL,
                0, combinedLight
        );

        poseStack.popPose();
    }
}
