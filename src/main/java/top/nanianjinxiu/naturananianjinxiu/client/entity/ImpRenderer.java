package top.nanianjinxiu.naturananianjinxiu.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.entity.Imp;

public class ImpRenderer extends MobRenderer<Imp, ImpModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NaturaNanianjinxiu.MODID, "textures/entity/imp.png");

    public ImpRenderer(EntityRendererProvider.Context context) {
        super(context, new ImpModel(context.bakeLayer(ImpModel.LAYER)), 0.0F);
    }

    @Override
    protected void scale(Imp entity, PoseStack pose, float partialTick) {
        // 自定义模型不自动处理幼年缩放，使用与碰撞箱一致的实体比例。
        float scale = entity.getScale();
        pose.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(Imp entity) {
        return TEXTURE;
    }
}
