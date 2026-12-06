package com.example.veya;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spLangue;
    private Button btnScanner, btnCarnet;
    private SharedPreferences prefs;

    private final String[] noms = {"Anglais", "Français", "Espagnol", "Allemand", "Italien", "Arabe"};
    private final String[] codes = {"en", "fr", "es", "de", "it", "ar"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init();
    }

    private void init() {
        spLangue = findViewById(R.id.spLangue);
        btnScanner = findViewById(R.id.btnScanner);
        btnCarnet = findViewById(R.id.btnCarnet);

        // SharedPreferences : on mémorise la langue choisie
        prefs = getSharedPreferences("lingualens", MODE_PRIVATE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, noms);
        spLangue.setAdapter(adapter);
        spLangue.setSelection(prefs.getInt("langue_index", 2));

        spLangue.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefs.edit().putInt("langue_index", position).apply();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Intent explicite avec extra : on envoie la langue choisie
        btnScanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ScanActivity.class);
                intent.putExtra("langue", codes[spLangue.getSelectedItemPosition()]);
                startActivity(intent);
            }
        });

        btnCarnet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ListeMotsActivity.class));
            }
        });
    }
}