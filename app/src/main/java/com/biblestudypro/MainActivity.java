package com.biblestudypro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.TextUtils;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Comparator;

public class MainActivity extends Activity {

    private JSONObject bible;

    private LinearLayout root;
    private LinearLayout versesLayout;
    private Spinner bookSpinner;
    private Spinner chapterSpinner;
    private EditText searchBox;
    private TextView status;

    private final ArrayList<String> bookKeys = new ArrayList<>();
    private final ArrayList<String> chapterKeys = new ArrayList<>();

    private String loadError = "";

    private final String[] englishBooks = {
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

    private final String[] romanianBooks = {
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

    private final ArrayList<String> displayNames = new ArrayList<>();

    private final int brown = Color.rgb(80,55,35);
    private final int background = Color.rgb(245,242,235);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadBible();

        if (bible == null) {
            showError();
        } else {
            showBible();
        }
    }

    private void loadBible() {
        try {
            bookKeys.clear();

            InputStream input =
                getAssets().open("Ron_wp_bible.json");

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

            Iterator<String> iterator = bible.keys();

            while (iterator.hasNext()) {
                String key = iterator.next();

                if (bible.optJSONObject(key) != null) {
                    bookKeys.add(key);
                }
            }

            if (bookKeys.isEmpty()) {
                throw new Exception(
                    "Fișierul JSON nu conține cărți biblice."
                );
            }

            final ArrayList<String> ordered = new ArrayList<>();

            for (String expected : englishBooks) {
                String found = findBookKey(expected);

                if (found != null) {
                    ordered.add(found);
                }
            }

            for (String key : bookKeys) {
                if (!ordered.contains(key)) {
                    ordered.add(key);
                }
            }

            bookKeys.clear();
            bookKeys.addAll(ordered);

            displayNames.clear();

            for (String key : bookKeys) {
                displayNames.add(getRomanianName(key));
            }

        } catch (Exception e) {
            bible = null;

            loadError = e.getClass().getSimpleName()
                + ": " + String.valueOf(e.getMessage());
        }
    }

    private String normalize(String value) {
        return value.replace(" ", "")
            .replace("_", "")
            .replace("-", "")
            .toLowerCase();
    }

    private String findBookKey(String expected) {
        String target = normalize(expected);

        for (String key : bookKeys) {
            if (normalize(key).equals(target)) {
                return key;
            }
        }

        return null;
    }

    private String getRomanianName(String key) {
        for (int i = 0; i < englishBooks.length; i++) {
            if (normalize(englishBooks[i])
                .equals(normalize(key))) {
                return romanianBooks[i];
            }
        }

        return key;
    }

    private void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 12);
        root.setBackgroundColor(background);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(25);
        heading.setTextColor(brown);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(8, 12, 8, 18);

        root.addView(heading);

        setContentView(root);
    }

    private void showError() {
        setup("BIBLE STUDY PRO");

        TextView error = new TextView(this);

        error.setText(
            "Nu am putut deschide Biblia.\n\n" +
            "Detalii tehnice:\n" + loadError +
            "\n\nVerifică fișierul:\n" +
            "app/src/main/assets/Ron_wp_bible.json"
        );

        error.setTextSize(16);
        error.setTextColor(Color.RED);
        error.setPadding(12, 12, 12, 12);

        root.addView(error);
    }

    private void showBible() {
        setup("BIBLE STUDY PRO");

        TextView label = new TextView(this);
        label.setText("Alege cartea biblică:");
        label.setTextSize(17);
        root.addView(label);

        bookSpinner = new Spinner(this);

        ArrayAdapter<String> bookAdapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                displayNames
            );

        bookAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        bookSpinner.setAdapter(bookAdapter);
        root.addView(bookSpinner);

        TextView chapterLabel = new TextView(this);
        chapterLabel.setText("Alege capitolul:");
        chapterLabel.setTextSize(17);
        root.addView(chapterLabel);

        chapterSpinner = new Spinner(this);
        root.addView(chapterSpinner);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setHint("Caută cuvânt sau expresie...");
        root.addView(searchBox);

        Button searchButton = new Button(this);
        searchButton.setText("Caută în Biblie");
        root.addView(searchButton);

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(brown);
        status.setPadding(4, 8, 4, 8);
        root.addView(status);

        ScrollView scroll = new ScrollView(this);

        versesLayout = new LinearLayout(this);
        versesLayout.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(versesLayout);

        root.addView(
            scroll,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1
            )
        );

        bookSpinner.setOnItemSelectedListener(
            new AdapterView.OnItemSelectedListener() {

                @Override
                public void onNothingSelected(
                    AdapterView<?> parent) {
                }

                @Override
                public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    loadChapters(position);
                }
            }
        );

        chapterSpinner.setOnItemSelectedListener(
            new AdapterView.OnItemSelectedListener() {

                @Override
                public void onNothingSelected(
                    AdapterView<?> parent) {
                }

                @Override
                public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    displayChapter(position);
                }
            }
        );

        searchButton.setOnClickListener(
            v -> searchBible()
        );

        status.setText(
            "Biblia a fost încărcată. " +
            bookKeys.size() + " cărți disponibile."
        );
    }

    private void loadChapters(int bookPosition) {
        try {
            if (bookPosition < 0 ||
                bookPosition >= bookKeys.size()) {
                return;
            }

            String key = bookKeys.get(bookPosition);

            JSONObject book = bible.getJSONObject(key);

            chapterKeys.clear();

            Iterator<String> iterator = book.keys();

            while (iterator.hasNext()) {
                String chapter = iterator.next();

                if (book.optJSONObject(chapter) != null) {
                    chapterKeys.add(chapter);
                }
            }

            Collections.sort(
                chapterKeys,
                Comparator.comparingInt(
                    Integer::parseInt
                )
            );

            if (chapterKeys.isEmpty()) {
                status.setText("Cartea nu conține capitole.");
                return;
            }

            ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    chapterKeys
                );

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            );

            chapterSpinner.setAdapter(adapter);

        } catch (Exception e) {
            status.setText(
                "Eroare la citirea capitolelor: " +
                e.getMessage()
            );
        }
    }

    private void displayChapter(int position) {
        try {
            if (position < 0 ||
                position >= chapterKeys.size()) {
                return;
            }

            int bookPosition =
                bookSpinner.getSelectedItemPosition();

            if (bookPosition < 0 ||
                bookPosition >= bookKeys.size()) {
                return;
            }

            String bookKey = bookKeys.get(bookPosition);
            String chapterKey = chapterKeys.get(position);

            JSONObject chapter = bible
                .getJSONObject(bookKey)
                .getJSONObject(chapterKey);

            versesLayout.removeAllViews();

            ArrayList<String> numbers = new ArrayList<>();

            Iterator<String> iterator = chapter.keys();

            while (iterator.hasNext()) {
                String number = iterator.next();

                if (chapter.has(number)) {
                    numbers.add(number);
                }
            }

            Collections.sort(
                numbers,
                Comparator.comparingInt(Integer::parseInt)
            );

            for (String number : numbers) {
                TextView verse = new TextView(this);

                verse.setText(
                    number + ". " + chapter.optString(number)
                );

                verse.setTextSize(17);
                verse.setTextColor(Color.DKGRAY);
                verse.setPadding(10, 10, 10, 10);

                versesLayout.addView(verse);
            }

            status.setText(
                getRomanianName(bookKey) +
                " " + chapterKey +
                " • " + numbers.size() + " versete"
            );

        } catch (Exception e) {
            status.setText(
                "Eroare la afișarea capitolului: " +
                e.getMessage()
            );
        }
    }

    private void searchBible() {
        String query = searchBox.getText()
            .toString()
            .trim()
            .toLowerCase();

        if (TextUtils.isEmpty(query)) {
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

                        String text =
                            chapter.optString(verseKey, "");

                        if (text.toLowerCase().contains(query)) {
                            TextView result = new TextView(this);

                            result.setText(
                                getRomanianName(bookKey) +
                                " " + chapterKey +
                                ":" + verseKey +
                                "\n" + text
                            );

                            result.setTextSize(16);
                            result.setTextColor(Color.DKGRAY);
                            result.setPadding(10, 12, 10, 12);

                            versesLayout.addView(result);

                            count++;

                            if (count >= 300) {
                                break;
                            }
                        }
                    }

                    if (count >= 300) {
                        break;
                    }
                }

                if (count >= 300) {
                    break;
                }
            }

            status.setText(
                "Rezultate găsite: " + count +
                (count == 300 ? " (primele 300)" : "")
            );

        } catch (Exception e) {
            status.setText(
                "Eroare la căutare: " + e.getMessage()
            );
        }
    }
}
