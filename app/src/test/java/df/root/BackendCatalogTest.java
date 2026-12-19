package df.root;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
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

    @Test public void taggedNextSpoofedUapi5CannotUsePinnedUapi7Backend() {
        assertFalse(BackendCatalog.compatibleSpoofedNextVersion(33355));
        assertTrue(BackendCatalog.compatibleSpoofedNextVersion(33764));
    }

    @Test public void upstreamKmiImagesRemainAvailable() {
        assertEquals("android12-5.10", KernelCompat.supportedKmi("5.10.220-android12-9"));
        assertEquals("android13-5.10", KernelCompat.supportedKmi("5.10.220-android13-9"));
        assertEquals("android13-5.15", KernelCompat.supportedKmi("5.15.191-android13-8"));
        assertEquals("android14-5.15", KernelCompat.supportedKmi("5.15.191-android14-8"));
        assertEquals("android14-6.1", KernelCompat.supportedKmi("6.1.100-android14-11"));
        assertEquals("android15-6.6", KernelCompat.supportedKmi("6.6.89-android15-7"));
        assertEquals("android16-6.12", KernelCompat.supportedKmi("6.12.30-android16-5-pd30ff70-abogki-4k"));
        assertEquals("android17-6.18", KernelCompat.supportedKmi("6.18.5-android17-1"));
        assertNull(KernelCompat.supportedKmi("6.1.100-android15-3"));
        assertNull(KernelCompat.supportedKmi("6.12.30-android16x"));
        assertEquals("android15-6.6", KernelCompat.supportedKmi("6.6.89-custom", "15"));
        assertNull(KernelCompat.supportedKmi("6.6.89-android16-custom", "15"));
    }
}
