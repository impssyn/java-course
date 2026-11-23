package ru.mephi.weather;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class YandexWeatherClient {

    private static final String FORECAST_URL = "https://api.weather.yandex.ru/v2/forecast";
    private static final String KEY_HEADER = "X-Yandex-Weather-Key";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final String apiKey;

    public YandexWeatherClient(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getForecast(double latitude, double longitude, int limit)
            throws IOException, InterruptedException {
        String url = FORECAST_URL + "?lat=" + latitude + "&lon=" + longitude + "&limit=" + limit;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header(KEY_HEADER, apiKey)
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Сервис вернул код " + response.statusCode() + ": " + response.body());
        }
        return response.body();
    }
}
