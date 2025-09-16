package de.lmu.ifi.researchime.contentextraction.model.event;

import java.util.List;

import de.lmu.ifi.researchime.contentextraction.model.event.Event;

public class SuggestionUpdateEvent extends Event {

    private List<WordSuggestion> eventMetaSuggestions;
    private Integer contentLength;

    public SuggestionUpdateEvent(List<WordSuggestion> wordSuggestions){
        super(Type.SUGGESTIONS_UPDATE);
        this.eventMetaSuggestions = wordSuggestions;
        if (wordSuggestions != null && wordSuggestions.size() > 0 && wordSuggestions.get(0).getTypedWord() != null) {
            this.contentLength = wordSuggestions.get(0).getTypedWord().length();
        }
    }

    @Override
    public String toString() {
        return String.format("%s - suggestions: '%s'", super.toString(), eventMetaSuggestions);
    }

    @Override
    public String toBriefString() {
        return String.format("%s - %d suggestions", super.toBriefString(), eventMetaSuggestions != null ? eventMetaSuggestions.size() : 0);
    }

    public List<WordSuggestion> getWordSuggestions(){
        return eventMetaSuggestions;
    }

    public Integer getContentLength() {
        return contentLength;
    }

    public void setContentLength(Integer contentLength) {
        this.contentLength = contentLength;
    }

    // TODO implement anonymize

}
