package org.acme.persistance.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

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

    @Column(name = "status_change_date", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime statusChangeDate;

    public WorkInProgressStatusLogEntity() {
    }

    public WorkInProgressStatusLogEntity (int id, int workInProgressId, int fromWorkInProgressStatusId,
                                          int toWorkInProgressStatusId, LocalDateTime statusChangeDate) {
        this.id = id;
        this.workInProgressId = workInProgressId;
        this.fromWorkInProgressStatusId = fromWorkInProgressStatusId;
        this.toWorkInProgressStatusId = toWorkInProgressStatusId;
        this.statusChangeDate = statusChangeDate;
    }

    @Override
    public String toString() {
        return "Work in progress status log{id=" + id + ", workInProgressId=" + workInProgressId + ", " +
                "fromWorkInProgressStatusId=" + fromWorkInProgressStatusId + ", " +
                "toWorkInProgressStatusId=" + toWorkInProgressStatusId + ", statusChangeDate=" + statusChangeDate + "}";
    }
}
