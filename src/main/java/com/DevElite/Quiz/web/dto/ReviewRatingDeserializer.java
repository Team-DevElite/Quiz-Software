package com.DevElite.Quiz.web.dto;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

/** Prevents fractional JSON ratings from being silently truncated in review requests. */
public class ReviewRatingDeserializer extends StdDeserializer<Integer> {

    public ReviewRatingDeserializer() {
        super(Integer.class);
    }

    /** Requires an integer JSON token; DTO validation handles nulls and the 1–5 range. */
    @Override
    public Integer deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT)) {
            return context.reportInputMismatch(Integer.class, "rating must be an integer");
        }
        return parser.getIntValue();
    }
}
