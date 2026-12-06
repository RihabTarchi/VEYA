package com.example.veya;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScanActivity extends AppCompatActivity {

    private static final int REQUEST_PHOTO = 1;

    private ImageView ivPhoto;
    private TextView tvOriginal, tvTraduction;
    private Button btnPhoto, btnEcouter, btnEnregistrer;

    private String langue = "fr";
    private String motOriginal = "";
    private String motTraduit = "";

    private TextToSpeech tts;
    private Translator translator;
    private ImageLabeler labeler;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);
        init();
    }

    private void init() {
        ivPhoto = findViewById(R.id.ivPhoto);
        tvOriginal = findViewById(R.id.tvOriginal);
        tvTraduction = findViewById(R.id.tvTraduction);
        btnPhoto = findViewById(R.id.btnPhoto);
        btnEcouter = findViewById(R.id.btnEcouter);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        db = new DBHelper(this);

        // Récupération de l'extra envoyé par MainActivity
        String l = getIntent().getStringExtra("langue");
        if (l != null) {
            langue = l;
        }

        // Reconnaissance d'objets (ML Kit)
        labeler = ImageLabeling.getClient(
                new ImageLabelerOptions.Builder().setConfidenceThreshold(0.4f).build());

        // Traducteur anglais -> langue choisie (inutile si la langue est l'anglais)
        String cible = TranslateLanguage.fromLanguageTag(langue);
        if (cible != null && !langue.equals("en")) {
            TranslatorOptions options = new TranslatorOptions.Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(cible)
                    .build();
            translator = Translation.getClient(options);
        }

        // Synthèse vocale (prononciation)
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(Locale.forLanguageTag(langue));
                }
            }
        });

        // Intent IMPLICITE : on demande à Android d'ouvrir une application caméra
        btnPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                try {
                    startActivityForResult(intent, REQUEST_PHOTO);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(ScanActivity.this, R.string.msg_pas_camera,
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        btnEcouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (motTraduit.isEmpty()) {
                    Toast.makeText(ScanActivity.this, R.string.msg_photo_d_abord,
                            Toast.LENGTH_SHORT).show();
                } else {
                    tts.speak(motTraduit, TextToSpeech.QUEUE_FLUSH, null, "mot");
                }
            }
        });

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (motOriginal.isEmpty()) {
                    Toast.makeText(ScanActivity.this, R.string.msg_photo_d_abord,
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(new Date());
                db.insertMot(new Mot(0, motOriginal, motTraduit, langue, date));
                Toast.makeText(ScanActivity.this, R.string.mot_enregistre,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Retour de la caméra (intent avec retour de valeur : Chapitre 5)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PHOTO && resultCode == RESULT_OK && data != null
                && data.getExtras() != null) {
            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            if (bitmap != null) {
                ivPhoto.setImageBitmap(bitmap);
                analyserImage(bitmap);
            }
        }
    }

    private void analyserImage(Bitmap bitmap) {
        motOriginal = "";
        motTraduit = "";
        tvTraduction.setText("");
        tvOriginal.setText(R.string.analyse_en_cours);

        InputImage image = InputImage.fromBitmap(bitmap, 0);
        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    if (labels.isEmpty()) {
                        tvOriginal.setText(R.string.aucun_objet);
                        return;
                    }
                    // Le premier label est celui qui a la meilleure confiance
                    motOriginal = labels.get(0).getText().toLowerCase(Locale.ENGLISH);
                    tvOriginal.setText(motOriginal);
                    traduire(motOriginal);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(ScanActivity.this, R.string.erreur_analyse,
                                Toast.LENGTH_LONG).show());
    }

    private void traduire(String mot) {
        if (translator == null) {          // langue = anglais : pas de traduction
            motTraduit = mot;
            tvTraduction.setText(mot);
            return;
        }
        tvTraduction.setText(R.string.traduction_en_cours);
        DownloadConditions conditions = new DownloadConditions.Builder().build();
        translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener(unused ->
                        translator.translate(mot)
                                .addOnSuccessListener(texte -> {
                                    motTraduit = texte;
                                    tvTraduction.setText(texte);
                                })
                                .addOnFailureListener(e ->
                                        tvTraduction.setText(R.string.erreur_traduction)))
                .addOnFailureListener(e ->
                        Toast.makeText(ScanActivity.this, R.string.erreur_modele,
                                Toast.LENGTH_LONG).show());
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (translator != null) {
            translator.close();
        }
        if (labeler != null) {
            labeler.close();
        }
        super.onDestroy();
    }
}