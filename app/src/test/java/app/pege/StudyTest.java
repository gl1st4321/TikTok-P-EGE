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
    @Test public void gradesEachAnswerFormat() {
        assertEquals("0.3", Study.normalize(" 0,30 ", "number"));
        assertEquals("1245", Study.normalize("5 124", "set"));
        assertEquals("12121", Study.normalize("12121", "sequence"));
        assertNotEquals("125", Study.normalize("1225", "set"));
        assertEquals("туфель", Study.normalize(" ТУФЕЛЬ ", "word"));
    }
}
