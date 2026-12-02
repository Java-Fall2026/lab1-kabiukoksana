package ua.carrental.validation;

import ua.carrental.model.Payment;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PaymentDateValidator
        implements ConstraintValidator<ValidPaymentDate, Payment> {

    @Override
    public boolean isValid(Payment payment,
                           ConstraintValidatorContext context) {

        if (payment == null ||
                payment.rental() == null ||
                payment.paymentDate() == null ||
                payment.rental().startDate() == null) {
            return true;
        }

        if (payment.paymentDate().isBefore(
                payment.rental().startDate())) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("paymentDate")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}