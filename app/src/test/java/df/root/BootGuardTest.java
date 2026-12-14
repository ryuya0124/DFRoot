package df.root;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class BootGuardTest {
    @Test public void firstBootStarts() {
        assertEquals(BootGuard.Decision.START, BootGuard.decide("boot-a", "", false, false));
    }

    @Test public void duplicateBootBroadcastDoesNotRestart() {
        assertEquals(BootGuard.Decision.SKIP,
                BootGuard.decide("boot-a", "boot-a", true, false));
    }

    @Test public void unexpectedRebootStopsAutoStart() {
        assertEquals(BootGuard.Decision.STOP,
                BootGuard.decide("boot-b", "boot-a", true, false));
    }

    @Test public void confirmedBootAllowsNextBoot() {
        assertEquals(BootGuard.Decision.START,
                BootGuard.decide("boot-b", "boot-a", false, false));
    }

    @Test public void missingBootIdFailsClosed() {
        assertEquals(BootGuard.Decision.STOP, BootGuard.decide("", "", false, false));
    }
}
