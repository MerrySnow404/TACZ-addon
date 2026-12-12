package com.mafuyu404.taczaddon.compat.tacz;

import com.mafuyu404.taczaddon.compat.tacz.contract.TaczFeature;

import static com.mafuyu404.taczaddon.compat.tacz.TaczCompatibilityProfile.*;

/** Runs against the actual TaCZ dependency without launching Minecraft. */
public final class TaczCompatibilityCheck {
    public static void main(String[] args) {
        expect(TACZ_1_1_8_HOTFIX, "1.1.8-hotfix", "1.1.8-hotfix2", "1.1.8-hotfix10");
        expect(TACZ_1_2_0, "1.2.0", "1.2.0-hotfix", "1.2.0-hotfix2", "1.2.1", " 1.2.10-HOTFIX3 ");
        expect(UNKNOWN, null, "", "1.1.8", "1.1.9", "1.2", "1.2.1-beta", "1.2.0-hotfix2-dev",
                "1.3.0", "1.20.0", "2.2.0");

        var version = TaczVersionReader.resolve();
        if (version.profile() == UNKNOWN) throw new AssertionError(version);
        for (var feature : TaczFeature.values()) {
            var contract = TaczContractRegistry.contractFor(feature, version.profile());
            if (contract == null) continue;
            var result = TaczBinaryProbe.inspect(contract);
            if (!result.passed()) throw new AssertionError(feature + " " + result.detail());
        }
        System.out.println("Checked TaCZ " + version.implementationVersion());
    }

    private static void expect(TaczCompatibilityProfile expected, String... versions) {
        for (String version : versions) {
            if (TaczVersionReader.profileForVersion(version) != expected) {
                throw new AssertionError("Unexpected profile for " + version);
            }
        }
    }
}
