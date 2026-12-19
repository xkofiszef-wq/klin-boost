package klinboost;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import klinboost.mixin.ModelPartInvoker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;

/**
 * The game draws a player's armour three times (the armour, its glint and its trim), and for each time it poses the
 * model again and walks every part through its rotations. Within one frame the same model, render state and starting
 * matrix always give the same matrices, so the first draw records where each part was drawn and the later draws only
 * write the cubes at those matrices. Only vanilla humanoid and player models; anything else is drawn as usual.
 * Render thread only.
 */
public final class Poses {
	/** One recorded draw: the starting matrix and, for each part that drew cubes, its matrix. */
	private static final class Recording {
		final PoseStack.Pose start = new PoseStack.Pose();
		Model<?> model;
		Recording next; // the same render state drawn with another model (armour layers, the body)
		final List<ModelPart> parts = new ArrayList<>();
		final List<PoseStack.Pose> poses = new ArrayList<>();
		boolean done;
	}

	// keyed by render state only: one map that keeps its capacity across frames instead of a map per model each frame
	private static final IdentityHashMap<Object, Recording> FRAME = new IdentityHashMap<>();
	private static final List<Recording> USED = new ArrayList<>();
	private static final List<Recording> FREE = new ArrayList<>();
	private static final List<PoseStack.Pose> FREE_POSES = new ArrayList<>();
	private static Recording current;
	private static boolean recording;

	private Poses() {
	}

	/** Start of a frame: render states are refilled each frame, so nothing recorded before is valid. */
	static final boolean DEBUG = Boolean.getBoolean("klinboost.debug");
	private static int debugFrames;

	public static void nextFrame() {
		// -Dklinboost.debug=true: pool sizes every 500 frames, to spot a leak
		if (DEBUG && ++debugFrames % 500 == 0) {
			System.out.println("KLINBOOST poses frame=" + debugFrames + " used=" + USED.size() + " free=" + FREE.size() + " freePoses=" + FREE_POSES.size() + " map=" + FRAME.size());
		}
		for (Recording r : USED) {
			FREE_POSES.addAll(r.poses);
			r.poses.clear();
			r.parts.clear();
			r.done = false;
			r.model = null;
			r.next = null;
		}
		FREE.addAll(USED);
		USED.clear();
		FRAME.clear(); // also drops models replaced by a resource reload
		current = null;
	}

	/** Stands in for model.setupAnim(state) when the game is about to draw a model submit. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void setup(Model model, Object state, PoseStack stack) {
		current = null;
		Class<?> type = model.getClass();
		if (state == null || type != HumanoidModel.class && type != PlayerModel.class) {
			model.setupAnim(state);
			return;
		}
		Recording head = FRAME.get(state);
		Recording r = head;
		while (r != null && r.model != model) {
			r = r.next;
		}
		PoseStack.Pose start = stack.last();
		if (r != null && r.done && same(r.start, start)) {
			current = r;
			return; // drawn from the recording, the model's parts are not needed
		}
		model.setupAnim(state);
		r = FREE.isEmpty() ? new Recording() : FREE.remove(FREE.size() - 1);
		r.start.set(start);
		USED.add(r);
		// goes first in the chain; a stale recording of this model (another starting matrix) stays behind it unused
		r.model = model;
		r.next = head;
		FRAME.put(state, r);
		current = r;
	}

	/** Stands in for model.renderToBuffer(...) right after setup. */
	public static void render(Model<?> model, PoseStack stack, VertexConsumer out, int light, int overlay, int color) {
		Recording r = current;
		if (r == null) {
			model.renderToBuffer(stack, out, light, overlay, color);
		} else if (r.done) {
			for (int i = 0; i < r.parts.size(); i++) {
				((ModelPartInvoker) (Object) r.parts.get(i)).klin$compile(r.poses.get(i), out, light, overlay, color);
			}
		} else {
			recording = true;
			try {
				model.renderToBuffer(stack, out, light, overlay, color);
			} finally {
				recording = false;
			}
			r.done = true;
		}
	}

	/** Called by ModelPart before it writes its cubes. */
	public static void onCompile(ModelPart part, PoseStack.Pose pose) {
		if (recording) {
			PoseStack.Pose copy = FREE_POSES.isEmpty() ? new PoseStack.Pose() : FREE_POSES.remove(FREE_POSES.size() - 1);
			copy.set(pose);
			current.parts.add(part);
			current.poses.add(copy);
		}
	}

	static boolean same(PoseStack.Pose a, PoseStack.Pose b) {
		return a.pose().equals(b.pose()) && a.normal().equals(b.normal());
	}
}
