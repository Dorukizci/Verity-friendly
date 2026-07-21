/*
 * Decompiled with CFR 0.152.
 */
package varmite.verity;

public class LauncherValidator {
    public static void validate() {
        String string;
        String string2 = System.getProperty("fml.ignoreInvalidMinecraftCertificates", "");
        if (string2.equalsIgnoreCase("true")) {
            LauncherValidator.crash();
        }
        if ((string = System.getProperty("java.class.path", "").toLowerCase()).contains("tlauncher") || string.contains("tlcore") || string.contains("skcraft") || string.contains("bakaxl")) {
            LauncherValidator.crash();
        }
    }

    private static void crash() {
        throw new RuntimeException("\n\n\u00a7c\u00a7l=== CRACKED LAUNCHER DETECTED ===\u00a7r\n\n\u00a7ePlease use the official Minecraft launcher, Modrinth, or CurseForge.\n\u00a7eCracked launchers are not supported.\n\u00a7r\n");
    }
}

