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
        String query = "SELECT v FROM VehicleEntity v WHERE v.ownerFirstName = :ownerFirstName";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("ownerFirstName", ownerFirstName));
        return vehiclePanacheQuery.list();
    }

    public List<VehicleEntity> findByOwnerLastName(String ownerLastName) {
        String query = "SELECT v FROM VehicleEntity v WHERE v.ownerLastName = :ownerLastName";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("ownerLastName", ownerLastName));
        return vehiclePanacheQuery.list();
    }

    public List<VehicleEntity> findByLicensePlate(String licensePlate) {
        String query = "SELECT v FROM VehicleEntity v WHERE v.licensePlate = :licensePlate";
        PanacheQuery<VehicleEntity> vehiclePanacheQuery = find(query, Map.of("licensePlate", licensePlate));
        return vehiclePanacheQuery.list();
    }
}
