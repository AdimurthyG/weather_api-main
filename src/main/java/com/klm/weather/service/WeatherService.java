package com.klm.weather.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klm.weather.dto.WeatherDto;
import com.klm.weather.exception.WeatherDBException;
import com.klm.weather.model.Weather;
import com.klm.weather.repository.WeatherRepository;
import com.klm.weather.util.WeatherSpecUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WeatherService {
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private WeatherRepository weatherRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public WeatherDto createWeather(WeatherDto weatherDto) {
        Weather weatherToBeSaved = new Weather(weatherDto.getId(), weatherDto.getDate(), weatherDto.getLat(), weatherDto.getLon(), weatherDto.getCity(), weatherDto.getState(), weatherDto.getTemperatures());

        Weather weather = weatherRepository.save(weatherToBeSaved);
        Weather savedWeather = Optional.ofNullable(weather)
                .filter(w -> w.getId() != null)
                .orElseThrow(() -> new WeatherDBException("Failed to save weather to the DB"));
        return WeatherDto.builder()
                .id(savedWeather.getId())
                .city(savedWeather.getCity())
                .date(savedWeather.getDate())
                .lat(savedWeather.getLat())
                .lon(savedWeather.getLon())
                .state(savedWeather.getState())
                .temperatures(savedWeather.getTemperatures())
                .build();
    }


    @Transactional(readOnly = true)
    public List<WeatherDto> getWeatherList(Optional<String> dateOpt, Optional<String> cityOpt, Optional<String> sortOpt) {
        Specification<Weather> spec = Specification.where(null);

        if (dateOpt.isPresent()) {
            LocalDate date = LocalDate.parse(dateOpt.get());
            spec = spec.and(WeatherSpecUtil.hasDate(date));
        }

        if (cityOpt.isPresent()) {
            Set<String> cities = new HashSet<>();
            for (String c : cityOpt.get().split(",")) {
                cities.add(c.trim().toLowerCase());
            }
            spec = spec.and(WeatherSpecUtil.hasCityInIgnoreCase(cities));
        }
        Sort sort = Sort.by("id");
        if (sortOpt.isPresent()) {
            String sortValue = sortOpt.get();
            if (sortValue.equals("date")) {
                sort = Sort.by("date").ascending().and(Sort.by("id"));
            } else if (sortValue.equals("-date")) {
                sort = Sort.by("date").descending().and(Sort.by("id"));
            }
        }
        List<Weather> weatherList = weatherRepository.findAll(spec, sort);
        List<WeatherDto> dtoList = weatherList.stream()
                .map(w -> WeatherDto.builder()
                        .id(w.getId())
                        .city(w.getCity())
                        .date(w.getDate())
                        .lat(w.getLat())
                        .lon(w.getLon())
                        .state(w.getState())
                        .temperatures(w.getTemperatures())
                        .build())
                .collect(Collectors.toList());
        return dtoList;
    }

    @Transactional(readOnly = true)
    public Optional<WeatherDto> getWeatherById(Integer id) {
        return weatherRepository.findById(id)
                .map(w -> WeatherDto.builder()
                        .id(w.getId())
                        .city(w.getCity())
                        .date(w.getDate())
                        .lat(w.getLat())
                        .lon(w.getLon())
                        .state(w.getState())
                        .temperatures(w.getTemperatures())
                        .build());
    }
}
