package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;
import java.util.Objects;

public class Branch extends BaseEntity {

    private final String name;
    private final String location;

    public Branch(String name, String location) {
        super();

        this.name = CarRentalUtils.requireNotBlank(
                name, "Branch name");

        this.location = CarRentalUtils.requireNotBlank(
                location, "Location");
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Branch other = (Branch) obj;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Branch{" +
                "name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}