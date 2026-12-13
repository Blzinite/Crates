package net.blzinite.crate.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.blzinite.crate.CrateMod;
import net.blzinite.crate.data.CrateData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

final class CrateItemRenderer extends BlockEntityWithoutLevelRenderer {
    CrateItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {

        Minecraft minecraft = Minecraft.getInstance();
        BakedModel frame = minecraft.getBlockRenderer().getBlockModel(CrateMod.CRATE.get().defaultBlockState());
        VertexConsumer vertices = ItemRenderer.getFoilBufferDirect(buffers, Sheets.cutoutBlockSheet(), true, stack.hasFoil());
        minecraft.getItemRenderer().renderModelLists(frame, stack, light, overlay, poses, vertices);

        CrateData data = stack.get(CrateMod.CRATE_DATA);
        if (data != null && data.count() > 0) {
            CrateFillRenderer.render(data.output(), data.count(), poses, buffers, light, overlay);
        }
    }
}
