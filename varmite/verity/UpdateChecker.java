package varmite.verity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.concurrent.CompletableFuture;

public class UpdateChecker {

    private static final String GITHUB_REPO = "BG_THOR/friendly-verity-pack";
    private static final String API_URL = "https://api.github.com/repos/" + GITHUB_REPO + "/releases/latest";
    private static final String CURRENT_VERSION = "5.5.1";

    private static volatile String latestVersion = null;
    private static volatile boolean checked = false;

    public static void checkAsync() {
        CompletableFuture.supplyAsync(() -> {
            try {
                URI uri = new URI(API_URL);
                HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int status = conn.getResponseCode();
                if (status != 200) return null;

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();
                String tag = json.get("tag_name").getAsString();
                if (tag.startsWith("v")) tag = tag.substring(1);
                return tag;
            } catch (Exception e) {
                System.out.println("[Verity Update] Failed to check for updates: " + e.getMessage());
                return null;
            }
        }).thenAccept(version -> {
            if (version != null && !version.isEmpty()) {
                latestVersion = version;
                checked = true;
                if (isNewer(version, CURRENT_VERSION)) {
                    System.out.println("[Verity Update] New version available: " + version + " (current: " + CURRENT_VERSION + ")");
                    System.out.println("[Verity Update] Download at: https://github.com/" + GITHUB_REPO + "/releases/tag/v" + version);
                } else {
                    System.out.println("[Verity Update] Already up to date (" + CURRENT_VERSION + ")");
                }
            }
        });
    }

    public static boolean hasUpdate() {
        return checked && latestVersion != null && isNewer(latestVersion, CURRENT_VERSION);
    }

    public static String getLatestVersion() {
        return latestVersion;
    }

    public static String getCurrentVersion() {
        return CURRENT_VERSION;
    }

    private static boolean isNewer(String latest, String current) {
        String[] latestParts = latest.split("\\.");
        String[] currentParts = current.split("\\.");
        int maxLen = Math.max(latestParts.length, currentParts.length);
        for (int i = 0; i < maxLen; i++) {
            int l = i < latestParts.length ? parseIntSafe(latestParts[i]) : 0;
            int c = i < currentParts.length ? parseIntSafe(currentParts[i]) : 0;
            if (l != c) return l > c;
        }
        return false;
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { return 0; }
    }
}
