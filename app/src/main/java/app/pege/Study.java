package app.pege;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

final class Study {
    static final String[] SUBJECTS = {"Русский язык", "Математика · база", "Математика · профиль", "Обществознание"};
    final SharedPreferences prefs;
    final JSONArray bank;

    Study(Context context) {
        prefs = context.getSharedPreferences("study", Context.MODE_PRIVATE);
        try (InputStream input = context.getAssets().open("bank.json");
             Scanner scanner = new Scanner(input, "UTF-8")) {
            bank = new JSONArray(scanner.useDelimiter("\\A").next());
        } catch (Exception e) { throw new IllegalStateException("Не удалось открыть задания", e); }
    }

    int interval() { return prefs.getInt("interval", 10); }
    boolean enabled(int subject) { return prefs.getBoolean("subject" + subject, true); }
    JSONArray queue() {
        try { return new JSONArray(prefs.getString("queue", "[]")); }
        catch (JSONException e) { throw new IllegalStateException(e); }
    }

    boolean swipe() {
        ArrayList<Integer> subjects = new ArrayList<>();
        for (int i = 0; i < SUBJECTS.length; i++) if (enabled(i)) subjects.add(i);
        if (subjects.isEmpty()) return false;
        int progress = prefs.getInt("progress", 0) + 1;
        if (progress < interval()) {
            prefs.edit().putInt("progress", progress).apply();
            return false;
        }
        int last = prefs.getInt("lastSubject", -1);
        int subject = subjects.get(0);
        for (int i : subjects) if (i > last) { subject = i; break; }
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < bank.length(); i++)
            if (bank.optJSONObject(i).optInt("subject") == subject) candidates.add(i);
        int cursor = prefs.getInt("next" + subject, 0) % candidates.size();
        String id = bank.optJSONObject(candidates.get(cursor)).optString("id");
        JSONArray queue = queue().put(id);
        prefs.edit().putInt("progress", 0).putInt("lastSubject", subject)
            .putInt("next" + subject, (cursor + 1) % candidates.size()).putString("queue", queue.toString()).apply();
        return true;
    }

    JSONObject current() {
        String id = queue().optString(0);
        for (int i = 0; i < bank.length(); i++) {
            JSONObject q = bank.optJSONObject(i);
            if (id.equals(q.optString("id"))) return q;
        }
        return null;
    }

    void complete() {
        JSONArray pending = queue();
        pending.remove(0);
        prefs.edit().putString("queue", pending.toString()).remove("submitted").apply();
    }

    static String normalize(String text, String kind) {
        String value = text.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "").replace('ё','е');
        if ("number".equals(kind)) {
            try { return new java.math.BigDecimal(value.replace(',', '.').replace('−', '-')).stripTrailingZeros().toPlainString(); }
            catch (NumberFormatException ignored) { return value; }
        }
        if ("set".equals(kind)) {
            char[] chars = value.toCharArray();
            Arrays.sort(chars);
            return new String(chars);
        }
        return value;
    }
}
