package com.weather.controller;

import com.weather.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class WeatherController {

    private WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/{city}")
    public Object getWeather(@PathVariable("city") String city) {
        return weatherService.getWeather(city);
    }

    @GetMapping("/{city}/{date1}")
    public Object getWeather(@PathVariable("city") String city, @PathVariable("date1") String date1) {
        return weatherService.getWeather(city, date1);
    }

    @GetMapping("/{city}/{date1}/{date2}")
    public Object getWeather(@PathVariable("city") String city, @PathVariable("date1") String date1, @PathVariable("date2") String date2) {
        return weatherService.getWeather(city, date1, date2);
    }
}
