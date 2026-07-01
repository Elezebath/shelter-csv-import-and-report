package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.util.*;
import java.util.stream.Collectors;

public class ShelterAnalyticsService {

    public ShelterReportData buildReportData(ImportResult importResult) {
        List<Animal> allAnimals = List.copyOf(importResult.allAnimals());

        Set<String> uniqueSpecies;
        Map<String, List<Animal>> animalsBySpecies;
        List<String> animalsNeedingVetInput;

        // Step 2:
        // Fill all collections:
        // - allAnimals (already available from import)
        // - uniqueSpecies
        // - animalsBySpecies
        // - animalsNeedingVetInput with format name(species)
        uniqueSpecies = allAnimals.stream().map(Animal::getSpecies).collect(Collectors.toCollection(TreeSet::new));
        animalsBySpecies = allAnimals.stream().collect(Collectors.groupingBy(Animal::getSpecies));
        animalsNeedingVetInput = allAnimals.stream()
                .filter(animal -> animal.getAge() == null)
                .map(animal -> animal.getName() + "(" + animal.getSpecies() + ")")
                .collect(Collectors.toList());


        // Step 3:
        // Add necessary fields to ShelterReportData
        // Use stream pipelines for:
        // - vaccinated vs unvaccinated counts per species
        // - oldest animal per species (excluding unknown ages)

        Map<String, Map<Boolean, Long>> vaccinatedCounts =
                allAnimals.stream()
                        .collect(Collectors.groupingBy(
                                Animal::getSpecies,
                                Collectors.groupingBy(
                                        Animal::isVaccinated,
                                        Collectors.counting()
                                )
                        ));


        Map<String, Optional<Animal>> oldestAnimals = allAnimals.stream()
                .filter(animal -> animal.getAge() != null)
                .collect(Collectors.groupingBy(
                        Animal::getSpecies,
                        Collectors.maxBy(Comparator.comparing(Animal::getAge))
                ));

        return new ShelterReportData(importResult, uniqueSpecies, animalsBySpecies, animalsNeedingVetInput, vaccinatedCounts, oldestAnimals);
    }
}
