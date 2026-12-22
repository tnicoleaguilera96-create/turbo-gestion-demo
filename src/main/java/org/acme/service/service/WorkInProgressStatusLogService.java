package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.acme.persistance.entity.WorkInProgressStatusLogEntity;
import org.acme.persistance.repository.WorkInProgressStatusLogRepository;

import java.time.Instant;
import java.util.List;


@ApplicationScoped
public class WorkInProgressStatusLogService {
    private final WorkInProgressStatusLogRepository logRepository;

    public WorkInProgressStatusLogService() {
        this.logRepository = new WorkInProgressStatusLogRepository();
    }

    public WorkInProgressStatusLogService(WorkInProgressStatusLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Transactional
    public WorkInProgressStatusLogEntity recordStatusChange(
            int workInProgressId,
            int fromStatusId,
            int toStatusId,
            Instant changeDate) {
        WorkInProgressStatusLogEntity log = new WorkInProgressStatusLogEntity();
        log.setWorkInProgressId(workInProgressId);
        log.setFromWorkInProgressStatusId(fromStatusId);
        log.setToWorkInProgressStatusId(toStatusId);
        log.setStatusChangeDate(changeDate != null ? changeDate : Instant.now());

        logRepository.persist(log);
        return log;
    }

    @Transactional
    public WorkInProgressStatusLogEntity getById(int id) {
        WorkInProgressStatusLogEntity log = logRepository.find("id", id).firstResult();
        if (log == null) {
            throw new NotFoundException("Status log not found with id: " + id);
        }
        return log;
    }

    @Transactional
    public List<WorkInProgressStatusLogEntity> getAll() {
        return logRepository.listAll();
    }

    @Transactional
    public List<WorkInProgressStatusLogEntity> findByWorkInProgressId(int workInProgressId) {
        return logRepository.findByWorkInProgressId(workInProgressId);
    }

    @Transactional
    public List<WorkInProgressStatusLogEntity> findByFromWorkInProgressStatusId(int fromStatusId) {
        return logRepository.findByFromWorkInProgressId(fromStatusId);
    }
}
