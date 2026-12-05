package app.pege;
import org.junit.Test;
import static org.junit.Assert.*;

public class StudyTest {
    @Test public void countsForwardTransitionsOnly() {
        PageCounter pages = new PageCounter();
        assertFalse(pages.advance(1,0,0));
        assertTrue(pages.advance(1,1,1));
        assertFalse(pages.advance(1,1,1));
        assertFalse(pages.advance(1,1,2));
        assertTrue(pages.advance(1,2,2));
        assertFalse(pages.advance(1,1,1));
        assertFalse(pages.advance(2,7,7));
        pages.reset();
        assertTrue(pages.advance(3,1,1));
    }
    @Test public void transientOverlayDoesNotDismissBadge() {
        assertFalse(Feed.leavesFeed("app.pege", "android.widget.Button", "app.pege", true));
        assertFalse(Feed.leavesFeed("com.android.systemui", "android.widget.FrameLayout", "app.pege", false));
        assertTrue(Feed.leavesFeed("app.pege", "app.pege.Home", "app.pege", true));
        assertTrue(Feed.leavesFeed("other.app", "other.MainActivity", "app.pege", false));
    }
    @Test public void acceptsSelectedAndSingleIndexScrollWithoutCountingAnimationsTwice() {
        PageCounter pages = new PageCounter();
        int selected = PageCounter.position(true, 1, -1, -1);
        assertTrue(pages.advance(7, selected, selected));
        int scroll = PageCounter.position(false, -1, 1, -1);
        assertFalse(pages.advance(7, scroll, scroll));
        assertEquals(-1, PageCounter.position(false, 0, 1, 2));
        assertEquals(-1, PageCounter.position(true, -1, -1, -1));
    }
    @Test public void gradesEachAnswerFormat() {
        assertEquals("0.3", Study.normalize(" 0,30 ", "number"));
        assertEquals("1245", Study.normalize("5 124", "set"));
        assertEquals("12121", Study.normalize("12121", "sequence"));
        assertNotEquals("125", Study.normalize("1225", "set"));
        assertEquals("туфель", Study.normalize(" ТУФЕЛЬ ", "word"));
    }
}
