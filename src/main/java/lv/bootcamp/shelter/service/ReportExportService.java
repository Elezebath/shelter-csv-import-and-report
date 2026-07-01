package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

@Slf4j
public class ReportExportService {

    public void writeReport(Path outputPath, ShelterReportData reportData) {
        // Step 4:
        // 1) Write upload-report.txt in required format.
        // 2) Include generated date, imported/skipped totals.
        // 3) Include unique species and per-species breakdown.
        // 4) Include - oldest animal per species.
        // 5) Include animalsNeedingVetInput as name(species), name2(species2).
        // 6) Use UTF-8 and try-with-resources.

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath.toFile(), StandardCharsets.UTF_8))) {
            writer.write("=== Shelter Intake Report ===");
            writer.newLine();
            writer.write("Date Generated : " + LocalDate.now(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            writer.newLine();
            writer.newLine();
            writer.write("Total Imported: " + reportData.importResult().allAnimals().size());
            writer.newLine();
            writer.write("Total Skipped: " + reportData.importResult().skippedRows());
            writer.newLine();
            writer.newLine();

            writer.write("--- Unique species ---");
            writer.newLine();
            writer.write(String.join(", ", reportData.uniqueSpecies()));
            writer.newLine();
            writer.newLine();
            writer.write("--- Per-species breakdown ---");
            writer.newLine();

            for (String species : reportData.uniqueSpecies()) {
                long total = reportData.animalsBySpecies().get(species).size();
                long vaccinated = reportData.vaccinatedCounts()
                        .getOrDefault(species, Collections.emptyMap())
                        .getOrDefault(true, 0L);

                writer.write(String.format("%s: %d total, %d vaccinated",
                        species, total, vaccinated));
                writer.newLine();
            }

            writer.newLine();
            writer.write("--- Oldest per species ---");
            writer.newLine();

            for (String species : reportData.oldestAnimals().keySet()) {
                reportData.oldestAnimals().get(species).ifPresent(animal -> {
                    try {
                        writer.write(String.format(
                                "%s: %s (age %d)",
                                species,
                                animal.getName(),
                                animal.getAge()
                        ));
                        writer.newLine();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }

            writer.newLine();
            writer.write("--- Needs Vet input to determine age ---");
            writer.newLine();
            writer.write(String.join(", ", reportData.animalsNeedingVetInput()));
            writer.newLine();
        } catch (Exception e) {
            log.error("Failed to write report", e);
        }

    }
}
