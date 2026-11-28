package com.cs475.salahcompanion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 25 multiple-choice questions on salah phrases and steps. Each quiz uses 10 random ones. */
public class QuestionBank {

    private static final List<Question> BANK = build();

    public static int size() {
        return BANK.size();
    }

    public static Question get(int index) {
        return BANK.get(index);
    }

    /** Returns `count` different question indexes in random order. */
    public static int[] randomOrder(int count) {
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < BANK.size(); i++) idx.add(i);
        Collections.shuffle(idx);
        int[] order = new int[count];
        for (int i = 0; i < count; i++) order[i] = idx.get(i);
        return order;
    }

    // English question, English options
    private static Question en(String text, int correct, String... options) {
        return new Question(text, null, options, correct, false);
    }

    // English question, Arabic options
    private static Question ar(String text, int correct, String... options) {
        return new Question(text, null, options, correct, true);
    }

    // Arabic phrase shown in the question, English options
    private static Question meaning(String arabic, int correct, String... options) {
        return new Question("What does this phrase mean?", arabic, options, correct, false);
    }

    private static List<Question> build() {
        List<Question> q = new ArrayList<>();

        // Rak'ahs and prayer times
        q.add(en("How many rak'ahs does the Fajr prayer have?", 1, "1", "2", "3", "4"));
        q.add(en("How many rak'ahs does the Maghrib prayer have?", 2, "4", "2", "3", "5"));
        q.add(en("How many rak'ahs does the Isha prayer have (fard)?", 3, "3", "2", "5", "4"));
        q.add(en("How many rak'ahs does the Dhuhr prayer have (fard)?", 0, "4", "2", "3", "6"));
        q.add(en("How many obligatory prayers are there each day?", 2, "3", "4", "5", "6"));
        q.add(en("Which prayer is prayed at dawn?", 1, "Dhuhr", "Fajr", "Asr", "Isha"));
        q.add(en("Which prayer is prayed just after sunset?", 0, "Maghrib", "Asr", "Fajr", "Dhuhr"));

        // What is said (Arabic options)
        q.add(ar("What is said to begin the prayer (Takbirat al-Ihram)?", 2,
                "سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ", "آمِينَ"));
        q.add(ar("What is said in ruku (bowing)?", 1,
                "سُبْحَانَ رَبِّيَ الْأَعْلَى", "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "رَبِّ اغْفِرْ لِي", "آمِينَ"));
        q.add(ar("What is said in sujood (prostration)?", 3,
                "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "رَبَّنَا وَلَكَ الْحَمْدُ", "رَبِّ اغْفِرْ لِي", "سُبْحَانَ رَبِّيَ الْأَعْلَى"));
        q.add(ar("What is said when sitting between the two sujood?", 0,
                "رَبِّ اغْفِرْ لِي", "سُبْحَانَ رَبِّيَ الْأَعْلَى", "اللَّهُ أَكْبَرُ", "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ"));
        q.add(ar("What is said after \"Sami'a Allahu liman hamidah\"?", 2,
                "آمِينَ", "رَبِّ اغْفِرْ لِي", "رَبَّنَا وَلَكَ الْحَمْدُ", "سُبْحَانَ اللَّهِ"));
        q.add(ar("What is said at the end of the prayer when turning right and left?", 1,
                "اللَّهُ أَكْبَرُ", "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", "آمِينَ", "سُبْحَانَ اللَّهِ"));
        q.add(ar("What do worshippers say after finishing Al-Fatiha?", 3,
                "سُبْحَانَ اللَّهِ", "اللَّهُ أَكْبَرُ", "الْحَمْدُ لِلَّهِ", "آمِينَ"));

        // What does it mean (English options)
        q.add(meaning("رَبِّ اغْفِرْ لِي", 1,
                "Glory be to my Lord", "My Lord, forgive me", "All praise is for Allah", "Allah is the Greatest"));
        q.add(meaning("سُبْحَانَ رَبِّيَ الْعَظِيمِ", 1,
                "Glory be to my Lord, the Most High", "Glory be to my Lord, the Most Great",
                "My Lord, forgive me", "Peace be upon you"));
        q.add(meaning("اللَّهُ أَكْبَرُ", 3,
                "Allah is One", "Praise be to Allah", "Glory be to Allah", "Allah is the Greatest"));
        q.add(meaning("السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", 0,
                "Peace and the mercy of Allah be upon you", "Allah is the Greatest",
                "My Lord, forgive me", "All praise is for Allah"));
        q.add(meaning("سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ", 2,
                "Glory be to Allah", "I seek refuge in Allah",
                "Allah hears the one who praises Him", "Allah is the Greatest"));
        q.add(meaning("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 3,
                "I seek Allah's forgiveness", "There is no god but Allah",
                "All praise is for Allah", "Glory be to Allah and praise be to Him"));

        // Steps of the prayer
        q.add(en("Which step comes right after ruku (bowing)?", 1,
                "Tasleem", "Rising from ruku", "Takbirat al-Ihram", "Tashahhud"));
        q.add(en("Which step comes first in the prayer?", 2,
                "Sujood", "Tasleem", "Niyyah (intention)", "Ruku"));
        q.add(en("Which step ends the prayer?", 3,
                "Tashahhud", "Salawat", "Sujood", "Tasleem"));
        q.add(en("Which surah is recited in every rak'ah of the prayer?", 2,
                "Al-Ikhlas", "An-Nas", "Al-Fatiha", "Al-Falaq"));
        q.add(en("Which parts of the body touch the ground in sujood?", 0,
                "Forehead, nose, palms, knees and toes", "Forehead and hands only",
                "Knees and elbows only", "Nose and heels only"));

        return q;
    }
}
