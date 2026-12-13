package ua.edu.nupp.kpp.client;

import javafx.concurrent.Task;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ImportShipmentsTask extends Task<Integer> {

    private static final Logger LOGGER = Logger.getLogger(ImportShipmentsTask.class.getName());
    private static final String EXPECTED_HEADER = "tracking_number;weight;declared_value;description";

    private final Path csvPath;
    private final HttpDeliveryClient apiClient;

    public ImportShipmentsTask(Path csvPath, HttpDeliveryClient apiClient) {
        this.csvPath = csvPath;
        this.apiClient = apiClient;
    }

    @Override
    protected Integer call() throws Exception {
        LOGGER.info("Starting background CSV import of shipments from file: " + csvPath);
        updateMessage("Читання CSV-файлу відправлень...");
        updateProgress(0, 1);

        if (csvPath == null || !Files.exists(csvPath) || !Files.isReadable(csvPath)) {
            throw new IllegalStateException("CSV file not found or not readable: " + csvPath);
        }

        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty.");
        }

        String header = lines.get(0).replace("\uFEFF", "").trim();
        if (!EXPECTED_HEADER.equals(header)) {
            throw new IllegalArgumentException(
                    "Invalid CSV header. Expected: '" + EXPECTED_HEADER + "', got: '" + header + "'"
            );
        }

        List<String> dataLines = lines.subList(1, lines.size()).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();

        int total = dataLines.size();
        if (total == 0) {
            updateProgress(1, 1);
            updateMessage("Немає рядків для імпорту.");
            return 0;
        }

        int processed = 0;
        int imported = 0;
        int skipped = 0;

        for (int i = 0; i < total; i++) {
            if (isCancelled()) {
                LOGGER.info("CSV import cancelled by user after processing " + processed + " of " + total + " rows.");
                updateMessage("Імпорт скасовано. Опрацьовано: " + processed + " із " + total + ", імпортовано: " + imported);
                break;
            }

            int fileLineNumber = i + 2;
            String line = dataLines.get(i);
            String[] fields = line.split(";", -1);

            if (fields.length != 4) {
                skipped++;
                processed++;
                LOGGER.warning("Row " + fileLineNumber + " skipped: expected 4 fields, got " + fields.length);
                updateProgress(processed, total);
                updateMessage("Опрацьовано " + processed + " із " + total + " (успішно: " + imported + ", пропущено: " + skipped + ")");
                continue;
            }

            try {
                String trackingNumber = fields[0].trim();
                double weight = Double.parseDouble(fields[1].trim().replace(",", "."));
                double declaredValue = Double.parseDouble(fields[2].trim().replace(",", "."));
                String description = fields[3].trim();

                if (trackingNumber.isEmpty() || description.isEmpty()) {
                    throw new IllegalArgumentException("Tracking number and description must not be empty");
                }
                if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0) {
                    throw new IllegalArgumentException("Weight must be positive");
                }
                if (Double.isNaN(declaredValue) || Double.isInfinite(declaredValue) || declaredValue < 0) {
                    throw new IllegalArgumentException("Declared value must be non-negative");
                }

                apiClient.addShipment(trackingNumber, weight, description, declaredValue);

                imported++;
                processed++;
                LOGGER.info("Row " + fileLineNumber + " imported successfully (trackingNumber=" + trackingNumber + ")");
            } catch (NumberFormatException ex) {
                skipped++;
                processed++;
                LOGGER.log(Level.WARNING, "Row " + fileLineNumber + " skipped due to invalid number format: " + line, ex);
            } catch (IllegalArgumentException ex) {
                skipped++;
                processed++;
                LOGGER.log(Level.WARNING, "Row " + fileLineNumber + " skipped: " + ex.getMessage() + " (" + line + ")", ex);
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "HTTP/server error while processing row " + fileLineNumber, ex);
                throw ex;
            }

            updateProgress(processed, total);
            updateMessage("Опрацьовано " + processed + " із " + total + " (успішно: " + imported + ", пропущено: " + skipped + ")");
        }

        LOGGER.info("Shipments CSV import finished. Processed: " + processed + ", imported: " + imported + ", skipped: " + skipped);
        return imported;
    }
}