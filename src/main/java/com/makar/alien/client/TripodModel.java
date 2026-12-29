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
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Loads the exact user-authored exe.bbmodel geometry and original bone hierarchy. */
public final class TripodModel extends HierarchicalModel<TripodEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(AlienMod.MODID, "tripod"), "main");

    private static final float MODEL_SCALE = 4.2F;
    private static final float LEG_LENGTH_SCALE = 2.0F;

    /*
     * The old model visibly floated roughly two blocks above the ground in-game.
     * The native geometry's calculated foot plane is 281.18 model pixels after
     * the 2x leg extension; this extra +32px compensates the observed renderer
     * offset and seats the feet on the terrain.
     */
    private static final float ROOT_Y = -249.1832F;

    private static final String[] LEG_NAMES = {"bone6", "bone7", "bone8", "bone9", "bone10", "bone11"};
    // Alternating three-leg support groups: 6/9/10, then 7/8/11.
    private static final float[] LEG_PHASE = {0.0F, Mth.PI, Mth.PI, 0.0F, 0.0F, Mth.PI};
    private static final float[] LEG_LIFT_SIGN = {1.0F, -1.0F, -1.0F, 1.0F, 1.0F, -1.0F};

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
        ModelPart legAssembly = skeleton.getChild("bone5");
        this.sensor = skeleton.getChild("bone2");
        this.leftSide = skeleton.getChild("bone3");
        this.rightSide = skeleton.getChild("bone4");

        for (int i = 0; i < LEG_NAMES.length; i++) {
            legs[i] = legAssembly.getChild(LEG_NAMES[i]);

            // The authored lower limbs run along each bone's local Y axis.
            // Stretch the six existing leg groups around their original pivots;
            // this preserves the user's joints and doesn't scale the torso.
            legs[i].yScale = LEG_LENGTH_SCALE;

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
        JsonObject source = readOriginalModel();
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
        if (elements.size() != 95 || groups.size() != 11) {
            throw new IllegalStateException("The bundled original alien model is incomplete: expected 95 cubes and 11 groups, got "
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

    private static JsonObject readOriginalModel() {
        try (InputStream resource = TripodModel.class.getResourceAsStream("/exe-original.bbmodel.gz.b64")) {
            if (resource == null) {
                throw new IllegalStateException("Missing original user model: exe-original.bbmodel.gz.b64");
            }
            try (InputStream decoded = Base64.getDecoder().wrap(resource);
                 GZIPInputStream gzip = new GZIPInputStream(decoded);
                 InputStreamReader reader = new InputStreamReader(gzip, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the user's original exe.bbmodel", exception);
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
        PartDefinition part = parent.addOrReplaceChild(name, CubeListBuilder.create(), pose);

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
                addCube(part, name, pivot, element);
            } else if (child.isJsonObject()) {
                addGroup(child.getAsJsonObject(), part, pivot, false, groups, elements);
            }
        }
        return part;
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
        if ("bone3".equals(groupName) || "bone4".equals(groupName)) { // matching side emitters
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
        float cycle = limbSwing * 0.38F;
        float idle = Mth.sin(ageInTicks * 0.035F);

        // Heavy chassis subtly rises and settles; the original leg pivots stay in their authored positions.
        assembly.y = ROOT_Y + idle * 0.28F;
        sensor.xRot = baseSensorX + headPitch * 0.0014F + Mth.sin(ageInTicks * 0.021F) * 0.025F;
        sensor.yRot = baseSensorY + netHeadYaw * 0.0018F + Mth.sin(ageInTicks * 0.017F) * 0.035F;
        leftSide.zRot = baseLeftZ + Mth.sin(ageInTicks * 0.07F) * 0.012F;
        rightSide.zRot = baseRightZ - Mth.sin(ageInTicks * 0.07F) * 0.012F;

        for (int i = 0; i < legs.length; i++) {
            float step = cycle + LEG_PHASE[i];
            float swing = Mth.sin(step);
            float lift = Math.max(0.0F, Mth.cos(step));

            // Restrained motion keeps this much longer, heavier leg planted for most of its stride.
            legs[i].xRot = baseLegX[i] + swing * 0.105F * walk;
            legs[i].yRot = baseLegY[i] + Mth.cos(step) * 0.025F * walk;
            legs[i].zRot = baseLegZ[i] + LEG_LIFT_SIGN[i] * lift * 0.018F * walk;
        }
    }
}