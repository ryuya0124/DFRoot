package df.root;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** KMI images bundled in the original DFRoot build. */
final class KernelCompat {
    private static final Pattern RELEASE = Pattern.compile(
            "^(\\d+)\\.(\\d+)\\.\\d+.*(?:^|-)android(\\d+)(?:-|$)");

    private KernelCompat() {}

    static String supportedKmi(String release) {
        Matcher match = RELEASE.matcher(release);
        if (!match.find()) return null;
        return listedKmi("android" + match.group(3) + "-" + match.group(1) + "." + match.group(2));
    }

    static String supportedKmi(String release, String vendorRelease) {
        String direct = supportedKmi(release);
        if (direct != null || release.contains("android")) return direct;
        Matcher kernel = Pattern.compile("^(\\d+)\\.(\\d+)\\.\\d+").matcher(release);
        if (!kernel.find() || !vendorRelease.matches("\\d+")) return null;
        return listedKmi("android" + vendorRelease + "-" + kernel.group(1) + "." + kernel.group(2));
    }

    private static String listedKmi(String kmi) {
        switch (kmi) {
            case "android12-5.10":
            case "android13-5.10":
            case "android13-5.15":
            case "android14-5.15":
            case "android14-6.1":
            case "android15-6.6":
            case "android16-6.12":
            case "android17-6.18": return kmi;
            default: return null;
        }
    }
}
