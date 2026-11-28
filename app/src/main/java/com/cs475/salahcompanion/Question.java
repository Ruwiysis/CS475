package com.cs475.salahcompanion;

public class Question {
    private final String text;
    private final String arabicPrompt;      // optional Arabic phrase shown under the question (null if none)
    private final String[] options;
    private final int correctIndex;
    private final boolean arabicOptions;    // true when the four options are Arabic

    public Question(String text, String arabicPrompt, String[] options,
                    int correctIndex, boolean arabicOptions) {
        this.text = text;
        this.arabicPrompt = arabicPrompt;
        this.options = options;
        this.correctIndex = correctIndex;
        this.arabicOptions = arabicOptions;
    }

    public String getText() { return text; }
    public String getArabicPrompt() { return arabicPrompt; }
    public String[] getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public boolean hasArabicOptions() { return arabicOptions; }
}
