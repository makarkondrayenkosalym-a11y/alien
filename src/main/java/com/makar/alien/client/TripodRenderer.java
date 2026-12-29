package com.makar.alien.client;

import com.makar.alien.AlienMod;
import com.makar.alien.entity.TripodEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class TripodRenderer extends MobRenderer<TripodEntity, TripodModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AlienMod.MODID, "textures/entity/tripod.png");

    public TripodRenderer(EntityRendererProvider.Context context) {
        super(context, new TripodModel(context.bakeLayer(TripodModel.LAYER_LOCATION)), 4.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(TripodEntity entity) {
        return TEXTURE;
    }
}
