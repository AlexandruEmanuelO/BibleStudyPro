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

        prefs = getSharedPreferences("BibleStudyPro", MODE_PRIVATE);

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
        addButton("✍ Comentarii", this::showCommentaries);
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

        Spinner bookSpinner = new Spinner(this);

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
                    View view,
                    int position,
                    long id) {

                    currentBook = bookKeys.get(position);
                    loadChapters(chapterSpinner, versesContainer);
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    currentChapter = position + 1;
                    displayVerses(versesContainer);
                }
            }
        );

        addBackButton();
    }

    private void loadChapters(
        Spinner chapterSpinner,
        LinearLayout target) {

        try {
            JSONObject book = bible.getJSONObject(currentBook);

            ArrayList<Integer> chapters = new ArrayList<>();
            Iterator<String> iterator = book.keys();

            while (iterator.hasNext()) {
                chapters.add(Integer.parseInt(iterator.next()));
            }

            Collections.sort(chapters);

            ArrayList<String> chapterNames = new ArrayList<>();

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
            Toast.makeText(this,
                "Eroare la încărcarea capitolelor",
                Toast.LENGTH_SHORT).show();
        }
    }

    private void displayVerses(LinearLayout target) {
        try {
            target.removeAllViews();

            JSONObject book = bible.getJSONObject(currentBook);
            JSONObject chapter = book.getJSONObject(
                String.valueOf(currentChapter)
            );

            int index = bookKeys.indexOf(currentBook);

            String name = index >= 0
                ? bookNames.get(index)
                : currentBook;

            TextView heading = textView(
                name + " - Capitolul " + currentChapter,20
            );

            heading.setTypeface(null,Typeface.BOLD);
            target.addView(heading);

            ArrayList<Integer> numbers = new ArrayList<>();
            Iterator<String> iterator = chapter.keys();

            while (iterator.hasNext()) {
                numbers.add(Integer.parseInt(iterator.next()));
            }

            Collections.sort(numbers);

            for (Integer number : numbers) {
                String verse = chapter.getString(
                    String.valueOf(number)
                );

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.TOP);
                row.setPadding(4,verseSpacing,4,verseSpacing);

                TextView verseNumber = textView(number + ".",15);
                verseNumber.setTypeface(null,Typeface.BOLD);
                verseNumber.setTextColor(Color.rgb(35,75,120));

                row.addView(verseNumber,
                    new LinearLayout.LayoutParams(36,-2));

                TextView verseText = textView(verse,fontSize);
                verseText.setSingleLine(false);
                verseText.setLineSpacing(5,1.0f);

                setVerseFont(verseText);

                row.addView(verseText,
                    new LinearLayout.LayoutParams(0,-2,1));

                target.addView(row);

                View line = new View(this);
                line.setBackgroundColor(
                    appTheme.equals("dark")
                        ? Color.DKGRAY
                        : Color.LTGRAY
                );

                target.addView(line,
                    new LinearLayout.LayoutParams(-1,1));
            }

        } catch (Exception e) {
            target.addView(textView("Eroare: " + e,15));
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
            String query = input.getText().toString().trim();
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
                    JSONObject book = bible.getJSONObject(bookKeys.get(i));
                    Iterator<String> chapters = book.keys();

                    while (chapters.hasNext()) {
                        String chapterNo = chapters.next();
                        JSONObject chapter = book.getJSONObject(chapterNo);
                        Iterator<String> verses = chapter.keys();

                        while (verses.hasNext()) {
                            String verseNo = verses.next();
                            String verse = chapter.getString(verseNo);

                            if (verse.toLowerCase().contains(query.toLowerCase())) {
                                TextView result = textView(
                                    bookNames.get(i) + " " +
                                    chapterNo + ":" + verseNo +
                                    "\n" + verse,16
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
        notes.setText(prefs.getString("notes",""));

        content.addView(notes,
            new LinearLayout.LayoutParams(-1,-2));

        Button save = button("Salvează notele");
        content.addView(save);

        save.setOnClickListener(v -> {
            prefs.edit()
                .putString("notes",notes.getText().toString())
                .apply();

            Toast.makeText(this,
                "Note salvate!",Toast.LENGTH_SHORT).show();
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

    // COMENTARII BIBLICE

    private void showCommentaries() {
        if (bible == null || bookKeys.isEmpty()) {
            clearScreen("COMENTARII");
            content.addView(textView(
                "Biblia nu a putut fi încărcată.",16
            ));
            addBackButton();
            return;
        }

        clearScreen("COMENTARII BIBLICE");

        content.addView(textView(
            "Alege pasajul pe care dorești să îl studiezi.",
            16
        ));

        content.addView(textView("Cartea biblică:",16));

        Spinner bookSpinner = new Spinner(this);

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

        content.addView(textView("Capitolul:",16));

        Spinner chapterSpinner = new Spinner(this);
        content.addView(chapterSpinner);

        content.addView(textView("Versetul:",16));

        Spinner verseSpinner = new Spinner(this);
        content.addView(verseSpinner);

        LinearLayout commentaryArea = new LinearLayout(this);
        commentaryArea.setOrientation(LinearLayout.VERTICAL);
        content.addView(commentaryArea);

        Runnable updateCommentary = () -> {
            try {
                if (currentBook.isEmpty()) return;

                JSONObject chapter = bible
                    .getJSONObject(currentBook)
                    .getJSONObject(String.valueOf(currentChapter));

                int selected = verseSpinner.getSelectedItemPosition();

                ArrayList<Integer> verseNumbers = new ArrayList<>();
                Iterator<String> keys = chapter.keys();

                while (keys.hasNext()) {
                    verseNumbers.add(Integer.parseInt(keys.next()));
                }

                Collections.sort(verseNumbers);

                if (selected < 0 || selected >= verseNumbers.size()) return;

                int verseNumber = verseNumbers.get(selected);
                String verseText = chapter.getString(
                    String.valueOf(verseNumber)
                );

                displayCommentary(
                    commentaryArea,
                    verseNumber,
                    verseText
                );

            } catch (Exception e) {
                commentaryArea.removeAllViews();
                commentaryArea.addView(textView(
                    "Nu am putut încărca pasajul.",15
                ));
            }
        };

        Runnable updateVerses = () -> {
            try {
                JSONObject chapter = bible
                    .getJSONObject(currentBook)
                    .getJSONObject(String.valueOf(currentChapter));

                ArrayList<Integer> verseNumbers = new ArrayList<>();
                Iterator<String> keys = chapter.keys();

                while (keys.hasNext()) {
                    verseNumbers.add(Integer.parseInt(keys.next()));
                }

                Collections.sort(verseNumbers);

                ArrayList<String> names = new ArrayList<>();

                for (Integer number : verseNumbers) {
                    names.add("Versetul " + number);
                }

                ArrayAdapter<String> adapter =
                    new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        names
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
                    View view,
                    int position,
                    long id) {

                    currentBook = bookKeys.get(position);

                    try {
                        JSONObject book = bible.getJSONObject(currentBook);

                        ArrayList<Integer> chapters = new ArrayList<>();
                        Iterator<String> keys = book.keys();

                        while (keys.hasNext()) {
                            chapters.add(Integer.parseInt(keys.next()));
                        }

                        Collections.sort(chapters);

                        ArrayList<String> names = new ArrayList<>();

                        for (Integer chapter : chapters) {
                            names.add(String.valueOf(chapter));
                        }

                        ArrayAdapter<String> adapter =
                            new ArrayAdapter<>(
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
                    View view,
                    int position,
                    long id) {

                    currentChapter = position + 1;
                    updateVerses.run();
                }
            }
        );

        verseSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    updateCommentary.run();
                }
            }
        );

        addBackButton();
    }

    private void displayCommentary(
        LinearLayout area,
        int verseNumber,
        String verseText) {

        area.removeAllViews();

        int index = bookKeys.indexOf(currentBook);

        String bookName = index >= 0
            ? bookNames.get(index)
            : currentBook;

        String reference =
            bookName + " " + currentChapter + ":" + verseNumber;

        addCommentaryHeading(area,reference);

        addCommentarySection(area,"TEXTUL BIBLIC",verseText);

        String commentary = getCommentary(
            currentBook,currentChapter,verseNumber
        );

        addCommentarySection(
            area,
            "EXPLICAȚIE",
            commentary
        );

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

        TextView source = textView(
            "Notă: explicațiile afișate sunt materiale de studiu redactate pentru aplicație, nu citate dintr-un comentariu publicat.",
            12
        );

        source.setTextColor(foregroundColor());
        area.addView(source);
    }

    private void addCommentaryHeading(
        LinearLayout area,
        String title) {

        TextView heading = textView(title,20);
        heading.setTypeface(null,Typeface.BOLD);
        heading.setPadding(8,18,8,12);
        area.addView(heading);
    }

    private void addCommentarySection(
        LinearLayout area,
        String title,
        String body) {

        TextView heading = textView(title,16);
        heading.setTypeface(null,Typeface.BOLD);
        heading.setTextColor(Color.rgb(35,75,120));

        TextView text = textView(body,16);
        text.setLineSpacing(5,1.0f);

        area.addView(heading);
        area.addView(text);

        View line = new View(this);
        line.setBackgroundColor(
            appTheme.equals("dark")
                ? Color.DKGRAY
                : Color.LTGRAY
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,1);

        p.setMargins(0,8,0,8);
        area.addView(line,p);
    }

    private String getCommentary(
        String book,
        int chapter,
        int verse) {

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

    // SETĂRI

    private void showSettings() {
        clearScreen("SETĂRI");

        content.addView(textView(
            "Personalizează aplicația",18
        ));

        content.addView(textView(
            "Aspectul aplicației",17
        ));

        RadioGroup themes = new RadioGroup(this);
        themes.setOrientation(RadioGroup.VERTICAL);

        String[] names = {"Luminos","Întunecat","Sepia"};
        String[] values = {"light","dark","sepia"};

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
                    .putString("appTheme",appTheme)
                    .apply();

                applyTheme();
                showSettings();
            }
        });

        content.addView(textView(
            "Mărimea textului Bibliei",17
        ));

        TextView sizeValue = textView(fontSize + " px",16);
        content.addView(sizeValue);

        SeekBar sizeBar = new SeekBar(this);
        sizeBar.setMax(12);
        sizeBar.setProgress(fontSize - 14);
        content.addView(sizeBar);

        sizeBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar,int progress,boolean fromUser) {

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

        content.addView(textView(
            "Spațierea dintre versete",17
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
                    SeekBar bar,int progress,boolean fromUser) {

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

        content.addView(textView("Stilul fontului",17));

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
                    View view,int position,long id) {

                    fontStyle = fontValues[position];

                    prefs.edit()
                        .putString("fontStyle",fontStyle)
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
