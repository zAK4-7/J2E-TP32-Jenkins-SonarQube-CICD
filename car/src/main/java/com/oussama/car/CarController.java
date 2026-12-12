package com.oussama.car;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cars")
public class CarController {

    private static final List<Car> CARS = List.of(
            new Car(1L, "Dacia", "Logan", 2024),
            new Car(2L, "Renault", "Clio", 2023),
            new Car(3L, "Peugeot", "208", 2022));

    @GetMapping
    public List<Car> findAll() {
        return CARS;
    }

    @GetMapping("/{id}")
    public Car findById(@PathVariable Long id) {
        return CARS.stream()
                .filter(car -> car.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new CarNotFoundException(id));
    }
}
