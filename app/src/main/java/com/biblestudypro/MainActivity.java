package com.biblestudypro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class MainActivity extends Activity {

    private JSONObject bible;
    private String loadError = "";

    private LinearLayout root;
    private LinearLayout content;
    private LinearLayout versesContainer;

    private SharedPreferences prefs;

    private ArrayList<String> bookKeys = new ArrayList<>();
    private ArrayList<String> bookNames = new ArrayList<>();

    private String currentBook = "";
    private int currentChapter = 1;

    private int fontSize = 17;
    private int verseSpacing = 8;
    private String appTheme = "light";
    private String fontStyle = "normal";

    private Spinner bookSpinner;
    private Spinner chapterSpinner;

    private final String[] englishBooks = {
        "Genesis","Exodus","Leviticus","Numbers","Deuteronomy",
        "Joshua","Judges","Ruth","1 Samuel","2 Samuel",
        "1 Kings","2 Kings","1 Chronicles","2 Chronicles",
        "Ezra","Nehemiah","Esther","Job","Psalms","Proverbs",
        "Ecclesiastes","Song of Solomon","Isaiah","Jeremiah",
        "Lamentations","Ezekiel","Daniel","Hosea","Joel",
        "Amos","Obadiah","Jonah","Micah","Nahum","Habakkuk",
        "Zephaniah","Haggai","Zechariah","Malachi",
        "Matthew","Mark","Luke","John","Acts","Romans",
        "1 Corinthians","2 Corinthians","Galatians","Ephesians",
        "Philippians","Colossians","1 Thessalonians",
        "2 Thessalonians","1 Timothy","2 Timothy","Titus",
        "Philemon","Hebrews","James","1 Peter","2 Peter",
        "1 John","2 John","3 John","Jude","Revelation"
    };

    private final String[] romanianBooks = {
        "Geneza","Exodul","Leviticul","Numeri","Deuteronomul",
        "Iosua","Judecători","Rut","1 Samuel","2 Samuel",
        "1 Împărați","2 Împărați","1 Cronici","2 Cronici",
        "Ezra","Neemia","Estera","Iov","Psalmi","Proverbe",
        "Eclesiastul","Cântarea Cântărilor","Isaia","Ieremia",
        "Plângerile lui Ieremia","Ezechiel","Daniel","Osea",
        "Ioel","Amos","Obadia","Iona","Mica","Naum",
        "Habacuc","Țefania","Hagai","Zaharia","Maleahi",
        "Matei","Marcu","Luca","Ioan","Faptele Apostolilor",
        "Romani","1 Corinteni","2 Corinteni","Galateni",
        "Efeseni","Filipeni","Coloseni","1 Tesaloniceni",
        "2 Tesaloniceni","1 Timotei","2 Timotei","Tit",
        "Filimon","Evrei","Iacov","1 Petru","2 Petru",
        "1 Ioan","2 Ioan","3 Ioan","Iuda","Apocalipsa"
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
            "BibleStudyPro", MODE_PRIVATE
        );

        fontSize = prefs.getInt("fontSize", 17);
        verseSpacing = prefs.getInt("verseSpacing", 8);
        appTheme = prefs.getString("appTheme", "light");
        fontStyle = prefs.getString("fontStyle", "normal");

        getWindow().setStatusBarColor(Color.rgb(25,39,58));
        getWindow().setNavigationBarColor(Color.BLACK);

        loadBible();
        createLayout();
        applyTheme();
        showMenu();
    }

    private void loadBible() {
        try {
            InputStream input =
                getAssets().open("RON_WP_bible.json");

            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            input.close();

            String json = new String(
                output.toByteArray(),
                StandardCharsets.UTF_8
            );

            bible = new JSONObject(json);

            for (int i = 0; i < englishBooks.length; i++) {
                String key = findBookKey(englishBooks[i]);

                if (key != null) {
                    bookKeys.add(key);
                    bookNames.add(romanianBooks[i]);
                }
            }

        } catch (Exception e) {
            loadError = e.toString();
            bible = null;
        }
    }

    private String normalize(String value) {
        return value.toLowerCase()
            .replace(" ","")
            .replace("_","")
            .replace("-","");
    }

    private String findBookKey(String name) {
        if (bible == null) return null;
        if (bible.has(name)) return name;

        Iterator<String> keys = bible.keys();

        while (keys.hasNext()) {
            String key = keys.next();

            if (normalize(key).equals(normalize(name))) {
                return key;
            }
        }

        return null;
    }

    private int backgroundColor() {
        if (appTheme.equals("dark")) {
            return Color.rgb(28,30,34);
        }

        if (appTheme.equals("sepia")) {
            return Color.rgb(244,232,210);
        }

        return Color.rgb(245,246,248);
    }

    private int foregroundColor() {
        if (appTheme.equals("dark")) {
            return Color.WHITE;
        }

        if (appTheme.equals("sepia")) {
            return Color.rgb(75,55,35);
        }

        return Color.rgb(35,40,48);
    }

    private void createLayout() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(backgroundColor());

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(14,14,14,14);
        content.setBackgroundColor(backgroundColor());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        setContentView(root);
    }

    private void clearScreen(String heading) {
        content.removeAllViews();

        TextView header = new TextView(this);
        header.setText(heading);
        header.setTextSize(21);
        header.setTypeface(null,Typeface.BOLD);
        header.setTextColor(Color.WHITE);
        header.setGravity(Gravity.CENTER);
        header.setPadding(12,18,12,18);
        header.setBackgroundColor(Color.rgb(25,39,58));

        content.addView(header,
            new LinearLayout.LayoutParams(-1,-2));

        content.setBackgroundColor(backgroundColor());
    }

    private TextView textView(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(foregroundColor());
        t.setPadding(8,8,8,8);
        t.setGravity(Gravity.TOP);
        t.setIncludeFontPadding(true);
        return t;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        return b;
    }

    private void addButton(String text, Runnable action) {
        Button b = button(text);
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);

        p.setMargins(0,5,0,5);
        content.addView(b,p);
    }

    private void addBackButton() {
        Button back = button("← Înapoi la meniu");
        back.setOnClickListener(v -> showMenu());

        content.addView(back,
            new LinearLayout.LayoutParams(-1,-2));
    }

    private void showMenu() {
        clearScreen("BIBLE STUDY PRO");

        addButton("📖 Biblia", this::showBible);
        addButton("🔎 Căutare în Biblie", this::showSearch);
        addButton("📝 Note personale", this::showNotes);
        addButton("🔖 Marcaje", this::showBookmarks);
        addButton("📚 Dicționar", () -> comingSoon("Dicționar"));
        addButton("📖 Concordanță", () -> comingSoon("Concordanță"));
        addButton("✍ Comentarii", () -> comingSoon("Comentarii"));
        addButton("⚙ Setări", this::showSettings);

        TextView info = textView(
            "Studiu biblic în limba română",15
        );

        info.setGravity(Gravity.CENTER);
        content.addView(info);
    }

    private void comingSoon(String name) {
        new AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage(
                "Acest modul va fi dezvoltat într-o versiune viitoare."
            )
            .setPositiveButton("OK",null)
            .show();
    }

    // BIBLIA

    private void showBible() {
        if (bible == null || bookKeys.isEmpty()) {
            clearScreen("Biblia");

            content.addView(textView(
                "Eroare la încărcarea Bibliei:\n" + loadError,
                15
            ));

            addBackButton();
            return;
        }

        clearScreen("BIBLIA");

        content.addView(textView("Alege cartea:",16));

        bookSpinner = new Spinner(this);

        ArrayAdapter<String> bookAdapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                bookNames
            );

        bookAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        bookSpinner.setAdapter(bookAdapter);
        content.addView(bookSpinner);

        content.addView(textView("Alege capitolul:",16));

        chapterSpinner = new Spinner(this);
        content.addView(chapterSpinner);

        versesContainer = new LinearLayout(this);
        versesContainer.setOrientation(
            LinearLayout.VERTICAL
        );

        content.addView(versesContainer);

        bookSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                @Override
                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    currentBook = bookKeys.get(position);
                    loadChapters();
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                @Override
                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    currentChapter = position + 1;
                    displayVerses();
                }
            }
        );

        addBackButton();
    }

    private void loadChapters() {
        try {
            JSONObject book =
                bible.getJSONObject(currentBook);

            ArrayList<Integer> chapters =
                new ArrayList<>();

            Iterator<String> iterator = book.keys();

            while (iterator.hasNext()) {
                chapters.add(
                    Integer.parseInt(iterator.next())
                );
            }

            Collections.sort(chapters);

            ArrayList<String> chapterNames =
                new ArrayList<>();

            for (Integer chapter : chapters) {
                chapterNames.add(String.valueOf(chapter));
            }

            ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    chapterNames
                );

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            );

            chapterSpinner.setAdapter(adapter);

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Eroare la încărcarea capitolelor",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void displayVerses() {
        try {
            versesContainer.removeAllViews();

            JSONObject book =
                bible.getJSONObject(currentBook);

            JSONObject chapter =
                book.getJSONObject(
                    String.valueOf(currentChapter)
                );

            int index = bookKeys.indexOf(currentBook);

            String name = index >= 0
                ? bookNames.get(index)
                : currentBook;

            TextView heading = textView(
                name + " - Capitolul " + currentChapter,
                20
            );

            heading.setTypeface(null,Typeface.BOLD);
            versesContainer.addView(heading);

            ArrayList<Integer> numbers =
                new ArrayList<>();

            Iterator<String> iterator = chapter.keys();

            while (iterator.hasNext()) {
                numbers.add(
                    Integer.parseInt(iterator.next())
                );
            }

            Collections.sort(numbers);

            for (Integer number : numbers) {
                String verse = chapter.getString(
                    String.valueOf(number)
                );

                LinearLayout row =
                    new LinearLayout(this);

                row.setOrientation(
                    LinearLayout.HORIZONTAL
                );

                row.setGravity(Gravity.TOP);
                row.setPadding(
                    4,verseSpacing,4,verseSpacing
                );

                TextView verseNumber =
                    textView(number + ".",15);

                verseNumber.setTypeface(
                    null,Typeface.BOLD
                );

                verseNumber.setTextColor(
                    Color.rgb(35,75,120)
                );

                row.addView(
                    verseNumber,
                    new LinearLayout.LayoutParams(36,-2)
                );

                TextView verseText =
                    textView(verse,fontSize);

                verseText.setSingleLine(false);
                verseText.setLineSpacing(5,1.0f);

                if (fontStyle.equals("serif")) {
                    verseText.setTypeface(Typeface.SERIF);
                } else if (fontStyle.equals("mono")) {
                    verseText.setTypeface(Typeface.MONOSPACE);
                } else {
                    verseText.setTypeface(Typeface.DEFAULT);
                }

                row.addView(
                    verseText,
                    new LinearLayout.LayoutParams(0,-2,1)
                );

                versesContainer.addView(row);

                View line = new View(this);
                line.setBackgroundColor(
                    appTheme.equals("dark")
                        ? Color.DKGRAY
                        : Color.LTGRAY
                );

                versesContainer.addView(
                    line,
                    new LinearLayout.LayoutParams(-1,1)
                );
            }

        } catch (Exception e) {
            versesContainer.addView(
                textView("Eroare: " + e,15)
            );
        }
    }

    // CAUTARE

    private void showSearch() {
        clearScreen("CĂUTARE");

        EditText input = new EditText(this);
        input.setHint("Scrie un cuvânt sau o expresie");
        content.addView(input);

        Button search = button("Caută");
        content.addView(search);

        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);

        search.setOnClickListener(v -> {
            String query =
                input.getText().toString().trim();

            results.removeAllViews();

            if (query.length() < 2) {
                results.addView(textView(
                    "Scrie cel puțin două caractere.",15
                ));
                return;
            }

            int count = 0;

            try {
                for (int i = 0; i < bookKeys.size(); i++) {
                    JSONObject book =
                        bible.getJSONObject(bookKeys.get(i));

                    Iterator<String> chapters = book.keys();

                    while (chapters.hasNext()) {
                        String chapterNo = chapters.next();

                        JSONObject chapter =
                            book.getJSONObject(chapterNo);

                        Iterator<String> verses = chapter.keys();

                        while (verses.hasNext()) {
                            String verseNo = verses.next();

                            String verse =
                                chapter.getString(verseNo);

                            if (verse.toLowerCase().contains(
                                query.toLowerCase()
                            )) {
                                TextView result = textView(
                                    bookNames.get(i) + " " +
                                    chapterNo + ":" + verseNo +
                                    "\n" + verse,
                                    16
                                );

                                result.setLineSpacing(4,1.0f);
                                results.addView(result);

                                count++;

                                if (count >= 100) break;
                            }
                        }

                        if (count >= 100) break;
                    }

                    if (count >= 100) break;
                }

                if (count == 0) {
                    results.addView(textView(
                        "Nu am găsit rezultate.",16
                    ));
                } else {
                    results.addView(textView(
                        "Rezultate: " + count,15
                    ));
                }

            } catch (Exception e) {
                results.addView(textView(
                    "Eroare la căutare: " + e,14
                ));
            }
        });

        addBackButton();
    }

    // NOTE

    private void showNotes() {
        clearScreen("NOTE PERSONALE");

        EditText notes = new EditText(this);
        notes.setHint("Scrie notele tale aici...");
        notes.setGravity(Gravity.TOP);
        notes.setMinLines(10);

        notes.setText(
            prefs.getString("notes","")
        );

        content.addView(
            notes,
            new LinearLayout.LayoutParams(-1,-2)
        );

        Button save = button("Salvează notele");
        content.addView(save);

        save.setOnClickListener(v -> {
            prefs.edit()
                .putString(
                    "notes",
                    notes.getText().toString()
                )
                .apply();

            Toast.makeText(
                this,
                "Note salvate!",
                Toast.LENGTH_SHORT
            ).show();
        });

        addBackButton();
    }

    // MARCAJE

    private void showBookmarks() {
        clearScreen("MARCAJE");

        content.addView(textView(
            "Marcajele pe versete vor fi dezvoltate într-o versiune viitoare.",
            16
        ));

        addBackButton();
    }

    // SETARI

    private void showSettings() {
        clearScreen("SETĂRI");

        content.addView(textView(
            "Personalizează aplicația",
            18
        ));

        // TEMA

        content.addView(textView(
            "Aspectul aplicației",
            17
        ));

        RadioGroup themes = new RadioGroup(this);
        themes.setOrientation(RadioGroup.VERTICAL);

        String[] names = {
            "Luminos","Întunecat","Sepia"
        };

        String[] values = {
            "light","dark","sepia"
        };

        for (int i = 0; i < names.length; i++) {
            RadioButton radio = new RadioButton(this);
            radio.setText(names[i]);
            radio.setTag(values[i]);
            radio.setTextColor(foregroundColor());

            themes.addView(radio);

            if (appTheme.equals(values[i])) {
                radio.setChecked(true);
            }
        }

        content.addView(themes);

        themes.setOnCheckedChangeListener(
            (group, checkedId) -> {
                RadioButton selected =
                    group.findViewById(checkedId);

                if (selected != null) {
                    appTheme =
                        selected.getTag().toString();

                    prefs.edit()
                        .putString("appTheme",appTheme)
                        .apply();

                    applyTheme();
                    showSettings();
                }
            }
        );

        // MARIME TEXT

        content.addView(textView(
            "Mărimea textului Bibliei",
            17
        ));

        TextView sizeValue = textView(
            fontSize + " px",16
        );

        content.addView(sizeValue);

        SeekBar sizeBar = new SeekBar(this);
        sizeBar.setMax(12);
        sizeBar.setProgress(fontSize - 14);
        content.addView(sizeBar);

        sizeBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar,
                    int progress,
                    boolean fromUser) {

                    fontSize = 14 + progress;
                    sizeValue.setText(fontSize + " px");

                    prefs.edit()
                        .putInt("fontSize",fontSize)
                        .apply();
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        // SPATIERE

        content.addView(textView(
            "Spațierea dintre versete",
            17
        ));

        TextView spacingValue = textView(
            verseSpacing + " unități",16
        );

        content.addView(spacingValue);

        SeekBar spacingBar = new SeekBar(this);
        spacingBar.setMax(20);
        spacingBar.setProgress(verseSpacing);
        content.addView(spacingBar);

        spacingBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar,
                    int progress,
                    boolean fromUser) {

                    verseSpacing = progress;
                    spacingValue.setText(
                        verseSpacing + " unități"
                    );

                    prefs.edit()
                        .putInt("verseSpacing",verseSpacing)
                        .apply();
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        // FONT

        content.addView(textView(
            "Stilul fontului",
            17
        ));

        String[] fontNames = {
            "Normal","Serif","Monospațiat"
        };

        String[] fontValues = {
            "normal","serif","mono"
        };

        Spinner fontSpinner = new Spinner(this);

        ArrayAdapter<String> fontAdapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                fontNames
            );

        fontAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        fontSpinner.setAdapter(fontAdapter);

        int selectedFont = 0;

        for (int i = 0; i < fontValues.length; i++) {
            if (fontStyle.equals(fontValues[i])) {
                selectedFont = i;
            }
        }

        fontSpinner.setSelection(selectedFont);
        content.addView(fontSpinner);

        fontSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    fontStyle = fontValues[position];

                    prefs.edit()
                        .putString("fontStyle",fontStyle)
                        .apply();
                }
            }
        );

        // RESETARE

        Button reset = button(
            "Resetează toate setările"
        );

        content.addView(reset);

        reset.setOnClickListener(v -> {
            fontSize = 17;
            verseSpacing = 8;
            appTheme = "light";
            fontStyle = "normal";

            prefs.edit()
                .putInt("fontSize",17)
                .putInt("verseSpacing",8)
                .putString("appTheme","light")
                .putString("fontStyle","normal")
                .apply();

            applyTheme();
            showSettings();
        });

        addBackButton();
    }

    // APLICARE TEMA

    private void applyTheme() {
        if (root == null || content == null) return;

        root.setBackgroundColor(backgroundColor());
        content.setBackgroundColor(backgroundColor());

        getWindow().setStatusBarColor(
            appTheme.equals("dark")
                ? Color.BLACK
                : Color.rgb(25,39,58)
        );

        getWindow().setNavigationBarColor(Color.BLACK);
    }
}
