package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class TypeOfWorkInProgressStatusRepository implements PanacheRepositoryBase<TypeOfWorkInProgressStatusEntity, Integer> {
    public List<TypeOfWorkInProgressStatusEntity> findById(int id) {
        String query = "SELECT towips FROM TypeOfWorkInProgressStatusEntity towips WHERE towips.id = :id";
        PanacheQuery<TypeOfWorkInProgressStatusEntity> typeOfWorkInProgressStatusPanacheQuery = find(query, Map.of("id", id));
        return typeOfWorkInProgressStatusPanacheQuery.list();
    }
    public List<TypeOfWorkInProgressStatusEntity> findByName(String name) {
        String normalizedName = name == null ? "" : name.trim().toLowerCase();
        String query = "SELECT towips FROM TypeOfWorkInProgressStatusEntity towips WHERE LOWER(towips.name) = :name";
        PanacheQuery<TypeOfWorkInProgressStatusEntity> typeOfWorkInProgressStatusPanacheQuery = find(query, Map.of("name", normalizedName));
        return typeOfWorkInProgressStatusPanacheQuery.list();
    }
}
