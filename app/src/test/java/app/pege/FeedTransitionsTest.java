package app.pege;

import org.junit.Test;
import static org.junit.Assert.*;

public class FeedTransitionsTest {
    private final FeedTransitions feed = new FeedTransitions();
    private boolean settle(String caption, long at) {
        feed.caption(caption, at);
        return feed.caption(caption, at + 350);
    }
    @Test public void captionOnlyFeedWithNoPagerEvents() {
        assertFalse(settle("one",0));
        assertTrue(settle("two",1000));
        assertFalse(settle("two",2000));
        assertFalse(settle("one",3000));
        assertTrue(settle("two",4000));
        feed.reset();
        assertFalse(settle("three",5000));
    }
    @Test public void combinesIndexAndCaptionWithoutDoubleCount() {
        settle("one",0);
        assertTrue(feed.page(1,1,1000));
        assertFalse(settle("two",1050));
        assertTrue(settle("three",3000));
        assertFalse(feed.page(1,2,3400));
    }
    @Test public void noIndexScrollCountsOncePerForwardPage() {
        assertFalse(feed.motion(200,1000,1000));
        assertTrue(feed.motion(600,1000,1100));
        assertFalse(feed.motion(200,1000,1150));
        assertFalse(feed.page(1,1,1180));
        assertFalse(feed.motion(-900,1000,2200));
        assertTrue(feed.motion(950,1000,3000));
    }
}
