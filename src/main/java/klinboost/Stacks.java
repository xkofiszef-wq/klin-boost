package klinboost;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.system.MemoryStack;

/**
 * Sodium asks LWJGL for the thread's MemoryStack (a ThreadLocal lookup) for every model cube and item quad it
 * writes, thousands of times a frame. The render thread's stack never changes, so it is looked up once.
 */
public final class Stacks {
	// written only by the render thread; any other thread never equals owner, so it takes the normal path
	private static Thread owner;
	private static MemoryStack stack;

	private Stacks() {
	}

	/** True on the render thread once push() has seen it there. */
	public static boolean onRenderThread() {
		return Thread.currentThread() == owner || owner == null && RenderSystem.isOnRenderThread();
	}

	public static MemoryStack push() {
		Thread t = Thread.currentThread();
		if (t == owner) {
			return stack.push();
		}
		MemoryStack s = MemoryStack.stackGet();
		if (owner == null && RenderSystem.isOnRenderThread()) {
			stack = s;
			owner = t;
		}
		return s.push();
	}
}
