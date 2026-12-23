package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.acme.service.dto.WorkInProgressStatusLogDto;
import org.acme.service.service.WorkInProgressStatusLogService;

import java.util.List;

@Path("/work-in-progress-status-logs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WorkInProgressStatusLogResource {

    private final WorkInProgressStatusLogService statusLogService;

    public WorkInProgressStatusLogResource() {
        this.statusLogService = new WorkInProgressStatusLogService();
    }

    public WorkInProgressStatusLogResource(WorkInProgressStatusLogService statusLogService) {
        this.statusLogService = statusLogService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressStatusLogDto> getAll() {
        return statusLogService.getAllDto();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public WorkInProgressStatusLogDto getById(@PathParam("id") int id) {
        return statusLogService.getByIdDto(id);
    }

    @GET
    @Path("/search/work-in-progress/{workInProgressId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressStatusLogDto> findByWorkInProgressId(@PathParam("workInProgressId") int workInProgressId) {
        return statusLogService.findByWorkInProgressIdDto(workInProgressId);
    }

    @GET
    @Path("/search/from-status/{fromStatusId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressStatusLogDto> findByFromWorkInProgressStatusId(@PathParam("fromStatusId") int fromStatusId) {
        return statusLogService.findByFromWorkInProgressStatusIdDto(fromStatusId);
    }
}
