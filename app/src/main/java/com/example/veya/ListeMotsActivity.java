package com.example.veya;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ListeMotsActivity extends AppCompatActivity {

    private ListView lvMots;
    private TextView tvVide;
    private DBHelper db;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_mots);
        init();
    }

    private void init() {
        lvMots = findViewById(R.id.lvMots);
        tvVide = findViewById(R.id.tvVide);
        db = new DBHelper(this);

        // Colonnes de la table -> TextView de l'item (item_mot.xml)
        String[] from = {DBHelper.COL_ORIGINAL, DBHelper.COL_TRADUCTION, DBHelper.COL_LANGUE};
        int[] to = {R.id.tvItemOriginal, R.id.tvItemTraduction, R.id.tvItemLangue};

        adapter = new SimpleCursorAdapter(this, R.layout.item_mot, db.getAllMots(), from, to, 0);
        lvMots.setAdapter(adapter);
        lvMots.setEmptyView(tvVide);

        // Clic sur un item -> activité Détail avec l'id du mot
        lvMots.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(ListeMotsActivity.this, DetailMotActivity.class);
                intent.putExtra("id", (int) id);   // id = valeur de la colonne _id
                startActivity(intent);
            }
        });
    }

    // On rafraîchit la liste quand on revient de l'activité Détail
    @Override
    protected void onResume() {
        super.onResume();
        adapter.changeCursor(db.getAllMots());
    }
}