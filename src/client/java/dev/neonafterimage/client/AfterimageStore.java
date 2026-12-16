package dev.neonafterimage.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class AfterimageStore {
    private static final int MAX_STATES = 7;
    private static final ArrayDeque<Snapshot> HISTORY = new ArrayDeque<>();

    private static final ThreadLocal<Boolean> RENDERING_GHOST =
            ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Integer> GHOST_ALPHA =
            ThreadLocal.withInitial(() -> 255);
    private static final ThreadLocal<Integer> GHOST_TINT =
            ThreadLocal.withInitial(() -> 0xFFFFFFFF);

    private static Snapshot current;

    private AfterimageStore() {}

    public record Snapshot(EntityRenderState state, double x, double y, double z) {}

    public static void capture(EntityRenderState state, double x, double y, double z) {
        current = new Snapshot(state, x, y, z);
        HISTORY.addLast(current);
        while (HISTORY.size() > MAX_STATES) {
            HISTORY.removeFirst();
        }
    }

    public static Snapshot current() {
        return current;
    }

    public static List<Snapshot> previousSnapshots() {
        if (HISTORY.size() <= 1) return List.of();
        List<Snapshot> result = new ArrayList<>(HISTORY);
        result.remove(result.size() - 1);
        return result;
    }

    public static void clear() {
        HISTORY.clear();
        current = null;
    }

    public static boolean isRenderingGhost() {
        return RENDERING_GHOST.get();
    }

    public static int ghostAlpha() {
        return GHOST_ALPHA.get();
    }

    public static int ghostTint() {
        return GHOST_TINT.get();
    }

    public static void beginGhost(int alpha, int tint) {
        RENDERING_GHOST.set(true);
        GHOST_ALPHA.set(alpha);
        GHOST_TINT.set(tint);
    }

    public static void endGhost() {
        RENDERING_GHOST.set(false);
        GHOST_ALPHA.set(255);
        GHOST_TINT.set(0xFFFFFFFF);
    }
}
