package com.example.journalapp.service;

import com.example.journalapp.Cache.AppCache;
import com.example.journalapp.Constants.Placeholders;
import com.example.journalapp.api.response.WeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AppCache appCache;

    @Autowired
    private RedisService redisService;

    public WeatherResponse getWeather(String city) {

        WeatherResponse weatherResponse =
                redisService.get("weather_of_" + city, WeatherResponse.class);

        if (weatherResponse != null) {
            return weatherResponse;
        } else {

            String baseUrl = appCache.appCache.get(AppCache.keys.WEATHER_API.toString());

            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromHttpUrl(baseUrl)
                    .queryParam("access_key", apiKey)
                    .queryParam("query", city);

            String finalUrl = builder.toUriString();
            System.out.println("FINAL WEATHER URL = " + finalUrl);

            ResponseEntity<WeatherResponse> response =
                    restTemplate.exchange(
                            finalUrl,
                            HttpMethod.GET,
                            null,
                            WeatherResponse.class
                    );

            WeatherResponse body = response.getBody();

            if (body != null) {
                redisService.set("weather_of_" + city, body, 300L);
            }

            return body;
        }
    }
}
