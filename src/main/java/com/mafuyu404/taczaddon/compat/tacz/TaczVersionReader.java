package com.mafuyu404.taczaddon.compat.tacz;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.regex.Pattern;

final class TaczVersionReader {
    private static final String TACZ_CLASS_RESOURCE =
            "com/tacz/guns/api/item/IGun.class";
    // Forge ranges can also admit qualifiers such as 1.2.1-beta.
    // Only select an adapter for release and hotfix builds.
    private static final Pattern RELEASE_120 = Pattern.compile(
            "1\\.2\\.[0-9]+(?:-hotfix[0-9]*)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern HOTFIX_118 = Pattern.compile(
            "1\\.1\\.8-hotfix[0-9]*", Pattern.CASE_INSENSITIVE);

    private TaczVersionReader() {
    }

    static TaczCompatibilityProfile profileForVersion(String version) {
        if (version == null) return TaczCompatibilityProfile.UNKNOWN;
        String value = version.trim();
        if (RELEASE_120.matcher(value).matches()) {
            return TaczCompatibilityProfile.TACZ_1_2_0;
        }
        if (HOTFIX_118.matcher(value).matches()) {
            return TaczCompatibilityProfile.TACZ_1_1_8_HOTFIX;
        }
        return TaczCompatibilityProfile.UNKNOWN;
    }

    static VersionResolution resolve() {
        ClassLoader loader = TaczVersionReader.class.getClassLoader();
        URL classResource = loader.getResource(TACZ_CLASS_RESOURCE);
        if (classResource == null) {
            return new VersionResolution(
                    false,
                    "unknown",
                    TaczCompatibilityProfile.UNKNOWN
            );
        }

        String version = readVersionFromTaczSource(loader);
        return new VersionResolution(
                true,
                version,
                profileForVersion(version)
        );
    }

    private static String readVersionFromTaczSource(
            ClassLoader loader
    ) {
        try {
            Enumeration<URL> manifests =
                    loader.getResources("META-INF/MANIFEST.MF");
            String fallbackVersion = null;
            while (manifests.hasMoreElements()) {
                URL manifest = manifests.nextElement();
                String version = readManifestVersion(manifest);
                if (version != null) {
                    if (belongsToTaczSource(manifest)) {
                        return version.trim();
                    }
                    if (fallbackVersion == null) {
                        fallbackVersion = version;
                    }
                }
            }
            if (fallbackVersion != null) {
                return fallbackVersion.trim();
            }
        } catch (IOException ignored) {
            return "unknown";
        }
        return "unknown";
    }

    private static boolean belongsToTaczSource(URL manifest)
            throws IOException {
        String external = manifest.toExternalForm();
        int marker = external.lastIndexOf(
                "!/META-INF/MANIFEST.MF"
        );
        if (marker < 0) {
            return false;
        }

        URL sourceRoot = new URL(external.substring(0, marker + 2));
        try (InputStream stream = new URL(
                sourceRoot,
                TACZ_CLASS_RESOURCE
        ).openStream()) {
            return stream != null;
        }
    }

    private static String readManifestVersion(URL manifest)
            throws IOException {
        try (InputStream stream = manifest.openStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             stream,
                             StandardCharsets.ISO_8859_1
                     )
             )) {
            boolean tacz = false;
            String version = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Implementation-Title:")) {
                    tacz = "tacz".equalsIgnoreCase(
                            line.substring(
                                    "Implementation-Title:".length()
                            ).trim()
                    );
                } else if (line.startsWith("Implementation-Version:")) {
                    version = line.substring(
                            "Implementation-Version:".length()
                    ).trim();
                }
            }
            return tacz ? version : null;
        }
    }

    record VersionResolution(
            boolean present,
            String implementationVersion,
            TaczCompatibilityProfile profile
    ) {
    }
}
