package com.biblestudypro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 40, 24, 24);
        layout.setBackgroundColor(Color.rgb(245, 242, 235));

        TextView title = new TextView(this);
        title.setText("BIBLE STUDY PRO");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(70, 50, 30));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(
            "Studiu biblic avansat\n\n" +
            "Biblia\n\n" +
            "Căutare\n\n" +
            "Paralel\n\n" +
            "Ebraică și Greacă\n\n" +
            "Lexicon Strong\n\n" +
            "Comentarii\n\n" +
            "Note personale"
        );
        subtitle.setTextSize(19);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(10, 40, 10, 10);
        layout.addView(subtitle);

        setContentView(layout);
    }
}
