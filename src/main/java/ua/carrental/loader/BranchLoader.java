package ua.carrental.loader;

import ua.carrental.exception.InvalidDataException;
import ua.carrental.model.Branch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BranchLoader {

    private static final Logger log =
            LoggerFactory.getLogger(BranchLoader.class);

    public static Branch parseLine(String line, int lineNumber)
            throws InvalidDataException {

        String[] parts = line.split(",", -1);

        if (parts.length != 2) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected 2 fields");
        }

        try {
            return new Branch(
                    parts[0].trim(),
                    parts[1].trim()
            );

        } catch (IllegalArgumentException e) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    public static List<Branch> load(Path path) {

        List<Branch> branches = new ArrayList<>();

        log.info("Reading branches from {}", path);

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            reader.readLine();

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    Branch branch = parseLine(line, lineNumber);
                    branches.add(branch);

                    log.info("Branch created at line {}", lineNumber);

                } catch (InvalidDataException e) {
                    log.warn("Invalid branch: {}", e.getMessage(), e);
                }
            }

            log.info("Loaded {} branches", branches.size());

        } catch (IOException | SecurityException e) {
            log.error("Cannot read file {}", path, e);

        } finally {
            log.info("Branch loading attempt finished");
        }

        return branches;
    }
}
