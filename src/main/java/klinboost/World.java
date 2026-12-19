package klinboost;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

/** Whether the level is being drawn right now (not the GUI), and distances from the camera of what it draws. */
public final class World {
	static boolean drawing;

	private World() {
	}

	/** Start of LevelRenderer.renderLevel. */
	public static void start() {
		drawing = true;
		Particles.nextFrame();
		Items.nextFrame();
	}

	public static void end() {
		drawing = false;
	}

	/** Squared distance from the camera of the pose's origin; world drawing uses camera relative matrices. */
	public static float distanceSq(PoseStack stack) {
		Matrix4f m = stack.last().pose();
		return m.m30() * m.m30() + m.m31() * m.m31() + m.m32() * m.m32();
	}

	/** True when glint should be dropped for something drawn at this pose. */
	public static boolean glintTooFar(PoseStack stack) {
		int d = Config.glintDistance;
		return drawing && d > 0 && distanceSq(stack) > (float) d * d;
	}
}
