package org.acme.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/")
public class FrontendPageResource {

    private final Template dashboard;
    private final Template vehicles;
    private final Template workInProgress;
    private final Template vehicleProblemTypes;
    private final Template workInProgressStatusLogs;
    private final Template recordForm;

    public FrontendPageResource(
            @Location("dashboard.qute.html") Template dashboard,
            @Location("vehicles.qute.html") Template vehicles,
            @Location("work-in-progress.qute.html") Template workInProgress,
            @Location("vehicle-problem-types.qute.html") Template vehicleProblemTypes,
            @Location("work-in-progress-status-logs.qute.html") Template workInProgressStatusLogs,
            @Location("record-form.qute.html") Template recordForm) {
        this.dashboard = dashboard;
        this.vehicles = vehicles;
        this.workInProgress = workInProgress;
        this.vehicleProblemTypes = vehicleProblemTypes;
        this.workInProgressStatusLogs = workInProgressStatusLogs;
        this.recordForm = recordForm;
    }

    @GET
    @Path("dashboard.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getDashboard() {
        return dashboard.instance();
    }

    @GET
    @Path("vehicles.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getVehicles() {
        return vehicles.instance();
    }

    @GET
    @Path("work-in-progress.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getWorkInProgress() {
        return workInProgress.instance();
    }

    @GET
    @Path("vehicle-problem-types.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getVehicleProblemTypes() {
        return vehicleProblemTypes.instance();
    }

    @GET
    @Path("work-in-progress-status-logs.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getWorkInProgressStatusLogs() {
        return workInProgressStatusLogs.instance();
    }

    @GET
    @Path("record-form.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getRecordForm() {
        return recordForm.instance();
    }
}
