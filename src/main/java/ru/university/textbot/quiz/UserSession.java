package ru.university.textbot.quiz;

public class UserSession {
    private final long userId;
    private QuizGame quizGame;
    private String currentQuestion;
    private final String userName;

    public UserSession(long userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        this.quizGame = null;
        this.currentQuestion = null;
    }

    public long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public QuizGame getQuizGame() {
        return quizGame;
    }

    public void setQuizGame(QuizGame quizGame) {
        this.quizGame = quizGame;
    }

    public String getCurrentQuestion() {
        return currentQuestion;
    }

    public void setCurrentQuestion(String currentQuestion) {
        this.currentQuestion = currentQuestion;
    }

    public boolean isQuizActive() {
        return quizGame != null && quizGame.isActive();
    }

    public void endQuiz() {
        this.quizGame = null;
        this.currentQuestion = null;
    }
}