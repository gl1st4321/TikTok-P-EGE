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
    private static final int INK = 0xff173633, ACCENT = 0xff00665e, PAPER = 0xfff7f8f2;
    private Study study;
    private LinearLayout root, body;
    private String tab;
    private int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        if (integrated()) setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        study = new Study(this);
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
    @Override public void onResume() { super.onResume(); render(); }

    private void render() {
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
        header.addView(title);
        root.addView(header);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(dp(14),0,dp(14),0);
        root.addView(tabs);
        for (String id : new String[]{"settings","quiz"}) {
            Button b = button(id.equals("settings") ? "Настройки" : "Задания · " + study.queue().length(), () -> {tab=id;render();});
            style(b, id.equals(tab));
            tabs.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
        }
        ScrollView scroll = new ScrollView(this);
        root.addView(scroll);
        body = new LinearLayout(this);
        body.setPadding(dp(22),dp(14),dp(22),dp(24));
        body.setOrientation(1);
        scroll.addView(body);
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
    private void style(Button b,boolean filled) {
        GradientDrawable bg = new GradientDrawable(); bg.setColor(filled ? ACCENT : PAPER);
        bg.setCornerRadius(dp(12)); b.setBackground(bg); b.setTextColor(filled ? Color.WHITE : INK);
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

    private void settings() {
        if (!integrated()) {
            tiktokSetupCard();
            String list = Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            boolean active = list != null && list.contains(getPackageName()+"/");
            title(active ? "Счётчик включён" : "Подключить счётчик");
            note(active ? "Кнопка «ЕГЭ» появится поверх ленты." : "В специальных возможностях Android выбери TikTok P-EGE и включи службу счётчика.");
            body.addView(button("Специальные возможности",() -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
            note("Диагностика ленты: " + Feed.diagnostic);
        }
        title("Мои предметы");
        for (int i=0;i<Study.SUBJECTS.length;i++) {
            final int subject=i;
            CheckBox box=new CheckBox(this);
            box.setText(Study.SUBJECTS[i]); box.setChecked(study.enabled(i));
            box.setOnCheckedChangeListener((v,checked) -> study.prefs.edit().putBoolean("subject"+subject,checked).apply());
            body.addView(box);
        }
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
    private void quiz() {
        JSONObject q=study.current();
        if (q==null) {title("Очередь пуста");note("Задание появится после "+study.interval()+" пролистываний с выбранными предметами.");return;}
        note(Study.SUBJECTS[q.optInt("subject")]+(q.has("sourceUrl") ? " · Банк ФИПИ · " : " · ФИПИ 2027 · № ")+q.optString("number"));
        title(q.optString("prompt"));
        String submitted=study.prefs.getString("submitted",null);
        if(submitted==null) {
            EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Короткий ответ"); body.addView(input);
            Button check=button("Проверить",() -> {
                String value=input.getText().toString().trim();
                if(value.isEmpty()){input.setError("Введи ответ");return;}
                study.prefs.edit().putString("submitted",value).apply(); render();
            });
            style(check,true);body.addView(check);
        } else {
            String key=q.optString("answer"),kind=q.optString("kind");
            boolean right=Study.normalize(key,kind).equals(Study.normalize(submitted,kind));
            title(right ? "Верно" : "Правильный ответ: "+key);
            if(!right) note("Твой ответ: "+submitted);
            note(q.optString("why"));
            body.addView(button("Готово",() -> {
                study.complete();
                if(study.current()==null && "quiz".equals(getIntent().getStringExtra("tab"))) finish();
                else render();
            }));
        }
        int s=q.optInt("subject");
        String code=s==0?"ru":s==3?"ob":"ma";
        body.addView(button(q.has("sourceUrl") ? "Открыть банк ФИПИ" : "Открыть демоверсию ФИПИ",() -> {
            Intent source=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(
                q.optString("sourceUrl","https://doc.fipi.ru/ege/demoversii-specifikacii-kodifikatory/2027/"+code+"_11_2027.zip")));
            try { startActivity(source); } catch(android.content.ActivityNotFoundException e) {
                Toast.makeText(this,"На устройстве нет браузера",Toast.LENGTH_SHORT).show();
            }
        }));
    }
}
