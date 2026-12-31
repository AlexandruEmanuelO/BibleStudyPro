package com.biblestudypro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.TextUtils;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;

public class MainActivity extends Activity {

    JSONObject bible;
    LinearLayout root, versesLayout;
    Spinner bookSpinner, chapterSpinner;
    EditText searchBox;
    TextView status;

    ArrayList<String> bookKeys = new ArrayList<>();
    ArrayList<String> chapterKeys = new ArrayList<>();
    HashMap<String,String> bookNames = new HashMap<>();

    int brown = Color.rgb(80,55,35);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadBible();
        prepareNames();

        if (bible == null) {
            showError();
        } else {
            showBible();
        }
    }

    void loadBible() {
        try {
            InputStream input = getAssets().open("Ron_wp_bible.json");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            input.close();
            String json = output.toString("UTF-8");
            bible = new JSONObject(json);

            Iterator<String> iterator = bible.keys();
            while (iterator.hasNext()) {
                bookKeys.add(iterator.next());
            }
            Collections.sort(bookKeys);

        } catch (Exception e) {
            bible = null;
        }
    }

    void prepareNames() {
        String[] english = {
            "Genesis","Exodus","Leviticus","Numbers","Deuteronomy",
            "Joshua","Judges","Ruth","1Samuel","2Samuel",
            "1Kings","2Kings","1Chronicles","2Chronicles","Ezra",
            "Nehemiah","Esther","Job","Psalms","Proverbs",
            "Ecclesiastes","SongofSolomon","Isaiah","Jeremiah",
            "Lamentations","Ezekiel","Daniel","Hosea","Joel",
            "Amos","Obadiah","Jonah","Micah","Nahum",
            "Habakkuk","Zephaniah","Haggai","Zechariah","Malachi",
            "Matthew","Mark","Luke","John","Acts",
            "Romans","1Corinthians","2Corinthians","Galatians",
            "Ephesians","Philippians","Colossians",
            "1Thessalonians","2Thessalonians","1Timothy","2Timothy",
            "Titus","Philemon","Hebrews","James","1Peter",
            "2Peter","1John","2John","3John","Jude","Revelation"
        };

        String[] romanian = {
            "Geneza","Exodul","Leviticul","Numeri","Deuteronomul",
            "Iosua","Judecători","Rut","1 Samuel","2 Samuel",
            "1 Împărați","2 Împărați","1 Cronici","2 Cronici","Ezra",
            "Neemia","Estera","Iov","Psalmii","Proverbele",
            "Eclesiastul","Cântarea Cântărilor","Isaia","Ieremia",
            "Plângerile lui Ieremia","Ezechiel","Daniel","Osea","Ioel",
            "Amos","Obadia","Iona","Mica","Naum",
            "Habacuc","Țefania","Hagai","Zaharia","Maleahi",
            "Matei","Marcu","Luca","Ioan","Faptele Apostolilor",
            "Romani","1 Corinteni","2 Corinteni","Galateni",
            "Efeseni","Filipeni","Coloseni",
            "1 Tesaloniceni","2 Tesaloniceni","1 Timotei","2 Timotei",
            "Tit","Filimon","Evrei","Iacov","1 Petru",
            "2 Petru","1 Ioan","2 Ioan","3 Ioan","Iuda","Apocalipsa"
        };

        for (int i = 0; i < english.length; i++) {
            bookNames.put(english[i], romanian[i]);
        }
    }

    void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,18,16,12);
        root.setBackgroundColor(Color.rgb(245,242,235));

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(25);
        heading.setTextColor(brown);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(8,12,8,18);
        root.addView(heading);

        setContentView(root);
    }

    void showError() {
        setup("BIBLE STUDY PRO");
        TextView error = new TextView(this);
        error.setText(
            "Nu am putut deschide Biblia.\n\n" +
            "Verifică dacă fișierul Ron_wp_bible.json " +
            "este în app/src/main/assets/"
        );
        error.setTextSize(18);
        root.addView(error);
    }

    void showBible() {
        setup("BIBLE STUDY PRO");

        TextView label = new TextView(this);
        label.setText("Alege cartea biblică:");
        label.setTextSize(17);
        root.addView(label);

        bookSpinner = new Spinner(this);
        ArrayList<String> displayNames = new ArrayList<>();

        for (String key : bookKeys) {
            displayNames.add(bookNames.containsKey(key)
                ? bookNames.get(key) : key);
        }

        bookSpinner.setAdapter(new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item,
            displayNames
        ));
        root.addView(bookSpinner);

        TextView chapterLabel = new TextView(this);
        chapterLabel.setText("Alege capitolul:");
        chapterLabel.setTextSize(17);
        root.addView(chapterLabel);

        chapterSpinner = new Spinner(this);
        root.addView(chapterSpinner);

        searchBox = new EditText(this);
        searchBox.setHint("Caută în Biblie...");
        root.addView(searchBox);

        Button searchButton = new Button(this);
        searchButton.setText("Caută");
        root.addView(searchButton);

        status = new TextView(this);
        status.setTextSize(14);
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        versesLayout = new LinearLayout(this);
        versesLayout.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(versesLayout);
        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        bookSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    android.view.View view, int position, long id) {
                    loadChapters(position);
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    android.view.View view, int position, long id) {
                    displayChapter(position);
                }
            }
        );

        searchButton.setOnClickListener(v -> searchBible());
    }

    void loadChapters(int bookPosition) {
        try {
            String key = bookKeys.get(bookPosition);
            JSONObject book = bible.getJSONObject(key);

            chapterKeys.clear();
            Iterator<String> iterator = book.keys();
            while (iterator.hasNext()) {
                chapterKeys.add(iterator.next());
            }

            Collections.sort(chapterKeys,
                (a,b) -> Integer.compare(
                    Integer.parseInt(a), Integer.parseInt(b)
                )
            );

            chapterSpinner.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,
                chapterKeys
            ));

        } catch (Exception e) {
            status.setText("Eroare la citirea capitolelor.");
        }
    }

    void displayChapter(int position) {
        try {
            String bookKey = bookKeys.get(
                bookSpinner.getSelectedItemPosition()
            );
            String chapterKey = chapterKeys.get(position);

            JSONObject chapter = bible.getJSONObject(bookKey)
                .getJSONObject(chapterKey);

            versesLayout.removeAllViews();

            Iterator<String> iterator = chapter.keys();
            ArrayList<String> numbers = new ArrayList<>();

            while (iterator.hasNext()) {
                numbers.add(iterator.next());
            }

            Collections.sort(numbers,
                (a,b) -> Integer.compare(
                    Integer.parseInt(a), Integer.parseInt(b)
                )
            );

            for (String number : numbers) {
                TextView verse = new TextView(this);
                verse.setText(number + ". " +
                    chapter.getString(number));
                verse.setTextSize(17);
                verse.setTextColor(Color.DKGRAY);
                verse.setPadding(8,10,8,10);
                versesLayout.addView(verse);
            }

            String name = bookNames.containsKey(bookKey)
                ? bookNames.get(bookKey) : bookKey;

            status.setText(name + " " + chapterKey +
                " • " + numbers.size() + " versete");

        } catch (Exception e) {
            status.setText("Eroare la afișarea capitolului.");
        }
    }

    void searchBible() {
        String query = searchBox.getText().toString()
            .trim().toLowerCase();

        if (query.isEmpty()) {
            status.setText("Scrie un cuvânt pentru căutare.");
            return;
        }

        versesLayout.removeAllViews();
        int count = 0;

        try {
            for (String bookKey : bookKeys) {
                JSONObject book = bible.getJSONObject(bookKey);
                Iterator<String> chapters = book.keys();

                while (chapters.hasNext()) {
                    String chapterKey = chapters.next();
                    JSONObject chapter =
                        book.getJSONObject(chapterKey);

                    Iterator<String> verses = chapter.keys();

                    while (verses.hasNext()) {
                        String verseKey = verses.next();
                        String verseText =
                            chapter.getString(verseKey);

                        if (verseText.toLowerCase().contains(query)) {
                            String name = bookNames.containsKey(bookKey)
                                ? bookNames.get(bookKey) : bookKey;

                            TextView result = new TextView(this);
                            result.setText(name + " " + chapterKey +
                                ":" + verseKey + "\n" + verseText);
                            result.setTextSize(16);
                            result.setTextColor(Color.DKGRAY);
                            result.setPadding(8,12,8,12);
                            versesLayout.addView(result);

                            count++;
                            if (count >= 300) break;
                        }
                    }
                    if (count >= 300) break;
                }
                if (count >= 300) break;
            }

            status.setText("Rezultate găsite: " + count);

        } catch (Exception e) {
            status.setText("Eroare la căutare.");
        }
    }
}
