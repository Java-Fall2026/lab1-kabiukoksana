package ua.carrental.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileStorage<T> {

    private final Class<T> type;
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileStorage(Class<T> type) {
        this.type = type;

        jsonMapper = configure(new ObjectMapper());
        yamlMapper = configure(new ObjectMapper(new YAMLFactory()));
    }

    private ObjectMapper configure(ObjectMapper mapper) {
        mapper.registerModule(new JavaTimeModule());

        mapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mapper.enable(
                SerializationFeature.INDENT_OUTPUT);

        mapper.enable(
                DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

        return mapper;
    }

    public ObjectMapper getMapper(Path file) {
        return switch (DataFormat.fromPath(file)) {
            case JSON -> jsonMapper;
            case YAML -> yamlMapper;
        };
    }

    public List<T> load(Path file) throws IOException {
        ObjectMapper mapper = getMapper(file);

        return mapper.readValue(
                file.toFile(),
                mapper.getTypeFactory()
                        .constructCollectionType(List.class, type));
    }

    public JsonNode readRecords(Path file) throws IOException {
        JsonNode records = getMapper(file).readTree(file.toFile());

        if (records == null || !records.isArray()) {
            throw new IOException("Expected an array of records");
        }

        return records;
    }

    public T readRecord(Path file, JsonNode record)
            throws IOException {

        return getMapper(file).treeToValue(record, type);
    }

    public void save(Path file, List<T> items)
            throws IOException {

        ObjectMapper mapper = getMapper(file);

        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        mapper.writeValue(file.toFile(), items);
    }
}