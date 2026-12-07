package app.pege;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Updates {
    private static final String REPO = "gl1st4321/TikTok-P-EGE";
    private static final String FILE = "TikTok-P-EGE.apk";
    private static final Pattern VERSION = Pattern.compile("v?(\\d{1,6})\\.(\\d{1,6})\\.(\\d{1,6})");

    static long version(String name) {
        Matcher match = VERSION.matcher(name);
        if (!match.matches()) return -1;
        return Long.parseLong(match.group(1)) * 1_000_000_000_000L
            + Long.parseLong(match.group(2)) * 1_000_000L + Long.parseLong(match.group(3));
    }

    static String check(String installedVersion) throws Exception {
        URL endpoint = new URL("https://api.github.com/repos/" + REPO + "/releases/latest");
        HttpURLConnection connection = (HttpURLConnection) endpoint.openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(6000);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try (InputStream stream = connection.getInputStream();
             Scanner scanner = new Scanner(stream, "UTF-8")) {
            JSONObject release = new JSONObject(scanner.useDelimiter("\\A").next());
            String tag = release.optString("tag_name");
            long installed = version(installedVersion);
            if (installed < 0 || version(tag) <= installed || release.optBoolean("draft")
                    || release.optBoolean("prerelease")) return null;
            JSONArray assets = release.getJSONArray("assets");
            String expected = "https://github.com/" + REPO + "/releases/download/" + tag + "/" + FILE;
            for (int i = 0; i < assets.length(); i++) {
                JSONObject asset = assets.getJSONObject(i);
                if (FILE.equals(asset.optString("name")) && "uploaded".equals(asset.optString("state"))
                        && expected.equals(asset.optString("browser_download_url"))) return expected;
            }
            throw new IllegalStateException("Companion APK missing");
        } finally {
            connection.disconnect();
        }
    }
}
