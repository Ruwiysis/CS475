package com.cs475.salahcompanion;

public class Flashcard {
    private final int id;
    private final String arabicText;
    private final String transliteration;
    private final String meaning;
    private final String category;
    private final boolean custom;

    public Flashcard(int id, String arabicText, String transliteration,
                     String meaning, String category, boolean custom) {
        this.id = id;
        this.arabicText = arabicText;
        this.transliteration = transliteration;
        this.meaning = meaning;
        this.category = category;
        this.custom = custom;
    }

    public int getId() { return id; }
    public String getArabicText() { return arabicText; }
    public String getTransliteration() { return transliteration; }
    public String getMeaning() { return meaning; }
    public String getCategory() { return category; }
    public boolean isCustom() { return custom; }
}
