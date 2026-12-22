package org.acme.service.dto;

import org.acme.persistance.entity.TypeOfVehicleProblemEntity;

public record TypeOfVehicleProblemDto(
        int id,
        String name,
        String description
) {
    public static TypeOfVehicleProblemDto fromEntity(TypeOfVehicleProblemEntity entity) {
        if (entity == null) {
            return null;
        }
        return new TypeOfVehicleProblemDto(
                entity.getId(),
                entity.getName(),
                entity.getDescription()
        );
    }

    public TypeOfVehicleProblemEntity toEntity() {
        TypeOfVehicleProblemEntity entity = new TypeOfVehicleProblemEntity();
        entity.setId(this.id);
        entity.setName(this.name);
        entity.setDescription(this.description);
        return entity;
    }

    public TypeOfVehicleProblemEntity toNewEntity() {
        TypeOfVehicleProblemEntity entity = new TypeOfVehicleProblemEntity();
        entity.setName(this.name);
        entity.setDescription(this.description);
        return entity;
    }
}
