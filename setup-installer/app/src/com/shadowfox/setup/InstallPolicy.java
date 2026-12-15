package com.shadowfox.setup;

import java.util.Locale;

/** Pure policy shared by UI, verification, and JVM regression tests. */
public final class InstallPolicy {
    public static boolean fireTv(String manufacturer, String model, boolean fireFeature) {
        return fireFeature || "amazon".equalsIgnoreCase(manufacturer) || model.toUpperCase(Locale.ROOT).startsWith("AFT");
    }
    public static boolean supported(int sdk,int minimum){return minimum>0 && sdk>=minimum;}
    public static boolean satisfied(long installed, long requested, boolean trusted) {
        return trusted && installed >= requested;
    }
    public static void verify(String expectedPackage, String actualPackage, long expectedVersion,
                              long actualVersion, String expectedSigner, String actualSigner) {
        if (!expectedPackage.equals(actualPackage)) throw new SecurityException("Downloaded app has the wrong package.");
        if (expectedVersion != actualVersion) throw new SecurityException("Downloaded app has the wrong version.");
        if (!expectedSigner.equalsIgnoreCase(actualSigner)) throw new SecurityException("Downloaded app has the wrong signing certificate.");
    }
    private InstallPolicy() {}
}
