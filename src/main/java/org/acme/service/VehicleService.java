package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.persistance.entity.VehicleEntity;
import org.acme.persistance.repository.VehicleRepository;


@ApplicationScoped
public class VehicleService {
    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    private void validateLicensePlateFormat(String licensePlate) {
        if (licensePlate == null || !licensePlate.matches("^[A-Z0-9]{5,7}$")) {
            throw new IllegalArgumentException("License plate format not valid.");
        }
    }

    @Transactional
    public VehicleEntity createVehicle(VehicleEntity vehicle) {
        validateLicensePlateFormat(vehicle.getLicensePlate());

        boolean exists = !vehicleRepository.findByLicensePlate(vehicle.getLicensePlate()).isEmpty();
        if (exists) {
            throw new IllegalArgumentException("Vehicle with license plate " + vehicle.getLicensePlate() + " already exists");
        }

        vehicleRepository.persist(vehicle);
        return vehicle;
    }

    @Transactional
    public VehicleEntity updateVehicle(Long id, VehicleEntity updatedVehicle) {
        VehicleEntity existing = vehicleRepository.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Vehicle with ID " + id + " not found");
        }

        // Validazione targa se essa cambia
        if (!existing.getLicensePlate().equals(updatedVehicle.getLicensePlate())) {
            validateLicensePlateFormat(updatedVehicle.getLicensePlate());
            boolean exists = !vehicleRepository.findByLicensePlate(updatedVehicle.getLicensePlate()).isEmpty();
            if (exists) {
                throw new IllegalArgumentException("La targa è già in uso su un altro veicolo.");
            }
            existing.setLicensePlate(updatedVehicle.getLicensePlate());
        }

        existing.setOwnerFirstName(updatedVehicle.getOwnerFirstName());
        existing.setOwnerLastName(updatedVehicle.getOwnerLastName());
        // Aggiorna eventuali altri campi...

        return existing;
    }

    @Transactional
    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }
}
