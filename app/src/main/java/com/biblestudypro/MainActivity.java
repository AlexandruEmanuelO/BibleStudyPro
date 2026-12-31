package com.biblestudypro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.TextUtils;
import android.content.SharedPreferences;

public class MainActivity extends Activity {

    LinearLayout root;
    SharedPreferences prefs;

    int bg = Color.rgb(245,242,235);
    int brown = Color.rgb(85,59,38);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("BibleStudyPro", MODE_PRIVATE);
        showHome();
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(brown);
        t.setPadding(16,16,16,16);
        return t;
    }

    void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,24,18,18);
        root.setBackgroundColor(bg);

        TextView heading = text(title,25);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);

        setContentView(root);

        Button back = new Button(this);
        back.setText("Acasă");
        back.setOnClickListener(v -> showHome());
        root.addView(back);
    }

    void addButton(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        root.addView(b);
    }

    void showHome() {
        setup("BIBLE STUDY PRO");

        root.addView(text(
            "Platformă de studiu biblic\nBiblie • Limbi originale • Lexicon",
            16
        ));

        addButton("Biblia", () -> showBible());
        addButton("Căutare", () -> showSearch());
        addButton("Paralel", () -> showParallel());
        addButton("Ebraică și Greacă", () -> showOriginal());
        addButton("Lexicon Strong", () -> showStrong());
        addButton("Comentarii", () -> showComments());
        addButton("Note personale", () -> showNotes());
    }

    void showBible() {
        setup("Biblia");
        root.addView(text(
            "Textul biblic complet va fi integrat după "
            + "adăugarea unei ediții autorizate.",
            17
        ));
        addButton("Geneza", () -> showChapter("Geneza"));
        addButton("Psalmii", () -> showChapter("Psalmii"));
        addButton("Matei", () -> showChapter("Matei"));
        addButton("Ioan", () -> showChapter("Ioan"));
        addButton("Romani", () -> showChapter("Romani"));
    }

    void showChapter(String book) {
        setup(book);
        root.addView(text(
            "Selectarea capitolelor și textul complet "
            + "vor fi conectate la baza biblică.",
            17
        ));
    }

    void showSearch() {
        setup("Căutare biblică");

        EditText query = new EditText(this);
        query.setHint("Introdu cuvântul sau expresia");
        root.addView(query);

        TextView result = text("",17);
        root.addView(result);

        addButton("Caută", () -> {
            String q = query.getText().toString().trim();
            result.setText(q.isEmpty()
                ? "Introdu un termen de căutare."
                : "Căutarea pentru „" + q
                + "” va folosi baza biblică integrată.");
        });
    }

    void showParallel() {
        setup("Biblia în paralel");
        root.addView(text(
            "Aici vom compara traducerile autorizate "
            + "verset cu verset.",
            17
        ));
    }

    void showOriginal() {
        setup("Ebraică și Greacă");
        root.addView(text(
            "Modul pregătit pentru textul ebraic, "
            + "grecesc, transliterare și analiză morfologică.",
            17
        ));
    }

    void showStrong() {
        setup("Lexicon Strong");
        root.addView(text(
            "Modul pregătit pentru dicționarele "
            + "Strong H și G.",
            17
        ));
    }

    void showComments() {
        setup("Comentarii biblice");
        root.addView(text(
            "Comentariile vor fi integrate cu "
            + "autorul și sursa fiecăruia.",
            17
        ));
    }

    void showNotes() {
        setup("Note personale");

        EditText notes = new EditText(this);
        notes.setHint("Scrie notele tale...");
        notes.setMinLines(6);
        notes.setGravity(Gravity.TOP);
        notes.setText(prefs.getString("notes",""));
        root.addView(notes);

        addButton("Salvează notele", () -> {
            prefs.edit()
                .putString("notes",notes.getText().toString())
                .apply();

            Toast.makeText(this,
                "Note salvate!",
                Toast.LENGTH_SHORT).show();
        });
    }
}
