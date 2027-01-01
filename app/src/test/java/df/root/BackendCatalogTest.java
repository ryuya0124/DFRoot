package df.root;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class BackendCatalogTest {
    @Test public void sameKmiSamsungModelsCanTryPinnedBackend() {
        String release = "6.12.69-android16-6-p342046c-abogkiS948QOPS1BZK6-4k";
        assertTrue(BackendCatalog.samsungPinnedCandidate(
                "samsung", release, "arm64-v8a", 37, 4096));
        assertTrue(BackendCatalog.samsungPinnedCandidate(
                "SAMSUNG", "6.12.76-android16-7-abF976B-4k", "arm64-v8a", 36, 4096));
        assertFalse(BackendCatalog.samsungPinnedCandidate(
                "google", release, "arm64-v8a", 37, 4096));
        assertFalse(BackendCatalog.samsungPinnedCandidate(
                "samsung", release, "arm64-v8a", 37, 16384));
        assertFalse(BackendCatalog.samsungPinnedCandidate(
                "samsung", release, "armeabi-v7a", 37, 4096));
        assertFalse(BackendCatalog.samsungPinnedCandidate(
                "samsung", release, "arm64-v8a", 35, 4096));
        assertFalse(BackendCatalog.samsungPinnedCandidate(
                "samsung", "6.6.69-android15-6-abS25-4k", "arm64-v8a", 36, 4096));
    }

    @Test public void officialKernelSu332MatchesBundledUapi7() {
        assertTrue(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32767));
    }

    @Test public void olderSamsungManagerIsRejectedBeforeRoot() {
        assertFalse(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32687));
    }

    @Test public void unknownFutureManagerNeedsReview() {
        assertFalse(BackendCatalog.compatibleVersion("me.weishu.kernelsu", 32773));
    }

    @Test public void nextManagerRequires350OrNewer() {
        assertFalse(BackendCatalog.compatibleVersion("com.rifsxd.ksunext", 33355));
        assertFalse(BackendCatalog.compatibleVersion("com.rifsxd.ksunext", 33764));
        assertTrue(BackendCatalog.compatibleVersion("com.rifsxd.ksunext", 33808));
    }

    @Test public void nextManagersUse350Uapi7() {
        assertFalse(BackendCatalog.compatibleSpoofedNextVersion(33355));
        assertFalse(BackendCatalog.compatibleSpoofedNextVersion(33764));
        assertTrue(BackendCatalog.compatibleSpoofedNextVersion(33808));
        assertTrue(BackendCatalog.compatibleSpoofedNextVersion(33809));
        assertTrue(BackendCatalog.compatibleVersion("com.rifsxd.ksunext", 33809));
        assertTrue(BackendCatalog.nextVersionAtLeast350("v3.5.0-spoofed"));
        assertTrue(BackendCatalog.nextVersionAtLeast350("v3.5.1-spoofed"));
        assertTrue(BackendCatalog.nextVersionAtLeast350("v3.6.0"));
        assertFalse(BackendCatalog.nextVersionAtLeast350("v3.4.9-spoofed"));
        assertEquals(7, BackendCatalog.requiredUapi("com.rifsxd.ksunext"));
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
