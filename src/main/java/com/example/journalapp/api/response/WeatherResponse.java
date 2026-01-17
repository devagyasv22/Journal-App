package com.example.journalapp.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data; // Import Lombok
import java.util.List;

@Data
public class WeatherResponse {
    private Current current;

    @Data
    public static class Current {
        private int temperature;
        @JsonProperty("weather_descriptions")
        private List<String> weatherDescriptions;
        private int feelslike;

    }
}