package org.acme.persistance.entity;

public class VehicleEntity {
    private int id;
    private String ownerFirstName;
    private String ownerLastName;
    private String licensePlate;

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
        return "Vehicle{" +
                "id" + id +
                ", owner_first_name'" + ownerFirstName + '\'' +
                ", owner_last_name'" + ownerLastName + '\'' +
                ", license_plate'" + licensePlate + '\'' +
                '}';
    }
}
