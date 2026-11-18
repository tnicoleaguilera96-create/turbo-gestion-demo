package org.acme.persistance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "type_of_vehicle_problem")
public class TypeOfVehicleProblemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    public TypeOfVehicleProblemEntity() {
    }

    public TypeOfVehicleProblemEntity(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Type of vehicle problem{id=" + id + ", name=" + name + ", description=" + description + "}";
    }
}
