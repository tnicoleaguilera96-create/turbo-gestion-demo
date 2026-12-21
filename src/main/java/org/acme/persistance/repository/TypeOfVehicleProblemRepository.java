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
        String query = "SELECT tovp FROM TypeOfVehicleProblem tovp WHERE tovp.id = :id";
        PanacheQuery typeOfVehicleProblemEntityPanacheQuery = find(query, Map.of("id", id));
        return typeOfVehicleProblemEntityPanacheQuery.list();
    }
    public List<TypeOfVehicleProblemEntity> findByName(String name) {
        String query = "SELECT tovp FROM TypeOfVehicleProblem tovp WHERE tovp.name = :name";
        PanacheQuery typeOfVehicleProblemEntityPanacheQuery = find(query, Map.of("name", name));
        return typeOfVehicleProblemEntityPanacheQuery.list();
    }
}
