package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.persistance.entity.VehicleEntity;
import org.acme.persistance.entity.WorkInProgressEntity;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class VehicleExcelExportService {

    private final WorkInProgressService workInProgressService;
    private final VehicleService vehicleService;
    private final TypeOfVehicleProblemService problemService;
    private final TypeOfWorkInProgressStatusService statusService;

    public VehicleExcelExportService() {
        this.workInProgressService = new WorkInProgressService();
        this.vehicleService = new VehicleService();
        this.problemService = new TypeOfVehicleProblemService();
        this.statusService = new TypeOfWorkInProgressStatusService();
    }

    public VehicleExcelExportService(
            WorkInProgressService workInProgressService,
            VehicleService vehicleService,
            TypeOfVehicleProblemService problemService,
            TypeOfWorkInProgressStatusService statusService) {
        this.workInProgressService = workInProgressService;
        this.vehicleService = vehicleService;
        this.problemService = problemService;
        this.statusService = statusService;
    }

    @Transactional
    public byte[] exportVehiclesInWorkshopToExcel() {
        List<WorkInProgressEntity> activeWips = workInProgressService.getAll().stream()
                .filter(wip -> wip.getVehicleCollectedDate() == null)
                .toList();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Vehicles in Workshop");

            String[] headers = {
                    "Vehicle ID",
                    "License Plate",
                    "Owner First Name",
                    "Owner Last Name",
                    "Work In Progress ID",
                    "Status",
                    "Problem Type",
                    "Acceptance Date",
                    "Start Work Date"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowIdx = 1;
            for (WorkInProgressEntity wip : activeWips) {
                VehicleEntity vehicle = vehicleService.getById(wip.getVehicleId());
                String statusName = statusService.getById(wip.getStatusId()).getName();
                String problemName = problemService.getById(wip.getVehicleProblemId()).getName();

                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(vehicle.getId());
                row.createCell(1).setCellValue(nullSafe(vehicle.getLicensePlate()));
                row.createCell(2).setCellValue(nullSafe(vehicle.getOwnerFirstName()));
                row.createCell(3).setCellValue(nullSafe(vehicle.getOwnerLastName()));
                row.createCell(4).setCellValue(wip.getId());
                row.createCell(5).setCellValue(nullSafe(statusName));
                row.createCell(6).setCellValue(nullSafe(problemName));
                row.createCell(7).setCellValue(formatInstant(wip.getAcceptanceWorkDate()));
                row.createCell(8).setCellValue(formatInstant(wip.getStartWorkDate()));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate Excel export for vehicles in workshop", e);
        }
    }

    private String formatInstant(Instant value) {
        return value != null ? value.toString() : "";
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
