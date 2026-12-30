package com.makar.alien.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripodModelKinematicsTest {

    @Test
    void ankleCorrectionIsNeutralForTheAuthoredRestPose() {
        Quaternionf hip = new Quaternionf().rotationZYX(0.13F, -0.24F, 0.31F);
        Quaternionf knee = new Quaternionf().rotationZYX(-0.08F, 0.17F, 0.05F);
        Quaternionf mid = new Quaternionf().rotationZYX(0.04F, -0.11F, 0.09F);
        Quaternionf foot = new Quaternionf().rotationZYX(-0.03F, 0.06F, -0.02F);
        Quaternionf neutralParent = new Quaternionf(hip).mul(knee).mul(mid);
        Vector3f authoredToe = new Vector3f(-3.573165F, 469.46897F, 0.000203F);

        Quaternionf delta = TripodModel.createFootRotationDelta(
                hip, knee, mid, foot, neutralParent, authoredToe, authoredToe);

        assertTrue(Math.abs(delta.w) > 0.99999F,
                "The ankle must not twist the toe when the target is its authored rest pose");
        assertEquals(0.0F, delta.x, 0.00001F);
        assertEquals(0.0F, delta.y, 0.00001F);
        assertEquals(0.0F, delta.z, 0.00001F);
    }

    @Test
    void antiparallelJointRotationUsesADeterministicAxis() {
        Vector3f from = new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f to = new Vector3f(0.0F, -1.0F, 0.0F);

        Quaternionf first = TripodModel.stableRotationTo(from, to);
        Quaternionf second = TripodModel.stableRotationTo(from, to);
        Vector3f achieved = first.transform(new Vector3f(from));

        assertTrue(achieved.dot(to) > 0.99999F,
                "The 180-degree joint correction must reach the requested direction");
        assertTrue(Math.abs(first.dot(second)) > 0.99999F,
                "The same anti-parallel input must always select the same rotation axis");
    }

    @Test
    void bendPoleDoesNotFlipWhenTheCandidateCrossesItsPreviousSide() {
        Vector3f target = new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f previous = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f candidateOnOppositeSide = new Vector3f(-1.0F, 0.0F, 0.0F);
        Vector3f stable = TripodModel.stabilizeBendPole(
                candidateOnOppositeSide, target, previous);
        assertTrue(stable.dot(previous) > 0.999F);
        assertEquals(1.0F, stable.length(), 0.0001F);
    }

    @Test
    void eulerBranchCrossingPiDoesNotCreateAFullTurn() {
        float previous = (float) Math.PI - 0.01F;
        float rawNextFrame = (float) -Math.PI + 0.01F;
        float continuous = TripodModel.unwrapAngle(rawNextFrame, previous);

        assertEquals(previous + 0.02F, continuous, 0.001F);
    }

    @Test
    void ankleCorrectionAimsTheToeVectorAtTheActualGroundTarget() {
        Quaternionf hip = new Quaternionf().rotationZYX(-0.21F, 0.34F, -0.48F);
        Quaternionf knee = new Quaternionf().rotationZYX(0.15F, -0.09F, 0.12F);
        Quaternionf mid = new Quaternionf().rotationZYX(-0.06F, 0.19F, -0.14F);
        Quaternionf foot = new Quaternionf().rotationZYX(0.11F, -0.07F, 0.03F);
        Quaternionf solvedParent = new Quaternionf(hip).mul(knee).mul(mid)
                .mul(new Quaternionf().rotationZYX(0.18F, -0.12F, 0.07F));
        Vector3f authoredToe = new Vector3f(0.0F, 458.35698F, 0.238981F);
        Vector3f targetToe = new Vector3f(35.0F, 456.0F, -18.0F);

        Quaternionf delta = TripodModel.createFootRotationDelta(
                hip, knee, mid, foot, solvedParent, authoredToe, targetToe);
        Vector3f restToeInFoot = new Quaternionf(hip).mul(knee).mul(mid).mul(foot).invert()
                .transform(new Vector3f(authoredToe));
        Vector3f achieved = new Quaternionf(solvedParent).mul(foot).mul(delta)
                .transform(restToeInFoot).normalize();
        Vector3f expected = new Vector3f(targetToe).normalize();

        assertTrue(achieved.dot(expected) > 0.99999F,
                "The ankle joint must orient the authored toe vector toward the ground target");
    }
}
