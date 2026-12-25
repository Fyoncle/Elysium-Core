package net.fyoncle.elysiumcore.custommenus;

record StartupLayout(int logoY, int logoHeight, int textY, int buttonY, int maxScroll) {
    static final int EDGE = 4;
    static final int GAP = 6;
    private static final int MIN_LOGO_HEIGHT = 24;

    public static StartupLayout fit(int height, int desiredLogo, int textHeight, int buttonsHeight) {
        int available = height - 2 * EDGE - buttonsHeight - GAP;
        int logo = Math.min(desiredLogo, available - textHeight - GAP);
        if (logo < MIN_LOGO_HEIGHT)
            logo = 0;
        int logoSpace = logo == 0 ? 0 : logo + GAP;
        int viewport = Math.min(textHeight, Math.max(0, available - logoSpace));
        int top = EDGE + Math.max(0, available - logoSpace - viewport) / 2;
        int textY = top + logoSpace;
        return new StartupLayout(top, logo, textY, textY + viewport + GAP, textHeight - viewport);
    }
}
