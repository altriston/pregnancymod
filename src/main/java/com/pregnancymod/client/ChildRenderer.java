package com.pregnancymod.client;

import com.pregnancymod.PregnancyMod;
import com.pregnancymod.entity.ChildEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChildRenderer extends MobRenderer<ChildEntity, ChildModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PregnancyMod.MODID, "textures/entity/child.png");

    public ChildRenderer(EntityRendererProvider.Context context) {
        super(context, new ChildModel(context.bakeLayer(ChildModel.LAYER_LOCATION)), 0.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(ChildEntity entity) {
        return TEXTURE;
    }
}
