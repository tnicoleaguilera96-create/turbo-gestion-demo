package org.acme.persistance.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "work_in_progress")
public class WorkInProgressEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "status_id", nullable = false)
    private int statusId;

    @Column(name = "vehicle_id", nullable = false)
    private int vehicleId;

    @Column(name = "vehicle_problem_id", nullable = false)
    private int vehicleProblemId;

    @Column(name = "acceptance_work_date", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime acceptanceWorkDate;

    @Column(name = "start_work_date", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime startWorkDate;

    @Column(name = "end_work_date", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime endWorkDate;

    @Column(name = "vehicle_collected_date", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime vehicleCollectedDate;

    public WorkInProgressEntity() {
    }

    public WorkInProgressEntity(int id, int statusId, int vehicleId, int vehicleProblemId,
                                LocalDateTime acceptanceWorkDate, LocalDateTime startWorkDate, LocalDateTime endWorkDate,
                                LocalDateTime vehicleCollectedDate) {
        this.id = id;
        this.statusId = statusId;
        this.vehicleId = vehicleId;
        this.vehicleProblemId = vehicleProblemId;
        this.acceptanceWorkDate = acceptanceWorkDate;
        this.startWorkDate = startWorkDate;
        this.endWorkDate = endWorkDate;
        this.vehicleCollectedDate = vehicleCollectedDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatusId() {
        return statusId;
    }

    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getVehicleProblemId() {
        return vehicleProblemId;
    }

    public void setVehicleProblemId(int vehicleProblemId) {
        this.vehicleProblemId = vehicleProblemId;
    }

    public LocalDateTime getAcceptanceWorkDate() {
        return acceptanceWorkDate;
    }

    public void setAcceptanceWorkDate(LocalDateTime acceptanceWorkDate) {
        this.acceptanceWorkDate = acceptanceWorkDate;
    }

    public LocalDateTime getStartWorkDate() {
        return startWorkDate;
    }

    public void setStartWorkDate(LocalDateTime startWorkDate) {
        this.startWorkDate = startWorkDate;
    }

    public LocalDateTime getEndWorkDate() {
        return endWorkDate;
    }

    public void setEndWorkDate(LocalDateTime endWorkDate) {
        this.endWorkDate = endWorkDate;
    }

    public LocalDateTime getVehicleCollectedDate() {
        return vehicleCollectedDate;
    }

    public void setVehicleCollectedDate(LocalDateTime vehicleCollectedDate) {
        this.vehicleCollectedDate = vehicleCollectedDate;
    }

    @Override
    public String toString() {
        return "Work in progress{id=" + id + ", statusId=" + statusId + ", vehicleId=" + vehicleId + ", " +
                "vehicleProblemId=" + vehicleProblemId + ", acceptanceWorkDate=" + acceptanceWorkDate + ", " +
                "startWorkDate=" + startWorkDate + ", endWorkDate=" + endWorkDate + ", " +
                "vehicleCollectedDate=" + vehicleCollectedDate + "}";
    }
}
