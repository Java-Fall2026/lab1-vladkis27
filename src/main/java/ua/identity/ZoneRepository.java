package ua.identity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import ua.parking.model.ZoneType;
import ua.parking.model.Zone;

public class ZoneRepository extends GenericRepository<Zone> {
        private static final Logger log = LoggerFactory.getLogger(DriverRepository.class);

        public ZoneRepository() {
            super("Zone", Zone::getZoneCode);   
        }
        public List<Zone> findAllSortedByRateDesc() {
            Comparator<Zone> comparator = Comparator.comparingDouble(Zone::getRatePerHour).reversed().thenComparing(Comparator.comparing(Zone::getZoneCode));
            return findAllSorted(comparator);
        }
        public List<Zone> findAllSortedByCode() {
            Comparator<Zone> comparator = Comparator.comparing(Zone::getZoneCode).thenComparingDouble(Zone::getRatePerHour);
            return findAllSorted(comparator);
        }

        // ЧАСТИНА 2

        public List<Zone> findByZoneCode(String part) {
            if(part == null || part.isBlank()) { log.warn("findByZoneCode: empty string"); return List.of(); }
            return stream().filter(z -> z.getZoneCode().toUpperCase().contains(part.toUpperCase())).sorted().toList();
        }
        public List<Zone> findByRateRange(double minRate, double maxRate) {
            return stream().filter(z -> z.getRatePerHour() >= minRate && z.getRatePerHour() <= maxRate).sorted(Comparator.comparingDouble(Zone::getRatePerHour)).toList();
        }
        public List<Zone> findByTypeAndMaxRate(ZoneType type, double maxRate) {
            return stream().filter(z -> z.getType() == type && z.getRatePerHour() <= maxRate).toList();
        }
        // 7 пункт
        public Optional<Zone> findFirstByType(ZoneType type) {
            if(type == null) {
                log.warn("findfirstByType: given type=null");
                return Optional.empty();
            }
            Optional<Zone> found = stream().filter(z -> z.getType() == type).findFirst();
            if(found.isPresent()) {
                log.info("findFirstByType{}: found {}", type, found.get());
            }
            else {
                log.warn("findFirstByType{}: not found", type);
            }
            return found;
        }
        // групування та агрегація
        public List<ZoneType> getUniqueZoneTypes() {
            List<ZoneType> types = stream().map(Zone::getType).distinct().toList();
            log.warn("GetUniqueZoneTypes: {}", types);
            return types;
        }
        public Map<ZoneType, List<Zone>> groupByType() {
            Map<ZoneType, List<Zone>> grouped = stream().collect(Collectors.groupingBy(Zone::getType));
            if(grouped.isEmpty()) {
                log.warn("Zones not found");
            }
            else {
                log.info("Grouped by {} zone types", grouped.size());
            }
            return grouped;
        }
        public Map<ZoneType, Long> countByType() {
            Map<ZoneType, Long> counts = stream().collect(Collectors.groupingBy(Zone::getType, Collectors.counting()));
            if(counts.isEmpty()) {
                log.warn("countByType: not found");
            }
            else {
                log.info("Zones ammount by types -> {}", counts);
            }
            return counts;
        }
        public double getMaxHourRate() {
            return stream().mapToDouble(Zone::getRatePerHour).max().orElse(0.0);
        }
        public double getTotalRate() {
            double sum = stream().mapToDouble(Zone::getRatePerHour).sum();
            //log.info("Total rate sum: {}", sum);
            return sum;
        }
}