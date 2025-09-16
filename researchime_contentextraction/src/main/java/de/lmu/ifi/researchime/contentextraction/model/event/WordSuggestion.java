package de.lmu.ifi.researchime.contentextraction.model.event;

import java.util.Objects;

/**
 * represents a prompted word in the suggestions strip
 */
public class WordSuggestion {

    private String word;
    private String displayedWord;
    private String typedWord;

    // content data abstracted
    private String wordAbstracted;
    private String displayedWordAbstracted;
    private String typedWordAbstracted;

    private int score;
    private String sourceDict;
    private int positionInStrip; // over all rows, e.g. a value between 0 and 5 in case of 2 rows à 3 suggestions
    private float layoutWeight;

    // settings
    private int suggestionsPerRow;
    private int amountOfWordSuggestions;

    // auto generated
    private int rowIndex;
    private int positionInRow;
    private boolean abbreviated;

    private Integer wordLength;
    private Integer displayedWordLength;
    private Integer typedWordLength;

    private int hashcode;

    public WordSuggestion(String word, String displayedWord, String typedWord, int score, String sourceDict, int positionInStrip, float layoutWeight, int suggestionsPerRow, int amountOfWordSuggestions) {
        this.word = word;
        this.displayedWord = displayedWord;
        this.typedWord = typedWord;
        this.score = score;
        this.sourceDict = sourceDict;
        this.positionInStrip = positionInStrip;
        this.layoutWeight = layoutWeight;
        this.suggestionsPerRow = suggestionsPerRow;
        this.amountOfWordSuggestions = amountOfWordSuggestions;

        // calc row index
        this.rowIndex = positionInStrip / suggestionsPerRow;

        // calc position index in row
        this.positionInRow = positionInStrip % suggestionsPerRow;

        // calc isAbbreviated (check for ...)
        this.abbreviated = !displayedWord.equals(word);

        if (this.word != null) {
            this.wordLength = this.word.length();
        }
        if (this.displayedWord != null) {
            this.displayedWordLength = this.displayedWord.length();
        }
        if (this.typedWord != null) {
            this.typedWordLength = this.typedWord.length();
        }

        this.hashcode = hashCode();
    }

    public String getWord() {
        return word;
    }

    public String getDisplayedWord() {
        return displayedWord;
    }

    public String getTypedWord() {
        return typedWord;
    }

    public void setWordAbstracted(String wordAbstracted) {
        this.wordAbstracted = wordAbstracted;
    }

    public void setDisplayedWordAbstracted(String displayedWordAbstracted) {
        this.displayedWordAbstracted = displayedWordAbstracted;
    }

    public void setTypedWordAbstracted(String typedWordAbstracted) {
        this.typedWordAbstracted = typedWordAbstracted;
    }

    public int getHashcode() {
        return hashcode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WordSuggestion that = (WordSuggestion) o;
        return score == that.score &&
                positionInStrip == that.positionInStrip &&
                Float.compare(that.layoutWeight, layoutWeight) == 0 &&
                suggestionsPerRow == that.suggestionsPerRow &&
                amountOfWordSuggestions == that.amountOfWordSuggestions &&
                rowIndex == that.rowIndex &&
                positionInRow == that.positionInRow &&
                abbreviated == that.abbreviated &&
                Objects.equals(word, that.word) &&
                Objects.equals(displayedWord, that.displayedWord) &&
                Objects.equals(typedWord, that.typedWord) &&
                Objects.equals(wordAbstracted, that.wordAbstracted) &&
                Objects.equals(displayedWordAbstracted, that.displayedWordAbstracted) &&
                Objects.equals(typedWordAbstracted, that.typedWordAbstracted) &&
                Objects.equals(sourceDict, that.sourceDict);
    }

    @Override
    public int hashCode() {
        return Objects.hash(word, displayedWord, typedWord, wordAbstracted, displayedWordAbstracted, typedWordAbstracted, score, sourceDict, positionInStrip, layoutWeight, suggestionsPerRow, amountOfWordSuggestions, rowIndex, positionInRow, abbreviated);
    }
}
