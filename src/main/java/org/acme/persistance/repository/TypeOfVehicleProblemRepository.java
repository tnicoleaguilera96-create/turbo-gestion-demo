package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;

import java.util.List;
import java.util.Map;

public class TypeOfVehicleProblemRepository implements PanacheRepositoryBase<TypeOfWorkInProgressStatusEntity, Long> {
    public List<TypeOfWorkInProgressStatusEntity> findById(int id) {
        String query = "SELECT tovp FROM TypeOfVehicleProblem tovp WHERE tovp.id = :id";
        PanacheQuery typeOfWorkInProgressStatusPanacheQuery = find(query, Map.of("id", id));
        return typeOfWorkInProgressStatusPanacheQuery.list();
    }
    public List<TypeOfWorkInProgressStatusEntity> findByName(String name) {
        String query = "SELECT tovp FROM TypeOfVehicleProblem tovp WHERE tovp.name = :name";
        PanacheQuery typeOfWorkInProgressStatusPanacheQuery = find(query, Map.of("name", name));
        return typeOfWorkInProgressStatusPanacheQuery.list();
    }
}
