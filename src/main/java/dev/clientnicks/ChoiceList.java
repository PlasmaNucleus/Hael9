package dev.clientnicks;

/** The list of values that slides open under a {@link dev.clientnicks.menu.MenuOption.Choice} in the /hael9 menu. */
final class ChoiceList {
    private static final float SLIDE_NANOS = 150_000_000f;

    private final int fullHeight;
    private boolean open;
    private boolean moving;
    /** How far the list is open, from 0 to 1. */
    private float progress;
    private long lastFrame = System.nanoTime();

    ChoiceList(int fullHeight) {
        this.fullHeight = fullHeight;
    }

    void toggle() {
        open = !open;
    }

    /** Moves the slide on. Called once per frame, before anything asks for the height. */
    void advance() {
        long now = System.nanoTime();
        float step = (now - lastFrame) / SLIDE_NANOS;
        lastFrame = now;
        moving = progress != (open ? 1 : 0);
        progress = Math.clamp(progress + (open ? step : -step), 0f, 1f);
    }

    boolean opening() {
        return open && moving;
    }

    boolean closed() {
        return !open && progress == 0;
    }

    int height() {
        float left = 1 - progress;
        return Math.round(fullHeight * (1 - left * left));
    }
}
