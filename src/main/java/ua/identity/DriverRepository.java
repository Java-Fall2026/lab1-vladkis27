package ua.identity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.parking.model.Driver;
import java.util.*;
import java.util.stream.Collectors;
public class DriverRepository extends GenericRepository<Driver> {
    private static final Logger log = LoggerFactory.getLogger(DriverRepository.class);
        public DriverRepository() {
            super("Driver", Driver::taxId);
        }
        public List<Driver> findAllSortedByNameDesc() {
            Comparator<Driver> comparator = Comparator.comparing(Driver::FullName).reversed().thenComparing(Comparator.comparing(Driver::taxId));
            return findAllSorted(comparator);
        }
        public List<Driver> findAllSortedByPhone() {
            Comparator<Driver> comparator = Comparator.comparing(Driver::phone);
            return findAllSorted(comparator);
        }

        // ЧАСТИНА 2

        public List<Driver> findByNameContaining(String q) {
            if(q == null || q.isBlank()) {
                return List.of();
            }
            return stream().filter(d -> d.FullName().toLowerCase().contains(q.toLowerCase())).sorted().toList();
        }
        public List<Driver> findByTaxIdRange(String minTaxId, String maxTaxId) {
            return stream().filter(d -> d.taxId().compareTo(minTaxId) >= 0 && d.taxId().compareTo(maxTaxId) <= 0).sorted().toList();
        }
        public List<Driver> findByNameAndPhone(String name, String phonePrefix) {
            return stream().filter(d -> d.FullName().toLowerCase().contains(name.toLowerCase()) && d.phone().startsWith(phonePrefix)).toList();
        }
        
        // 7 пункт
        public List<String> getUniquePhonePrefixes() {
            List<String> prefixes = stream().map(d -> d.phone().substring(0, 6)).distinct().sorted().toList();
            return prefixes;
        }
        public Optional<Driver> findfirstByPhone(String phone) {
            if(phone == null) {
                return Optional.empty();
            }
            return stream().filter(d -> d.phone().equals(phone)).findFirst();
        }
        // 8
        public Map<String, List<Driver>> groupByPhonePrefix() {
            return stream().collect(Collectors.groupingBy(d -> d.phone().substring(0, 6)));
        }
        public Map<String, Long> countByPhonePrefix() {
            Map<String, Long> counts = stream().collect(Collectors.groupingBy(d -> d.phone().substring(0, 6), Collectors.counting()));
            if(counts.isEmpty()) {
                log.warn("countbyPhonePRefix: repo is empty");
            }
            else {
                log.info("countbyPhonePrefix: counted for {} prefixes", counts.size());
            }
            return counts;
        }
        //агрегація через reduce
        public int getTotalTaxIdLength() {
            int total = stream().map(d -> d.taxId().length()).reduce(0, Integer::sum);
            log.info("getTotalTaxIdLength: {}, total");
            return total;
        }
}