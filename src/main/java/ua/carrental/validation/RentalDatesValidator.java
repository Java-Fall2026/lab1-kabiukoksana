package ua.carrental.validation;

import ua.carrental.model.Rental;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RentalDatesValidator
        implements ConstraintValidator<ValidRentalDates, Rental> {

    @Override
    public boolean isValid(Rental rental,
                           ConstraintValidatorContext context) {

        if (rental == null ||
                rental.startDate() == null ||
                rental.endDate() == null) {
            return true;
        }

        if (!rental.endDate().isAfter(rental.startDate())) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("endDate")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}