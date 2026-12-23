package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.service.dto.VehicleDto;
import org.acme.service.service.VehicleService;

import java.util.List;

@Path("/vehicles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VehicleResource {

    private final VehicleService vehicleService;

    public VehicleResource() {
        this.vehicleService = new VehicleService();
    }

    public VehicleResource(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GET
    @Transactional
    public List<VehicleDto> getAll() {
        return vehicleService.getAllDto();
    }

    @GET
    @Path("/{id}")
    @Transactional
    public VehicleDto getById(@PathParam("id") int id) {
        return vehicleService.getByIdDto(id);
    }

    @GET
    @Path("/search/license-plate")
    @Transactional
    public List<VehicleDto> findByLicensePlate(@QueryParam("value") String licensePlate) {
        return vehicleService.findByLicensePlateDto(licensePlate);
    }

    @GET
    @Path("/search/first-name")
    @Transactional
    public List<VehicleDto> findByOwnerFirstName(@QueryParam("value") String ownerFirstName) {
        return vehicleService.findByOwnerFirstNameDto(ownerFirstName);
    }

    @GET
    @Path("/search/last-name")
    @Transactional
    public List<VehicleDto> findByOwnerLastName(@QueryParam("value") String ownerLastName) {
        return vehicleService.findByOwnerLastNameDto(ownerLastName);
    }

    @POST
    @Transactional
    public Response create(VehicleDto dto) {
        VehicleDto created = vehicleService.createDto(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public VehicleDto update(@PathParam("id") int id, VehicleDto dto) {
        return vehicleService.updateDto(id, dto);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") int id) {
        vehicleService.delete(id);
        return Response.noContent().build();
    }
}
