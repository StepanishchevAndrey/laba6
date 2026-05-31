package ru.university.textbot.quiz;

import java.util.*;

public class QuizGame {
    private final Map<String, Integer> events; // событие год
    private final Set<String> askedEvents; // уже заданные вопросы
    private final List<String> eventList;
    private int score;
    private boolean active;

    public QuizGame(Map<String, Integer> events) {
        this.events = events;
        this.askedEvents = new HashSet<>();
        this.eventList = new ArrayList<>(events.keySet());
        this.score = 0;
        this.active = false;
    }

    public void start() {
        this.active = true;
        this.askedEvents.clear();
        this.score = 0;
    }

    public void stop() {
        this.active = false;
    }

    public boolean isActive() {
        return active;
    }

    public int getScore() {
        return score;
    }

    public String getNextQuestion() {
        if (!active) return null;
        if (askedEvents.size() >= events.size()) return null;

        String event;
        do {
            event = eventList.get(new Random().nextInt(eventList.size()));
        } while (askedEvents.contains(event));

        askedEvents.add(event);
        return event;
    }

    public boolean checkAnswer(String eventName, int userYear) {
        if (!events.containsKey(eventName)) return false;
        return events.get(eventName) == userYear;
    }

    public String processAnswer(String eventName, String userInput) {
        if (!active) return "❌ Викторина не активна. Начните с /quiz";

        try {
            int userYear = Integer.parseInt(userInput.trim());
            boolean correct = checkAnswer(eventName, userYear);

            if (correct) {
                score++;
                int correctYear = events.get(eventName);
                return "✅ Правильно! " + eventName + " — " + correctYear + " год.\n📊 Счёт: " + score;
            } else {
                int correctYear = events.get(eventName);
                return "❌ Неправильно.\nПравильный ответ: " + correctYear + " год.\n📊 Счёт: " + score;
            }
        } catch (NumberFormatException e) {
            return "⚠️ Введите год цифрами (например: 1961)";
        }
    }

    public boolean hasMoreQuestions() {
        return askedEvents.size() < events.size();
    }

    public int getTotalQuestions() {
        return events.size();
    }

    public int getAskedCount() {
        return askedEvents.size();
    }
}