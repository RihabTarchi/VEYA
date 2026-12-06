package com.example.veya;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailMotActivity extends AppCompatActivity {

    private EditText etOriginal, etTraduction;
    private Button btnModifier, btnSupprimer, btnEcouter, btnPartager;
    private DBHelper db;
    private Mot mot;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_mot);
        init();
    }

    private void init() {
        etOriginal = findViewById(R.id.etOriginal);
        etTraduction = findViewById(R.id.etTraduction);
        btnModifier = findViewById(R.id.btnModifier);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnEcouter = findViewById(R.id.btnEcouter);
        btnPartager = findViewById(R.id.btnPartager);

        db = new DBHelper(this);

        // Récupération de l'id envoyé par ListeMotsActivity
        int id = getIntent().getIntExtra("id", -1);
        mot = db.getOneMot(id);
        if (mot == null) {
            finish();
            return;
        }
        etOriginal.setText(mot.getMotOriginal());
        etTraduction.setText(mot.getTraduction());

        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(Locale.forLanguageTag(mot.getLangue()));
                }
            }
        });

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mot.setMotOriginal(etOriginal.getText().toString());
                mot.setTraduction(etTraduction.getText().toString());
                db.updateMot(mot);
                Toast.makeText(DetailMotActivity.this, R.string.mot_modifie,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnSupprimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.deleteMot(mot.getId());
                Toast.makeText(DetailMotActivity.this, R.string.mot_supprime,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnEcouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tts.speak(etTraduction.getText().toString(),
                        TextToSpeech.QUEUE_FLUSH, null, "mot");
            }
        });

        // Intent IMPLICITE : partager le mot avec une autre application
        btnPartager.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT,
                        etOriginal.getText() + " = " + etTraduction.getText());
                startActivity(Intent.createChooser(intent, getString(R.string.btn_partager)));
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}