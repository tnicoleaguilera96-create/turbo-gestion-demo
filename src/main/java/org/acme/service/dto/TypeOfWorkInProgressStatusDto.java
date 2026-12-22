package org.acme.service.dto;

import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;

public record TypeOfWorkInProgressStatusDto(
        int id,
        String name,
        String description
) {
    public static TypeOfWorkInProgressStatusDto fromEntity(TypeOfWorkInProgressStatusEntity entity) {
        if (entity == null) {
            return null;
        }
        return new TypeOfWorkInProgressStatusDto(
                entity.getId(),
                entity.getName(),
                entity.getDescription()
        );
    }

    public TypeOfWorkInProgressStatusEntity toEntity() {
        TypeOfWorkInProgressStatusEntity entity = new TypeOfWorkInProgressStatusEntity();
        entity.setId(this.id);
        entity.setName(this.name);
        entity.setDescription(this.description);
        return entity;
    }

    public TypeOfWorkInProgressStatusEntity toNewEntity() {
        TypeOfWorkInProgressStatusEntity entity = new TypeOfWorkInProgressStatusEntity();
        entity.setName(this.name);
        entity.setDescription(this.description);
        return entity;
    }
}
