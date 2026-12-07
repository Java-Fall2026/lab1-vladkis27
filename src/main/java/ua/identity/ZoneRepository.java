package ua.identity;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import ua.parking.model.ZoneType;
import ua.parking.model.Zone;

public class ZoneRepository extends GenericRepository<Zone> {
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
            if(part == null || part.isBlank()) { return List.of(); }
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
            return stream().filter(z -> z.getType() == type).findFirst();
        }
        // групування та агрегація
        public double getMaxHourRate() {
            return stream().mapToDouble(Zone::getRatePerHour).max().orElse(0.0);
        }
}