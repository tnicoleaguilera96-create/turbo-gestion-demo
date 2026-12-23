package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.acme.persistance.entity.TypeOfVehicleProblemEntity;
import org.acme.persistance.repository.TypeOfVehicleProblemRepository;
import org.acme.service.dto.TypeOfVehicleProblemDto;

import java.util.List;

@ApplicationScoped
public class TypeOfVehicleProblemService {
    private final TypeOfVehicleProblemRepository problemRepository;

    public TypeOfVehicleProblemService() {
        this.problemRepository = new TypeOfVehicleProblemRepository();
    }

    public TypeOfVehicleProblemService(TypeOfVehicleProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional
    public TypeOfVehicleProblemEntity create(String name, String description) {
        TypeOfVehicleProblemEntity entity = new TypeOfVehicleProblemEntity();
        entity.setName(requireNonBlank(name, "Problem name is required"));
        entity.setDescription(requireNonBlank(description, "Problem description is required"));
        problemRepository.persist(entity);
        return entity;
    }

    @Transactional
    public TypeOfVehicleProblemDto createDto(TypeOfVehicleProblemDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Problem type data is required");
        }
        return TypeOfVehicleProblemDto.fromEntity(create(dto.name(), dto.description()));
    }

    @Transactional
    public TypeOfVehicleProblemEntity getById(int id) {
        TypeOfVehicleProblemEntity entity = problemRepository.find("id", id).firstResult();
        if (entity == null) {
            throw new NotFoundException("Vehicle problem not found with id: " + id);
        }
        return entity;
    }

    @Transactional
    public TypeOfVehicleProblemDto getByIdDto(int id) {
        return TypeOfVehicleProblemDto.fromEntity(getById(id));
    }

    @Transactional
    public List<TypeOfVehicleProblemEntity> getAll() {
        return problemRepository.listAll();
    }

    @Transactional
    public List<TypeOfVehicleProblemDto> getAllDto() {
        return getAll().stream().map(TypeOfVehicleProblemDto::fromEntity).toList();
    }

    @Transactional
    public List<TypeOfVehicleProblemEntity> findByName(String name) {
        return problemRepository.findByName(name);
    }

    @Transactional
    public List<TypeOfVehicleProblemDto> findByNameDto(String name) {
        return findByName(name).stream().map(TypeOfVehicleProblemDto::fromEntity).toList();
    }

    @Transactional
    public TypeOfVehicleProblemEntity update(int id, String name, String description) {
        TypeOfVehicleProblemEntity entity = getById(id);
        entity.setName(requireNonBlank(name, "Problem name is required"));
        entity.setDescription(requireNonBlank(description, "Problem description is required"));
        return entity;
    }

    @Transactional
    public TypeOfVehicleProblemDto updateDto(int id, TypeOfVehicleProblemDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Problem type data is required");
        }
        return TypeOfVehicleProblemDto.fromEntity(update(id, dto.name(), dto.description()));
    }

    @Transactional
    public void delete(int id) {
        TypeOfVehicleProblemEntity entity = getById(id);
        problemRepository.delete(entity);
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
