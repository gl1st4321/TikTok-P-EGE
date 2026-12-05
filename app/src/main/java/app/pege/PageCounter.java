package app.pege;

final class PageCounter {
    private int index = -1;
    private int window = -1;

    static int position(boolean selected, int current, int from, int to) {
        if (selected && current >= 0) return current;
        // During animation a range can span two videos. Wait for the settled page.
        return from >= 0 && (to == from || to == -1) ? from : -1;
    }

    boolean advance(int windowId, int from, int to) {
        if (from < 0 || from != to) return false;
        boolean forward = window == windowId && index >= 0 ? from > index : from == 1;
        index = from;
        window = windowId;
        return forward;
    }

    void reset() { index = -1; window = -1; }
}
