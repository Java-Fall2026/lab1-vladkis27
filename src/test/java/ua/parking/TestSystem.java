package ua.parking;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.parking.model.Driver;
import ua.storage.FileStorage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TestSystem {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Збереження й читання JSON через FileStorage")
    void testSaveAndLoadJson() throws IOException {
        FileStorage<Driver> storage = new FileStorage<>(Driver.class);
        Path jsonFile = tempDir.resolve("drivers.json");

        List<Driver> drivers = List.of(
                new Driver("11111", "Петренко Іван", "+380501112233"),
                new Driver("22222", "Коваленко Марія", "+380672223344")
        );

        storage.save(jsonFile, drivers);
        List<Driver> loaded = storage.load(jsonFile);

        assertEquals(drivers, loaded);
    }

}