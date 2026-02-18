package com.weather.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.model.City;
import com.weather.model.WeatherResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Service
public class WeatherService {
    private static final String OPEN_METEO_API = "https://api.open-meteo.com/v1/forecast";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<City> getCities() {
        return Arrays.asList(
                new City("Київ", 50.4501, 30.5234),
                new City("Харків", 50.0055, 36.2304),
                new City("Одеса", 46.4856, 30.7326),
                new City("Львів", 49.8397, 24.0297),
                new City("Донецьк", 48.0159, 37.8028),
                new City("Запоріжжя", 47.8389, 35.1395),
                new City("Дніпро", 48.4647, 35.0461),
                new City("Кривий Ріг", 47.9132, 33.3839),
                new City("Миколаїв", 46.9750, 31.9946),
                new City("Полтава", 49.5992, 34.5501)
        );
    }

    public WeatherResponse getWeather(String cityName) {
        City city = getCities().stream()
                .filter(c -> c.getName().equalsIgnoreCase(cityName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Місто не знайдено: " + cityName));

        try {
            // Явно встановлюємо US локаль, щоб використовувати крапку як розділювач
            String url = String.format(java.util.Locale.US,
                    "%s?latitude=%.2f&longitude=%.2f&current=temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=Europe/Kyiv&forecast_days=7",
                    OPEN_METEO_API,
                    city.getLatitude(),
                    city.getLongitude()
            );

            System.out.println("API URL: " + url);

            String response = restTemplate.getForObject(url, String.class);

            if (response == null || response.isEmpty()) {
                throw new RuntimeException("Пуста відповідь від API");
            }

            System.out.println("API Response: " + response.substring(0, Math.min(200, response.length())));

            // API тепер повертає один об'єкт, не масив
            WeatherResponse weatherResponse = objectMapper.readValue(response, WeatherResponse.class);

            if (weatherResponse == null || weatherResponse.getCurrent() == null) {
                throw new RuntimeException("Неправильна структура даних від API");
            }

            return weatherResponse;

        } catch (Exception e) {
            System.err.println("Помилка при отриманні погоди: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Помилка при отриманні даних про погоду: " + e.getMessage());
        }
    }

    public String getWeatherDescription(int code) {
        return switch (code) {
            case 0 -> "☀️ Ясно";
            case 1, 2 -> "🌤️ Переважно ясно";
            case 3 -> "☁️ Хмарно";
            case 45, 48 -> "🌫️ Туман";
            case 51, 53, 55, 61, 63, 65, 80, 81, 82 -> "🌧️ Дощ";
            case 71, 73, 75, 77, 85, 86 -> "❄️ Сніг";
            case 95, 96, 99 -> "⛈️ Гроза";
            default -> "Unknown";
        };
    }
}