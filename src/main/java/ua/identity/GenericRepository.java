package ua.identity;

import java.util.*;
import org.slf4j.LoggerFactory;
import ua.parking.exception.DuplicateIdentityException;
import org.slf4j.Logger;
import java.util.stream.Stream;
public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);
    private final Map<String, T> items = new LinkedHashMap<>();
    private final IdentityExtractor<T> extractor;
    private final String entityName;
    public GenericRepository(String entityName, IdentityExtractor<T> extractor) {
        if(entityName == null || entityName.isBlank() || extractor == null) {
            throw new IllegalArgumentException("Entity name or extractor must not be null");
        }
        this.extractor = extractor;
        this.entityName = entityName;
    }
    public void add(T item) {
        if(item == null) {
            throw new IllegalArgumentException("Cannot add null item");
        }
        String id = extractor.identityOf(item);
        if(items.containsKey(id)) {
            String msg = String.format("Dublicat in repository '%s'! '%s' already exists", id, entityName);
            log.error(msg);
            throw new DuplicateIdentityException(msg);
        }
        items.put(id, item);
        log.info("Successfully added object with id={}", id);
    } 
    public boolean addIfAbsent(T item) {
        if(item == null) {
            throw new IllegalArgumentException("Cannot add null item");
        }
        String id = extractor.identityOf(item);
        if(items.containsKey(id)) {
            String msg = String.format("Dublicat in repository '%s'! '%s' already exists ( if absent )", entityName, id);
            log.warn(msg);
            return false;
        }
        items.put(id, item);
        log.info("Successfully added object with id={}", id);
        return true;
    }
    public void addAll(Collection<? extends T> items) {
        if(items == null) {
            throw new IllegalArgumentException("Collection if items must not be null");
        }
        for(T item : items) {
            addIfAbsent(item);
        }
    }
    public boolean removeByIdentity(String identity) {
        if(identity == null) {
            log.warn("Cannot remove {} with null identity", entityName);
            throw new IllegalArgumentException("Cannot remove null item");
        }
        T removed = items.remove(identity);
        if(removed != null) {
            log.info("Successfully removed object with id={}", identity);
            return true;
        }
        log.warn("{} with id={} not found for deletion", entityName, identity);
        return false;
    }
    public Optional<T> findByIdentity(String identity) {
        if(identity == null) {
            throw new IllegalArgumentException("Cannot find null item");
        }
        T found = items.get(identity);
        if(found != null) {
            log.debug("Found object in {} by identity={}", entityName, identity);
            return Optional.of(found);
        }
        return Optional.empty();
    }
    public List<T> findAll() {
        return List.copyOf(items.values());
    }
    public int size() {
        return items.size();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        if(comparator == null) {
            throw new IllegalArgumentException("Comparator must not be null");
        }
        return items.values().stream().sorted(comparator).toList();
    }
    public List<T> findAllSortedByIdentity(SortOrder order) {
        if(order == null) {
            throw new IllegalArgumentException("SortOrder must not be null");
        }
        Comparator<String> keyComparator = (order == SortOrder.ASC) ? Comparator.naturalOrder() : Comparator.reverseOrder();
        return items.keySet().stream().sorted(keyComparator).map(items::get).toList();
    }


    // ЧАСТИНА 2

    public Stream<T> stream() {
        return items.values().stream();
    }
}