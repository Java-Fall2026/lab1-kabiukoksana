package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;

public record Branch(
        String name,
        String location
) {
    public Branch {
        name = CarRentalUtils.requireNotBlank(
                name, "Branch name");

        location = CarRentalUtils.requireNotBlank(
                location, "Location");
    }
}