package net.fyoncle.elysiumcore.client;

public final class HeadHurtState {
    private static final int UNSET = -1;
    private static int overlay = UNSET;

    private HeadHurtState() {
    }

    public static int overlayOr(int original) {
        return overlay == UNSET ? original : overlay;
    }

    public static void renderSkull(int value, Runnable draw) {
        int previous = overlay;
        overlay = value;
        try {
            draw.run();
        } finally {
            overlay = previous;
        }
    }
}