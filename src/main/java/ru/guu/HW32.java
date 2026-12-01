package ru.guu;

import java.nio.file.Path;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class HW32 extends Application {
    final Snake game = new Snake();
    final Canvas canvas = new Canvas(400, 400);
    final Label status = new Label("Ожидание");
    final Label message = new Label();
    final Finish finish = new Finish();
    ResultStorage storage = new ResultStorage(Path.of("results.txt"));
    Timeline timer;
    AudioClip sound;
    String soundError = "";
    Button pause;
    int soundRequests;

    void loadSound() {
        try {
            var resource = getClass().getResource("end.wav");
            if (resource == null) throw new IllegalStateException("end.wav не найден");
            sound = new AudioClip(resource.toExternalForm());
        } catch (RuntimeException e) { soundError = "Звук недоступен: " + e.getMessage(); }
    }

    void newGame() {
        timer.stop();
        finish.reset();
        game.start();
        soundRequests = 0;
        message.setText("");
        pause.setText("Пауза");
        pause.setDisable(false);
        draw();
        timer.playFromStart();
        canvas.requestFocus();
    }

    void update() {
        game.step();
        draw();
        if (game.state == Snake.State.FINISHED) end();
    }

    void end() {
        timer.stop();
        pause.setDisable(true);
        String text = finish.record(storage, game.score(), game.fields(), () -> {
            soundRequests++;
            if (sound == null) throw new IllegalStateException(soundError);
            sound.play(0.3);
        });
        if (!text.isEmpty()) message.setText(text);
    }

    void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#f2f2f2"));g.fillRect(0,0,400,400);
        g.setFill(Color.DARKGREEN);
        for (int[] cell : game.body) g.fillRect(cell[0]*20+1,cell[1]*20+1,18,18);
        if (game.state != Snake.State.WAITING && game.body.size() < 400) {
            g.setFill(Color.CRIMSON);g.fillOval(game.foodX*20+2,game.foodY*20+2,16,16);
        }
        if (game.state == Snake.State.WAITING) status.setText("Ожидание. Нажмите Начать");
        else if (game.state == Snake.State.PAUSED) status.setText("Пауза. " + "Очки: " + game.score);
        else if (game.state == Snake.State.FINISHED) status.setText(game.reason + ". Очки: " + game.score);
        else status.setText("Очки: " + game.score);
    }

    @Override
    public void start(Stage stage) {
        loadSound();
        Label rules = new Label("Стрелки — движение. Еда даёт 10 очков. Стена и собственное тело завершают игру. Заполните поле для победы.");
        rules.setWrapText(true);
        rules.setMaxWidth(400);
        message.setMinHeight(60);
        status.setWrapText(true);status.setMaxWidth(400);
        message.setWrapText(true);message.setMaxWidth(400);
        Button start = new Button("Начать");
        Button again = new Button("Новая игра");
        Button exit = new Button("Выход");
        pause = new Button("Пауза");pause.setDisable(true);
        timer = new Timeline(new KeyFrame(Duration.millis(120), event -> update()));
        timer.setCycleCount(Timeline.INDEFINITE);
        start.setOnAction(event -> { if (game.state == Snake.State.WAITING) newGame(); });
        again.setOnAction(event -> newGame());
        exit.setOnAction(event -> stage.close());
        pause.setOnAction(event -> {
            game.pause();
            if (game.state == Snake.State.PAUSED) { timer.pause(); pause.setText("Продолжить"); }
            else if (game.state == Snake.State.RUNNING) { timer.play(); pause.setText("Пауза"); }
            draw();canvas.requestFocus();
        });
        for (Button button : new Button[]{start,again,pause,exit}) button.setFocusTraversable(false);
        VBox root = new VBox(10, rules, canvas, status, new HBox(8,start,pause,again,exit), message);
        root.setPadding(new Insets(16));
        Scene scene = new Scene(root);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP: game.turn(0,-1); break;
                case DOWN: game.turn(0,1); break;
                case LEFT: game.turn(-1,0); break;
                case RIGHT: game.turn(1,0); break;
                default: return;
            }
            event.consume();
        });
        stage.setScene(scene);stage.setTitle("Змейка — ДЗ2");stage.setResizable(false);
        stage.setOnCloseRequest(event -> timer.stop());
        draw();stage.show();canvas.setFocusTraversable(true);canvas.requestFocus();
    }

    @Override
    public void stop() { if (timer != null) timer.stop(); if (sound != null) sound.stop(); }
    public static void main(String[] args) { launch(args); }
}
