package de.lmu.ifi.researchime.contentextraction.model.event;

import de.lmu.ifi.researchime.contentextraction.model.event.Event;

public class SuggestionAmountChangeEvent extends Event {

    private String content;

    public SuggestionAmountChangeEvent(int suggestionAmount, int diff){
        super(Type.SUGGESTION_AMOUNT_CHANGE);
        this.content = "{\"amountNew\":"+suggestionAmount+",\"diff\":"+diff+"}";
    }

}
