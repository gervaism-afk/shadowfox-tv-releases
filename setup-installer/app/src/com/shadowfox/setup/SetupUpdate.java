package com.shadowfox.setup;

import java.net.URI;
import org.json.JSONObject;

/** A signed Setup release still has to match the installed app's identity. */
public final class SetupUpdate {
    public static final String PACKAGE = "com.shadowfox.setup";
    public static JSONObject parse(String body, String installedSigner) throws Exception {
        JSONObject release = new JSONObject(body);
        if (release.getInt("schemaVersion") != 1 || !PACKAGE.equals(release.getString("packageName")))
            throw new SecurityException("Invalid Setup release identity");
        String version = release.getString("version");
        if (version.trim().isEmpty() || version.length() > 40 || version.matches("(?s).*[\\p{Cntrl}].*"))
            throw new SecurityException("Invalid Setup version");
        if (release.getLong("versionCode") < 1 || release.getInt("minSdk") < 24 || release.getInt("minSdk") > 100)
            throw new SecurityException("Invalid Setup requirements");
        String certificate = release.getString("certificateSha256");
        if (!certificate.matches("[a-f0-9]{64}") || !certificate.equals(installedSigner))
            throw new SecurityException("Setup update signer does not match this installation");
        URI url = new URI(release.getString("url"));
        if (!"https".equals(url.getScheme()) || url.getHost() == null || url.getUserInfo() != null
                || url.getFragment() != null || release.getString("url").length() > 2048)
            throw new SecurityException("Invalid Setup download address");
        if (!release.getString("sha256").matches("[a-f0-9]{64}") || release.getLong("size") < 1
                || release.getLong("size") > 134217728L)
            throw new SecurityException("Invalid Setup integrity data");
        release.put("name", "ShadowFox TV Setup");
        return release;
    }
    public static boolean newer(long releaseCode, long installedCode) {
        return releaseCode > installedCode;
    }
}
