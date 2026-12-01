package ru.guu;

import java.nio.file.Files;
import java.nio.file.Path;

public class Check {
    static int count;
    static void check(String name, boolean ok) {
        System.out.println(name + ": ожидается true, получено " + ok + "; " + (ok ? "OK" : "FAIL"));
        if (!ok) throw new AssertionError(name);
        count++;
    }

    public static void main(String[] args) throws Exception {
        Snake game = new Snake();
        check("Стартовый экран",game.state==Snake.State.WAITING);
        game.start();
        check("Начальная длина", game.body.size()==3 && game.score==0);
        game.foodX=11;game.foodY=10;game.step();
        check("Еда: рост и 10 очков",game.body.size()==4 && game.score==10);
        check("Еда не в теле",!game.occupied(game.foodX,game.foodY,game.body.size()));
        game.start();game.foodX=0;game.foodY=0;
        game.turn(-1,0);game.step();
        check("Обратный ход запрещён",game.body.get(0)[0]==11 && game.body.get(0)[1]==10);
        game.turn(0,-1);game.turn(-1,0);game.step();
        check("Два поворота за тик запрещены",game.body.get(0)[0]==11 && game.body.get(0)[1]==9);
        game.pause();int headX=game.body.get(0)[0],headY=game.body.get(0)[1];
        game.turn(-1,0);game.step();check("Пауза заморозила ввод и модель",game.body.get(0)[0]==headX && game.body.get(0)[1]==headY);
        game.pause();check("Продолжение",game.state==Snake.State.RUNNING);
        game.start();game.foodX=0;game.foodY=0;
        for(int i=0;i<20;i++)game.step();
        check("Стена завершает игру",game.state==Snake.State.FINISHED && game.reason.contains("стеной"));
        game.start();game.body.clear();
        for(int[] cell:new int[][]{{2,2},{2,3},{3,3},{3,2},{3,1}})game.body.add(cell);
        game.foodX=9;game.foodY=9;game.step();
        check("Самостолкновение",game.state==Snake.State.FINISHED && game.reason.contains("с собой"));
        game.start();game.body.clear();
        for(int[] cell:new int[][]{{2,2},{2,3},{3,3},{3,2}})game.body.add(cell);
        game.foodX=9;game.foodY=9;game.step();
        check("Освободившийся хвост доступен",game.state==Snake.State.RUNNING && game.body.get(0)[0]==3 && game.body.get(0)[1]==2);
        game.start();game.body.clear();game.body.add(new int[]{18,19});
        for(int y=0;y<20;y++)for(int x=0;x<20;x++)
            if(!(y==19 && (x==18||x==19)))game.body.add(new int[]{x,y});
        game.foodX=19;game.foodY=19;game.step();
        check("Полное поле: победа без вечного поиска еды",game.body.size()==400 && game.state==Snake.State.FINISHED && game.result().equals("Win"));
        game.start();check("Новая партия сбросила данные",game.body.size()==3 && game.score==0 && game.state==Snake.State.RUNNING);
        Path directory = Files.createTempDirectory("game-check-");
        try {
            Path file = directory.resolve("results.txt");
            ResultStorage storage = new ResultStorage(file);
            Finish finish = new Finish();
            int[] sounds = {0};
            check("Незавершённая партия не создаёт файл", !Files.exists(file));
            String message = finish.record(storage, 20, "Game: Snake Result: GameOver", () -> sounds[0]++);
            finish.record(storage, 20, "Game: Snake Result: GameOver", () -> sounds[0]++);
            check("Одна партия: одна строка и один звук", Files.readAllLines(file).size() == 1 && sounds[0] == 1);
            check("Успешная запись не скрыта", message.equals("Результат сохранён"));
            String line = Files.readAllLines(file).get(0);
            check("Системная дата и единый формат", line.matches("\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2} Score: 20 Game: Snake Result: GameOver"));
            finish.reset();
            finish.record(storage, 20, "Game: Snake Result: GameOver", () -> sounds[0]++);
            check("Две партии: две строки", Files.readAllLines(file).size() == 2 && sounds[0] == 2);
            Finish failure = new Finish();
            String error = failure.record(new ResultStorage(directory), 20, "Game: Snake Result: GameOver", () -> {});
            check("Ошибка файла обработана", error.startsWith("Не удалось сохранить результат:"));
            Finish noSound = new Finish();
            String warning = noSound.record(storage, 20, "Game: Snake Result: GameOver", () -> { throw new IllegalStateException("test"); });
            check("Отсутствие звука не ломает сохранение", warning.contains("Звук недоступен") && Files.readAllLines(file).size() == 3);
        } finally {
            Files.deleteIfExists(directory.resolve("results.txt"));
            Files.delete(directory);
        }
        System.out.println("Всего проверок: " + count);
    }
}
