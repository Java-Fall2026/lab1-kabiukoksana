package ua.carrental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = RentalDatesValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRentalDates {

    String message() default
            "Дата завершення повинна бути пізніше дати початку";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}