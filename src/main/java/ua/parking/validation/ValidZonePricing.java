package ua.parking.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ZonePricingValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidZonePricing {
    String message() default "VIP zone pricing cant be less than 50";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}