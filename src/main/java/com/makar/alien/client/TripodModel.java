package com.makar.alien.client;

import com.makar.alien.AlienMod;
import com.makar.alien.entity.TripodEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class TripodModel extends HierarchicalModel<TripodEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(AlienMod.MODID, "tripod"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart frontKnee;
    private final ModelPart leftKnee;
    private final ModelPart rightKnee;

    public TripodModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("sensor_head");
        this.frontLeg = root.getChild("front_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.frontKnee = frontLeg.getChild("knee");
        this.leftKnee = leftLeg.getChild("knee");
        this.rightKnee = rightLeg.getChild("knee");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-22.0F, -14.0F, -18.0F, 44.0F, 28.0F, 36.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-24.0F, -11.0F, -18.0F, 48.0F, 12.0F, 36.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-18.0F, 10.0F, -15.0F, 36.0F, 10.0F, 30.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-13.0F, -8.0F, -23.0F, 26.0F, 17.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 144).addBox(-8.0F, -2.0F, -25.0F, 16.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-28.0F, -7.0F, -9.0F, 7.0F, 15.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(21.0F, -7.0F, -9.0F, 7.0F, 15.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(-12.0F, -6.0F, 17.0F, 24.0F, 14.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-5.0F, -29.0F, -5.0F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -112.0F, 0.0F));

        body.addOrReplaceChild("side_vents_left", CubeListBuilder.create()
                .texOffs(360, 0).addBox(-2.0F, -4.0F, -14.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-17.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("side_vents_right", CubeListBuilder.create()
                .texOffs(360, 0).addBox(-2.0F, -4.0F, -14.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(17.0F, 0.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("sensor_head", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-11.0F, -9.0F, -11.0F, 22.0F, 18.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 5.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(-3.0F, -22.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 144).addBox(-9.0F, -4.0F, -14.0F, 18.0F, 11.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 144).addBox(-6.0F, -1.0F, -15.0F, 12.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-15.0F, -4.0F, 0.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(10.0F, -4.0F, 0.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -140.0F, 0.0F));

        createLeg(root, "front_leg", PartPose.offsetAndRotation(0.0F, -100.0F, 0.0F, -0.52F, 0.0F, 0.0F));
        createLeg(root, "left_leg", PartPose.offsetAndRotation(0.0F, -100.0F, 0.0F, 0.26F, 0.0F, -0.47F));
        createLeg(root, "right_leg", PartPose.offsetAndRotation(0.0F, -100.0F, 0.0F, 0.26F, 0.0F, 0.47F));

        return LayerDefinition.create(mesh, 512, 256);
    }

    private static PartDefinition createLeg(PartDefinition root, String name, PartPose pose) {
        PartDefinition leg = root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(184, 0).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 49.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(184, 0).addBox(-9.0F, 9.0F, -8.0F, 18.0F, 22.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-2.0F, 5.0F, -9.0F, 4.0F, 41.0F, 2.0F, new CubeDeformation(0.0F)), pose);

        PartDefinition knee = leg.addOrReplaceChild("knee", CubeListBuilder.create()
                .texOffs(360, 0).addBox(-8.0F, -4.0F, -8.0F, 16.0F, 13.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 45.0F, 0.0F));

        PartDefinition lower = knee.addOrReplaceChild("lower", CubeListBuilder.create()
                .texOffs(184, 0).addBox(-4.5F, 0.0F, -4.5F, 9.0F, 64.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(184, 0).addBox(-6.0F, 23.0F, -6.0F, 12.0F, 27.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(360, 0).addBox(-1.5F, 3.0F, -7.0F, 3.0F, 55.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 3.0F, 0.0F));

        lower.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(360, 0).addBox(-10.0F, 0.0F, -14.0F, 20.0F, 7.0F, 28.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(-8.0F, 3.0F, -20.0F, 16.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(-13.0F, 3.0F, -5.0F, 6.0F, 5.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(136, 144).addBox(7.0F, 3.0F, -5.0F, 6.0F, 5.0F, 13.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 60.0F, 0.0F));
        return leg;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(TripodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float phase = limbSwing * 0.28F;
        float sway = Mth.sin(ageInTicks * 0.055F);

        this.body.y = -112.0F + sway * 1.2F;
        this.body.zRot = sway * 0.012F;
        this.head.yRot = netHeadYaw * 0.008F + Mth.sin(ageInTicks * 0.025F) * 0.12F;
        this.head.xRot = headPitch * 0.006F + Mth.sin(ageInTicks * 0.04F) * 0.035F;

        this.frontLeg.xRot = -0.52F + Mth.cos(phase) * 0.10F * walk;
        this.leftLeg.xRot = 0.26F + Mth.cos(phase + 2.094F) * 0.08F * walk;
        this.rightLeg.xRot = 0.26F + Mth.cos(phase + 4.188F) * 0.08F * walk;
        this.leftLeg.zRot = -0.47F + Mth.sin(phase + 2.094F) * 0.07F * walk;
        this.rightLeg.zRot = 0.47F + Mth.sin(phase + 4.188F) * 0.07F * walk;

        this.frontKnee.xRot = 0.12F + Mth.sin(phase + 0.6F) * 0.10F * walk;
        this.leftKnee.xRot = 0.12F + Mth.sin(phase + 2.7F) * 0.10F * walk;
        this.rightKnee.xRot = 0.12F + Mth.sin(phase + 4.8F) * 0.10F * walk;
    }
}
