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
import android.content.Intent;
import android.net.Uri;
import android.content.ClipboardManager;
import android.content.ClipData;

import org.json.JSONObject;
import org.json.JSONArray;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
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

    // DICTIONAR BIBLIC ROMANESC
    // Numerele Strong sunt indicate orientativ pentru termenii grecești.

    private final String[][] dictionaryEntries = {
        {"Har", "Favoarea nemeritata oferita de Dumnezeu omului.", "Efeseni 2:8-9; Romani 3:24", "G5485"},
        {"Credinta", "Increderea in Dumnezeu si in Cuvantul Sau, exprimata prin ascultare.", "Evrei 11:1; Romani 10:17", "G4102"},
        {"Dragoste", "Iubirea care cauta binele celuilalt si reflecta caracterul lui Dumnezeu.", "1 Corinteni 13:4-7; 1 Ioan 4:8", "G26"},
        {"Pace", "Impacarea si linistea care vin de la Dumnezeu.", "Ioan 14:27; Filipeni 4:7", "G1515"},
        {"Mantuire", "Eliberarea omului de pacat prin lucrarea lui Isus Hristos.", "Romani 1:16; Efeseni 2:8", "G4991"},
        {"Pacat", "Rasvratirea sau abaterea de la voia si caracterul sfant al lui Dumnezeu.", "Romani 3:23; 1 Ioan 3:4", "G266"},
        {"Pocainta", "Schimbarea mintii si intoarcerea omului de la pacat catre Dumnezeu.", "Faptele 2:38; 2 Corinteni 7:10", "G3341"},
        {"Evanghelie", "Vestea buna despre Isus Hristos, moartea si invierea Lui.", "Marcu 1:1; 1 Corinteni 15:1-4", "G2098"},
        {"Biserica", "Adunarea celor chemati de Dumnezeu si uniti prin credinta in Hristos.", "Matei 16:18; Efeseni 5:25", "G1577"},
        {"Apostol", "Persoana trimisa cu o insarcinare pentru vestirea mesajului lui Hristos.", "Luca 6:13; Efeseni 4:11", "G652"},
        {"Botez", "Randuiала crestina care simbolizeaza identificarea cu moartea si invierea lui Hristos.", "Romani 6:3-4; Matei 28:19", "G908"},
        {"Duh", "Termen care poate desemna duhul omului sau Duhul Sfant, in functie de context.", "Ioan 4:24; Ioan 14:26", "G4151"},
        {"Adevar", "Ceea ce este real, drept si vrednic de incredere inaintea lui Dumnezeu.", "Ioan 14:6; Ioan 17:17", "G225"},
        {"Iertare", "Indepartarea vinei pacatului prin harul si lucrarea lui Dumnezeu.", "Efeseni 1:7; Coloseni 1:14", "G859"},
        {"Mila", "Compasiunea si indurarea aratate fata de cel aflat in nevoie.", "Luca 6:36; Efeseni 2:4", "G1656"},
        {"Neprihanire", "Starea de dreptate inaintea lui Dumnezeu, primita prin credinta in Hristos.", "Romani 3:22; Romani 5:1", "G1343"},
        {"Slava", "Maretia, onoarea si splendoarea care Ii apartin lui Dumnezeu.", "Ioan 1:14; Romani 11:36", "G1391"},
        {"Viata", "Existenta si viata adevarata, care isi gasesc izvorul in Dumnezeu.", "Ioan 1:4; Ioan 10:10", "G2222"},
        {"Cuvant", "Mesajul rostit sau descoperit de Dumnezeu; in Ioan 1, titlu al lui Hristos.", "Ioan 1:1; Evrei 4:12", "G3056"},
        {"Inviere", "Ridicarea din moarte; in mod central, invierea trupeasca a lui Isus Hristos.", "Ioan 11:25; 1 Corinteni 15:20", "G386"},
        {"Imparatie", "Domnia si autoritatea lui Dumnezeu.", "Matei 6:33; Marcu 1:15", "G932"},
        {"Nadejde", "Asteptarea increzatoare a implinirii promisiunilor lui Dumnezeu.", "Romani 5:5; Evrei 6:19", "G1680"},
        {"Intelepciune", "Capacitatea de a trai potrivit adevarului si voii lui Dumnezeu.", "Iacov 1:5; Proverbe 9:10", "G4678"},
        {"Legamant", "Angajamentul solemn prin care Dumnezeu isi exprima promisiunile.", "Geneza 15:18; Luca 22:20", "G1242"},
        {"Sfintire", "Lucrarea prin care credinciosul este pus deoparte pentru Dumnezeu si transformat.", "1 Tesaloniceni 4:3; Evrei 10:10", "G38"},
        {"Rascumparare", "Eliberarea prin plata unui pret; in crestinism, lucrarea lui Hristos.", "Marcu 10:45; Efeseni 1:7", "G629"},
        {"Impacare", "Restabilirea relatiei dintre Dumnezeu si om prin Hristos.", "Romani 5:10; 2 Corinteni 5:18", "G2643"},
        {"Prooroc", "Persoana chemata sa transmita mesajul lui Dumnezeu.", "Deuteronomul 18:18; Faptele 3:22", "G4396"},
        {"Ucenic", "Persoana care invata de la Isus si Il urmeaza.", "Matei 28:19; Luca 14:27", "G3101"},
        {"Inchinare", "Cinstirea si adorarea lui Dumnezeu.", "Ioan 4:23-24; Romani 12:1", "G4352"},
        {"Binecuvantare", "Favoare sau dar primit de la Dumnezeu.", "Efeseni 1:3; Galateni 3:14", "G2129"},
        {"Adevarata viata", "Viata in comuniune cu Dumnezeu prin Isus Hristos.", "Ioan 17:3; 1 Ioan 5:11", "G2222"},
        {"Sluga", "Persoana care slujeste; termen folosit si pentru slujirea fata de Dumnezeu.", "Matei 20:26; Romani 1:1", "G1401"},
        {"Putere", "Capacitate, autoritate sau forta; in anumite contexte, puterea lui Dumnezeu.", "Faptele 1:8; 2 Timotei 1:7", "G1411"},
        {"Inger", "Mesager; fiinta spirituala trimisa de Dumnezeu.", "Luca 1:26; Evrei 1:14", "G32"},
        {"Domn", "Titlu de autoritate si stapanire, folosit pentru Dumnezeu si Isus.", "Romani 10:9; Filipeni 2:11", "G2962"},
        {"Mantuitor", "Cel care elibereaza si aduce mantuirea.", "Luca 2:11; Tit 2:13", "G4990"},
        {"Adevarata inchinare", "Inchinare adusa lui Dumnezeu in duh si adevar.", "Ioan 4:23-24", "G4352"},
        {"Dreptate", "Conformitatea cu ceea ce este drept inaintea lui Dumnezeu.", "Matei 5:6; Romani 6:13", "G1343"},
        {"Rabdarе", "Perseverenta si statornicia in incercari.", "Romani 5:3-4; Iacov 1:3", "G5281"}
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("BibleStudyPro", MODE_PRIVATE);

        fontSize = prefs.getInt("fontSize", 17);
        verseSpacing = prefs.getInt("verseSpacing", 8);
        appTheme = prefs.getString("appTheme", "light");
        fontStyle = prefs.getString("fontStyle", "normal");

        getWindow().setStatusBarColor(Color.rgb(25, 39, 58));
        getWindow().setNavigationBarColor(Color.BLACK);

        loadBible();
        createLayout();
        applyTheme();
        showMenu();
    }

    // INCARCAREA BIBLIEI

    private void loadBible() {
        try {
            InputStream input = getAssets().open("RON_WP_bible.json");
            ByteArrayOutputStream output = new ByteArrayOutputStream();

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
            .replace(" ", "")
            .replace("_", "")
            .replace("-", "");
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

    // ASPECT

    private int backgroundColor() {
        if (appTheme.equals("dark")) {
            return Color.rgb(28, 30, 34);
        }

        if (appTheme.equals("sepia")) {
            return Color.rgb(244, 232, 210);
        }

        return Color.rgb(245, 246, 248);
    }

    private int foregroundColor() {
        if (appTheme.equals("dark")) {
            return Color.WHITE;
        }

        if (appTheme.equals("sepia")) {
            return Color.rgb(75, 55, 35);
        }

        return Color.rgb(35, 40, 48);
    }

    private void createLayout() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(backgroundColor());

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(14, 14, 14, 14);
        content.setBackgroundColor(backgroundColor());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    private void clearScreen(String heading) {
        content.removeAllViews();

        TextView header = new TextView(this);
        header.setText(heading);
        header.setTextSize(21);
        header.setTypeface(null, Typeface.BOLD);
        header.setTextColor(Color.WHITE);
        header.setGravity(Gravity.CENTER);
        header.setPadding(12, 18, 12, 18);
        header.setBackgroundColor(Color.rgb(25, 39, 58));

        content.addView(header,
            new LinearLayout.LayoutParams(-1, -2));

        content.setBackgroundColor(backgroundColor());
    }

    private TextView textView(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(foregroundColor());
        t.setPadding(8, 8, 8, 8);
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
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, 5, 0, 5);
        content.addView(b, p);
    }

    private void addBackButton() {
        Button back = button("← Înapoi la meniu");
        back.setOnClickListener(v -> showMenu());

        content.addView(back,
            new LinearLayout.LayoutParams(-1, -2));
    }

    // MENIU

    private void showMenu() {
        clearScreen("BIBLE STUDY PRO");

        addButton("📖 Biblia", this::showBible);
        addButton("🔎 Căutare în Biblie", this::showSearch);
        addButton("📝 Note personale", this::showNotes);
        addButton("🔖 Marcaje", this::showBookmarks);
        addButton("📚 Dicționar biblic Strong", this::showDictionary);
        addButton("📖 Concordanță", this::showConcordance);
        addButton("✍ Comentarii", this::showCommentaries);
        addButton("⚙ Setări", this::showSettings);

        TextView info = textView(
            "Studiu biblic în limba română", 15
        );

        info.setGravity(Gravity.CENTER);
        content.addView(info);
    }

    // UTILITARE BIBLICE

    private ArrayList<Integer> getNumbers(JSONObject object) {
        ArrayList<Integer> numbers = new ArrayList<>();
        Iterator<String> iterator = object.keys();

        while (iterator.hasNext()) {
            try {
                numbers.add(Integer.parseInt(iterator.next()));
            } catch (Exception ignored) {}
        }

        Collections.sort(numbers);
        return numbers;
    }

    private String getBookName(String key) {
        int index = bookKeys.indexOf(key);

        if (index >= 0) return bookNames.get(index);
        return key;
    }

    private JSONObject getChapter(String book, int chapter)
        throws Exception {

        return bible.getJSONObject(book)
            .getJSONObject(String.valueOf(chapter));
    }

    private ArrayList<Integer> getChapterNumbers(String book)
        throws Exception {

        return getNumbers(bible.getJSONObject(book));
    }

    // BIBLIA

    private void showBible() {
        if (bible == null || bookKeys.isEmpty()) {
            clearScreen("BIBLIA");
            content.addView(textView(
                "Eroare la încărcarea Bibliei:\n" + loadError, 15
            ));
            addBackButton();
            return;
        }

        clearScreen("BIBLIA");
        content.addView(textView("Alege cartea:", 16));

        Spinner bookSpinner = new Spinner(this);

        ArrayAdapter<String> bookAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, bookNames
        );

        bookAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        bookSpinner.setAdapter(bookAdapter);
        content.addView(bookSpinner);

        content.addView(textView("Alege capitolul:", 16));

        Spinner chapterSpinner = new Spinner(this);
        content.addView(chapterSpinner);

        versesContainer = new LinearLayout(this);
        versesContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(versesContainer);

        bookSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    currentBook = bookKeys.get(position);
                    loadChapters(chapterSpinner);
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    try {
                        ArrayList<Integer> chapters =
                            getChapterNumbers(currentBook);

                        if (position < chapters.size()) {
                            currentChapter = chapters.get(position);
                            displayVerses(versesContainer);
                        }
                    } catch (Exception ignored) {}
                }
            }
        );

        addBackButton();
    }

    private void loadChapters(Spinner chapterSpinner) {
        try {
            ArrayList<Integer> chapters =
                getChapterNumbers(currentBook);

            ArrayList<String> names = new ArrayList<>();

            for (Integer chapter : chapters) {
                names.add(String.valueOf(chapter));
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, names
            );

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            );

            chapterSpinner.setAdapter(adapter);

        } catch (Exception e) {
            Toast.makeText(this,
                "Eroare la încărcarea capitolelor",
                Toast.LENGTH_SHORT).show();
        }
    }

    // AFISARE VERSETE

    private void displayVerses(LinearLayout target) {
        try {
            target.removeAllViews();

            JSONObject chapter = getChapter(
                currentBook, currentChapter
            );

            TextView heading = textView(
                getBookName(currentBook) +
                " - Capitolul " + currentChapter, 20
            );

            heading.setTypeface(null, Typeface.BOLD);
            target.addView(heading);

            for (Integer number : getNumbers(chapter)) {
                String verse = chapter.getString(
                    String.valueOf(number)
                );

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.TOP);
                row.setPadding(6, 6 + verseSpacing, 6, 6 + verseSpacing);

                TextView verseNumber = textView(number + ".", 15);
                verseNumber.setTypeface(null, Typeface.BOLD);
                verseNumber.setTextColor(Color.rgb(35, 75, 120));

                LinearLayout.LayoutParams numberParams =
                    new LinearLayout.LayoutParams(38, -2);

                row.addView(verseNumber, numberParams);

                TextView verseText = textView(verse, fontSize);
                verseText.setGravity(Gravity.TOP);
                verseText.setSingleLine(false);
                verseText.setHorizontallyScrolling(false);
                verseText.setIncludeFontPadding(true);
                verseText.setLineSpacing(6, 1.15f);

                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    verseText.setBreakStrategy(
                        android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY
                    );
                }

                setVerseFont(verseText);

                LinearLayout.LayoutParams textParams =
                    new LinearLayout.LayoutParams(0, -2, 1f);

                textParams.setMargins(4, 0, 8, 0);
                row.addView(verseText, textParams);

                Button mark = button(
                    isBookmarked(currentBook, currentChapter, number)
                        ? "★" : "☆"
                );

                mark.setTextSize(20);
                mark.setMinWidth(42);
                mark.setMinimumWidth(42);
                mark.setPadding(0, 0, 0, 0);

                mark.setOnClickListener(v -> {
                    toggleBookmark(
                        currentBook, currentChapter, number
                    );

                    mark.setText(
                        isBookmarked(
                            currentBook, currentChapter, number
                        ) ? "★" : "☆"
                    );
                });

                row.addView(mark,
                    new LinearLayout.LayoutParams(-2, -2));

                target.addView(row);

                View line = new View(this);
                line.setBackgroundColor(
                    appTheme.equals("dark")
                        ? Color.DKGRAY : Color.LTGRAY
                );

                target.addView(line,
                    new LinearLayout.LayoutParams(-1, 1));
            }

        } catch (Exception e) {
            target.addView(textView("Eroare: " + e, 15));
        }
    }

    private void setVerseFont(TextView view) {
        if (fontStyle.equals("serif")) {
            view.setTypeface(Typeface.SERIF);
        } else if (fontStyle.equals("mono")) {
            view.setTypeface(Typeface.MONOSPACE);
        } else {
            view.setTypeface(Typeface.DEFAULT);
        }
    }

    // CAUTARE SIMPLA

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
            String query = input.getText().toString().trim();
            results.removeAllViews();

            if (query.length() < 2) {
                results.addView(textView(
                    "Scrie cel puțin două caractere.", 15
                ));
                return;
            }

            int count = 0;

            try {
                String normalizedQuery = normalizeSearch(query);

                for (int i = 0; i < bookKeys.size(); i++) {
                    JSONObject book = bible.getJSONObject(bookKeys.get(i));

                    for (Integer chapterNo : getNumbers(book)) {
                        JSONObject chapter = book.getJSONObject(
                            String.valueOf(chapterNo)
                        );

                        for (Integer verseNo : getNumbers(chapter)) {
                            String verse = chapter.getString(
                                String.valueOf(verseNo)
                            );

                            if (normalizeSearch(verse).contains(normalizedQuery)) {
                                TextView result = textView(
                                    bookNames.get(i) + " " +
                                    chapterNo + ":" + verseNo +
                                    "\n" + verse, 16
                                );

                                result.setLineSpacing(4, 1.0f);
                                results.addView(result);
                                count++;

                                if (count >= 100) break;
                            }
                        }

                        if (count >= 100) break;
                    }

                    if (count >= 100) break;
                }

                results.addView(textView(
                    count == 0
                        ? "Nu am găsit rezultate."
                        : "Rezultate afișate: " + count,
                    15
                ));

            } catch (Exception e) {
                results.addView(textView(
                    "Eroare la căutare: " + e, 14
                ));
            }
        });

        addBackButton();
    }

    // NOTE PERSONALE

    private void showNotes() {
        clearScreen("NOTE PERSONALE");

        EditText notes = new EditText(this);
        notes.setHint("Scrie notele tale aici...");
        notes.setGravity(Gravity.TOP);
        notes.setMinLines(10);
        notes.setText(prefs.getString("notes", ""));

        content.addView(notes,
            new LinearLayout.LayoutParams(-1, -2));

        Button save = button("Salvează notele");
        content.addView(save);

        save.setOnClickListener(v -> {
            prefs.edit()
                .putString("notes", notes.getText().toString())
                .apply();

            Toast.makeText(this,
                "Note salvate!", Toast.LENGTH_SHORT).show();
        });

        addBackButton();
    }

    // MARCAJE

    private JSONArray getBookmarks() {
        try {
            return new JSONArray(
                prefs.getString("bookmarks", "[]")
            );
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private String bookmarkKey(
        String book, int chapter, int verse) {

        return book + "|" + chapter + "|" + verse;
    }

    private boolean isBookmarked(
        String book, int chapter, int verse) {

        String wanted = bookmarkKey(book, chapter, verse);
        JSONArray bookmarks = getBookmarks();

        for (int i = 0; i < bookmarks.length(); i++) {
            if (wanted.equals(bookmarks.optString(i))) {
                return true;
            }
        }

        return false;
    }

    private void toggleBookmark(
        String book, int chapter, int verse) {

        String wanted = bookmarkKey(book, chapter, verse);
        JSONArray old = getBookmarks();
        JSONArray updated = new JSONArray();

        boolean found = false;

        for (int i = 0; i < old.length(); i++) {
            String item = old.optString(i);

            if (item.equals(wanted)) {
                found = true;
            } else {
                updated.put(item);
            }
        }

        if (!found) {
            updated.put(wanted);
            Toast.makeText(this,
                "Verset adăugat la marcaje.",
                Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                "Marcaj eliminat.",
                Toast.LENGTH_SHORT).show();
        }

        prefs.edit()
            .putString("bookmarks", updated.toString())
            .apply();
    }

    private void showBookmarks() {
        clearScreen("MARCAJE");

        JSONArray bookmarks = getBookmarks();

        if (bookmarks.length() == 0) {
            content.addView(textView(
                "Nu ai salvat încă niciun verset.\n\n" +
                "Deschide Biblia și apasă ☆ lângă un verset.",
                16
            ));
            addBackButton();
            return;
        }

        content.addView(textView(
            "Versete salvate: " + bookmarks.length(), 17
        ));

        for (int i = 0; i < bookmarks.length(); i++) {
            String item = bookmarks.optString(i);
            String[] parts = item.split("\\|");

            if (parts.length != 3) continue;

            String book = parts[0];
            int chapterNo;
            int verseNo;

            try {
                chapterNo = Integer.parseInt(parts[1]);
                verseNo = Integer.parseInt(parts[2]);
            } catch (Exception e) {
                continue;
            }

            String verseText;

            try {
                verseText = getChapter(book, chapterNo)
                    .getString(String.valueOf(verseNo));
            } catch (Exception e) {
                verseText = "Text indisponibil.";
            }

            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setPadding(6, 10, 6, 10);

            TextView reference = textView(
                getBookName(book) + " " +
                chapterNo + ":" + verseNo, 17
            );

            reference.setTypeface(null, Typeface.BOLD);

            itemLayout.addView(reference);
            itemLayout.addView(textView(verseText, 16));

            Button remove = button("Șterge marcajul");

            final String savedBook = book;
            final int savedChapter = chapterNo;
            final int savedVerse = verseNo;

            remove.setOnClickListener(v -> {
                toggleBookmark(
                    savedBook, savedChapter, savedVerse
                );
                showBookmarks();
            });

            itemLayout.addView(remove);
            content.addView(itemLayout);

            View line = new View(this);
            line.setBackgroundColor(Color.LTGRAY);
            content.addView(line,
                new LinearLayout.LayoutParams(-1, 1));
        }

        addBackButton();
    }

    // NORMALIZARE TEXT

    private String normalizeSearch(String value) {
        String result = Normalizer.normalize(
            value.toLowerCase(),
            Normalizer.Form.NFD
        );

        return result
            .replaceAll("\\p{M}+", "")
            .replace("ş", "s")
            .replace("ţ", "t")
            .trim()
            .replaceAll("\\s+", " ");
    }

    private int countOccurrences(String text, String query) {
        if (query.isEmpty()) return 0;

        int count = 0;
        int position = 0;

        while ((position = text.indexOf(query, position)) != -1) {
            count++;
            position += query.length();
        }

        return count;
    }

    // DICTIONAR BIBLIC SI STRONG IN ROMANA

    private void showDictionary() {
        clearScreen("DICȚIONAR BIBLIC STRONG");

        content.addView(textView(
            "Caută un termen biblic sau teologic în română.",
            16
        ));

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Exemplu: har, credință, mântuire...");
        content.addView(input);

        Button search = button("Caută în dicționar");
        content.addView(search);

        Button strong = button("Deschide Strong în română");
        content.addView(strong);

        strong.setOnClickListener(v ->
            openStrongDictionary(input.getText().toString().trim())
        );

        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);

        search.setOnClickListener(v -> {
            String query = normalizeSearch(
                input.getText().toString()
            );

            results.removeAllViews();

            if (query.length() < 2) {
                results.addView(textView(
                    "Scrie cel puțin două caractere.", 15
                ));
                return;
            }

            int count = 0;

            for (String[] entry : dictionaryEntries) {
                if (normalizeSearch(entry[0]).contains(query) ||
                    normalizeSearch(entry[1]).contains(query)) {

                    Button item = button(entry[0] + "  →");
                    results.addView(item);

                    item.setOnClickListener(v ->
                        showDictionaryEntry(entry)
                    );

                    count++;
                }
            }

            if (count == 0) {
                results.addView(textView(
                    "Termenul nu se află în dicționarul local. Îl poți căuta în dicționarul Strong.",
                    15
                ));

                Button online = button("Caută online în Strong");
                results.addView(online);

                online.setOnClickListener(v ->
                    openStrongDictionary(input.getText().toString().trim())
                );
            } else {
                results.addView(textView(
                    "Termeni găsiți: " + count, 14
                ));
            }
        });

        Button all = button("Afișează toți termenii");
        content.addView(all);

        all.setOnClickListener(v -> {
            results.removeAllViews();

            for (String[] entry : dictionaryEntries) {
                Button item = button(entry[0] + "  →");
                results.addView(item);

                item.setOnClickListener(x ->
                    showDictionaryEntry(entry)
                );
            }
        });

        addBackButton();
    }

    private void showDictionaryEntry(String[] entry) {
        String strongNumber = entry.length > 3 ? entry[3] : "";

        String message =
            "DEFINIȚIE\n\n" + entry[1] +
            "\n\nREFERINȚE BIBLICE\n\n" + entry[2];

        if (!strongNumber.isEmpty()) {
            message += "\n\nNUMĂR STRONG ORIENTATIV\n\n" + strongNumber;
        }

        new AlertDialog.Builder(this)
            .setTitle(entry[0])
            .setMessage(message)
            .setPositiveButton("Caută în Strong", (dialog, which) -> {
                if (!strongNumber.isEmpty()) {
                    openStrongDictionary(strongNumber);
                } else {
                    openStrongDictionary(entry[0]);
                }
            })
            .setNegativeButton("Închide", null)
            .show();
    }

    private void openStrongDictionary(String term) {
        try {
            if (term != null && !term.trim().isEmpty()) {
                ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

                if (clipboard != null) {
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("Termen biblic", term)
                    );
                }
            }

            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://scriptura.ro/dictionar")
            );

            startActivity(intent);

            if (term != null && !term.trim().isEmpty()) {
                Toast.makeText(this,
                    "Termenul a fost copiat. Lipește-l în căutarea de pe site.",
                    Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this,
                "Nu am putut deschide dicționarul.",
                Toast.LENGTH_LONG).show();
        }
    }

    // CONCORDANTA BIBLICA

    private void showConcordance() {
        clearScreen("CONCORDANȚĂ BIBLICĂ");

        content.addView(textView(
            "Caută un cuvânt sau o expresie în întreaga Biblie.",
            16
        ));

        EditText input = new EditText(this);
        input.setHint("Exemplu: dragoste, credință, Dumnezeu");
        input.setSingleLine(true);
        content.addView(input);

        content.addView(textView("Caută în:", 15));

        Spinner filter = new Spinner(this);

        String[] options = {
            "Toată Biblia",
            "Vechiul Testament",
            "Noul Testament"
        };

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, options
        );

        filterAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        filter.setAdapter(filterAdapter);
        content.addView(filter);

        Button search = button("Caută în concordanță");
        content.addView(search);

        TextView summary = textView("", 16);
        summary.setTypeface(null, Typeface.BOLD);
        content.addView(summary);

        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);

        search.setOnClickListener(v -> {
            String query = normalizeSearch(
                input.getText().toString()
            );

            results.removeAllViews();
            summary.setText("");

            if (query.length() < 2) {
                summary.setText(
                    "Scrie cel puțin două caractere."
                );
                return;
            }

            int totalOccurrences = 0;
            int totalVerses = 0;

            try {
                for (int i = 0; i < bookKeys.size(); i++) {
                    boolean oldTestament = i < 39;
                    int selectedFilter = filter.getSelectedItemPosition();

                    if (selectedFilter == 1 && !oldTestament) continue;
                    if (selectedFilter == 2 && oldTestament) continue;

                    JSONObject book = bible.getJSONObject(bookKeys.get(i));
                    boolean headingAdded = false;

                    for (Integer chapterNo : getNumbers(book)) {
                        JSONObject chapter = book.getJSONObject(
                            String.valueOf(chapterNo)
                        );

                        for (Integer verseNo : getNumbers(chapter)) {
                            String verse = chapter.getString(
                                String.valueOf(verseNo)
                            );

                            int occurrences = countOccurrences(
                                normalizeSearch(verse), query
                            );

                            if (occurrences > 0) {
                                if (!headingAdded) {
                                    TextView heading = textView(
                                        "\n" + bookNames.get(i), 18
                                    );

                                    heading.setTypeface(null, Typeface.BOLD);
                                    results.addView(heading);
                                    headingAdded = true;
                                }

                                TextView result = textView(
                                    bookNames.get(i) + " " +
                                    chapterNo + ":" + verseNo +
                                    "  (" + occurrences + ")\n" +
                                    verse,
                                    15
                                );

                                result.setLineSpacing(4, 1.0f);
                                results.addView(result);

                                View line = new View(this);
                                line.setBackgroundColor(Color.LTGRAY);

                                results.addView(line,
                                    new LinearLayout.LayoutParams(-1, 1));

                                totalOccurrences += occurrences;
                                totalVerses++;
                            }
                        }
                    }
                }

                summary.setText(
                    "TOTAL APARIȚII: " + totalOccurrences +
                    "\nVERSETE GĂSITE: " + totalVerses
                );

                if (totalVerses == 0) {
                    results.addView(textView(
                        "Nu am găsit nicio apariție.", 16
                    ));
                }

            } catch (Exception e) {
                results.addView(textView(
                    "Eroare la concordanță: " + e.getMessage(),
                    14
                ));
            }
        });

        addBackButton();
    }

    // COMENTARII BIBLICE

    private void showCommentaries() {
        if (bible == null || bookKeys.isEmpty()) {
            clearScreen("COMENTARII");
            content.addView(textView(
                "Biblia nu a putut fi încărcată.", 16
            ));
            addBackButton();
            return;
        }

        clearScreen("COMENTARII BIBLICE");

        content.addView(textView(
            "Alege pasajul pe care dorești să îl studiezi.",
            16
        ));

        content.addView(textView("Cartea biblică:", 16));

        Spinner bookSpinner = new Spinner(this);

        ArrayAdapter<String> bookAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, bookNames
        );

        bookAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        bookSpinner.setAdapter(bookAdapter);
        content.addView(bookSpinner);

        content.addView(textView("Capitolul:", 16));

        Spinner chapterSpinner = new Spinner(this);
        content.addView(chapterSpinner);

        content.addView(textView("Versetul:", 16));

        Spinner verseSpinner = new Spinner(this);
        content.addView(verseSpinner);

        LinearLayout commentaryArea = new LinearLayout(this);
        commentaryArea.setOrientation(LinearLayout.VERTICAL);
        content.addView(commentaryArea);

        Runnable updateCommentary = () -> {
            try {
                JSONObject chapter = getChapter(
                    currentBook, currentChapter
                );

                ArrayList<Integer> verseNumbers = getNumbers(chapter);
                int selected = verseSpinner.getSelectedItemPosition();

                if (selected < 0 || selected >= verseNumbers.size()) return;

                int verseNumber = verseNumbers.get(selected);
                String verseText = chapter.getString(
                    String.valueOf(verseNumber)
                );

                displayCommentary(
                    commentaryArea, verseNumber, verseText
                );

            } catch (Exception e) {
                commentaryArea.removeAllViews();
                commentaryArea.addView(textView(
                    "Nu am putut încărca pasajul.", 15
                ));
            }
        };

        Runnable updateVerses = () -> {
            try {
                JSONObject chapter = getChapter(
                    currentBook, currentChapter
                );

                ArrayList<Integer> verseNumbers = getNumbers(chapter);
                ArrayList<String> names = new ArrayList<>();

                for (Integer number : verseNumbers) {
                    names.add("Versetul " + number);
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, names
                );

                adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                );

                verseSpinner.setAdapter(adapter);

            } catch (Exception e) {
                Toast.makeText(this,
                    "Eroare la încărcarea versetelor",
                    Toast.LENGTH_SHORT).show();
            }
        };

        bookSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    currentBook = bookKeys.get(position);

                    try {
                        ArrayList<Integer> chapters =
                            getChapterNumbers(currentBook);

                        ArrayList<String> names = new ArrayList<>();

                        for (Integer chapter : chapters) {
                            names.add(String.valueOf(chapter));
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            MainActivity.this,
                            android.R.layout.simple_spinner_item,
                            names
                        );

                        adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                        );

                        chapterSpinner.setAdapter(adapter);

                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                            "Eroare la încărcarea capitolelor",
                            Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    try {
                        ArrayList<Integer> chapters =
                            getChapterNumbers(currentBook);

                        if (position < chapters.size()) {
                            currentChapter = chapters.get(position);
                            updateVerses.run();
                        }
                    } catch (Exception ignored) {}
                }
            }
        );

        verseSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    updateCommentary.run();
                }
            }
        );

        addBackButton();
    }

    private void displayCommentary(
        LinearLayout area, int verseNumber, String verseText) {

        area.removeAllViews();

        String reference =
            getBookName(currentBook) + " " +
            currentChapter + ":" + verseNumber;

        addCommentaryHeading(area, reference);

        addCommentarySection(area, "TEXTUL BIBLIC", verseText);

        String commentary = getCommentary(
            currentBook, currentChapter, verseNumber
        );

        addCommentarySection(area, "EXPLICAȚIE", commentary);

        addCommentarySection(
            area,
            "ÎNTREBARE PENTRU STUDIU",
            "Ce ne învață acest verset despre Dumnezeu, despre om și despre relația dintre ei? Citește și versetele din jur pentru a înțelege pasajul în context."
        );

        addCommentarySection(
            area,
            "APLICAȚIE PRACTICĂ",
            "Gândește-te cum se poate reflecta adevărul acestui pasaj în credința, alegerile și comportamentul tău de zi cu zi."
        );

        area.addView(textView(
            "Notă: explicațiile afișate sunt materiale de studiu redactate pentru aplicație, nu citate dintr-un comentariu publicat.",
            12
        ));
    }

    private void addCommentaryHeading(
        LinearLayout area, String title) {

        TextView heading = textView(title, 20);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(8, 18, 8, 12);
        area.addView(heading);
    }

    private void addCommentarySection(
        LinearLayout area, String title, String body) {

        TextView heading = textView(title, 16);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(Color.rgb(35, 75, 120));

        TextView text = textView(body, 16);
        text.setLineSpacing(5, 1.0f);

        area.addView(heading);
        area.addView(text);

        View line = new View(this);
        line.setBackgroundColor(
            appTheme.equals("dark") ? Color.DKGRAY : Color.LTGRAY
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 1);

        p.setMargins(0, 8, 0, 8);
        area.addView(line, p);
    }

    private String getCommentary(
        String book, int chapter, int verse) {

        String key = book + "|" + chapter + "|" + verse;

        switch (key) {

            case "Genesis|1|1":
                return "Versetul deschide relatarea creației. Dumnezeu este prezentat ca sursa existenței tuturor lucrurilor. Cerurile și pământul exprimă totalitatea creației. Textul începe cu Dumnezeu, nu cu omul sau cu materia. Ideea centrală este că lumea nu este independentă de Creator.";

            case "Genesis|1|2":
                return "Pământul este descris înainte de organizarea lui în forma prezentată în continuarea capitolului. Întunericul și adâncul apelor creează cadrul relatării, iar Duhul lui Dumnezeu este prezent deasupra apelor. Versetul pregătește momentul în care Dumnezeu aduce ordine și viață.";

            case "Genesis|1|3":
                return "Dumnezeu vorbește, iar lumina apare. Cuvântul divin are autoritate și putere creatoare. Lumina este primul element separat și numit în relatarea creației. Textul subliniază că Dumnezeu aduce ordine acolo unde era întuneric.";

            case "Genesis|1|27":
                return "Omul este creat după chipul lui Dumnezeu. Această afirmație oferă demnitate fiecărei persoane și arată că omul are o responsabilitate specială în creație. Textul menționează atât bărbatul, cât și femeia ca purtători ai chipului lui Dumnezeu.";

            case "Psalms|23|1":
                return "Imaginea păstorului exprimă grija, conducerea și protecția lui Dumnezeu. David Îl prezintă pe Domnul ca pe Cel care poartă de grijă celui care Îi aparține. Încrederea exprimată aici nu înseamnă absența dificultăților, ci siguranța prezenței și îngrijirii lui Dumnezeu.";

            case "Isaiah|40|31":
                return "Versetul vorbește despre puterea primită de cei care își pun nădejdea în Domnul. Imaginea vulturilor sugerează înnoire și rezistență. Contextul capitolului este unul de încurajare pentru un popor obosit și apăsat.";

            case "Matthew|5|9":
                return "Fericirea făcătorilor de pace nu se referă doar la evitarea conflictelor. Ea descrie oameni care caută împăcarea și lucrează pentru relații drepte. Ei reflectă caracterul lui Dumnezeu, care cheamă oamenii la împăcare.";

            case "Matthew|6|33":
                return "Isus îi îndeamnă pe ascultători să pună Împărăția lui Dumnezeu și dreptatea Lui pe primul loc. Contextul vorbește despre îngrijorările legate de hrană, îmbrăcăminte și viitor. Prioritatea spirituală nu elimină responsabilitățile zilnice, ci le așază într-o perspectivă a încrederii în Dumnezeu.";

            case "John|1|1":
                return "Evanghelia după Ioan începe prezentând Cuvântul ca fiind existent de la început, aflat în relație cu Dumnezeu și având natură divină. În continuarea pasajului, Cuvântul este identificat cu Isus Hristos. Versetul este fundamental pentru înțelegerea identității lui Hristos în Evanghelia după Ioan.";

            case "John|3|16":
                return "Versetul rezumă mesajul iubirii lui Dumnezeu și al mântuirii prin Fiul Său. Dragostea divină este prezentată prin dăruirea Fiului, iar răspunsul omului este credința. Scopul exprimat este viața veșnică, nu condamnarea.";

            case "John|14|6":
                return "Isus Se prezintă ca singura cale către Tatăl și ca adevărul și viața. În context, El îi încurajează pe ucenici înainte de plecarea Sa. Afirmația arată rolul central al lui Hristos în relația omului cu Dumnezeu.";

            case "Romans|3|23":
                return "Pavel afirmă că toți oamenii au păcătuit și sunt lipsiți de slava lui Dumnezeu. Ideea elimină mândria spirituală și arată nevoia universală de har. În contextul epistolei, versetul pregătește explicația îndreptățirii prin credință.";

            case "Romans|5|8":
                return "Dragostea lui Dumnezeu este demonstrată prin faptul că Hristos a murit pentru oameni în timp ce aceștia erau încă păcătoși. Inițiativa mântuirii vine de la Dumnezeu. Textul pune accentul pe har, nu pe meritul omului.";

            case "Romans|8|28":
                return "Pavel vorbește despre lucrarea lui Dumnezeu în viața celor care Îl iubesc și sunt chemați după planul Său. Versetul nu promite că fiecare eveniment este bun în sine, ci afirmă că Dumnezeu poate lucra chiar și prin împrejurări grele pentru împlinirea planului Său.";

            case "Ephesians|2|8":
                return "Mântuirea este prezentată ca dar al harului lui Dumnezeu, primit prin credință. Omul nu o poate câștiga prin propriile merite. În continuarea pasajului, Pavel explică faptul că faptele bune sunt rezultatul vieții noi, nu prețul mântuirii.";

            case "Ephesians|2|9":
                return "Pavel exclude lauda omului ca și cum mântuirea ar fi rezultatul performanței personale. Accentul cade pe harul lui Dumnezeu. Versetul trebuie citit împreună cu versetul următor, care vorbește despre viața pregătită de Dumnezeu pentru fapte bune.";

            case "Philippians|4|13":
                return "Pavel vorbește despre puterea de a rămâne credincios atât în lipsuri, cât și în belșug. Contextul nu este o promisiune că orice obiectiv personal va fi împlinit, ci mărturia că Hristos îl întărește în orice împrejurare.";

            case "1 John|4|8":
                return "Dumnezeu este prezentat ca izvorul iubirii. Ioan arată că iubirea adevărată nu este doar o emoție, ci reflectă caracterul lui Dumnezeu. În context, dragostea față de aproapele este o dovadă a cunoașterii lui Dumnezeu.";

            default:
                return "Pentru acest verset nu este încă disponibil un comentariu explicativ dedicat. Citește versetele dinainte și de după el, observă cine vorbește, cui îi vorbește și care este ideea principală a pasajului. Modulul va putea fi completat treptat cu explicații documentate pentru fiecare capitol și verset.";
        }
    }

    // SETARI

    private void showSettings() {
        clearScreen("SETĂRI");

        content.addView(textView(
            "Personalizează aplicația", 18
        ));

        content.addView(textView(
            "Aspectul aplicației", 17
        ));

        RadioGroup themes = new RadioGroup(this);
        themes.setOrientation(RadioGroup.VERTICAL);

        String[] names = {"Luminos", "Întunecat", "Sepia"};
        String[] values = {"light", "dark", "sepia"};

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

        themes.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selected = group.findViewById(checkedId);

            if (selected != null) {
                appTheme = selected.getTag().toString();

                prefs.edit()
                    .putString("appTheme", appTheme)
                    .apply();

                applyTheme();
                showSettings();
            }
        });

        content.addView(textView(
            "Mărimea textului Bibliei", 17
        ));

        TextView sizeValue = textView(fontSize + " px", 16);
        content.addView(sizeValue);

        SeekBar sizeBar = new SeekBar(this);
        sizeBar.setMax(12);
        sizeBar.setProgress(fontSize - 14);
        content.addView(sizeBar);

        sizeBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean fromUser) {

                    fontSize = 14 + progress;
                    sizeValue.setText(fontSize + " px");

                    prefs.edit()
                        .putInt("fontSize", fontSize)
                        .apply();
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        content.addView(textView(
            "Spațierea dintre versete", 17
        ));

        TextView spacingValue = textView(
            verseSpacing + " unități", 16
        );

        content.addView(spacingValue);

        SeekBar spacingBar = new SeekBar(this);
        spacingBar.setMax(20);
        spacingBar.setProgress(verseSpacing);
        content.addView(spacingBar);

        spacingBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean fromUser) {

                    verseSpacing = progress;
                    spacingValue.setText(
                        verseSpacing + " unități"
                    );

                    prefs.edit()
                        .putInt("verseSpacing", verseSpacing)
                        .apply();
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        content.addView(textView("Stilul fontului", 17));

        String[] fontNames = {
            "Normal", "Serif", "Monospațiat"
        };

        String[] fontValues = {
            "normal", "serif", "mono"
        };

        Spinner fontSpinner = new Spinner(this);

        ArrayAdapter<String> fontAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, fontNames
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
                    View view, int position, long id) {

                    fontStyle = fontValues[position];

                    prefs.edit()
                        .putString("fontStyle", fontStyle)
                        .apply();
                }
            }
        );

        Button reset = button("Resetează toate setările");
        content.addView(reset);

        reset.setOnClickListener(v -> {
            fontSize = 17;
            verseSpacing = 8;
            appTheme = "light";
            fontStyle = "normal";

            prefs.edit()
                .putInt("fontSize", 17)
                .putInt("verseSpacing", 8)
                .putString("appTheme", "light")
                .putString("fontStyle", "normal")
                .apply();

            applyTheme();
            showSettings();
        });

        addBackButton();
    }

    private void applyTheme() {
        if (root == null || content == null) return;

        root.setBackgroundColor(backgroundColor());
        content.setBackgroundColor(backgroundColor());

        getWindow().setStatusBarColor(
            appTheme.equals("dark")
                ? Color.BLACK
                : Color.rgb(25, 39, 58)
        );

        getWindow().setNavigationBarColor(Color.BLACK);
    }
}
