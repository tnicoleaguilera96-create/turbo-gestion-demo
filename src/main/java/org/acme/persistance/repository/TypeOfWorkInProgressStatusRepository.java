package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;

import java.util.List;
import java.util.Map;

public class TypeOfWorkInProgressStatusRepository implements PanacheRepositoryBase<TypeOfWorkInProgressStatusEntity, Long> {
    public List<TypeOfWorkInProgressStatusEntity> findByName(String name) {
        String query = "SELECT towips FROM TypeOfWorkInProgressStatus towips WHERE towips.name = :name";
        PanacheQuery typeOfWorkInProgressStatusPanacheQuery = find(query, Map.of("name", name));
        return typeOfWorkInProgressStatusPanacheQuery.list();
    }
}
