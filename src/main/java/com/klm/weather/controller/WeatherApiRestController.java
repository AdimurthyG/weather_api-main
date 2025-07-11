package com.klm.weather.controller;

import com.klm.weather.dto.WeatherDto;
import com.klm.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/weather")
public class WeatherApiRestController {
    @Autowired
    private WeatherService weatherService;

    @PostMapping
    public ResponseEntity<WeatherDto> createWeather(@RequestBody WeatherDto weatherRequest) {
        return new ResponseEntity<>(weatherService.createWeather(weatherRequest), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<WeatherDto>> getWeatherList(@RequestParam Optional<String> date,
                                                           @RequestParam Optional<String> city,
                                                           @RequestParam Optional<String> sort) {
        return new ResponseEntity<>(weatherService.getWeatherList(date, city, sort), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WeatherDto> getWeatherById(@PathVariable("id") Integer id) {
        return weatherService.getWeatherById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

}
