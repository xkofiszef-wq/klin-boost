package klinboost;

//? if =26.3 {
/*import com.mojang.renderpearl.api.vertex.VertexFormat;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
//?}

/**
 * Sodium looks up the vertex converter behind a lock on every copy between two vertex formats (glint, trims,
 * sprite-wrapped buffers). Only a handful of format pairs are in use, so the last few answers are kept without a lock.
 */
public final class Serializers {
	private record Entry(VertexFormat from, VertexFormat to, Object serializer) {
	}

	// slots hold immutable entries: a thread that reads a stale or empty slot just asks Sodium as before
	private static final Entry[] SLOTS = new Entry[4];
	private static int next;

	private Serializers() {
	}

	public static Object find(VertexFormat from, VertexFormat to) {
		for (Entry e : SLOTS) {
			if (e != null && e.from == from && e.to == to) {
				return e.serializer;
			}
		}
		return null;
	}

	public static void remember(VertexFormat from, VertexFormat to, Object serializer) {
		if (serializer != null && find(from, to) == null) {
			SLOTS[next++ & 3] = new Entry(from, to, serializer);
		}
	}
}
