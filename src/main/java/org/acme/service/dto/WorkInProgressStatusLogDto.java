package org.acme.service.dto;

import org.acme.persistance.entity.WorkInProgressStatusLogEntity;

import java.time.Instant;

public record WorkInProgressStatusLogDto(
        int id,
        int workInProgressId,
        int fromWorkInProgressStatusId,
        int toWorkInProgressStatusId,
        Instant statusChangeDate
) {
    public static WorkInProgressStatusLogDto fromEntity(WorkInProgressStatusLogEntity entity) {
        if (entity == null) {
            return null;
        }
        return new WorkInProgressStatusLogDto(
                entity.getId(),
                entity.getWorkInProgressId(),
                entity.getFromWorkInProgressStatusId(),
                entity.getToWorkInProgressStatusId(),
                entity.getStatusChangeDate()
        );
    }

    public WorkInProgressStatusLogEntity toEntity() {
        WorkInProgressStatusLogEntity entity = new WorkInProgressStatusLogEntity();
        entity.setId(this.id);
        entity.setWorkInProgressId(this.workInProgressId);
        entity.setFromWorkInProgressStatusId(this.fromWorkInProgressStatusId);
        entity.setToWorkInProgressStatusId(this.toWorkInProgressStatusId);
        entity.setStatusChangeDate(this.statusChangeDate);
        return entity;
    }

    public WorkInProgressStatusLogEntity toNewEntity() {
        WorkInProgressStatusLogEntity entity = new WorkInProgressStatusLogEntity();
        entity.setWorkInProgressId(this.workInProgressId);
        entity.setFromWorkInProgressStatusId(this.fromWorkInProgressStatusId);
        entity.setToWorkInProgressStatusId(this.toWorkInProgressStatusId);
        entity.setStatusChangeDate(this.statusChangeDate);
        return entity;
    }
}
