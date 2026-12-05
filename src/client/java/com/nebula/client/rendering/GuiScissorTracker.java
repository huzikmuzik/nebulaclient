package com.nebula.client.rendering;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.WeakHashMap;

public final class GuiScissorTracker {
	private static final Map<GuiGraphicsExtractor, Deque<ScreenRectangle>> SCISSORS = new WeakHashMap<>();

	private GuiScissorTracker() {
	}

	public static ScreenRectangle current(GuiGraphicsExtractor graphics) {
		return stack(graphics).peek();
	}

	public static void push(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2) {
		ScreenRectangle requested = new ScreenRectangle(x1, y1, x2 - x1, y2 - y1).transformMaxBounds(graphics.pose());
		ScreenRectangle intersection = stack(graphics).peek().intersection(requested);
		stack(graphics).push(intersection == null ? new ScreenRectangle(0, 0, 0, 0) : intersection);
	}

	public static void pop(GuiGraphicsExtractor graphics) {
		Deque<ScreenRectangle> stack = stack(graphics);
		if (stack.size() > 1) {
			stack.pop();
		}
	}

	private static Deque<ScreenRectangle> stack(GuiGraphicsExtractor graphics) {
		return SCISSORS.computeIfAbsent(graphics, g -> {
			Deque<ScreenRectangle> stack = new ArrayDeque<>();
			stack.push(new ScreenRectangle(0, 0, g.guiWidth(), g.guiHeight()));
			return stack;
		});
	}
}
