package ru.guu;

import java.io.IOException;

public class Finish {
    private boolean recorded;

    public String record(ResultStorage storage, int score, String fields, Runnable sound) {
        if (recorded) return "";
        recorded = true;
        String message;
        try {
            storage.save(score, fields);
            message = "Результат сохранён";
        } catch (IOException e) {
            message = "Не удалось сохранить результат: " + e.getMessage();
        }
        try {
            sound.run();
        } catch (RuntimeException e) {
            message += ". Звук недоступен: " + e.getMessage();
        }
        return message;
    }

    public void reset() { recorded = false; }
}
