package org.acme.service.dto;

import org.acme.persistance.entity.VehicleEntity;

public record VehicleDto(
        int id,
        String ownerFirstName,
        String ownerLastName,
        String licensePlate
) {
    public static VehicleDto fromEntity(VehicleEntity entity) {
        if (entity == null) {
            return null;
        }
        return new VehicleDto(
                entity.getId(),
                entity.getOwnerFirstName(),
                entity.getOwnerLastName(),
                entity.getLicensePlate()
        );
    }

    public VehicleEntity toEntity() {
        VehicleEntity entity = new VehicleEntity();
        entity.setId(this.id);
        entity.setOwnerFirstName(this.ownerFirstName);
        entity.setOwnerLastName(this.ownerLastName);
        entity.setLicensePlate(this.licensePlate);
        return entity;
    }

    public VehicleEntity toNewEntity() {
        VehicleEntity entity = new VehicleEntity();
        entity.setOwnerFirstName(this.ownerFirstName);
        entity.setOwnerLastName(this.ownerLastName);
        entity.setLicensePlate(this.licensePlate);
        return entity;
    }
}
