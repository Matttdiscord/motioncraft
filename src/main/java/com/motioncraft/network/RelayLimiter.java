package com.motioncraft.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RelayLimiter {
	private static final int CLEANUP_THRESHOLD = 512;

	private final int maxEmotes;
	private final long windowMillis;
	private final Map<UUID, Window> windows = new HashMap<>();

	public RelayLimiter(int maxEmotes, double windowSeconds) {
		this.maxEmotes = Math.max(1, maxEmotes);
		this.windowMillis = Math.max(1L, Math.round(windowSeconds * 1000.0));
	}

	public boolean allow(UUID player, long nowMillis) {
		if (player == null) {
			return false;
		}
		if (windows.size() > CLEANUP_THRESHOLD) {
			prune(nowMillis);
		}
		Window window = windows.get(player);
		if (window == null || nowMillis - window.start >= windowMillis || nowMillis < window.start) {
			windows.put(player, new Window(nowMillis));
			return true;
		}
		if (window.count >= maxEmotes) {
			return false;
		}
		window.count++;
		return true;
	}

	public void prune(long nowMillis) {
		windows.entrySet().removeIf(entry -> nowMillis - entry.getValue().start >= windowMillis
				|| nowMillis < entry.getValue().start);
	}

	public void clear() {
		windows.clear();
	}

	public int maxEmotes() {
		return maxEmotes;
	}

	public long windowMillis() {
		return windowMillis;
	}

	private static final class Window {
		private final long start;
		private int count = 1;

		private Window(long start) {
			this.start = start;
		}
	}
}
