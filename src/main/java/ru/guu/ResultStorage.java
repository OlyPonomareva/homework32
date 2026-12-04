// Классы игры входят в пакет ru.guu; пакет объединяет связанные классы под общим именем.
package ru.guu;
// Подключаем IOException: тип ошибки чтения или записи файла.
import java.io.IOException;
// Подключаем StandardCharsets: обозначение кодировки UTF-8.
import java.nio.charset.StandardCharsets;
// Подключаем Files: готовые операции чтения и записи файлов.
import java.nio.file.Files;
// Подключаем Path: объект пути к файлу.
import java.nio.file.Path;
// Подключаем StandardOpenOption: режимы создания и дописывания файла.
import java.nio.file.StandardOpenOption;
// Подключаем LocalDateTime: текущие системные дата и время.
import java.time.LocalDateTime;
// Подключаем DateTimeFormatter: правило превращения даты и времени в строку.
import java.time.format.DateTimeFormatter;

// Работа только с файлом результатов; этот класс не управляет игровыми правилами.
public class ResultStorage {
    // Храним путь к файлу результатов; Path описывает расположение файла.
    private final Path file;

    // Конструктор хранилища получает путь к файлу, в который будут дописываться результаты.
    public ResultStorage(Path file) {
        // Запоминаем переданный путь; благодаря параметру тесты могут использовать временный файл.
        this.file = file;
    // Конец конструктора ResultStorage.
    }

    // Дописать один результат; IOException предупреждает вызывающий код о возможной ошибке файла.
    public void save(int score, String fields) throws IOException {
        // Берём системные дату и время и превращаем их в текст вида 05.12.2026 14:30.
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        // Собираем одну строку результата с датой, очками и данными игры; в конце ставим перевод строки.
        Files.writeString(file, date + " Score: " + score + " " + fields + System.lineSeparator(),
        // Пишем текст в UTF-8; CREATE создаёт отсутствующий файл, APPEND дописывает к прежним результатам.
        StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    // Конец метода save.
    }
// Конец описания класса ResultStorage.
}
