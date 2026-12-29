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

/** Six-legged alien walker: three bilateral pairs with an alternating tripod gait. */
public final class TripodModel extends HierarchicalModel<TripodEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(AlienMod.MODID, "tripod"), "main");
    private static final String[] NAMES = {
            "front_left", "front_right", "middle_left", "middle_right", "rear_left", "rear_right"
    };
    private static final float[] PHASE = {0, Mth.PI, Mth.PI, 0, 0, Mth.PI};
    private static final float[] X_BASE = {-0.20F, -0.20F, 0, 0, 0.20F, 0.20F};
    private static final float[] Z_BASE = {0.28F, -0.28F, 0.34F, -0.34F, 0.28F, -0.28F};

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart[] knees = new ModelPart[6];

    public TripodModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = root.getChild("sensor_head");
        for (int i = 0; i < NAMES.length; i++) {
            legs[i] = root.getChild(NAMES[i]);
            knees[i] = legs[i].getChild("knee");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-22, -15, -19, 44, 29, 38, new CubeDeformation(0))
                .texOffs(0, 0).addBox(-25, -10, -16, 50, 13, 32, new CubeDeformation(0))
                .texOffs(0, 0).addBox(-17, 12, -13, 34, 13, 26, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-12, -7, -25, 24, 13, 8, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-8, -3, -29, 16, 8, 5, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-29, -7, -9, 7, 15, 18, new CubeDeformation(0))
                .texOffs(180, 0).addBox(22, -7, -9, 7, 15, 18, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-11, 19, -10, 22, 9, 20, new CubeDeformation(0))
                .texOffs(0, 72).addBox(-7, 26, -7, 14, 3, 14, new CubeDeformation(0)),
                PartPose.offset(0, -112, 0));

        for (int side : new int[]{-1, 1}) {
            body.addOrReplaceChild("gill_" + side, CubeListBuilder.create()
                    .texOffs(180, 0).addBox(-2, -5, -12, 4, 12, 24, new CubeDeformation(0)),
                    PartPose.offset(side * 23, 1, 0));
            for (int z : new int[]{-16, 0, 16}) {
                body.addOrReplaceChild("socket_" + side + "_" + z, CubeListBuilder.create()
                        .texOffs(180, 0).addBox(-7, -7, -8, 14, 14, 16, new CubeDeformation(0))
                        .texOffs(68, 72).addBox(-4, -8, -5, 8, 3, 10, new CubeDeformation(0)),
                        PartPose.offset(side * (z == 0 ? 20 : 17), 7, z));
            }
        }

        PartDefinition head = root.addOrReplaceChild("sensor_head", CubeListBuilder.create()
                .texOffs(128, 0).addBox(-12, -10, -12, 24, 20, 24, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-9, -14, -9, 18, 5, 18, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-2, -22, -2, 4, 10, 4, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-5, -25, -5, 10, 4, 10, new CubeDeformation(0))
                .texOffs(0, 72).addBox(-9, -4, -16, 7, 8, 4, new CubeDeformation(0))
                .texOffs(0, 72).addBox(2, -4, -16, 7, 8, 4, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-15, -2, -4, 4, 5, 10, new CubeDeformation(0))
                .texOffs(180, 0).addBox(11, -2, -4, 4, 5, 10, new CubeDeformation(0)),
                PartPose.offset(0, -142, -2));
        head.addOrReplaceChild("antenna_left", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.5F, -16, -1.5F, 3, 17, 3, new CubeDeformation(0)),
                PartPose.offset(-8, -10, 2));
        head.addOrReplaceChild("antenna_right", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.5F, -16, -1.5F, 3, 17, 3, new CubeDeformation(0)),
                PartPose.offset(8, -10, 2));

        createLeg(root, "front_left", -17, -16, -0.20F, 0.0F, 0.28F);
        createLeg(root, "front_right", 17, -16, -0.20F, 0.0F, -0.28F);
        createLeg(root, "middle_left", -21, 0, 0.0F, 1.5707963F, 0.34F);
        createLeg(root, "middle_right", 21, 0, 0.0F, -1.5707963F, -0.34F);
        createLeg(root, "rear_left", -17, 16, 0.20F, 3.1415927F, 0.28F);
        createLeg(root, "rear_right", 17, 16, 0.20F, 3.1415927F, -0.28F);
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void createLeg(PartDefinition root, String name, float x, float z, float xRot, float yRot, float zRot) {
        PartDefinition leg = root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(92, 0).addBox(-6, 0, -6, 12, 42, 12, new CubeDeformation(0))
                .texOffs(92, 0).addBox(-9, 8, -8, 18, 19, 16, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-10, 16, -9, 20, 5, 18, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-2, 4, -9, 4, 34, 3, new CubeDeformation(0)),
                PartPose.offsetAndRotation(x, -104, z, xRot, yRot, zRot));
        PartDefinition knee = leg.addOrReplaceChild("knee", CubeListBuilder.create()
                .texOffs(180, 0).addBox(-8, -5, -8, 16, 14, 16, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-6, -7, -6, 12, 4, 12, new CubeDeformation(0)),
                PartPose.offset(0, 39, 0));
        PartDefinition lower = knee.addOrReplaceChild("lower", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-4.5F, 0, -4.5F, 9, 56, 9, new CubeDeformation(0))
                .texOffs(92, 0).addBox(-7, 15, -7, 14, 26, 14, new CubeDeformation(0))
                .texOffs(180, 0).addBox(-1.5F, 3, -6.5F, 3, 49, 2, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-5, 24, 5, 10, 19, 3, new CubeDeformation(0)),
                PartPose.offset(0, 4, 0));
        lower.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(180, 0).addBox(-11, 0, -13, 22, 7, 30, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-9, 2, -23, 6, 5, 13, new CubeDeformation(0))
                .texOffs(68, 72).addBox(-3, 2, -25, 6, 5, 15, new CubeDeformation(0))
                .texOffs(68, 72).addBox(3, 2, -23, 6, 5, 13, new CubeDeformation(0)),
                PartPose.offset(0, 53, 0));
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(TripodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount, 0, 1);
        float phase = limbSwing * 0.46F;
        float idle = Mth.sin(ageInTicks * 0.045F);
        body.y = -112 + idle * 1.25F;
        body.zRot = idle * 0.012F;
        head.yRot = netHeadYaw * 0.0075F + Mth.sin(ageInTicks * 0.022F) * 0.15F;
        head.xRot = headPitch * 0.006F + Mth.sin(ageInTicks * 0.038F) * 0.035F;
        for (int i = 0; i < legs.length; i++) {
            float step = phase + PHASE[i];
            float stride = Mth.cos(step) * walk;
            legs[i].xRot = X_BASE[i] + stride * 0.15F;
            legs[i].zRot = Z_BASE[i] + Mth.sin(step) * 0.075F * walk;
            knees[i].xRot = 0.08F + Math.max(0.0F, Mth.sin(step + 0.35F)) * 0.30F * walk;
        }
    }
}
