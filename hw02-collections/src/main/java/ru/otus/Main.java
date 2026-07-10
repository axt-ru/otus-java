package ru.otus;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        String[] words = {
                "яблоко", "груша", "слива", "яблоко", "апельсин",
                "груша", "яблоко", "банан", "слива", "яблоко",
                "киви", "банан", "груша", "апельсин", "яблоко"
        };

        ArrayUtils.swap(words, 0, words.length - 1);
        System.out.println("Массив после swap: " + ArrayUtils.toArrayList(words));

        Set<String> uniqueWords = new LinkedHashSet<>(ArrayUtils.toArrayList(words));
        System.out.println("Уникальные слова: " + uniqueWords);

        Map<String, Integer> wordCounts = new HashMap<>();
        for (String word : words) {
            wordCounts.put(word, wordCounts.getOrDefault(word, 0) + 1);
        }
        wordCounts.forEach((word, count) ->
                System.out.println(word + " — " + count));
    }
}