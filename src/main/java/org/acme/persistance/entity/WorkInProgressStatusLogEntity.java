package org.acme.persistance.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "work_in_progress_status_log")
public class WorkInProgressStatusLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "work_in_progress_id", nullable = false)
    private int workInProgressId;

    @Column(name = "from_work_in_progress_status_id", nullable = false)
    private int fromWorkInProgressStatusId;

    @Column(name = "to_work_in_progress_status_id", nullable = false)
    private int toWorkInProgressStatusId;

    @Column(name = "status_change_date", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE", updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Instant statusChangeDate;

    public WorkInProgressStatusLogEntity() {
    }

    public WorkInProgressStatusLogEntity (int id, int workInProgressId, int fromWorkInProgressStatusId,
                                          int toWorkInProgressStatusId, Instant statusChangeDate) {
        this.id = id;
        this.workInProgressId = workInProgressId;
        this.fromWorkInProgressStatusId = fromWorkInProgressStatusId;
        this.toWorkInProgressStatusId = toWorkInProgressStatusId;
        this.statusChangeDate = statusChangeDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getWorkInProgressId() {
        return workInProgressId;
    }

    public void setWorkInProgressId(int workInProgressId) {
        this.workInProgressId = workInProgressId;
    }

    public int getFromWorkInProgressStatusId() {
        return fromWorkInProgressStatusId;
    }

    public void setFromWorkInProgressStatusId(int fromWorkInProgressStatusId) {
        this.fromWorkInProgressStatusId = fromWorkInProgressStatusId;
    }

    public int getToWorkInProgressStatusId() {
        return toWorkInProgressStatusId;
    }

    public void setToWorkInProgressStatusId(int toWorkInProgressStatusId) {
        this.toWorkInProgressStatusId = toWorkInProgressStatusId;
    }

    public Instant getStatusChangeDate() {
        return statusChangeDate;
    }

    public void setStatusChangeDate(Instant statusChangeDate) {
        this.statusChangeDate = statusChangeDate;
    }

    @Override
    public String toString() {
        return "Work in progress status log{id=" + id + ", workInProgressId=" + workInProgressId + ", " +
                "fromWorkInProgressStatusId=" + fromWorkInProgressStatusId + ", " +
                "toWorkInProgressStatusId=" + toWorkInProgressStatusId + ", statusChangeDate=" + statusChangeDate + "}";
    }
}
