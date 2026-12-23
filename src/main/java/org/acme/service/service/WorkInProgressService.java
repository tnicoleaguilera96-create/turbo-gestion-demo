package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.acme.persistance.entity.WorkInProgressEntity;
import org.acme.persistance.repository.WorkInProgressRepository;
import org.acme.service.dto.WorkInProgressDto;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class WorkInProgressService {
    private static final String STATUS_ARRIVED = "Arrived";
    private static final String STATUS_ACCEPTED = "Accepted";
    private static final String STATUS_IN_PROGRESS = "In Progress";
    private static final String STATUS_READY = "Ready";
    private static final String STATUS_COLLECTED = "Collected";

    private final WorkInProgressRepository workInProgressRepository;
    private final VehicleService vehicleService;
    private final TypeOfVehicleProblemService problemService;
    private final TypeOfWorkInProgressStatusService statusService;
    private final WorkInProgressStatusLogService statusLogService;

    public WorkInProgressService() {
        this.workInProgressRepository = new WorkInProgressRepository();
        this.vehicleService = new VehicleService();
        this.problemService = new TypeOfVehicleProblemService();
        this.statusService = new TypeOfWorkInProgressStatusService();
        this.statusLogService = new WorkInProgressStatusLogService();
    }

    public WorkInProgressService(
            WorkInProgressRepository workInProgressRepository,
            VehicleService vehicleService,
            TypeOfVehicleProblemService problemService,
            TypeOfWorkInProgressStatusService statusService,
            WorkInProgressStatusLogService statusLogService) {
        this.workInProgressRepository = workInProgressRepository;
        this.vehicleService = vehicleService;
        this.problemService = problemService;
        this.statusService = statusService;
        this.statusLogService = statusLogService;
    }

    @Transactional
    public WorkInProgressEntity create(int vehicleId, int vehicleProblemId) {
        vehicleService.getById(vehicleId);
        problemService.getById(vehicleProblemId);

        int initialStatusId = statusService.findRequiredByName(STATUS_ARRIVED).getId();

        WorkInProgressEntity entity = new WorkInProgressEntity();
        entity.setVehicleId(vehicleId);
        entity.setVehicleProblemId(vehicleProblemId);
        entity.setStatusId(initialStatusId);

        workInProgressRepository.persist(entity);
        return entity;
    }

    @Transactional
    public WorkInProgressDto createDto(int vehicleId, int vehicleProblemId) {
        return WorkInProgressDto.fromEntity(create(vehicleId, vehicleProblemId));
    }

    @Transactional
    public WorkInProgressEntity getById(int id) {
        WorkInProgressEntity entity = workInProgressRepository.find("id", id).firstResult();
        if (entity == null) {
            throw new NotFoundException("Work in progress not found with id: " + id);
        }
        return entity;
    }

    @Transactional
    public WorkInProgressDto getByIdDto(int id) {
        return WorkInProgressDto.fromEntity(getById(id));
    }

    @Transactional
    public List<WorkInProgressEntity> getAll() {
        return workInProgressRepository.listAll();
    }

    @Transactional
    public List<WorkInProgressDto> getAllDto() {
        return getAll().stream().map(WorkInProgressDto::fromEntity).toList();
    }

    @Transactional
    public WorkInProgressEntity changeStatus(int workInProgressId, int targetStatusId) {
        WorkInProgressEntity wip = getById(workInProgressId);
        var targetStatus = statusService.getById(targetStatusId);

        int currentStatusId = wip.getStatusId();
        if (currentStatusId == targetStatusId) {
            throw new IllegalArgumentException("Work in progress is already in status id: " + targetStatusId);
        }

        String targetStatusName = targetStatus.getName().trim();
        Instant now = Instant.now();

        if (STATUS_ACCEPTED.equalsIgnoreCase(targetStatusName)) {
            if (wip.getAcceptanceWorkDate() == null) {
                wip.setAcceptanceWorkDate(now);
            }
            if (wip.getStartWorkDate() == null) {
                wip.setStartWorkDate(now);
            }
        } else if (STATUS_IN_PROGRESS.equalsIgnoreCase(targetStatusName)) {
            if (wip.getStartWorkDate() == null) {
                wip.setStartWorkDate(now);
            }
        } else if (STATUS_READY.equalsIgnoreCase(targetStatusName)) {
            if (wip.getEndWorkDate() == null) {
                wip.setEndWorkDate(now);
            }
        } else if (STATUS_COLLECTED.equalsIgnoreCase(targetStatusName)) {
            if (wip.getEndWorkDate() == null) {
                wip.setEndWorkDate(now);
            }
            if (wip.getVehicleCollectedDate() == null) {
                wip.setVehicleCollectedDate(now);
            }
        }

        wip.setStatusId(targetStatusId);
        statusLogService.recordStatusChange(workInProgressId, currentStatusId, targetStatusId, now);

        return wip;
    }

    @Transactional
    public WorkInProgressDto changeStatusDto(int workInProgressId, int targetStatusId) {
        return WorkInProgressDto.fromEntity(changeStatus(workInProgressId, targetStatusId));
    }

    @Transactional
    public void delete(int id) {
        WorkInProgressEntity entity = getById(id);
        workInProgressRepository.delete(entity);
    }

    @Transactional
    public List<WorkInProgressEntity> findByStatusId(int statusId) {
        return workInProgressRepository.findByStatusId(statusId);
    }

    @Transactional
    public List<WorkInProgressDto> findByStatusIdDto(int statusId) {
        return findByStatusId(statusId).stream().map(WorkInProgressDto::fromEntity).toList();
    }

    @Transactional
    public List<WorkInProgressEntity> findByVehicleId(int vehicleId) {
        return workInProgressRepository.findByVehicleId(vehicleId);
    }

    @Transactional
    public List<WorkInProgressDto> findByVehicleIdDto(int vehicleId) {
        return findByVehicleId(vehicleId).stream().map(WorkInProgressDto::fromEntity).toList();
    }
}
