package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CsvImportService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int COLUMN_COUNT = 5;


    public ImportResult importAnimals(Path inputPath) {

        int importedRows = 0;
        int skippedRows = 0;
        List<Animal> animals = new ArrayList<>();

        log.info("Starting import from {}", inputPath);

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(inputPath.toFile(), StandardCharsets.UTF_8))) {

            reader.readLine(); // Skip header

            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Animal animal = parseAnimal(line);
                    animals.add(animal);
                    importedRows++;

                } catch (IllegalArgumentException | DateTimeParseException e) {
                    skippedRows++;
                    log.warn("Skipping malformed row: {} ({})", line, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("Failed to read input file", e);
        }

        log.info("Imported {} animals, skipped {} rows", importedRows, skippedRows);

        return new ImportResult(animals, skippedRows);
    }
    private Animal parseAnimal(String line) {

        String[] parts = line.split(",");

        if (parts.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("Wrong number of columns");
        }

        String name = parts[0].trim();
        String species = parts[1].trim();
        String ageValue = parts[2].trim();
        String vaccinatedValue = parts[3].trim();
        String dateValue = parts[4].trim();

        if (name.isEmpty() || species.isEmpty() || dateValue.isEmpty()) {
            throw new IllegalArgumentException("Required field is empty");
        }

        Integer age = ageValue.isEmpty() ? null : Integer.parseInt(ageValue);

        if (age != null && age <= 0) {
            throw new IllegalArgumentException("Age must be positive");
        }

        boolean vaccinated = parseBoolean(vaccinatedValue);

        LocalDate intakeDate = LocalDate.parse(dateValue, DATE_FORMATTER);

        return new Animal(name, species, age, vaccinated, intakeDate);
    }

    private boolean parseBoolean(String value) {

        if (!value.equalsIgnoreCase("true")
                && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Invalid vaccinated value");
        }

        return Boolean.parseBoolean(value);
    }
}

