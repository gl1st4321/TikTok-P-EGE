package app.pege;

/** Combines page indices with a stable caption when the client omits the index. */
final class FeedTransitions {
    private final PageCounter pages = new PageCounter();
    private String settled, candidate;
    private final java.util.ArrayDeque<String> history = new java.util.ArrayDeque<>();
    private int displacement;
    private long motionAt = -5000;
    private boolean motionCounted;
    private long indexAt = -5000, captionAt = -5000;
    private int lastIndex = -1, lastWindow = -1;
    private boolean indexAfterCaption;

    boolean page(int window, int index, long now) {
        if (index < 0 || (lastWindow == window && lastIndex == index)) return false;
        lastWindow = window;
        lastIndex = index;
        boolean forward = pages.advance(window, index, index);
        indexAt = now;
        boolean countedByCaption = !indexAfterCaption && now - captionAt < 1000;
        indexAfterCaption = true;
        return forward && !countedByCaption && !(motionCounted && now - motionAt < 1000);
    }

    boolean caption(String value, long now) {
        if (value == null) { candidate = null; return false; }
        if (!value.equals(candidate)) { candidate = value; return false; }
        if (value.equals(settled)) return false;
        boolean forward = settled != null;
        if (value.equals(history.peekLast())) {
            history.removeLast();
            forward = false;
        } else if (settled != null) {
            if (history.size() >= 12) history.removeFirst();
            history.addLast(settled);
        }
        settled = value;
        if (!forward || now - indexAt < 1000 || (motionCounted && now - motionAt < 1000)) return false;
        captionAt = now;
        indexAfterCaption = false;
        return true;
    }

    boolean motion(int dy, int height, long now) {
        if (dy == 0 || height <= 0) return false;
        if (now - motionAt > 220) { displacement = 0; motionCounted = false; }
        motionAt = now;
        displacement += dy;
        if (motionCounted || displacement < height * 0.75) return false;
        motionCounted = true;
        return now - indexAt >= 1000 && now - captionAt >= 1000;
    }

    void reset() {
        pages.reset();
        settled = candidate = null;
        history.clear();
        displacement = 0;
        motionCounted = false; motionAt = -5000;
        lastWindow = lastIndex = -1;
        indexAt = captionAt = -5000;
        indexAfterCaption = false;
    }
}
