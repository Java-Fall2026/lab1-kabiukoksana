package ua.carrental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PaymentDateValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPaymentDate {

    String message() default
            "Дата платежу не може бути раніше початку оренди";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}