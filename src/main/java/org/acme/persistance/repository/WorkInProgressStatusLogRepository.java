package org.acme.persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;
import org.acme.persistance.entity.WorkInProgressStatusLogEntity;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class WorkInProgressStatusLogRepository implements PanacheRepositoryBase<WorkInProgressStatusLogEntity, Integer> {
    public List<WorkInProgressStatusLogEntity> findById(int id) {
        String query = "SELECT wipsl FROM WorkInProgressStatusLogEntity wipsl WHERE wipsl.id = :id";
        PanacheQuery<WorkInProgressStatusLogEntity> workInProgressStatusLogPanacheQuery = find(query, Map.of("id", id));
        return workInProgressStatusLogPanacheQuery.list();
    }
    public List<WorkInProgressStatusLogEntity> findByWorkInProgressId(int workInProgressId) {
        String query = "SELECT wipsl FROM WorkInProgressStatusLogEntity wipsl WHERE wipsl.workInProgressId = :workInProgressId";
        PanacheQuery<WorkInProgressStatusLogEntity> workInProgressStatusLogPanacheQuery = find(query, Map.of("workInProgressId", workInProgressId));
        return workInProgressStatusLogPanacheQuery.list();
    }
    public List<WorkInProgressStatusLogEntity> findByFromWorkInProgressId(int fromWorkInProgressStatusId) {
        String query = "SELECT wipsl FROM WorkInProgressStatusLogEntity wipsl WHERE wipsl.fromWorkInProgressStatusId = :fromWorkInProgressStatusId";
        PanacheQuery<WorkInProgressStatusLogEntity> workInProgressStatusLogPanacheQuery = find(query, Map.of("fromWorkInProgressStatusId", fromWorkInProgressStatusId));
        return workInProgressStatusLogPanacheQuery.list();
    }
}
