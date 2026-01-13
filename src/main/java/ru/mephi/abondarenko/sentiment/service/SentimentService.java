package ru.mephi.abondarenko.sentiment.service;

import org.springframework.stereotype.Service;

@Service
public class SentimentService {

    public String analyze(String text) {
        String t = (text == null ? "" : text).toLowerCase();

        if (containsAny(t, "good", "love", "great", "awesome", "excellent", "cool")) return "positive";
        if (containsAny(t, "bad", "hate", "awful", "terrible", "worst", "trash")) return "negative";
        return "neutral";
    }

    private boolean containsAny(String text, String... tokens) {
        for (String token : tokens) {
            if (text.contains(token)) return true;
        }
        return false;
    }
}
