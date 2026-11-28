package ua.identity;

import java.util.*;
import org.slf4j.LoggerFactory;

import ua.parking.exception.DuplicateIdentityException;
import org.slf4j.Logger;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);
    private final List<T> items = new ArrayList<>();
    private final IdentityExtractor<T> extractor;
    private final String entityName;
    public GenericRepository(IdentityExtractor<T> extractor, String entityName) {
        this.extractor = extractor;
        this.entityName = entityName;
    }
    public void add(T item) {
        if(item == null) {
            throw new IllegalArgumentException("Cannot add null item");
        }
        String id = extractor.identityOf(item);
        if(findByIdentity(id).isPresent()) {
            String msg = String.format("Dublicat in repository '%s'! '%s' already exists", id, entityName);
            log.error(msg);
            throw new DuplicateIdentityException(msg);
        }
        items.add(item);
        log.info("Successfully added object with id={}", id);
    }
    public boolean remove(String identity) {
        if(identity == null) {
            log.warn("Cannot remove {} with null identity", entityName);
            return false;
        }
        for(int i = 0; i < items.size(); i++) {
            if(identity.equals(extractor.identityOf(items.get(i)))) {
                items.remove(i);
                log.info("Successfully removed object with id={}", identity);
                return true;
            }
        }
        log.warn("{} with id={} not found for deletion", entityName, identity);
        return false;
    }
    public Optional<T> findByIdentity(String identity) {
        if(identity == null) {
            log.warn("Cannot find null item {}", identity);
            return Optional.empty();
        }
        for(T item : items) {
         if(identity.equals(extractor.identityOf(item))) {
            log.debug("Found object in {} by identity={}", entityName, identity);
            return Optional.of(item);
         }
        }
        return Optional.empty();
    }
    public List<T> findAll() {
        return List.copyOf(items);
    }
}