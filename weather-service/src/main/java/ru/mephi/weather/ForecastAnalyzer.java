package ru.mephi.weather;

import org.json.JSONArray;
import org.json.JSONObject;

public class ForecastAnalyzer {

    private final JSONObject forecast;

    public ForecastAnalyzer(String responseBody) {
        this.forecast = new JSONObject(responseBody);
    }

    public int getCurrentTemperature() {
        return forecast.getJSONObject("fact").getInt("temp");
    }

    public int getForecastDayCount() {
        return forecast.getJSONArray("forecasts").length();
    }

    public double getAverageDayTemperature(int dayCount) {
        JSONArray forecasts = forecast.getJSONArray("forecasts");
        if (dayCount < 1 || dayCount > forecasts.length()) {
            throw new IllegalArgumentException("Некорректное количество суток: " + dayCount);
        }

        double temperatureSum = 0;
        for (int i = 0; i < dayCount; i++) {
            JSONObject dayPart = forecasts.getJSONObject(i)
                    .getJSONObject("parts")
                    .getJSONObject("day");
            temperatureSum += dayPart.getDouble("temp_avg");
        }
        return temperatureSum / dayCount;
    }
}
