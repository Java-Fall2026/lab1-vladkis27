package ua.storage;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.identity.GenericRepository;
import ua.parking.exception.DuplicateIdentityException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class DataLoader<T> {
    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FileStorage<T> storage;
    private final Validator validator;

    public DataLoader(Class<T> entityClass) {
        this.storage = new FileStorage<>(entityClass);
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public LoadResult load(Path file, GenericRepository<T> repository) {
        List<T> items;
        try {
            items = storage.load(file);
        } catch (Exception e) {
            RejectedRecord fileError = new RejectedRecord(0, "file", "Cant read the file: " + e.getMessage());
            log.error("File {}: read 0, added 0, vidhyleno 1", file);
            log.warn("Vidhyleno file {}: [field={}] {}", file, fileError.field(), fileError.message());
            return new LoadResult(0, 0, List.of(fileError));
        }

        if (items == null) {
            items = List.of();
        }

        int readCount = items.size();
        int addedCount = 0;
        List<RejectedRecord> rejected = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            int recordNumber = i + 1;
            T item = items.get(i);

            if (item == null) {
                rejected.add(new RejectedRecord(recordNumber, "record", "Record is null"));
                continue;
            }

            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                for (ConstraintViolation<T> v : violations) {
                    String fieldName = v.getPropertyPath().toString();
                    if (fieldName.isBlank()) {
                        fieldName = "object";
                    }
                    rejected.add(new RejectedRecord(recordNumber, fieldName, v.getMessage()));
                }
                continue;
            }

            try {
                boolean added = repository.addIfAbsent(item);
                if (added) {
                    addedCount++;
                } else {
                    rejected.add(new RejectedRecord(recordNumber, "identity", "Dublicate"));
                }
            } catch (DuplicateIdentityException e) {
                rejected.add(new RejectedRecord(recordNumber, "identity", "Dublicate: " + e.getMessage()));
            }
        }

        log.info("File {}: read {}, added {}, vidhyleno {}", file, readCount, addedCount, rejected.size());
        for (RejectedRecord r : rejected) {
            log.warn("Vidhyleno record #{} (file {}): field='{}', reason='{}'",
                    r.recordNumber(), file, r.field(), r.message());
        }

        return new LoadResult(readCount, addedCount, rejected);
    }
}