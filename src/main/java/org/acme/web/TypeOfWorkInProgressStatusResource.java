package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.acme.service.dto.TypeOfWorkInProgressStatusDto;
import org.acme.service.service.TypeOfWorkInProgressStatusService;

import java.util.List;

@Path("/work-in-progress-statuses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TypeOfWorkInProgressStatusResource {

    private final TypeOfWorkInProgressStatusService statusService;

    public TypeOfWorkInProgressStatusResource() {
        this.statusService = new TypeOfWorkInProgressStatusService();
    }

    public TypeOfWorkInProgressStatusResource(TypeOfWorkInProgressStatusService statusService) {
        this.statusService = statusService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<TypeOfWorkInProgressStatusDto> getAll() {
        return statusService.getAllDto();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public TypeOfWorkInProgressStatusDto getById(@PathParam("id") int id) {
        return statusService.getByIdDto(id);
    }

    @GET
    @Path("/search/name")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<TypeOfWorkInProgressStatusDto> findByName(@QueryParam("value") String name) {
        return statusService.findByNameDto(name);
    }
}
