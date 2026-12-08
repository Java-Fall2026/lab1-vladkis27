package ua.parking.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.parking.model.Zone;
import ua.parking.model.ZoneType;

public class ZonePricingValidator implements ConstraintValidator<ValidZonePricing, Zone> {

    @Override
    public boolean isValid(Zone zone, ConstraintValidatorContext context) {
        if (zone == null) {
            return true;
        }
        if (zone.getType() == ZoneType.VIP && zone.getRatePerHour() < 50.0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("ratePerHour")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}