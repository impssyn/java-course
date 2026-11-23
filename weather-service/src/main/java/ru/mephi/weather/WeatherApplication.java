package ru.mephi.weather;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WeatherApplication {

    private static final String API_KEY_NAME = "YANDEX_WEATHER_KEY";
    private static final Path ENV_FILE = Path.of(".env");
    private static final double DEFAULT_LATITUDE = 55.75;
    private static final double DEFAULT_LONGITUDE = 37.62;
    private static final int DEFAULT_LIMIT = 7;

    public static void main(String[] args) {
        String apiKey = loadApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Задайте ключ API в переменной окружения " + API_KEY_NAME
                    + " или в файле .env");
            return;
        }

        double latitude;
        double longitude;
        int limit;
        try {
            latitude = args.length > 0 ? Double.parseDouble(args[0]) : DEFAULT_LATITUDE;
            longitude = args.length > 1 ? Double.parseDouble(args[1]) : DEFAULT_LONGITUDE;
            limit = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_LIMIT;
        } catch (NumberFormatException exception) {
            System.out.println("Использование: <широта> <долгота> <количество суток>");
            return;
        }
        if (limit < 1) {
            System.out.println("Количество суток должно быть положительным числом");
            return;
        }

        YandexWeatherClient client = new YandexWeatherClient(apiKey);
        String responseBody;
        try {
            responseBody = client.getForecast(latitude, longitude, limit);
        } catch (IOException | InterruptedException exception) {
            System.out.println("Не удалось получить прогноз: " + exception.getMessage());
            return;
        }

        System.out.println("Ответ сервиса:");
        System.out.println(responseBody);

        ForecastAnalyzer analyzer = new ForecastAnalyzer(responseBody);
        System.out.println();
        System.out.println("Текущая температура (fact.temp): " + analyzer.getCurrentTemperature() + " °C");

        int dayCount = Math.min(limit, analyzer.getForecastDayCount());
        if (dayCount == 0) {
            System.out.println("В ответе нет прогноза по дням");
            return;
        }
        System.out.printf("Средняя дневная температура за %d сут.: %.1f °C%n",
                dayCount, analyzer.getAverageDayTemperature(dayCount));
    }

    private static String loadApiKey() {
        String apiKey = System.getenv(API_KEY_NAME);
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKey;
        }
        if (!Files.exists(ENV_FILE)) {
            return null;
        }
        try {
            for (String line : Files.readAllLines(ENV_FILE)) {
                String trimmedLine = line.trim();
                if (trimmedLine.startsWith(API_KEY_NAME + "=")) {
                    return trimmedLine.substring(API_KEY_NAME.length() + 1).trim();
                }
            }
        } catch (IOException exception) {
            System.out.println("Не удалось прочитать файл .env: " + exception.getMessage());
        }
        return null;
    }
}
