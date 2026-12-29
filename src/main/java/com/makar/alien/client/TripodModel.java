package com.makar.alien.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Loads the exact user-authored exxe.bbmodel geometry and original bone hierarchy. */
public final class TripodModel extends HierarchicalModel<TripodEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(AlienMod.MODID, "tripod"), "main");

    private static final float MODEL_SCALE = 8.4F; // doubled visual scale
    // At 8.4x the calculated foot plane is 265.34 model units.
    // Compensate for the vanilla 1.501-block LivingEntityRenderer translation (24.016 model units).
    private static final float ROOT_Y = -241.324F;

    private static final String[] LEG_NAMES = {"bone6", "bone7", "bone8", "bone9", "bone10", "bone11"};
    // Three sequential tripod phases. The six authored leg groups move as three coordinated pairs.
    private static final float TWO_THIRDS_PI = Mth.TWO_PI / 3.0F;
    private static final float[] LEG_PHASE = {0.0F, TWO_THIRDS_PI, TWO_THIRDS_PI * 2.0F,
            0.0F, TWO_THIRDS_PI, TWO_THIRDS_PI * 2.0F};
    // z-rotation sign lifts each authored foot away from the ground on its swing phase.
    private static final float[] LEG_LIFT_SIGN = {-1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 1.0F};
    private static final float[] LEG_SIDE_SIGN = {-1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 1.0F};

    private final ModelPart root;
    private final ModelPart assembly;
    private final ModelPart sensor;
    private final ModelPart leftSide;
    private final ModelPart rightSide;
    private final ModelPart[] legs = new ModelPart[6];
    private final float[] baseLegX = new float[6];
    private final float[] baseLegY = new float[6];
    private final float[] baseLegZ = new float[6];
    private final float baseSensorX;
    private final float baseSensorY;
    private final float baseLeftZ;
    private final float baseRightZ;

    public TripodModel(ModelPart root) {
        this.root = root;
        this.assembly = root.getChild("bb_model");
        ModelPart skeleton = assembly.getChild("bone");
        this.sensor = skeleton.getChild("bone2");
        this.leftSide = skeleton.getChild("bone3");
        this.rightSide = skeleton.getChild("bone4");

        for (int i = 0; i < LEG_NAMES.length; i++) {
            // bone5 is flattened into the body because its pivot is exactly the same as bone.
            // Every leg is now a direct child of the main chassis in the ragdoll skeleton.
            legs[i] = skeleton.getChild(LEG_NAMES[i]);

            // The new uploaded model already contains the longer leg geometry; do not stretch it again.
            baseLegX[i] = legs[i].xRot;
            baseLegY[i] = legs[i].yRot;
            baseLegZ[i] = legs[i].zRot;
        }
        baseSensorX = sensor.xRot;
        baseSensorY = sensor.yRot;
        baseLeftZ = leftSide.zRot;
        baseRightZ = rightSide.zRot;
    }

    public static LayerDefinition createBodyLayer() {
        JsonObject source = readUserModel();
        Map<String, JsonObject> groups = new HashMap<>();
        Map<String, JsonObject> elements = new HashMap<>();
        for (JsonElement group : source.getAsJsonArray("groups")) {
            JsonObject object = group.getAsJsonObject();
            groups.put(object.get("uuid").getAsString(), object);
        }
        for (JsonElement element : source.getAsJsonArray("elements")) {
            JsonObject object = element.getAsJsonObject();
            elements.put(object.get("uuid").getAsString(), object);
        }
        if (elements.size() != 112 || groups.size() != 13) {
            throw new IllegalStateException("The bundled exxe.bbmodel is incomplete: expected 112 cubes and 13 groups, got "
                    + elements.size() + " cubes and " + groups.size() + " groups");
        }

        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition assembly = root.addOrReplaceChild("bb_model", CubeListBuilder.create(),
                PartPose.offset(0.0F, ROOT_Y, 0.0F));
        float[] rootPivot = {0.0F, 32.0F, 0.0F};
        for (JsonElement node : source.getAsJsonArray("outliner")) {
            if (node.isJsonObject()) {
                addGroup(node.getAsJsonObject(), assembly, rootPivot, true, groups, elements);
            }
        }
        return LayerDefinition.create(mesh, 2048, 2048);
    }

    private static JsonObject readUserModel() {
        try (InputStream resource = TripodModel.class.getResourceAsStream("/exxe.bbmodel")) {
            if (resource == null) {
                throw new IllegalStateException("Missing uploaded user model: exxe.bbmodel");
            }
            try (InputStreamReader reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the user's exxe.bbmodel", exception);
        }
    }

    private static PartDefinition addGroup(JsonObject node, PartDefinition parent, float[] parentPivot,
                                           boolean rootGroup, Map<String, JsonObject> groups,
                                           Map<String, JsonObject> elements) {
        String uuid = node.get("uuid").getAsString();
        JsonObject groupData = groups.get(uuid);
        if (groupData == null) {
            throw new IllegalStateException("Original model references a missing bone: " + uuid);
        }
        String name = groupData.get("name").getAsString();
        float[] pivot = vector(groupData, "origin", new float[]{0.0F, 32.0F, 0.0F});
        float[] rotation = vector(groupData, "rotation", new float[]{0.0F, 0.0F, 0.0F});
        PartPose pose = rootGroup ? PartPose.ZERO : PartPose.offsetAndRotation(
                (pivot[0] - parentPivot[0]) * MODEL_SCALE,
                (parentPivot[1] - pivot[1]) * MODEL_SCALE,
                (pivot[2] - parentPivot[2]) * MODEL_SCALE,
                -Mth.DEG_TO_RAD * rotation[0],
                Mth.DEG_TO_RAD * rotation[1],
                -Mth.DEG_TO_RAD * rotation[2]);
        // bone5 is only a redundant zero-rotation wrapper around the torso and all six legs.
        // Its origin exactly matches bone, so flattening it preserves every world-space vertex
        // while making the six leg bones direct descendants of the torso for ragdoll systems.
        if (!rootGroup && "bone5".equals(name)
                && Math.abs(pivot[0] - parentPivot[0]) < 0.0001F
                && Math.abs(pivot[1] - parentPivot[1]) < 0.0001F
                && Math.abs(pivot[2] - parentPivot[2]) < 0.0001F
                && Math.abs(rotation[0]) < 0.0001F
                && Math.abs(rotation[1]) < 0.0001F
                && Math.abs(rotation[2]) < 0.0001F) {
            addGroupChildren(node, parent, pivot, name, groups, elements);
            return parent;
        }

        PartDefinition part = parent.addOrReplaceChild(name, CubeListBuilder.create(), pose);
        addGroupChildren(node, part, pivot, name, groups, elements);
        return part;
    }

    private static void addGroupChildren(JsonObject node, PartDefinition part, float[] pivot, String groupName,
                                         Map<String, JsonObject> groups, Map<String, JsonObject> elements) {
        for (JsonElement child : node.getAsJsonArray("children")) {
            if (child.isJsonPrimitive()) {
                String elementId = child.getAsString();
                JsonObject element = elements.get(elementId);
                if (element == null) {
                    throw new IllegalStateException("Original model references a missing cube: " + elementId);
                }
                if (element.has("visibility") && !element.get("visibility").getAsBoolean()) {
                    continue;
                }
                addCube(part, groupName, pivot, element);
            } else if (child.isJsonObject()) {
                addGroup(child.getAsJsonObject(), part, pivot, false, groups, elements);
            }
        }
    }

    private static void addCube(PartDefinition parent, String groupName, float[] groupPivot, JsonObject element) {
        String uuid = element.get("uuid").getAsString();
        float[] from = vector(element, "from", new float[]{0.0F, 0.0F, 0.0F});
        float[] to = vector(element, "to", new float[]{1.0F, 1.0F, 1.0F});
        float[] origin = vector(element, "origin", groupPivot);
        float[] rotation = vector(element, "rotation", new float[]{0.0F, 0.0F, 0.0F});

        // Blockbench Y-up to Minecraft Y-down, preserving every source cube's pivot and rotation.
        float x = (from[0] - origin[0]) * MODEL_SCALE;
        float y = (origin[1] - to[1]) * MODEL_SCALE;
        float z = (from[2] - origin[2]) * MODEL_SCALE;
        float width = (to[0] - from[0]) * MODEL_SCALE;
        float height = (to[1] - from[1]) * MODEL_SCALE;
        float depth = (to[2] - from[2]) * MODEL_SCALE;
        int[] uv = textureOffset(groupName);

        CubeListBuilder cube = CubeListBuilder.create().texOffs(uv[0], uv[1])
                .addBox(x, y, z, width, height, depth, new CubeDeformation(0.0F));
        PartPose pose = PartPose.offsetAndRotation(
                (origin[0] - groupPivot[0]) * MODEL_SCALE,
                (groupPivot[1] - origin[1]) * MODEL_SCALE,
                (origin[2] - groupPivot[2]) * MODEL_SCALE,
                -Mth.DEG_TO_RAD * rotation[0],
                Mth.DEG_TO_RAD * rotation[1],
                -Mth.DEG_TO_RAD * rotation[2]);
        parent.addOrReplaceChild("cube_" + uuid.replace("-", ""), cube, pose);
    }

    /**
     * Stable material origins: mirror groups share the same atlas region.
     * No per-cube random UV offsets, so panels cannot turn into patchwork.
     */
    private static int[] textureOffset(String groupName) {
        if ("bone2".equals(groupName)) { // brighter polished steel head cap and sensor crown
            return new int[]{1024, 0};
        }
        if ("bone3".equals(groupName) || "bone4".equals(groupName)
                || "bone12".equals(groupName) || "bone13".equals(groupName)) { // matching side appendages
            return new int[]{0, 1024};
        }
        if (groupName.equals("bone6") || groupName.equals("bone7") || groupName.equals("bone8")
                || groupName.equals("bone9") || groupName.equals("bone10") || groupName.equals("bone11")) {
            return new int[]{0, 0}; // all six legs share one seamless dark-steel material
        }
        return new int[]{1024, 1024}; // central hull
    }

    private static float[] vector(JsonObject object, String property, float[] fallback) {
        JsonArray values = object.getAsJsonArray(property);
        if (values == null || values.size() < 3) {
            return fallback;
        }
        return new float[]{values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat()};
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(TripodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float cycle = limbSwing * 0.48F;
        float idle = Mth.sin(ageInTicks * 0.035F);

        // A towering, aquatic-feeling chassis rolls over the current support pair rather than bouncing like a horse.
        float slowSway = Mth.sin(ageInTicks * 0.018F);
        assembly.y = ROOT_Y + idle * 0.18F + (1.0F - Mth.cos(cycle * 3.0F)) * 0.42F * walk;
        assembly.xRot = (Mth.sin(cycle) * 0.035F + slowSway * 0.012F) * walk;
        assembly.zRot = (Mth.sin(cycle * 0.5F) * 0.026F + Mth.sin(ageInTicks * 0.013F) * 0.008F);

        sensor.xRot = baseSensorX + headPitch * 0.0012F
                + Mth.sin(ageInTicks * 0.021F) * (walk > 0.05F ? 0.035F : 0.06F);
        sensor.yRot = baseSensorY + netHeadYaw * 0.0016F + Mth.sin(ageInTicks * 0.017F) * 0.045F;
        leftSide.zRot = baseLeftZ + Mth.sin(ageInTicks * 0.07F) * 0.018F;
        rightSide.zRot = baseRightZ - Mth.sin(ageInTicks * 0.07F) * 0.018F;

        for (int i = 0; i < legs.length; i++) {
            float step = (cycle + LEG_PHASE[i]) % Mth.TWO_PI;
            if (step < 0.0F) {
                step += Mth.TWO_PI;
            }

            // Each pair performs a long, deliberate three-beat step: planted load, recovery lift, reach, then a probing touchdown.
            final float stanceEnd = 4.05F;
            float stride;
            float lift;
            float probe;
            if (step < stanceEnd) {
                float stance = step / stanceEnd;
                stride = 0.34F - stance * 0.68F;
                lift = Mth.sin(stance * Mth.PI) * 0.018F;
                probe = 0.0F;
            } else {
                float swing = (step - stanceEnd) / (Mth.TWO_PI - stanceEnd);
                float eased = swing * swing * (3.0F - 2.0F * swing);
                stride = -0.34F + eased * 0.68F;
                lift = Mth.sin(swing * Mth.PI);
                float touch = Mth.clamp((swing - 0.56F) / 0.44F, 0.0F, 1.0F);
                probe = touch * touch * (3.0F - 2.0F * touch);
            }

            // When standing, the limbs still sample the air one after another like articulated feelers.
            float idleProbe = (1.0F - walk) * Math.max(0.0F,
                    Mth.sin(ageInTicks * 0.021F + i * 1.85F)) * 0.025F;

            legs[i].xRot = baseLegX[i] + (stride * 0.42F + probe * 0.075F + idleProbe * 0.55F) * walk
                    + idleProbe;
            legs[i].yRot = baseLegY[i] + LEG_SIDE_SIGN[i] * (0.035F + probe * 0.095F + idleProbe * 0.25F);
            legs[i].zRot = baseLegZ[i] + LEG_LIFT_SIGN[i] * (lift * 0.39F + probe * 0.055F + idleProbe * 0.5F) * walk
                    + LEG_LIFT_SIGN[i] * idleProbe * 0.5F;
        }
    }
}