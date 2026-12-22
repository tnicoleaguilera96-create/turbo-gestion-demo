package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.persistance.entity.TypeOfVehicleProblemEntity;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class TypeOfVehicleProblemRepository implements PanacheRepositoryBase<TypeOfVehicleProblemEntity, Integer> {
    public List<TypeOfVehicleProblemEntity> findById(int id) {
        String query = "SELECT tovp FROM TypeOfVehicleProblemEntity tovp WHERE tovp.id = :id";
        PanacheQuery<TypeOfVehicleProblemEntity> typeOfVehicleProblemEntityPanacheQuery = find(query, Map.of("id", id));
        return typeOfVehicleProblemEntityPanacheQuery.list();
    }

    public TypeOfVehicleProblemEntity findSingleById(int id) {
        String query = "SELECT tovp FROM TypeOfVehicleProblemEntity tovp WHERE tovp.id = :id";
        PanacheQuery<TypeOfVehicleProblemEntity> typeOfVehicleProblemEntityPanacheQuery = find(query, Map.of("id", id));
        return typeOfVehicleProblemEntityPanacheQuery.firstResult();
    }

    public List<TypeOfVehicleProblemEntity> findByName(String name) {
        String normalizedName = name == null ? "" : name.trim().toLowerCase();
        String query = "SELECT tovp FROM TypeOfVehicleProblemEntity tovp WHERE LOWER(tovp.name) = :name";
        PanacheQuery<TypeOfVehicleProblemEntity> typeOfVehicleProblemEntityPanacheQuery = find(query, Map.of("name", normalizedName));
        return typeOfVehicleProblemEntityPanacheQuery.list();
    }
}
