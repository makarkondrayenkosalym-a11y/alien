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
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads the exact user-authored exxe.bbmodel geometry.
 * Each long leg strut is split into three mechanically linked, animated sections.
 */
public final class TripodModel extends HierarchicalModel<TripodEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(AlienMod.MODID, "tripod"), "main");

    private static final float MODEL_SCALE = 8.4F;
    private static final float ROOT_Y = -241.324F;
    // Contact points are the centers of the six lowest foot pads in the supplied Blockbench model.
    private static final float[] FOOT_LOCAL_X = {-1.606F, 2.000F, 2.000F, -1.606F, -1.606F, 2.364F};
    private static final float[] FOOT_LOCAL_Z = {-1.070F, -1.070F, 0.505F, 0.505F, -2.645F, -2.645F};

    private static final String[] LEG_NAMES = {"bone6", "bone7", "bone8", "bone9", "bone10", "bone11"};
    // Alternating hexapod tripod gait: left-front + right-middle + left-rear, then the opposite trio.
    private static final float[] LEG_PHASE = {Mth.PI, 0.0F, Mth.PI, 0.0F, 0.0F, Mth.PI};
    private static final float[] LEG_SIDE_SIGN = {-1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 1.0F};

    private final ModelPart root;
    private final ModelPart assembly;
    private final ModelPart sensor;
    private final ModelPart leftSide;
    private final ModelPart rightSide;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart[] knees = new ModelPart[6];
    private final ModelPart[] feet = new ModelPart[6];

    private final float[] baseLegX = new float[6];
    private final float[] baseLegY = new float[6];
    private final float[] baseLegZ = new float[6];
    private final float[] baseKneeX = new float[6];
    private final float[] baseKneeZ = new float[6];
    private final float[] baseFootX = new float[6];
    private final float[] baseFootY = new float[6];
    private final float[] baseFootZ = new float[6];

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
            legs[i] = skeleton.getChild(LEG_NAMES[i]);
            knees[i] = legs[i].getChild(LEG_NAMES[i] + "_knee");
            feet[i] = knees[i].getChild(LEG_NAMES[i] + "_foot");

            baseLegX[i] = legs[i].xRot;
            baseLegY[i] = legs[i].yRot;
            baseLegZ[i] = legs[i].zRot;
            baseKneeX[i] = knees[i].xRot;
            baseKneeZ[i] = knees[i].zRot;
            baseFootX[i] = feet[i].xRot;
            baseFootY[i] = feet[i].y;
            baseFootZ[i] = feet[i].zRot;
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
        float[] childPivot = pivot;
        float partX = (pivot[0] - parentPivot[0]) * MODEL_SCALE;
        float partY = (parentPivot[1] - pivot[1]) * MODEL_SCALE;
        float partZ = (pivot[2] - parentPivot[2]) * MODEL_SCALE;

        // Blockbench groups are not necessarily rigged at the real hip. Recenter each leg bone
        // on the upper end of its long strut, shifting the part and all child cubes together.
        // The extra parent-space offset is rotated by the original group rotation, preserving
        // every vertex in the neutral pose while giving the hip a mechanically correct pivot.
        if (!rootGroup && isLegGroup(name)) {
            LegBeamSelection selection = findMainBeam(node, pivot, groupData, elements);
            if (selection != null) {
                float[] hipOffset = calculateSegmentPivot(
                        selection.beam, pivot, selection.axis, selection.proximal);
                Vector3f parentOffset = rotateGroup(hipOffset, rotation);
                partX += parentOffset.x;
                partY += parentOffset.y;
                partZ += parentOffset.z;
                childPivot = new float[]{
                        pivot[0] + hipOffset[0] / MODEL_SCALE,
                        pivot[1] - hipOffset[1] / MODEL_SCALE,
                        pivot[2] + hipOffset[2] / MODEL_SCALE
                };
            }
        }

        PartPose pose = rootGroup ? PartPose.ZERO : PartPose.offsetAndRotation(
                partX, partY, partZ,
                -Mth.DEG_TO_RAD * rotation[0],
                Mth.DEG_TO_RAD * rotation[1],
                -Mth.DEG_TO_RAD * rotation[2]);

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
        addGroupChildren(node, part, childPivot, name, groups, elements);
        return part;
    }

    private static void addGroupChildren(JsonObject node, PartDefinition part, float[] pivot, String groupName,
                                         Map<String, JsonObject> groups, Map<String, JsonObject> elements) {
        if (isLegGroup(groupName)) {
            addSegmentedLegChildren(node, part, pivot, groupName, groups, elements);
            return;
        }

        for (JsonElement child : node.getAsJsonArray("children")) {
            if (child.isJsonPrimitive()) {
                String elementId = child.getAsString();
                JsonObject element = elements.get(elementId);
                if (element == null) {
                    throw new IllegalStateException("Original model references a missing cube: " + elementId);
                }
                if (!element.has("visibility") || element.get("visibility").getAsBoolean()) {
                    addCube(part, groupName, pivot, element);
                }
            } else if (child.isJsonObject()) {
                addGroup(child.getAsJsonObject(), part, pivot, false, groups, elements);
            }
        }
    }

    private static boolean isLegGroup(String name) {
        for (String legName : LEG_NAMES) {
            if (legName.equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Splits the longest narrow beam in each authored leg into upper, middle and lower pieces.
     * Each cut is placed in the original rotated cube's coordinate frame, so all geometry is
     * perfectly aligned in the neutral pose. The two child pivots then animate as knee and ankle.
     */
    private static void addSegmentedLegChildren(JsonObject node, PartDefinition leg, float[] groupPivot,
                                                String groupName, Map<String, JsonObject> groups,
                                                Map<String, JsonObject> elements) {
        JsonObject groupData = groups.get(node.get("uuid").getAsString());
        LegBeamSelection selection = findMainBeam(node, groupPivot, groupData, elements);
        if (selection == null) {
            // Keep the original geometry intact if a future model revision changes the beam layout.
            for (JsonElement child : node.getAsJsonArray("children")) {
                if (child.isJsonPrimitive()) {
                    JsonObject element = elements.get(child.getAsString());
                    if (element != null && (!element.has("visibility") || element.get("visibility").getAsBoolean())) {
                        addCube(leg, groupName, groupPivot, element);
                    }
                } else if (child.isJsonObject()) {
                    addGroup(child.getAsJsonObject(), leg, groupPivot, false, groups, elements);
                }
            }
            return;
        }

        JsonObject mainBeam = selection.beam;
        int mainAxis = selection.axis;
        float proximal = selection.proximal;
        float distal = selection.distal;
        float[] from = vector(mainBeam, "from", new float[]{0.0F, 0.0F, 0.0F});
        float[] to = vector(mainBeam, "to", new float[]{1.0F, 1.0F, 1.0F});
        float cutOne = Mth.lerp(0.36F, proximal, distal);
        float cutTwo = Mth.lerp(0.70F, proximal, distal);

        float[] kneePivot = calculateSegmentPivot(mainBeam, groupPivot, mainAxis, cutOne);
        float[] anklePivot = calculateSegmentPivot(mainBeam, groupPivot, mainAxis, cutTwo);

        PartDefinition knee = leg.addOrReplaceChild(groupName + "_knee", CubeListBuilder.create(),
                PartPose.offset(kneePivot[0], kneePivot[1], kneePivot[2]));
        PartDefinition foot = knee.addOrReplaceChild(groupName + "_foot", CubeListBuilder.create(),
                PartPose.offset(anklePivot[0] - kneePivot[0],
                        anklePivot[1] - kneePivot[1], anklePivot[2] - kneePivot[2]));

        addJointHub(knee, groupName + "_knee_hub", 14, groupName);
        addJointHub(foot, groupName + "_ankle_hub", 12, groupName);

        String mainId = mainBeam.get("uuid").getAsString();
        float nearLow = Math.min(proximal, cutOne);
        float nearHigh = Math.max(proximal, cutOne);
        float midLow = Math.min(cutOne, cutTwo);
        float midHigh = Math.max(cutOne, cutTwo);
        float farLow = Math.min(cutTwo, distal);
        float farHigh = Math.max(cutTwo, distal);

        addCubeSlice(leg, groupName, groupPivot, mainBeam, mainAxis,
                nearLow, nearHigh, new float[]{0.0F, 0.0F, 0.0F}, "_upper");
        addCubeSlice(knee, groupName, groupPivot, mainBeam, mainAxis,
                midLow, midHigh, kneePivot, "_middle");
        addCubeSlice(foot, groupName, groupPivot, mainBeam, mainAxis,
                farLow, farHigh, anklePivot, "_lower");

        for (JsonElement child : node.getAsJsonArray("children")) {
            if (!child.isJsonPrimitive()) {
                continue;
            }
            String elementId = child.getAsString();
            if (mainId.equals(elementId)) {
                continue;
            }
            JsonObject element = elements.get(elementId);
            if (element == null || (element.has("visibility")
                    && !element.get("visibility").getAsBoolean())) {
                continue;
            }

            float[] cubeFrom = vector(element, "from", new float[]{0.0F, 0.0F, 0.0F});
            float[] cubeTo = vector(element, "to", new float[]{1.0F, 1.0F, 1.0F});
            float center = (cubeFrom[mainAxis] + cubeTo[mainAxis]) * 0.5F;
            float distanceFromHip = Math.abs(center - proximal);
            if (distanceFromHip <= Math.abs(cutOne - proximal)) {
                addCubeSegment(leg, groupName, groupPivot, element,
                        new float[]{0.0F, 0.0F, 0.0F}, "_upper");
            } else if (distanceFromHip <= Math.abs(cutTwo - proximal)) {
                addCubeSegment(knee, groupName, groupPivot, element, kneePivot, "_middle");
            } else {
                addCubeSegment(foot, groupName, groupPivot, element, anklePivot, "_lower");
            }
        }
    }

    private static final class LegBeamSelection {
        private final JsonObject beam;
        private final int axis;
        private final float proximal;
        private final float distal;

        private LegBeamSelection(JsonObject beam, int axis, float proximal, float distal) {
            this.beam = beam;
            this.axis = axis;
            this.proximal = proximal;
            this.distal = distal;
        }
    }

    private static LegBeamSelection findMainBeam(JsonObject node, float[] groupPivot,
                                                   JsonObject groupData, Map<String, JsonObject> elements) {
        if (groupData == null) {
            return null;
        }

        JsonObject mainBeam = null;
        int mainAxis = -1;
        float mainLength = 0.0F;
        for (JsonElement child : node.getAsJsonArray("children")) {
            if (!child.isJsonPrimitive()) {
                continue;
            }
            JsonObject candidate = elements.get(child.getAsString());
            if (candidate == null || (candidate.has("visibility")
                    && !candidate.get("visibility").getAsBoolean())) {
                continue;
            }

            float[] from = vector(candidate, "from", new float[]{0.0F, 0.0F, 0.0F});
            float[] to = vector(candidate, "to", new float[]{1.0F, 1.0F, 1.0F});
            float[] size = {Math.abs(to[0] - from[0]), Math.abs(to[1] - from[1]),
                    Math.abs(to[2] - from[2])};
            int axis = size[0] >= size[1] && size[0] >= size[2] ? 0
                    : size[1] >= size[2] ? 1 : 2;
            float longest = size[axis];
            float shortestA = size[(axis + 1) % 3];
            float shortestB = size[(axis + 2) % 3];
            if (longest > mainLength && longest >= 20.0F
                    && shortestA <= 5.0F && shortestB <= 5.0F) {
                mainBeam = candidate;
                mainAxis = axis;
                mainLength = longest;
            }
        }

        if (mainBeam == null || mainAxis < 0) {
            return null;
        }

        float[] from = vector(mainBeam, "from", new float[]{0.0F, 0.0F, 0.0F});
        float[] to = vector(mainBeam, "to", new float[]{1.0F, 1.0F, 1.0F});
        float fromAxis = from[mainAxis];
        float toAxis = to[mainAxis];
        float[] groupRotation = vector(groupData, "rotation", new float[]{0.0F, 0.0F, 0.0F});
        float fromY = rotateGroupY(
                calculateSegmentPivot(mainBeam, groupPivot, mainAxis, fromAxis), groupRotation);
        float toY = rotateGroupY(
                calculateSegmentPivot(mainBeam, groupPivot, mainAxis, toAxis), groupRotation);

        // Model Y grows downward: the upper/proximal end is the endpoint with the smaller Y.
        float proximal = fromY <= toY ? fromAxis : toAxis;
        float distal = fromY <= toY ? toAxis : fromAxis;
        return new LegBeamSelection(mainBeam, mainAxis, proximal, distal);
    }

    private static Vector3f rotateGroup(float[] modelOffset, float[] rotation) {
        Quaternionf groupRotation = new Quaternionf().rotationZYX(
                -rotation[2] * Mth.DEG_TO_RAD,
                rotation[1] * Mth.DEG_TO_RAD,
                -rotation[0] * Mth.DEG_TO_RAD);
        return groupRotation.transform(new Vector3f(modelOffset[0], modelOffset[1], modelOffset[2]));
    }

    private static float[] calculateSegmentPivot(JsonObject beam, float[] groupPivot,
                                                 int axis, float axisCoordinate) {
        float[] from = vector(beam, "from", new float[]{0.0F, 0.0F, 0.0F});
        float[] to = vector(beam, "to", new float[]{1.0F, 1.0F, 1.0F});
        float[] origin = vector(beam, "origin", groupPivot);
        float[] rotation = vector(beam, "rotation", new float[]{0.0F, 0.0F, 0.0F});

        float[] point = {
                (from[0] + to[0]) * 0.5F,
                (from[1] + to[1]) * 0.5F,
                (from[2] + to[2]) * 0.5F
        };
        point[axis] = axisCoordinate;

        float localX = (point[0] - origin[0]) * MODEL_SCALE;
        float localY = (origin[1] - point[1]) * MODEL_SCALE;
        float localZ = (point[2] - origin[2]) * MODEL_SCALE;

        float rotX = -rotation[0] * Mth.DEG_TO_RAD;
        float rotY = rotation[1] * Mth.DEG_TO_RAD;
        float rotZ = -rotation[2] * Mth.DEG_TO_RAD;
        Quaternionf cubeRotation = new Quaternionf().rotationZYX(rotZ, rotY, rotX);
        Vector3f rotatedPoint = cubeRotation.transform(new Vector3f(localX, localY, localZ));

        float baseX = (origin[0] - groupPivot[0]) * MODEL_SCALE;
        float baseY = (groupPivot[1] - origin[1]) * MODEL_SCALE;
        float baseZ = (origin[2] - groupPivot[2]) * MODEL_SCALE;
        return new float[]{baseX + rotatedPoint.x, baseY + rotatedPoint.y, baseZ + rotatedPoint.z};
    }

    private static void addJointHub(PartDefinition parent, String name, int size, String groupName) {
        int[] uv = textureOffset(groupName);
        CubeListBuilder hub = CubeListBuilder.create().texOffs(uv[0], uv[1])
                .addBox(-size * 0.5F, -size * 0.5F, -size * 0.5F,
                        size, size, size, new CubeDeformation(0.0F));
        parent.addOrReplaceChild(name, hub, PartPose.ZERO);
    }

    private static void addCube(PartDefinition parent, String groupName, float[] groupPivot, JsonObject element) {
        addCubePart(parent, groupName, groupPivot, element,
                new float[]{0.0F, 0.0F, 0.0F}, -1, 0.0F, 0.0F, "");
    }

    private static void addCubeSegment(PartDefinition parent, String groupName, float[] groupPivot,
                                       JsonObject element, float[] parentPivotOffset, String suffix) {
        addCubePart(parent, groupName, groupPivot, element,
                parentPivotOffset, -1, 0.0F, 0.0F, suffix);
    }

    private static void addCubeSlice(PartDefinition parent, String groupName, float[] groupPivot,
                                     JsonObject element, int sliceAxis, float sliceLow, float sliceHigh,
                                     float[] parentPivotOffset, String suffix) {
        addCubePart(parent, groupName, groupPivot, element,
                parentPivotOffset, sliceAxis, sliceLow, sliceHigh, suffix);
    }

    private static void addCubePart(PartDefinition parent, String groupName, float[] groupPivot,
                                    JsonObject element, float[] parentPivotOffset, int sliceAxis,
                                    float sliceLow, float sliceHigh, String suffix) {
        String uuid = element.get("uuid").getAsString();
        float[] from = vector(element, "from", new float[]{0.0F, 0.0F, 0.0F});
        float[] to = vector(element, "to", new float[]{1.0F, 1.0F, 1.0F});
        float[] origin = vector(element, "origin", groupPivot);
        float[] rotation = vector(element, "rotation", new float[]{0.0F, 0.0F, 0.0F});
        if (sliceAxis >= 0) {
            from[sliceAxis] = sliceLow;
            to[sliceAxis] = sliceHigh;
        }

        float x = (from[0] - origin[0]) * MODEL_SCALE;
        float y = (origin[1] - to[1]) * MODEL_SCALE;
        float z = (from[2] - origin[2]) * MODEL_SCALE;
        float width = (to[0] - from[0]) * MODEL_SCALE;
        float height = (to[1] - from[1]) * MODEL_SCALE;
        float depth = (to[2] - from[2]) * MODEL_SCALE;
        int[] uv = textureOffset(groupName);

        CubeListBuilder cube = CubeListBuilder.create().texOffs(uv[0], uv[1])
                .addBox(x, y, z, width, height, depth, new CubeDeformation(0.0F));

        float cubeX = (origin[0] - groupPivot[0]) * MODEL_SCALE - parentPivotOffset[0];
        float cubeY = (groupPivot[1] - origin[1]) * MODEL_SCALE - parentPivotOffset[1];
        float cubeZ = (origin[2] - groupPivot[2]) * MODEL_SCALE - parentPivotOffset[2];
        PartPose pose = PartPose.offsetAndRotation(cubeX, cubeY, cubeZ,
                -Mth.DEG_TO_RAD * rotation[0],
                Mth.DEG_TO_RAD * rotation[1],
                -Mth.DEG_TO_RAD * rotation[2]);
        parent.addOrReplaceChild("cube_" + uuid.replace("-", "") + suffix, cube, pose);
    }

    private static int[] textureOffset(String groupName) {
        if ("bone2".equals(groupName)) {
            return new int[]{1024, 0};
        }
        if ("bone3".equals(groupName) || "bone4".equals(groupName)
                || "bone12".equals(groupName) || "bone13".equals(groupName)) {
            return new int[]{0, 1024};
        }
        if (isLegGroup(groupName)) {
            return new int[]{0, 0};
        }
        return new int[]{1024, 1024};
    }

    private static float[] vector(JsonObject object, String property, float[] fallback) {
        JsonArray values = object.getAsJsonArray(property);
        if (values == null || values.size() < 3) {
            return fallback;
        }
        return new float[]{values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat()};
    }

    private static float rotateGroupY(float[] modelOffset, float[] rotation) {
        return rotateGroup(modelOffset, rotation).y;
    }

    private static float sampleFootTerrain(TripodEntity entity, int legIndex) {
        // Match the model renderer's 180° - bodyYaw rotation, then sample directly under this foot pad.
        float renderYaw = (180.0F - entity.getYRot()) * Mth.DEG_TO_RAD;
        float cos = Mth.cos(renderYaw);
        float sin = Mth.sin(renderYaw);
        float localX = FOOT_LOCAL_X[legIndex];
        float localZ = FOOT_LOCAL_Z[legIndex];
        double worldX = entity.getX() + cos * localX + sin * localZ;
        double worldZ = entity.getZ() - sin * localX + cos * localZ;
        int blockX = Mth.floor(worldX);
        int blockZ = Mth.floor(worldZ);
        BlockPos samplePos = new BlockPos(blockX, Mth.floor(entity.getY()), blockZ);
        if (!entity.level().hasChunkAt(samplePos)) {
            return 0.0F;
        }

        int surfaceY = entity.level().getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
        return Mth.clamp(surfaceY - (float) entity.getY(), -3.0F, 3.0F);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    private static float smoothStep(float value) {
        float t = Mth.clamp(value, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float smoothStep(float value) {
        float t = Mth.clamp(value, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @Override
    public void setupAnim(TripodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float cycle = limbSwing * 0.62F;
        float idle = Mth.sin(ageInTicks * 0.035F);
        float slowSway = Mth.sin(ageInTicks * 0.018F);

        final float stanceEnd = Mth.TWO_PI * 0.64F;
        float supportX = 0.0F;
        float supportZ = 0.0F;
        float supportCount = 0.0F;
        float totalLift = 0.0F;

        // Measure the support triangle before moving the body. The feet that are planted
        // determine a subtle center-of-mass lean rather than an arbitrary sinusoidal roll.
        for (int i = 0; i < legs.length; i++) {
            float step = (cycle + LEG_PHASE[i]) % Mth.TWO_PI;
            if (step < 0.0F) {
                step += Mth.TWO_PI;
            }
            if (step < stanceEnd) {
                supportX += FOOT_LOCAL_X[i];
                supportZ += FOOT_LOCAL_Z[i];
                supportCount += 1.0F;
            } else {
                float swing = (step - stanceEnd) / (Mth.TWO_PI - stanceEnd);
                totalLift += Mth.sin(swing * Mth.PI);
            }
        }

        float supportLeanX = supportCount > 0.0F ? supportX / supportCount : 0.0F;
        float supportLeanZ = supportCount > 0.0F ? supportZ / supportCount : 0.0F;
        float liftBob = totalLift / legs.length;

        // Heavy chassis: almost no bounce; pitch and roll follow the active support triangle.
        assembly.y = ROOT_Y + idle * 0.14F + liftBob * 0.10F * walk;
        assembly.xRot = Mth.clamp(-supportLeanZ * 0.0045F, -0.018F, 0.018F)
                + (slowSway * 0.008F) * (1.0F - walk);
        assembly.zRot = Mth.clamp(supportLeanX * 0.006F, -0.018F, 0.018F)
                + Mth.sin(ageInTicks * 0.013F) * 0.006F;

        // The sensor scans independently and counteracts a fraction of the body's pitch.
        sensor.xRot = baseSensorX + headPitch * 0.0012F - assembly.xRot * 0.30F
                + Mth.sin(ageInTicks * 0.021F) * (walk > 0.05F ? 0.035F : 0.06F);
        sensor.yRot = baseSensorY + netHeadYaw * 0.0016F
                + Mth.sin(ageInTicks * 0.017F) * 0.045F;
        leftSide.zRot = baseLeftZ + Mth.sin(ageInTicks * 0.07F) * 0.018F;
        rightSide.zRot = baseRightZ - Mth.sin(ageInTicks * 0.07F) * 0.018F;

        for (int i = 0; i < legs.length; i++) {
            float step = (cycle + LEG_PHASE[i]) % Mth.TWO_PI;
            if (step < 0.0F) {
                step += Mth.TWO_PI;
            }

            float stride;
            float lift;
            float touchdown;
            float support;
            if (step < stanceEnd) {
                // A mostly linear planted sweep reduces foot skating while the chassis advances.
                float stance = step / stanceEnd;
                stride = 0.30F - stance * 0.60F;
                lift = 0.0F;
                touchdown = 0.0F;
                support = 1.0F;
            } else {
                // The foot recovers through a high, smooth arc before probing the ground.
                float swing = (step - stanceEnd) / (Mth.TWO_PI - stanceEnd);
                float eased = smoothStep(swing);
                stride = -0.30F + eased * 0.60F;
                lift = Mth.sin(swing * Mth.PI);
                touchdown = smoothStep((swing - 0.72F) / 0.28F);
                support = 0.0F;
            }

            float terrainDelta = sampleFootTerrain(entity, i);
            float contactWeight = 1.0F - walk * lift;
            float idleProbe = (1.0F - walk) * Math.max(0.0F,
                    Mth.sin(ageInTicks * 0.021F + i * 1.85F)) * 0.020F;

            // The recentered hip is now at the real proximal end of the metallic strut.
            // Swing is angular at the hip; knee flexion is delayed until the recovery phase.
            float hipSwing = stride * 0.66F * walk + idleProbe * 0.45F;
            legs[i].xRot = baseLegX[i] + hipSwing;
            legs[i].yRot = baseLegY[i] + LEG_SIDE_SIGN[i] * (0.020F + lift * 0.030F);
            legs[i].zRot = baseLegZ[i] + LEG_SIDE_SIGN[i] * (0.022F + (1.0F - support) * 0.020F);

            float terrainFlex = Mth.clamp(terrainDelta * 0.026F, -0.12F, 0.12F) * contactWeight;
            float kneeFlex = walk * (lift * 0.56F + touchdown * 0.055F)
                    + terrainFlex + idleProbe * 0.25F;
            float kneeSide = walk * lift * 0.060F + terrainDelta * 0.008F * contactWeight;

            knees[i].xRot = baseKneeX[i] + kneeFlex;
            knees[i].zRot = baseKneeZ[i] + LEG_SIDE_SIGN[i] * kneeSide;

            // Counter-rotate the ankle against hip + knee so the foot does not point backward in mid-step.
            feet[i].xRot = baseFootX[i] - (hipSwing + kneeFlex) * 0.88F;
            feet[i].zRot = baseFootZ[i] - LEG_SIDE_SIGN[i] * kneeSide * 0.70F;
            feet[i].y = baseFootY[i] - terrainDelta * 16.0F * contactWeight;
        }
    }
}
