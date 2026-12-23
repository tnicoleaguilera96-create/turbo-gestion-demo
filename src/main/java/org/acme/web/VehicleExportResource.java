package org.acme.web;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import org.acme.service.service.VehicleExcelExportService;

@Path("/vehicles/export")
@Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
public class VehicleExportResource {

    private final VehicleExcelExportService exportService;

    public VehicleExportResource() {
        this.exportService = new VehicleExcelExportService();
    }

    public VehicleExportResource(VehicleExcelExportService exportService) {
        this.exportService = exportService;
    }

    @GET
    @Path("/excel")
    @Transactional
    public Response exportVehiclesInWorkshopExcel() {
        byte[] excelBytes = exportService.exportVehiclesInWorkshopToExcel();
        return Response.ok(excelBytes)
                .header("Content-Disposition", "attachment; filename=\"vehicles-in-workshop.xlsx\"")
                .build();
    }
}
