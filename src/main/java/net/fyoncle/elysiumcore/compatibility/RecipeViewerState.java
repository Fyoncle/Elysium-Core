package net.fyoncle.elysiumcore.compatibility;

public final class RecipeViewerState {
    private static boolean active;

    private RecipeViewerState() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void render(Runnable draw) {
        boolean previous = active;
        active = true;
        try {
            draw.run();
        } finally {
            active = previous;
        }
    }
}