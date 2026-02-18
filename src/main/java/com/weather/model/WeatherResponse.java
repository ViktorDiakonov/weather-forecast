package com.weather.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherResponse {
    public double latitude;
    public double longitude;
    public CurrentWeather current;
    public Daily daily;

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentWeather {
        @JsonProperty("temperature_2m")
        public double temperature;
        @JsonProperty("relative_humidity_2m")
        public double humidity;
        @JsonProperty("weather_code")
        public int weatherCode;
        @JsonProperty("wind_speed_10m")
        public double windSpeed;

    }

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Daily {
        public String[] time;
        @JsonProperty("temperature_2m_max")
        public double[] tempMax;
        @JsonProperty("temperature_2m_min")
        public double[] tempMin;
        @JsonProperty("weather_code")
        public int[] weatherCode;

    }

}