package net.blzinite.crate.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.blzinite.crate.CrateManagerHolder;
import net.blzinite.crate.block.CrateFill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.data.ModelData;

final class CrateFillRenderer {
    private static final float MIN = CrateFill.WALL / 16f;
    private static final float MAX = 1 - MIN;
    private static final float BASE = CrateFill.FLOOR / 16f;

    private CrateFillRenderer() {}

    static void render(Item output, int count, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        int level = CrateFill.level(count);
        if (level == 0) return;
        float top = CrateFill.surface(level) / 16f;
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation texture = CrateManagerHolder.getClientTexture(output);
        TextureAtlasSprite sprite = texture == null ? null : mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(texture);
        if (sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            sprite = mc.getItemRenderer().getModel(output.getDefaultInstance(), mc.level, null, 0).getParticleIcon(ModelData.EMPTY);
        }

        VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        PoseStack.Pose pose = poses.last();
        float u0 = sprite.getU(MIN), u1 = sprite.getU(MAX);
        float v0 = sprite.getV(MIN), v1 = sprite.getV(MAX);
        vertex(buffer, pose, Direction.UP, MIN, top, MIN, u0, v0, light, overlay);
        vertex(buffer, pose, Direction.UP, MIN, top, MAX, u0, v1, light, overlay);
        vertex(buffer, pose, Direction.UP, MAX, top, MAX, u1, v1, light, overlay);
        vertex(buffer, pose, Direction.UP, MAX, top, MIN, u1, v0, light, overlay);

        float vTop = sprite.getV(1 - top);
        float vBase = sprite.getV(1 - BASE);
        side(buffer, pose, Direction.NORTH, MAX, MIN, MIN, MIN, top, u0, u1, vTop, vBase, light, overlay);
        side(buffer, pose, Direction.SOUTH, MIN, MAX, MAX, MAX, top, u0, u1, vTop, vBase, light, overlay);
        side(buffer, pose, Direction.WEST, MIN, MIN, MIN, MAX, top, u0, u1, vTop, vBase, light, overlay);
        side(buffer, pose, Direction.EAST, MAX, MAX, MAX, MIN, top, u0, u1, vTop, vBase, light, overlay);
    }

    private static void side(VertexConsumer buffer, PoseStack.Pose pose, Direction face, float x0, float z0, float x1, float z1, float top, float u0, float u1, float vTop, float vBase, int light, int overlay) {
        vertex(buffer, pose, face, x0, BASE, z0, u0, vBase, light, overlay);
        vertex(buffer, pose, face, x1, BASE, z1, u1, vBase, light, overlay);
        vertex(buffer, pose, face, x1, top, z1, u1, vTop, light, overlay);
        vertex(buffer, pose, face, x0, top, z0, u0, vTop, light, overlay);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Direction face, float x, float y, float z, float u, float v, int light, int overlay) {
        buffer.addVertex(pose.pose(), x, y, z)
                .setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(overlay).setLight(light)
                .setNormal(pose, face.getStepX(), face.getStepY(), face.getStepZ());
    }
}
