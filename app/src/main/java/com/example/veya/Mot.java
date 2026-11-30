package com.example.veya;

// Classe POJO (modèle) : même structure que la table "mot"
public class Mot {
    private int id;
    private String motOriginal;
    private String traduction;
    private String langue;
    private String date;

    public Mot() {
    }

    public Mot(int id, String motOriginal, String traduction, String langue, String date) {
        this.id = id;
        this.motOriginal = motOriginal;
        this.traduction = traduction;
        this.langue = langue;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMotOriginal() { return motOriginal; }
    public void setMotOriginal(String motOriginal) { this.motOriginal = motOriginal; }

    public String getTraduction() { return traduction; }
    public void setTraduction(String traduction) { this.traduction = traduction; }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}