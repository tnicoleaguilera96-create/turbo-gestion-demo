package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.service.dto.TypeOfVehicleProblemDto;
import org.acme.service.service.TypeOfVehicleProblemService;

import java.util.List;

@Path("/vehicle-problem-types")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TypeOfVehicleProblemResource {

    private final TypeOfVehicleProblemService problemService;

    public TypeOfVehicleProblemResource() {
        this.problemService = new TypeOfVehicleProblemService();
    }

    public TypeOfVehicleProblemResource(TypeOfVehicleProblemService problemService) {
        this.problemService = problemService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<TypeOfVehicleProblemDto> getAll() {
        return problemService.getAllDto();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public TypeOfVehicleProblemDto getById(@PathParam("id") int id) {
        return problemService.getByIdDto(id);
    }

    @GET
    @Path("/search/name")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<TypeOfVehicleProblemDto> findByName(@QueryParam("value") String name) {
        return problemService.findByNameDto(name);
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response create(TypeOfVehicleProblemDto dto) {
        TypeOfVehicleProblemDto created = problemService.createDto(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public TypeOfVehicleProblemDto update(@PathParam("id") int id, TypeOfVehicleProblemDto dto) {
        return problemService.updateDto(id, dto);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") int id) {
        problemService.delete(id);
        return Response.noContent().build();
    }
}
