package app.pege;

import org.junit.Test;
import static org.junit.Assert.*;

public class UpdatesTest {
    @Test public void ordersStableReleaseVersionsNumerically() {
        assertTrue(Updates.version("v0.10.0") > Updates.version("0.9.9"));
        assertTrue(Updates.version("v1.0.0") > Updates.version("0.999999.999999"));
        assertEquals(Updates.version("0.5.0"), Updates.version("v0.5.0"));
        assertEquals(-1L, Updates.version("v0.5.0-preview"));
        assertEquals(-1L, Updates.version("latest"));
    }
}
