package org.acme;

import io.quarkus.arc.Arc;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import java.time.Instant;
import java.util.Scanner;
import org.acme.persistance.repository.WorkInProgressRepository;
import org.acme.service.service.TypeOfVehicleProblemService;
import org.acme.service.service.TypeOfWorkInProgressStatusService;
import org.acme.service.service.VehicleService;
import org.acme.service.service.WorkInProgressService;
import org.acme.service.service.WorkInProgressStatusLogService;

@QuarkusMain
@ApplicationScoped
public class Main implements QuarkusApplication {

    private final VehicleService vehicleService;
    private final TypeOfVehicleProblemService problemService;
    private final TypeOfWorkInProgressStatusService statusService;
    private final WorkInProgressService workInProgressService;
    private final WorkInProgressStatusLogService statusLogService;
    private final WorkInProgressRepository workInProgressRepository;

    public Main(
            VehicleService vehicleService,
            TypeOfVehicleProblemService problemService,
            TypeOfWorkInProgressStatusService statusService,
            WorkInProgressService workInProgressService,
            WorkInProgressStatusLogService statusLogService,
            WorkInProgressRepository workInProgressRepository) {
        this.vehicleService = vehicleService;
        this.problemService = problemService;
        this.statusService = statusService;
        this.workInProgressService = workInProgressService;
        this.statusLogService = statusLogService;
        this.workInProgressRepository = workInProgressRepository;
    }

    public static void main(String... args) {
        Quarkus.run(Main.class, args);
    }

    @Override
    public int run(String... args) {
        Arc.container().instance(Main.class).get().runConsole();
        return 0;
    }

    @ActivateRequestContext
    void runConsole() {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println("""

                        === WORKSHOP MANAGEMENT ===
                        1. Vehicle registration & search
                        2. Vehicle problem types
                        3. Work in progress statuses (read-only)
                        4. Job orders / Work in progress
                        5. Status logs (read-only)
                        0. Exit
                        Select category: """);
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> vehicleSubmenu(scanner);
                        case "2" -> problemSubmenu(scanner);
                        case "3" -> statusSubmenu(scanner);
                        case "4" -> workInProgressSubmenu(scanner);
                        case "5" -> logSubmenu(scanner);
                        case "0" -> running = false;
                        default -> System.out.println("Invalid option.");
                    }
                } catch (Exception ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }

    private void vehicleSubmenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("""

                    [Vehicle Menu]
                    1. Register vehicle
                    2. List all vehicles
                    3. Find by ID
                    4. Find by license plate
                    5. Find by owner last name
                    6. Find by owner first name
                    7. Update vehicle
                    8. Delete vehicle
                    0. Back to main menu
                    Choice: """);
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.print("Owner first name: ");
                    String firstName = scanner.nextLine();
                    System.out.print("Owner last name: ");
                    String lastName = scanner.nextLine();
                    System.out.print("License plate: ");
                    String plate = scanner.nextLine();
                    System.out.println("Registered: " + vehicleService.create(firstName, lastName, plate));
                }
                case "2" -> vehicleService.getAll().forEach(System.out::println);
                case "3" -> System.out.println(vehicleService.getById(readInt(scanner, "Vehicle ID: ")));
                case "4" -> {
                    System.out.print("License plate: ");
                    vehicleService.findByLicensePlate(scanner.nextLine()).forEach(System.out::println);
                }
                case "5" -> {
                    System.out.print("Owner last name: ");
                    vehicleService.findByOwnerLastName(scanner.nextLine()).forEach(System.out::println);
                }
                case "6" -> {
                    System.out.print("Owner first name: ");
                    vehicleService.findByOwnerFirstName(scanner.nextLine()).forEach(System.out::println);
                }
                case "7" -> {
                    int id = readInt(scanner, "Vehicle ID to update: ");
                    System.out.print("Owner first name: ");
                    String firstName = scanner.nextLine();
                    System.out.print("Owner last name: ");
                    String lastName = scanner.nextLine();
                    System.out.print("License plate: ");
                    String plate = scanner.nextLine();
                    System.out.println("Updated: " + vehicleService.update(id, firstName, lastName, plate));
                }
                case "8" -> {
                    int id = readInt(scanner, "Vehicle ID to delete: ");
                    vehicleService.delete(id);
                    System.out.println("Deleted vehicle " + id);
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void problemSubmenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("""

                    [Vehicle Problem Types Menu]
                    1. Create problem type
                    2. List all problem types
                    3. Find by ID
                    4. Find by name
                    5. Update problem type
                    6. Delete problem type
                    0. Back to main menu
                    Choice: """);
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.print("Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Description: ");
                    String desc = scanner.nextLine();
                    System.out.println("Created: " + problemService.create(name, desc));
                }
                case "2" -> problemService.getAll().forEach(System.out::println);
                case "3" -> System.out.println(problemService.getById(readInt(scanner, "Problem ID: ")));
                case "4" -> {
                    System.out.print("Name: ");
                    problemService.findByName(scanner.nextLine()).forEach(System.out::println);
                }
                case "5" -> {
                    int id = readInt(scanner, "Problem ID to update: ");
                    System.out.print("Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Description: ");
                    String desc = scanner.nextLine();
                    System.out.println("Updated: " + problemService.update(id, name, desc));
                }
                case "6" -> {
                    int id = readInt(scanner, "Problem ID to delete: ");
                    problemService.delete(id);
                    System.out.println("Deleted problem type " + id);
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void statusSubmenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("""

                    [Work In Progress Statuses Menu - Read-Only]
                    1. List all statuses
                    2. Find by ID
                    3. Find by name
                    0. Back to main menu
                    Choice: """);
            switch (scanner.nextLine().trim()) {
                case "1" -> statusService.getAll().forEach(System.out::println);
                case "2" -> System.out.println(statusService.getById(readInt(scanner, "Status ID: ")));
                case "3" -> {
                    System.out.print("Name: ");
                    statusService.findByName(scanner.nextLine()).forEach(System.out::println);
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void workInProgressSubmenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("""

                    [Work In Progress Menu]
                    1. Open work in progress
                    2. List all work in progress
                    3. Find by ID
                    4. Change status
                    5. Find by status ID
                    6. Find by vehicle ID
                    7. Find by acceptance date (Instant ISO-8601)
                    8. Find by start date (Instant ISO-8601)
                    9. Delete work in progress
                    0. Back to main menu
                    Choice: """);
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    int vehicleId = readInt(scanner, "Vehicle ID: ");
                    int problemId = readInt(scanner, "Problem ID: ");
                    System.out.println("Opened: " + workInProgressService.create(vehicleId, problemId));
                }
                case "2" -> workInProgressService.getAll().forEach(System.out::println);
                case "3" -> System.out.println(workInProgressService.getById(readInt(scanner, "WIP ID: ")));
                case "4" -> {
                    int wipId = readInt(scanner, "WIP ID: ");
                    int targetStatusId = readInt(scanner, "Target status ID: ");
                    System.out.println("Updated: " + workInProgressService.changeStatus(wipId, targetStatusId));
                }
                case "5" -> workInProgressService.findByStatusId(readInt(scanner, "Status ID: ")).forEach(System.out::println);
                case "6" -> workInProgressService.findByVehicleId(readInt(scanner, "Vehicle ID: ")).forEach(System.out::println);
                case "7" -> {
                    System.out.print("Acceptance date (e.g. 2026-12-21T10:40:00Z): ");
                    workInProgressRepository.findByAcceptanceWorkDate(Instant.parse(scanner.nextLine().trim()))
                            .forEach(System.out::println);
                }
                case "8" -> {
                    System.out.print("Start date (e.g. 2026-12-21T10:40:00Z): ");
                    workInProgressRepository.findByStartWorkDate(Instant.parse(scanner.nextLine().trim()))
                            .forEach(System.out::println);
                }
                case "9" -> {
                    int id = readInt(scanner, "WIP ID to delete: ");
                    workInProgressService.delete(id);
                    System.out.println("Deleted WIP " + id);
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void logSubmenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("""

                    [Status Logs Menu - Read-Only]
                    1. List all logs
                    2. Find by ID
                    3. Find by work in progress ID
                    4. Find by from-status ID
                    0. Back to main menu
                    Choice: """);
            switch (scanner.nextLine().trim()) {
                case "1" -> statusLogService.getAll().forEach(System.out::println);
                case "2" -> System.out.println(statusLogService.getById(readInt(scanner, "Log ID: ")));
                case "3" -> statusLogService.findByWorkInProgressId(readInt(scanner, "WIP ID: ")).forEach(System.out::println);
                case "4" -> statusLogService.findByFromWorkInProgressStatusId(readInt(scanner, "From status ID: "))
                        .forEach(System.out::println);
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}