package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.persistance.repository.WorkInProgressRepository;
import org.acme.service.dto.WorkInProgressDto;
import org.acme.service.service.WorkInProgressService;

import java.time.Instant;
import java.util.List;

@Path("/work-in-progress")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WorkInProgressResource {

    private final WorkInProgressService workInProgressService;
    private final WorkInProgressRepository workInProgressRepository;

    public WorkInProgressResource() {
        this.workInProgressService = new WorkInProgressService();
        this.workInProgressRepository = new WorkInProgressRepository();
    }

    public WorkInProgressResource(
            WorkInProgressService workInProgressService,
            WorkInProgressRepository workInProgressRepository) {
        this.workInProgressService = workInProgressService;
        this.workInProgressRepository = workInProgressRepository;
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response create(
            @QueryParam("vehicleId") int vehicleId,
            @QueryParam("vehicleProblemId") int vehicleProblemId) {
        WorkInProgressDto created = workInProgressService.createDto(vehicleId, vehicleProblemId);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressDto> getAll() {
        return workInProgressService.getAllDto();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public WorkInProgressDto getById(@PathParam("id") int id) {
        return workInProgressService.getByIdDto(id);
    }

    @GET
    @Path("/search/status/{statusId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressDto> findByStatusId(@PathParam("statusId") int statusId) {
        return workInProgressService.findByStatusIdDto(statusId);
    }

    @GET
    @Path("/search/vehicle/{vehicleId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressDto> findByVehicleId(@PathParam("vehicleId") int vehicleId) {
        return workInProgressService.findByVehicleIdDto(vehicleId);
    }

    @GET
    @Path("/search/acceptance-date")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressDto> findByAcceptanceWorkDate(@QueryParam("value") String value) {
        Instant date = Instant.parse(value.trim());
        return workInProgressRepository.findByAcceptanceWorkDate(date)
                .stream()
                .map(WorkInProgressDto::fromEntity)
                .toList();
    }

    @GET
    @Path("/search/start-date")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<WorkInProgressDto> findByStartWorkDate(@QueryParam("value") String value) {
        Instant date = Instant.parse(value.trim());
        return workInProgressRepository.findByStartWorkDate(date)
                .stream()
                .map(WorkInProgressDto::fromEntity)
                .toList();
    }

    @PUT
    @Path("/{id}/status/{targetStatusId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public WorkInProgressDto changeStatus(
            @PathParam("id") int id,
            @PathParam("targetStatusId") int targetStatusId) {
        return workInProgressService.changeStatusDto(id, targetStatusId);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") int id) {
        workInProgressService.delete(id);
        return Response.noContent().build();
    }
}
