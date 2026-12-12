package com.noor.quran.ocean;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.io.*;

public class MainActivity extends Activity {
    int page = 1;
    int fontSize = 23;
    int cyan = Color.rgb(91,225,235);
    int pearl = Color.rgb(226,246,248);
    int dark = Color.rgb(4,24,43);
    Typeface quranFont;
    LinearLayout root, content;
    TextView pageNumber;
    SharedPreferences prefs;

    int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + .5f);
    }

    GradientDrawable gradient(int a, int b, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{a,b}
        );
        d.setCornerRadius(dp(radius));
        if(stroke != 0) d.setStroke(dp(1),stroke);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(true);
        return t;
    }

    TextView glassButton(String value) {
        TextView t = text(value,17,pearl);
        t.setPadding(dp(17),dp(12),dp(17),dp(12));
        t.setBackground(gradient(
            Color.argb(150,64,153,177),
            Color.argb(65,5,35,66),
            22,Color.argb(155,117,228,237)
        ));
        t.setElevation(dp(7));
        t.setShadowLayer(dp(5),0,dp(3),Color.argb(80,75,220,235));
        t.setClickable(true);
        t.setFocusable(true);
        t.setOnTouchListener((v,e) -> {
            if(e.getAction()==android.view.MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(.95f).scaleY(.95f).setDuration(100).start();
            } else if(e.getAction()==android.view.MotionEvent.ACTION_UP ||
                      e.getAction()==android.view.MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
            }
            return false;
        });
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(3,20,36));
        getWindow().setNavigationBarColor(Color.rgb(3,20,36));
        prefs = getSharedPreferences("noor_ocean",MODE_PRIVATE);
        page = prefs.getInt("last_page",1);
        fontSize = prefs.getInt("font_size",23);
        try {
            quranFont = Typeface.createFromAsset(getAssets(),"fonts/UthmanicHafs.ttf");
        } catch(Exception e) {}
        showHome();
    }

    void base(String title) {
        FrameLayout stage = new FrameLayout(this);
        stage.addView(new OceanBackground(this), new FrameLayout.LayoutParams(-1,-1));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(15),dp(18),dp(12));
        root.setBackgroundColor(Color.TRANSPARENT);
        stage.addView(root, new FrameLayout.LayoutParams(-1,-1));
        setContentView(stage);

        TextView heading = text(title,23,pearl);
        heading.setTypeface(null,Typeface.BOLD);
        heading.setPadding(0,dp(8),0,dp(18));
        root.addView(heading);
    }

    void showHome() {
        base("۞ نُورُ القُرآن ۞");

        TextView subtitle = text("O C E A N   G L A S S",12,cyan);
        root.addView(subtitle);

        TextView hero = text("رحلتك مع القرآن الكريم",25,pearl);
        hero.setTypeface(null,Typeface.BOLD);
        hero.setPadding(0,dp(45),0,dp(12));
        root.addView(hero);

        TextView desc = text("سكينة • تدبّر • نور",15,
            Color.rgb(160,205,218));
        root.addView(desc);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(20),dp(25),dp(20),dp(25));
        card.setBackground(gradient(
            Color.argb(135,29,104,132),
            Color.argb(95,9,48,79),
            28,Color.argb(125,99,218,231)
        ));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
            -1,dp(190));
        cp.setMargins(0,dp(35),0,dp(20));
        root.addView(card,cp);

        TextView mark = text("۞",44,cyan);
        card.addView(mark);

        TextView label = text("مصحف المدينة المنورة",20,pearl);
        label.setPadding(0,dp(8),0,dp(5));
        card.addView(label);

        TextView pages = text("604 صفحة • بالرسم العثماني",13,
            Color.rgb(170,215,225));
        card.addView(pages);

        TextView open = glassButton("ابدأ القراءة  ←");
        open.setTextSize(18);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(
            -1,dp(58));
        op.setMargins(0,dp(12),0,dp(12));
        root.addView(open,op);
        open.setOnClickListener(v -> showReader());

        TextView saved = glassButton("الانتقال إلى آخر إشارة مرجعية");
        root.addView(saved,new LinearLayout.LayoutParams(-1,dp(52)));
        saved.setOnClickListener(v -> {
            page = prefs.getInt("bookmark",1);
            showReader();
        });

        TextView index = glassButton("۞ فهرس السور");
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1,dp(54));
        ip.setMargins(0,dp(10),0,0);
        root.addView(index,ip);
        index.setOnClickListener(v -> showSurahIndex());

        TextView settings = glassButton("إعدادات القراءة  ⚙");
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1,dp(54));
        ep.setMargins(0,dp(10),0,0);
        root.addView(settings,ep);
        settings.setOnClickListener(v -> showReaderSettings());

        TextView juz = glassButton("فهرس الأجزاء الثلاثين");
        LinearLayout.LayoutParams jp = new LinearLayout.LayoutParams(-1,dp(54));
        jp.setMargins(0,dp(10),0,0);
        root.addView(juz,jp);
        juz.setOnClickListener(v -> showJuzIndex());

        TextView last = text("آخر صفحة: "+prefs.getInt("last_page",1),
            13,Color.rgb(150,195,210));
        last.setPadding(0,dp(22),0,0);
        root.addView(last);
    }

    void showReader() {
        prefs.edit().putInt("last_page",page).apply();
        base("۞ نُورُ القُرآن ۞");

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER);
        top.setPadding(dp(10),dp(8),dp(10),dp(8));
        top.setBackground(gradient(
            Color.argb(100,35,107,133),
            Color.argb(55,12,53,82),
            20,Color.argb(80,105,220,231)
        ));
        root.addView(top,new LinearLayout.LayoutParams(-1,dp(45)));

        TextView info = text("المصحف الشريف   •   صفحة "+page,
            14,pearl);
        top.addView(info);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
            -1,0,1);
        sp.setMargins(0,dp(12),0,dp(12));
        root.addView(scroll,sp);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(8),dp(14),dp(8),dp(14));
        scroll.addView(content);

        loadPage();

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(0,dp(8),0,dp(5));
        root.addView(controls);

        TextView previous = glassButton("❮");
        TextView next = glassButton("❯");
        pageNumber = glassButton(String.valueOf(page));
        TextView bookmark = glassButton("۞");

        controls.addView(previous);
        addSpace(controls);
        controls.addView(pageNumber);
        addSpace(controls);
        controls.addView(next);
        addSpace(controls);
        controls.addView(bookmark);

        previous.setOnClickListener(v -> changePage(-1));
        next.setOnClickListener(v -> changePage(1));
        pageNumber.setOnClickListener(v -> askPage());
        bookmark.setOnClickListener(v -> {
            prefs.edit().putInt("bookmark",page).apply();
            Toast.makeText(this,"تم حفظ الإشارة المرجعية",Toast.LENGTH_SHORT).show();
        });

        content.setOnTouchListener(new View.OnTouchListener() {
            float x,y;
            public boolean onTouch(View v, android.view.MotionEvent e) {
                if(e.getAction()==MotionEvent.ACTION_DOWN) {
                    x=e.getX(); y=e.getY(); return true;
                }
                if(e.getAction()==MotionEvent.ACTION_UP) {
                    float dx=e.getX()-x;
                    if(Math.abs(dx)>dp(65)) changePage(dx>0?1:-1);
                    return true;
                }
                return true;
            }
        });
    }


    void showSurahIndex() {
        final String[] names = {
            "الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام",
            "الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد",
            "إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه",
            "الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء",
            "النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب",
            "سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت",
            "الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح",
            "الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن",
            "الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف",
            "الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك",
            "القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر",
            "القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس",
            "التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق",
            "الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى",
            "الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات",
            "القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون",
            "الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس"
        };

        try {
            InputStream in=getAssets().open("quran/page-map.json");
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            byte[] b=new byte[2048]; int n;
            while((n=in.read(b))!=-1) out.write(b,0,n);
            in.close();
            JSONArray map=new JSONArray(new String(out.toByteArray(),"UTF-8"));
            int[] pages=new int[114];
            for(int i=0;i<map.length();i++) {
                JSONObject item=map.getJSONObject(i);
                int sura=item.getInt("sura");
                if(sura>=1 && sura<=114 && pages[sura-1]==0)
                    pages[sura-1]=item.getInt("page");
            }

            new AlertDialog.Builder(this)
                .setTitle("۞ فهرس سور القرآن الكريم")
                .setItems(names,(dialog,which)->{
                    if(pages[which]>0) {
                        page=pages[which];
                        showReader();
                    } else {
                        Toast.makeText(this,"تعذر تحديد صفحة السورة",Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إغلاق",null)
                .show();
        } catch(Exception e) {
            Toast.makeText(this,"تعذر تحميل فهرس السور",Toast.LENGTH_SHORT).show();
        }
    }


    void showJuzIndex() {
        String[] names=new String[30];
        for(int i=0;i<30;i++) names[i]="الجزء "+(i+1);
        try {
            InputStream in=getAssets().open("quran/page-map.json");
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            byte[] b=new byte[2048]; int n;
            while((n=in.read(b))!=-1) out.write(b,0,n);
            in.close();
            JSONArray map=new JSONArray(new String(out.toByteArray(),"UTF-8"));
            int[] pages=new int[30];
            int[] suras={1,2,2,2,2,2,2,2,2,2,2,11,12,15,17,18,21,23,25,27,29,33,36,39,41,46,51,58,67,78};
            int[] ayas={1,142,253,93,1,82,142,1,89,1,6,1,53,1,1,75,1,1,21,56,46,31,28,32,47,1,31,1,1,1};
            for(int i=0;i<map.length();i++){
                JSONObject o=map.getJSONObject(i);
                for(int j=0;j<30;j++){
                    if(pages[j]==0 && o.getInt("sura")==suras[j] && o.getInt("aya")>=ayas[j])
                        pages[j]=o.getInt("page");
                }
            }
            new AlertDialog.Builder(this).setTitle("۞ فهرس الأجزاء")
            .setItems(names,(d,w)->{
                if(pages[w]>0){page=pages[w];showReader();}
            }).setNegativeButton("إغلاق",null).show();
        }catch(Exception e){
            Toast.makeText(this,"تعذر تحميل الفهرس",Toast.LENGTH_SHORT).show();
        }
    }


    void showReaderSettings() {
        String[] choices={"صغير","متوسط","كبير","كبير جدًا"};
        int[] sizes={19,23,27,31};
        new AlertDialog.Builder(this)
            .setTitle("۞ حجم خط القرآن")
            .setSingleChoiceItems(choices,
                fontSize==19?0:fontSize==27?2:fontSize==31?3:1,
                (dialog,which)->{
                    fontSize=sizes[which];
                    prefs.edit().putInt("font_size",fontSize).apply();
                    dialog.dismiss();
                    if(content!=null) showReader();
                })
            .setNegativeButton("إغلاق",null)
            .show();
    }

    void addSpace(LinearLayout row) {
        View gap = new View(this);
        row.addView(gap,new LinearLayout.LayoutParams(dp(7),1));
    }

    void loadPage() {
        content.removeAllViews();
        try {
            String filename = String.format(
                java.util.Locale.US,"quran/layout/page-%03d.json",page);
            InputStream in = getAssets().open(filename);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while((n=in.read(buffer))!=-1) out.write(buffer,0,n);
            in.close();

            JSONObject data = new JSONObject(
                new String(out.toByteArray(),"UTF-8"));
            JSONArray lines = data.getJSONArray("lines");

            for(int i=0;i<lines.length();i++) {
                JSONObject line = lines.getJSONObject(i);
                String type = line.optString("type");
                String value = line.optString("text");

                TextView verse = text(value, type.equals("surah-header")?fontSize-2:fontSize,
                    type.equals("surah-header")?cyan:pearl);
                verse.setGravity(Gravity.CENTER);
                verse.setTextDirection(View.TEXT_DIRECTION_RTL);
                verse.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                if(quranFont!=null) verse.setTypeface(quranFont);
                verse.setPadding(dp(2),dp(9),dp(2),dp(9));
                verse.setLineSpacing(dp(5),1.05f);

                if(type.equals("surah-header")) {
                    verse.setBackground(gradient(
                        Color.argb(85,30,105,130),
                        Color.argb(35,12,49,76),
                        15,Color.argb(80,94,218,230)
                    ));
                    LinearLayout.LayoutParams hp =
                        new LinearLayout.LayoutParams(-1,-2);
                    hp.setMargins(0,dp(8),0,dp(12));
                    content.addView(verse,hp);
                } else {
                    content.addView(verse,new LinearLayout.LayoutParams(
                        -1,-2));
                }
            }
        } catch(Exception e) {
            TextView error = text("تعذر تحميل الصفحة "+page,18,pearl);
            content.addView(error);
        }
        if(pageNumber!=null) pageNumber.setText(String.valueOf(page));
    }

    void changePage(int amount) {
        int nextPage = page + amount;
        if(nextPage<1 || nextPage>604) return;
        page=nextPage;
        prefs.edit().putInt("last_page",page).apply();
        showReader();
        content.setAlpha(0f);
        content.setTranslationX(amount > 0 ? dp(45) : -dp(45));
        content.animate().alpha(1f).translationX(0).setDuration(260).start();
    }

    void askPage() {
        EditText input = new EditText(this);
        input.setInputType(2);
        input.setHint("رقم الصفحة من 1 إلى 604");
        new AlertDialog.Builder(this)
            .setTitle("الانتقال إلى صفحة")
            .setView(input)
            .setPositiveButton("انتقال",(d,w)->{
                try {
                    int p=Integer.parseInt(input.getText().toString());
                    if(p>=1 && p<=604) {
                        page=p;
                        showReader();
                    }
                } catch(Exception ignored) {}
            })
            .setNegativeButton("إلغاء",null)
            .show();
    }

    @Override public void onBackPressed() {
        if(content!=null) {
            content=null;
            showHome();
        } else {
            super.onBackPressed();
        }
    }
}
