package df.root;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class BackendCatalogTest {
    @Test public void officialKernelSu332MatchesBundledUapi7() {
        assertTrue(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32767));
    }

    @Test public void olderSamsungManagerIsRejectedBeforeRoot() {
        assertFalse(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32687));
    }

    @Test public void unknownFutureManagerNeedsReview() {
        assertFalse(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32773));
    }

    @Test public void installedNextManagerMatchesPinnedBackend() {
        assertTrue(BackendCatalog.compatibleVersion("com.rifsxd.ksunext", 33764));
    }
}
