package org.acme.service.dto;

import org.acme.persistance.entity.WorkInProgressEntity;

import java.time.Instant;

public record WorkInProgressDto(
        int id,
        int statusId,
        int vehicleId,
        int vehicleProblemId,
        Instant acceptanceWorkDate,
        Instant startWorkDate,
        Instant endWorkDate,
        Instant vehicleCollectedDate
) {
    public static WorkInProgressDto fromEntity(WorkInProgressEntity entity) {
        if (entity == null) {
            return null;
        }
        return new WorkInProgressDto(
                entity.getId(),
                entity.getStatusId(),
                entity.getVehicleId(),
                entity.getVehicleProblemId(),
                entity.getAcceptanceWorkDate(),
                entity.getStartWorkDate(),
                entity.getEndWorkDate(),
                entity.getVehicleCollectedDate()
        );
    }

    public WorkInProgressEntity toEntity() {
        WorkInProgressEntity entity = new WorkInProgressEntity();
        entity.setId(this.id);
        entity.setStatusId(this.statusId);
        entity.setVehicleId(this.vehicleId);
        entity.setVehicleProblemId(this.vehicleProblemId);
        entity.setAcceptanceWorkDate(this.acceptanceWorkDate);
        entity.setStartWorkDate(this.startWorkDate);
        entity.setEndWorkDate(this.endWorkDate);
        entity.setVehicleCollectedDate(this.vehicleCollectedDate);
        return entity;
    }

    public WorkInProgressEntity toNewEntity() {
        WorkInProgressEntity entity = new WorkInProgressEntity();
        entity.setStatusId(this.statusId);
        entity.setVehicleId(this.vehicleId);
        entity.setVehicleProblemId(this.vehicleProblemId);
        entity.setAcceptanceWorkDate(this.acceptanceWorkDate);
        entity.setStartWorkDate(this.startWorkDate);
        entity.setEndWorkDate(this.endWorkDate);
        entity.setVehicleCollectedDate(this.vehicleCollectedDate);
        return entity;
    }
}
