package net.fyoncle.elysiumcore.compatibility;

public final class ContainerBreakState {
    private static final ThreadLocal<Boolean> DROPPING = ThreadLocal.withInitial(() -> false);

    private ContainerBreakState() {
    }

    public static boolean isDropping() {
        return DROPPING.get();
    }

    public static void run(Runnable action) {
        boolean previous = DROPPING.get();
        DROPPING.set(true);
        try {
            action.run();
        } finally {
            DROPPING.set(previous);
        }
    }
}
