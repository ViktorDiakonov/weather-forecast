package com.weather.controller;

import com.weather.model.City;
import com.weather.model.WeatherResponse;
import com.weather.service.WeatherService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@AllArgsConstructor
@Controller
public class WeatherController {
    private final WeatherService weatherService;

    @GetMapping("/")
    public String index(Model model, @RequestParam(value = "city", required = false, defaultValue = "Київ") String city) {
        List<City> cities = weatherService.getCities();

        try {
            WeatherResponse weather = weatherService.getWeather(city);

            if (weather != null && weather.getCurrent() != null) {
                System.out.println("===== WEATHER DATA =====");
                System.out.println("City: " + city);
                System.out.println("Temperature: " + weather.getCurrent().temperature);
                System.out.println("Humidity: " + weather.getCurrent().humidity);
                System.out.println("Wind Speed: " + weather.getCurrent().windSpeed);
                System.out.println("Weather Code: " + weather.getCurrent().weatherCode);
                System.out.println("Current object: " + weather.getCurrent());
                System.out.println("=======================");

                model.addAttribute("weather", weather);
                model.addAttribute("cityName", city);
                model.addAttribute("currentDescription", weatherService.getWeatherDescription(weather.getCurrent().weatherCode));
            } else {
                model.addAttribute("error", "Не вдалося отримати дані про погоду. Спробуйте ще раз.");
            }
        } catch (Exception e) {
            System.err.println("Помилка контролера: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Помилка при завантаженні даних: " + e.getMessage());
        }

        model.addAttribute("cities", cities);
        return "index";
    }
}