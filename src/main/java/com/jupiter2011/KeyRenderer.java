package com.jupiter2011;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Ключ рисуется как «плоская» картинка с лицом, повёрнутая к камере. */
public class KeyRenderer extends EntityRenderer<KeyEntity> {
    private static final ResourceLocation TEX =
            new ResourceLocation(JupiterMod.MODID, "textures/entity/key_monster.png");

    public KeyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.3f;
    }

    @Override
    public ResourceLocation getTextureLocation(KeyEntity e) { return TEX; }

    @Override
    public void render(KeyEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        PoseStack.Pose pose = ps.last();
        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        v(vc, m, n, light, -0.6f, 0.0f, 0f, 1f);
        v(vc, m, n, light, 0.6f, 0.0f, 1f, 1f);
        v(vc, m, n, light, 0.6f, 1.2f, 1f, 0f);
        v(vc, m, n, light, -0.6f, 1.2f, 0f, 0f);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    private static void v(VertexConsumer vc, Matrix4f m, Matrix3f n, int light, float x, float y, float u, float v) {
        vc.vertex(m, x, y, 0f).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0f, 1f, 0f).endVertex();
    }
}
