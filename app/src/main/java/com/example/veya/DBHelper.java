package com.example.veya;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// Classe Helper (TP6) : création de la base et opérations LDD / LMD
public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "lingualens.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "mot";
    public static final String COL_ID = "_id";          // "_id" obligatoire pour SimpleCursorAdapter
    public static final String COL_ORIGINAL = "mot_original";
    public static final String COL_TRADUCTION = "traduction";
    public static final String COL_LANGUE = "langue";
    public static final String COL_DATE = "date_ajout";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ORIGINAL + " TEXT, "
                + COL_TRADUCTION + " TEXT, "
                + COL_LANGUE + " TEXT, "
                + COL_DATE + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ---------- LMD ----------
    public void insertMot(Mot m) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_ORIGINAL, m.getMotOriginal());
        v.put(COL_TRADUCTION, m.getTraduction());
        v.put(COL_LANGUE, m.getLangue());
        v.put(COL_DATE, m.getDate());
        db.insert(TABLE, null, v);
        db.close();
    }

    public void updateMot(Mot m) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_ORIGINAL, m.getMotOriginal());
        v.put(COL_TRADUCTION, m.getTraduction());
        v.put(COL_LANGUE, m.getLangue());
        v.put(COL_DATE, m.getDate());
        db.update(TABLE, v, COL_ID + "=?", new String[]{String.valueOf(m.getId())});
        db.close();
    }

    public void deleteMot(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ---------- SELECT ----------
    // rawQuery : tous les mots (le plus récent en premier)
    // NB : on ne ferme pas la base ici, sinon le Cursor serait fermé
    public Cursor getAllMots() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY " + COL_ID + " DESC", null);
    }

    // query : un mot selon son id
    public Mot getOneMot(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        Mot m = null;
        if (c.moveToFirst()) {
            m = new Mot(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4));
        }
        c.close();
        db.close();
        return m;
    }
}