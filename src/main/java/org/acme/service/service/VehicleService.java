package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.acme.persistance.entity.VehicleEntity;
import org.acme.persistance.repository.VehicleRepository;

import java.util.List;
import java.util.regex.Pattern;


@ApplicationScoped
public class VehicleService {
    private static final Pattern LICENSE_PLATE_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{3}[A-Z]{2}$");

    private final VehicleRepository vehicleRepository;

    public VehicleService() {
        this.vehicleRepository = new VehicleRepository();
    }

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public VehicleEntity create(String ownerFirstName, String ownerLastName, String licensePlate) {
        String normalizedPlate = normalizeAndValidatePlate(licensePlate);
        ensureUniquePlate(normalizedPlate, null);

        VehicleEntity entity = new VehicleEntity();
        entity.setOwnerFirstName(requireNonBlank(ownerFirstName, "Owner first name is required"));
        entity.setOwnerLastName(requireNonBlank(ownerLastName, "Owner last name is required"));
        entity.setLicensePlate(normalizedPlate);

        vehicleRepository.persist(entity);
        return entity;
    }

    @Transactional
    public VehicleEntity getById(int id) {
        VehicleEntity entity = vehicleRepository.find("id", id).firstResult();
        if (entity == null) {
            throw new NotFoundException("Vehicle not found with id: " + id);
        }
        return entity;
    }

    @Transactional
    public List<VehicleEntity> getAll() {
        return vehicleRepository.listAll();
    }

    @Transactional
    public VehicleEntity update(int id, String ownerFirstName, String ownerLastName, String licensePlate) {
        VehicleEntity entity = getById(id);
        String normalizedPlate = normalizeAndValidatePlate(licensePlate);
        ensureUniquePlate(normalizedPlate, id);

        entity.setOwnerFirstName(requireNonBlank(ownerFirstName, "Owner first name is required"));
        entity.setOwnerLastName(requireNonBlank(ownerLastName, "Owner last name is required"));
        entity.setLicensePlate(normalizedPlate);

        return entity;
    }

    @Transactional
    public void delete(int id) {
        VehicleEntity entity = getById(id);
        vehicleRepository.delete(entity);
    }

    @Transactional
    public List<VehicleEntity> findByLicensePlate(String licensePlate) {
        String normalizedPlate = licensePlate == null ? "" : licensePlate.trim().toUpperCase();
        return vehicleRepository.findByLicensePlate(normalizedPlate);
    }

    @Transactional
    public List<VehicleEntity> findByOwnerLastName(String ownerLastName) {
        return vehicleRepository.findByOwnerLastName(ownerLastName);
    }

    @Transactional
    public List<VehicleEntity> findByOwnerFirstName(String ownerFirstName) {
        return vehicleRepository.findByOwnerFirstName(ownerFirstName);
    }

    private String normalizeAndValidatePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate is required");
        }
        String normalized = licensePlate.trim().toUpperCase();
        if (!LICENSE_PLATE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid license plate format: " + licensePlate);
        }
        return normalized;
    }

    private void ensureUniquePlate(String normalizedPlate, Integer currentId) {
        List<VehicleEntity> existing = vehicleRepository.findByLicensePlate(normalizedPlate);
        for (VehicleEntity v : existing) {
            if (currentId == null || v.getId() != currentId) {
                throw new IllegalArgumentException("License plate already exists: " + normalizedPlate);
            }
        }
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
