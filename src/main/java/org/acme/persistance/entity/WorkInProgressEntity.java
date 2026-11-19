package org.acme.persistance.entity;

import jakarta.persistence.*;

import java.time.Instant;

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

    @Column(name = "acceptance_work_date", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE", updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Instant acceptanceWorkDate;

    @Column(name = "start_work_date", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE",  updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Instant startWorkDate;

    @Column(name = "end_work_date", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE",  updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Instant endWorkDate;

    @Column(name = "vehicle_collected_date", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE",  updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Instant vehicleCollectedDate;

    public WorkInProgressEntity() {
    }

    public WorkInProgressEntity(int id, int statusId, int vehicleId, int vehicleProblemId,
                                Instant acceptanceWorkDate, Instant startWorkDate, Instant endWorkDate,
                                Instant vehicleCollectedDate) {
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

    public Instant getAcceptanceWorkDate() {
        return acceptanceWorkDate;
    }

    public void setAcceptanceWorkDate(Instant acceptanceWorkDate) {
        this.acceptanceWorkDate = acceptanceWorkDate;
    }

    public Instant getStartWorkDate() {
        return startWorkDate;
    }

    public void setStartWorkDate(Instant startWorkDate) {
        this.startWorkDate = startWorkDate;
    }

    public Instant getEndWorkDate() {
        return endWorkDate;
    }

    public void setEndWorkDate(Instant endWorkDate) {
        this.endWorkDate = endWorkDate;
    }

    public Instant getVehicleCollectedDate() {
        return vehicleCollectedDate;
    }

    public void setVehicleCollectedDate(Instant vehicleCollectedDate) {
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
