package ua.carrental.loader;

import ua.carrental.repository.GenericRepository;
import ua.carrental.storage.FileStorage;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class DataLoader<T> {

    private static final Logger logger =
            LoggerFactory.getLogger(DataLoader.class);

    private final FileStorage<T> storage;
    private final GenericRepository<T> repository;
    private final Validator validator;

    public DataLoader(FileStorage<T> storage,
                      GenericRepository<T> repository,
                      Validator validator) {

        this.storage = storage;
        this.repository = repository;
        this.validator = validator;
    }

    public LoadResult load(Path file) {

        List<RejectedRecord> rejected = new ArrayList<>();

        int readCount = 0;
        int addedCount = 0;

        JsonNode records;

        try {
            records = storage.readRecords(file);

        } catch (IOException | IllegalArgumentException e) {

            logger.error("Cannot read file {}: {}",
                    file, e.getMessage());

            rejected.add(new RejectedRecord(
                    0, "file", e.getMessage()));

            logger.info("File {}: read=0, added=0, rejected=1",
                    file);

            return new LoadResult(0, 0, rejected);
        }

        for (JsonNode record : records) {

            readCount++;

            try {
                T item = storage.readRecord(file, record);

                if (item == null) {
                    reject(rejected, readCount,
                            "record", "Запис не може бути порожнім");
                    continue;
                }

                Set<ConstraintViolation<T>> violations =
                        validator.validate(item);

                if (!violations.isEmpty()) {

                    for (ConstraintViolation<T> violation : violations) {

                        reject(
                                rejected,
                                readCount,
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        );
                    }

                    continue;
                }

                if (repository.addIfAbsent(item)) {
                    addedCount++;
                } else {
                    reject(rejected, readCount,
                            "identity", "Duplicate identity");
                }

            } catch (IOException | IllegalArgumentException e) {

                reject(rejected, readCount,
                        "record", e.getMessage());
            }
        }

        LoadResult result = new LoadResult(
                readCount, addedCount, rejected);

        logger.info(
                "File {}: read={}, added={}, rejected={}",
                file,
                result.readCount(),
                result.addedCount(),
                result.rejectedCount()
        );

        return result;
    }

    private void reject(List<RejectedRecord> rejected,
                        int number,
                        String field,
                        String message) {

        rejected.add(new RejectedRecord(
                number, field, message));

        logger.warn("Rejected record {}: {} - {}",
                number, field, message);
    }
}