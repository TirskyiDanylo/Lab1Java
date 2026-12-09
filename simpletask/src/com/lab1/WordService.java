package com.lab1;

import java.util.Arrays;

public class WordService {

    public String[] splitWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        return text.trim().split("\\s+");
    }

    public boolean hasOnlyUniqueChars(String word) {
        for (int i = 0; i < word.length(); i++) {
            for (int j = i + 1; j < word.length(); j++) {
                if (word.charAt(i) == word.charAt(j)) {
                    return false;
                }
            }
        }
        return true;
    }

    public String[] findWordsWithUniqueChars(String text) {
        String[] words = splitWords(text);
        String[] temp = new String[words.length];
        int count = 0;
        for (String word : words) {
            if (hasOnlyUniqueChars(word)) {
                temp[count++] = word;
            }
        }
        return Arrays.copyOf(temp, count);
    }

    public String findRepeatedChars(String word) {
        StringBuilder repeated = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            boolean seenBefore = false;
            for (int k = 0; k < i; k++) {
                if (word.charAt(k) == c) {
                    seenBefore = true;
                    break;
                }
            }
            if (!seenBefore) {
                for (int j = i + 1; j < word.length(); j++) {
                    if (word.charAt(j) == c) {
                        repeated.append(c);
                        break;
                    }
                }
            }
        }
        return repeated.toString();
    }
}
