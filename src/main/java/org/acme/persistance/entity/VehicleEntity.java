package org.acme.persistance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle")
public class VehicleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "owner_first_name", nullable = false)
    private String ownerFirstName;

    @Column(name = "owner_last_name", nullable = false)
    private String ownerLastName;

    @Column(name = "license_plate", nullable = false)
    private String licensePlate;

    public VehicleEntity() {
    }

    public VehicleEntity(int id, String ownerFirstName, String ownerLastName, String licensePlate) {
        this.id = id;
        this.ownerFirstName = ownerFirstName;
        this.ownerLastName = ownerLastName;
        this.licensePlate = licensePlate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOwnerFirstName() {
        return ownerFirstName;
    }

    public void setOwnerFirstName(String ownerFirstName) {
        this.ownerFirstName = ownerFirstName;
    }

    public String getOwnerLastName() {
        return ownerLastName;
    }

    public void setOwnerLastName(String ownerLastName) {
        this.ownerLastName = ownerLastName;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", ownerFirstName=" + ownerFirstName + ", ownerLastName=" + ownerLastName + ", " +
                "licensePlate=" + licensePlate + "}";
    }
}
