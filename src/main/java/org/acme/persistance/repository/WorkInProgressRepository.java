package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;
import org.acme.persistance.entity.WorkInProgressEntity;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class WorkInProgressRepository implements PanacheRepositoryBase<WorkInProgressEntity, Integer> {
    public List<WorkInProgressEntity> findById(int id) {
        String query = "SELECT wip FROM WorkInProgressEntity wip WHERE wip.id = :id";
        PanacheQuery<WorkInProgressEntity> workInProgressPanacheQuery = find(query, Map.of("id", id));
        return workInProgressPanacheQuery.list();
    }
    public List<WorkInProgressEntity> findByStatusId(int statusId) {
        String query = "SELECT wip FROM WorkInProgressEntity wip WHERE wip.statusId = :statusId";
        PanacheQuery<WorkInProgressEntity> workInProgressPanacheQuery = find(query, Map.of("statusId", statusId));
        return workInProgressPanacheQuery.list();
    }
    public List<WorkInProgressEntity> findByVehicleId(int vehicleId) {
        String query = "SELECT wip FROM WorkInProgressEntity wip WHERE wip.vehicleId = :vehicleId";
        PanacheQuery<WorkInProgressEntity> workInProgressPanacheQuery = find(query, Map.of("vehicleId", vehicleId));
        return workInProgressPanacheQuery.list();
    }
    public List<WorkInProgressEntity> findByAcceptanceWorkDate(Instant acceptanceWorkDate) {
        String query = "SELECT wip FROM WorkInProgressEntity wip WHERE wip.acceptanceWorkDate = :acceptanceWorkDate";
        PanacheQuery<WorkInProgressEntity> workInProgressPanacheQuery = find(query, Map.of("acceptanceWorkDate", acceptanceWorkDate));
        return workInProgressPanacheQuery.list();
    }
    public List<WorkInProgressEntity> findByStartWorkDate(Instant startWorkDate) {
        String query = "SELECT wip FROM WorkInProgressEntity wip WHERE wip.startWorkDate = :startWorkDate";
        PanacheQuery<WorkInProgressEntity> workInProgressPanacheQuery = find(query, Map.of("startWorkDate", startWorkDate));
        return workInProgressPanacheQuery.list();
    }
}
