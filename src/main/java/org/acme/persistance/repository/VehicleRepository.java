package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;
import org.acme.persistance.entity.VehicleEntity;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class VehicleRepository implements PanacheRepositoryBase<VehicleEntity, Integer> {
    public List<VehicleEntity> findById(int id) {
        String query = "SELECT v FROM VehicleEntity v WHERE v.id = :id";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("id", id));
        return vehiclePanacheQuery.list();
    }
    public List<VehicleEntity> findByOwnerFirstName(String ownerFirstName) {
        String normalizedFirstName = ownerFirstName == null ? "" : ownerFirstName.trim().toLowerCase();
        String query = "SELECT v FROM VehicleEntity v WHERE LOWER(v.ownerFirstName) = :ownerFirstName";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("ownerFirstName", normalizedFirstName));
        return vehiclePanacheQuery.list();
    }

    public List<VehicleEntity> findByOwnerLastName(String ownerLastName) {
        String normalizedLastName = ownerLastName == null ? "" : ownerLastName.trim().toLowerCase();
        String query = "SELECT v FROM VehicleEntity v WHERE LOWER(v.ownerLastName) = :ownerLastName";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("ownerLastName", normalizedLastName));
        return vehiclePanacheQuery.list();
    }

    public List<VehicleEntity> findByLicensePlate(String licensePlate) {
        String query = "SELECT v FROM VehicleEntity v WHERE v.licensePlate = :licensePlate";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("licensePlate", licensePlate));
        return vehiclePanacheQuery.list();
    }
}
