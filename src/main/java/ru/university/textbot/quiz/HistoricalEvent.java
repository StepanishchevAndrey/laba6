package ru.university.textbot.quiz;

public class HistoricalEvent {
    private final String eventName;
    private final int year;

    public HistoricalEvent(String eventName, int year) {
        this.eventName = eventName;
        this.year = year;
    }

    public String getEventName() {
        return eventName;
    }

    public int getYear() {
        return year;
    }
}