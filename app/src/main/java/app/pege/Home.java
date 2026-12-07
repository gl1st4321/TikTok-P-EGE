package app.pege;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import org.json.JSONObject;

public class Home extends Activity {
    private static final int INK = 0xff142e29, ACCENT = 0xff075b49, PAPER = 0xffeff3ee;
    private Study study;
    private LinearLayout root, body, page;
    private ScrollView scroll;
    private TextView updateStatus;
    private Button updateAction;
    private String installedVersion = "";
    private String updateUrl;
    private String updateMessage = "Проверка обновлений";
    private long checkedAt = -1;
    private boolean checking;
    private String tab;
    private int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        if (integrated()) setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        study = new Study(this);
        try { installedVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        tab = state == null ? getIntent().getStringExtra("tab") : state.getString("tab");
        if (tab == null) tab = "settings";
    }
    @Override public void onSaveInstanceState(Bundle state) { super.onSaveInstanceState(state); state.putString("tab", tab); }
    @Override public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        tab = intent.getStringExtra("tab");
        if (tab == null) tab = "settings";
    }
    @Override public void onResume() {
        super.onResume();
        render();
        if (!integrated() && (checkedAt < 0 || android.os.SystemClock.elapsedRealtime() - checkedAt > 900_000)) {
            checkUpdates();
        }
    }

    private void checkUpdates() {
        if (checking) return;
        checking = true;
        updateMessage = "Проверяем GitHub…";
        showUpdateStatus();
        new Thread(() -> {
            String result = null;
            String message;
            try {
                result = Updates.check(installedVersion);
                message = result == null ? "Установлена последняя версия"
                    : "Доступна версия " + android.net.Uri.parse(result).getPathSegments().get(4).substring(1);
            } catch (Exception e) {
                message = "Не удалось проверить обновления";
            }
            String download = result;
            String status = message;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                checking = false;
                checkedAt = android.os.SystemClock.elapsedRealtime();
                updateUrl = download;
                updateMessage = status;
                showUpdateStatus();
            });
        }, "release-check").start();
    }

    private void showUpdateStatus() {
        if (updateStatus == null || updateAction == null) return;
        updateStatus.setText(updateMessage);
        updateAction.setText(updateUrl == null ? "Проверить обновления" : "Скачать обновление");
        updateAction.setEnabled(!checking);
    }

    private void render() {
        updateStatus = null;
        updateAction = null;
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(PAPER);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
            return insets;
        });
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(root);
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20),dp(12),dp(20),dp(8));
        ImageView avatar = new ImageView(this);
        if (integrated()) {
            try (java.io.InputStream in = getAssets().open("pege-sheep.png")) {
                avatar.setImageBitmap(android.graphics.BitmapFactory.decodeStream(in));
            } catch (java.io.IOException ignored) {}
        } else avatar.setImageResource(R.drawable.sheep);
        header.addView(avatar,dp(48),dp(48));
        TextView title = label("TikTok P-EGE",24,true);
        title.setPadding(dp(12),0,0,0);
        LinearLayout identity = new LinearLayout(this);
        identity.setOrientation(1);
        identity.setPadding(dp(12), 0, 0, 0);
        title.setPadding(0, 0, 0, 0);
        identity.addView(title);
        TextView subtitle = label("ЕГЭ между роликами", 14, false);
        subtitle.setTextColor(0xff48645a);
        identity.addView(subtitle);
        header.addView(identity);
        root.addView(header);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(dp(14),0,dp(14),0);
        root.addView(tabs);
        for (String id : new String[]{"settings","quiz"}) {
            Button b = button(id.equals("settings") ? "Настройки" : "Задания · " + study.queue().length(), () -> {tab=id;render();});
            style(b, id.equals(tab));
            tabs.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
        }
        scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        page = new LinearLayout(this);
        page.setPadding(dp(18), dp(12), dp(18), dp(24));
        page.setOrientation(1);
        scroll.addView(page);
        body = page;
        if ("quiz".equals(tab)) quiz(); else settings();
    }
    private TextView label(String text,int size,boolean bold) {
        TextView v = new TextView(this);
        v.setText(text); v.setTextSize(size); v.setTextColor(INK);
        if (bold) v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }
    private void title(String text) {
        TextView v = label(text,20,true);
        v.setPadding(0,dp(18),0,dp(6)); body.addView(v);
    }
    private void note(String text) { body.addView(label(text,16,false)); }
    private Button button(String text,Runnable action) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false);
        b.setOnClickListener(v -> action.run()); return b;
    }
    private GradientDrawable surface(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        return bg;
    }
    private void style(Button b, boolean filled) {
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(filled ? 0x33ffffff : 0x17075b49),
            surface(filled ? ACCENT : 0xffe1ebe1, 14), null));
        b.setTextColor(filled ? Color.WHITE : INK);
    }
    private void section(int color) {
        body = new LinearLayout(this);
        body.setOrientation(1);
        body.setPadding(dp(18), dp(12), dp(18), dp(16));
        body.setBackground(surface(color, 22));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        page.addView(body, params);
    }
    private boolean integrated() { return !getPackageName().equals("app.pege"); }
    private void tiktokSetupCard() {
        Intent client = getPackageManager().getLaunchIntentForPackage("com.zhiliaoapp.musically");
        if (client == null) client = getPackageManager().getLaunchIntentForPackage("com.ss.android.ugc.trill");
        final Intent installedClient = client;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(12));
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(0xffe4f2eb);
        panel.setCornerRadius(dp(18));
        card.setBackground(panel);
        body.addView(card);

        card.addView(label("TikTok You", 24, true));
        TextView description = label(installedClient == null
            ? "Скачай APK с сайта авторов и установи его. Затем вернись сюда и включи счётчик."
            : "TikTok уже установлен. Можно открыть его и перейти в ленту.", 16, false);
        description.setPadding(0, dp(6), 0, dp(12));
        card.addView(description);

        Button primary = button(installedClient == null ? "Скачать TikTok You" : "Открыть TikTok",
            () -> openExternal(installedClient == null ? link("https://ttyou.app/go/direct/") : installedClient));
        primary.setMinHeight(dp(48));
        primary.setTextSize(16);
        style(primary, true);
        card.addView(primary);

        Button sources = button(installedClient == null ? "Другие способы загрузки" : "Страница TikTok You",
            () -> openExternal(link("https://ttyou.app/#download")));
        sources.setMinHeight(dp(48));
        LinearLayout.LayoutParams sourceParams = new LinearLayout.LayoutParams(-1, -2);
        sourceParams.topMargin = dp(8);
        card.addView(sources, sourceParams);

        Button playStore = button("Официальный TikTok в Google Play", () -> {
            String url = "https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically";
            try { startActivity(link(url).setPackage("com.android.vending")); }
            catch (android.content.ActivityNotFoundException missingStore) { openExternal(link(url)); }
        });
        playStore.setMinHeight(dp(48));
        body.addView(playStore);
    }

    private Intent link(String url) {
        return new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
    }

    private void openExternal(Intent intent) {
        try { startActivity(intent); }
        catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "Не удалось открыть. Проверь, что установлен браузер или TikTok.", Toast.LENGTH_LONG).show();
        }
    }

    private void updatesCard() {
        section(Color.WHITE);
        title("Версия " + installedVersion);
        updateStatus = label(updateMessage, 16, false);
        updateStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        body.addView(updateStatus);
        updateAction = button("", () -> {
            if (updateUrl == null) checkUpdates(); else openExternal(link(updateUrl));
        });
        updateAction.setMinHeight(dp(48));
        style(updateAction, true);
        body.addView(updateAction);
        showUpdateStatus();
    }

    private void settings() {
        if (!integrated()) {
            section(Color.WHITE);
            tiktokSetupCard();
            updatesCard();
            String list = Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            boolean active = list != null && list.contains(getPackageName()+"/");
            section(Color.WHITE);
            title(active ? "Счётчик включён" : "Подключить счётчик");
            note(active ? "Кнопка «ЕГЭ» появится поверх ленты." : "В специальных возможностях Android выбери TikTok P-EGE и включи службу счётчика.");
            body.addView(button("Специальные возможности",() -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
            note("Диагностика ленты: " + Feed.diagnostic);
        }
        section(Color.WHITE);
        title("Мои предметы");
        primaryAction("Только русский и общество", () -> {
            android.content.SharedPreferences.Editor edit = study.prefs.edit();
            for (int subject = 0; subject < Study.SUBJECTS.length; subject++) {
                edit.putBoolean("subject" + subject, subject == 0 || subject == 3);
            }
            edit.apply();
            render();
        });
        for (int subject : new int[]{0, 3, 2, 1}) {
            CheckBox box = new CheckBox(this);
            box.setText(Study.SUBJECTS[subject]);
            box.setTextSize(16);
            box.setMinHeight(dp(48));
            box.setChecked(study.enabled(subject));
            box.setOnCheckedChangeListener((v, checked) ->
                study.prefs.edit().putBoolean("subject" + subject, checked).apply());
            body.addView(box);
        }
        section(Color.WHITE);
        title("Когда показывать задание");
        RadioGroup group=new RadioGroup(this);
        String[] modes={"Сразу после пролистываний","Копить и решать позже"};
        for (int i=0;i<modes.length;i++) {
            final boolean immediate=i==0;
            RadioButton radio=new RadioButton(this); radio.setText(modes[i]); group.addView(radio);
            radio.setChecked(study.prefs.getBoolean("immediate",true)==immediate);
            radio.setOnClickListener(v -> study.prefs.edit().putBoolean("immediate",immediate).apply());
        }
        body.addView(group);
        title("Пролистываний на одно задание");
        EditText interval=new EditText(this); interval.setSingleLine(true); interval.setInputType(InputType.TYPE_CLASS_NUMBER);
        interval.setText(String.valueOf(study.interval())); body.addView(interval);
        body.addView(button("Сохранить интервал",() -> {
            int value;
            try { value=Integer.parseInt(interval.getText().toString()); }
            catch(NumberFormatException e) { value=0; }
            if(value<1 || value>9999){interval.setError("Введи число от 1 до 9999");return;}
            study.prefs.edit().putInt("interval",value).putInt("progress", Math.min(value-1,study.prefs.getInt("progress",0))).apply();
            Toast.makeText(this,"Интервал сохранён",Toast.LENGTH_SHORT).show();
        }));
        if (integrated()) return;
        section(Color.WHITE);
        title("Другой пакет TikTok You");
        note("Если у клона другое имя пакета, укажи его здесь.");
        EditText pkg=new EditText(this); pkg.setSingleLine(true); pkg.setHint("com.example.tiktok");
        pkg.setText(study.prefs.getString("customPackage","")); body.addView(pkg);
        body.addView(button("Сохранить пакет",() -> {
            String name=pkg.getText().toString().trim();
            if(!name.isEmpty() && !name.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")){
                pkg.setError("Проверь имя пакета"); return;
            }
            study.prefs.edit().putString("customPackage",name).apply();
            Toast.makeText(this,"Сохранено",Toast.LENGTH_SHORT).show();
        }));
    }
    private void primaryAction(String text, Runnable action) {
        Button b = button(text, action);
        style(b, true);
        b.setMinHeight(dp(52));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        body.addView(b, params);
    }

    private void submitAnswer(String value) {
        study.prefs.edit().putString("submitted", value.trim()).apply();
        render();
    }

    private void quiz() {
        JSONObject question = study.current();
        if (question == null) {
            section(Color.WHITE);
            title("Очередь пуста");
            note("Задание появится после " + study.interval() + " пролистываний с выбранными предметами.");
            return;
        }

        int subject = question.optInt("subject");
        String number = question.optString("number");
        boolean openBank = question.has("sourceUrl");
        section(0xffdceee0);
        TextView subjectLabel = label(Study.SUBJECTS[subject], 16, true);
        subjectLabel.setTextColor(ACCENT);
        body.addView(subjectLabel);
        title(openBank ? "Код ФИПИ " + number : "Задание № " + number);
        note(openBank ? "Открытый банк ФИПИ" : "Демоверсия ФИПИ 2027");

        String prompt = question.optString("prompt");
        String kind = question.optString("kind");
        String answer = question.optString("answer");
        String submitted = study.prefs.getString("submitted", null);
        section(Color.WHITE);
        title("Условие");
        java.util.regex.Matcher options = java.util.regex.Pattern
            .compile("(?m)^([1-9])\\)\\s+").matcher(prompt);
        java.util.ArrayList<Integer> starts = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> content = new java.util.ArrayList<>();
        java.util.ArrayList<String> digits = new java.util.ArrayList<>();
        while ("set".equals(kind) && options.find()) {
            starts.add(options.start());
            content.add(options.end());
            digits.add(options.group(1));
        }
        boolean selectable = digits.size() >= 2 && new java.util.HashSet<>(digits).size() == digits.size();
        for (char digit : answer.toCharArray()) selectable &= digits.contains(String.valueOf(digit));
        if (selectable) {
            showOptions(prompt, starts, content, digits, submitted, answer);
        } else {
            promptText(prompt);
            if (submitted == null) showAnswerField(kind);
        }
        if (submitted != null) {
            boolean correct = Study.normalize(answer, kind).equals(Study.normalize(submitted, kind));
            section(correct ? 0xffe0f2e6 : 0xffffefdc);
            View review = body;
            title(correct ? "Верно" : "Разбор ответа");
            if (!correct) note("Твой ответ — " + submitted);
            note("Правильный ответ — " + answer);
            promptText(question.optString("why"));
            primaryAction(study.queue().length() > 1 ? "Следующее задание" : "Готово", () -> {
                study.complete();
                if (study.current() == null && "quiz".equals(getIntent().getStringExtra("tab"))) finish();
                else render();
            });
            scroll.post(() -> {
                scroll.smoothScrollTo(0, review.getTop());
                review.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
            });
        }
        String code = subject == 0 ? "ru" : subject == 3 ? "ob" : "ma";
        body.addView(button(openBank ? "Открыть банк ФИПИ" : "Открыть демоверсию ФИПИ",
            () -> openExternal(link(question.optString("sourceUrl",
                "https://doc.fipi.ru/ege/demoversii-specifikacii-kodifikatory/2027/" + code + "_11_2027.zip")))));
    }

    private void promptText(String text) {
        TextView view = label(text, 17, false);
        view.setTextIsSelectable(true);
        view.setLineSpacing(dp(4), 1);
        view.setPadding(0, dp(8), 0, dp(8));
        body.addView(view);
    }

    private void showOptions(String prompt, java.util.List<Integer> starts,
                             java.util.List<Integer> content, java.util.List<String> digits,
                             String submitted, String answer) {
        promptText(prompt.substring(0, starts.get(0)).trim());
        java.util.ArrayList<CheckBox> boxes = new java.util.ArrayList<>();
        for (int i = 0; i < digits.size(); i++) {
            int end = i + 1 == digits.size() ? prompt.length() : starts.get(i + 1);
            String digit = digits.get(i);
            String option = digit + ". " + prompt.substring(content.get(i), end).trim();
            if (submitted != null && answer.contains(digit)) option += "\nВерный вариант";
            CheckBox box = new CheckBox(this);
            box.setText(option);
            box.setTextSize(16);
            box.setMinHeight(dp(48));
            box.setPadding(dp(6), dp(8), dp(8), dp(8));
            if (submitted != null) {
                box.setClickable(false);
                box.setFocusable(false);
            }
            box.setChecked(submitted != null && submitted.contains(digit));
            box.setBackground(surface(submitted != null && answer.contains(digit)
                ? 0xffdceee0 : 0xfff0f4ee, 12));
            LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, -2);
            row.bottomMargin = dp(8);
            body.addView(box, row);
            boxes.add(box);
        }
        if (submitted != null) return;
        TextView feedback = label("", 15, false);
        body.addView(feedback);
        primaryAction("Проверить ответ", () -> {
            StringBuilder selected = new StringBuilder();
            for (int i = 0; i < boxes.size(); i++) {
                if (boxes.get(i).isChecked()) selected.append(digits.get(i));
            }
            if (selected.length() == 0) feedback.setText("Выбери хотя бы один вариант.");
            else submitAnswer(selected.toString());
        });
    }

    private void showAnswerField(String kind) {
        note("number".equals(kind) ? "Введи число" : "word".equals(kind) ? "Введи слово" : "Введи цифры без запятых");
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setMinHeight(dp(48));
        if ("number".equals(kind)) {
            input.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789-−.,"));
            input.setRawInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_SIGNED | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        } else if (!"word".equals(kind)) input.setInputType(InputType.TYPE_CLASS_NUMBER);
        body.addView(input);
        primaryAction("Проверить ответ", () -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) input.setError("Введи ответ");
            else submitAnswer(value);
        });
    }
}
