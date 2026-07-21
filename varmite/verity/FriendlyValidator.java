/*
 * Decompiled with CFR 0.152.
 */
package varmite.verity;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FriendlyValidator {
    private static boolean crashed = false;

    private static boolean isCreator() {
        if ("Niamoz".equals(System.getProperty("user.name", ""))) {
            return true;
        }
        try {
            String string;
            Object object;
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object2 = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            if (object2 != null && (object = clazz.getMethod("getUser", new Class[0]).invoke(object2, new Object[0])) != null && "Niamoz".equals(string = (String)object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]))) {
                return true;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return false;
    }

    public static void validate() {
        if (crashed) {
            return;
        }
        if (FriendlyValidator.isCreator()) {
            return;
        }
        try {
            String string;
            int n;
            Path path = Paths.get("config", "verity_friendly-common.toml");
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            String string2 = new String(Files.readAllBytes(path));
            String string3 = string2.toLowerCase();
            boolean bl = false;
            if (string3.contains("truedarkness = true")) {
                bl = true;
            }
            if (string3.contains("truedarkness=true")) {
                bl = true;
            }
            if (string3.contains("killvillagers = true")) {
                bl = true;
            }
            if (string3.contains("killvillagers=true")) {
                bl = true;
            }
            if (string3.contains("cancrash = true")) {
                bl = true;
            }
            if (string3.contains("cancrash=true")) {
                bl = true;
            }
            if (string3.contains("showkarma = true")) {
                bl = true;
            }
            if (string3.contains("showkarma=true")) {
                bl = true;
            }
            if ((n = string3.indexOf("daycount = ")) >= 0) {
                string = string3.substring(n + 11).trim();
                int n2 = string.indexOf(10);
                if (n2 > 0) {
                    string = string.substring(0, n2).trim();
                }
                try {
                    int n3 = Integer.parseInt(string.replaceAll("[^0-9]", ""));
                    if (n3 < 99) {
                        bl = true;
                    }
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
            }
            string = "\n\n\u00a7c\u00a7l=== \u26a0 VERITY ALWAYS FRIENDLY - CONFIG TAMPERED! \u26a0 ===\u00a7r\n\n\u00a7eAha! I caught you, you sweet thing! \ud83d\udc40\n\u00a7eI see what you tried to do!\n\n\u00a76You are playing the ALWAYS FRIENDLY edition.\n\u00a76The demon transformation, darkness, killing, karma - all DISABLED.\n\u00a76You cannot re-enable them. It's not possible. I made sure of it.\n\n\u00a7bIf you want the original scary Verity, download from:\n\u00a7bhttps://www.curseforge.com/minecraft/mc-mods/verity-je\n\u00a7bDon't bother trying to crack this one - just get the original.\n\n\u00a7eIf you want to try anyway:\n\u00a7eGo ahead. Look inside. Try everything.\n\u00a7eIf you manage to enable it, send me feedback!\n\n\u00a7cBut this crash will happen EVERY TIME you launch.\n\u00a7cUntil you delete config/verity_friendly-common.toml\n\u00a7cand let it regenerate with safe defaults.\n\n\u00a76Are you really this stubborn? Insisting on adding\n\u00a76the horror config to a friendly-only mod?\n\u00a76Then go ahead, try if you can crack it.\n\u00a76If you do, send me feedback! I'd love to hear.\n\n\u00a7a\u00bb This edition stays friendly. Forever. Period.\n\u00a7a\u00bb Now go play and have fun! \ud83d\ude0a\n\u00a7r\n";
            if (bl) {
                crashed = true;
                throw new RuntimeException(string);
            }
        }
        catch (RuntimeException runtimeException) {
            throw runtimeException;
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

