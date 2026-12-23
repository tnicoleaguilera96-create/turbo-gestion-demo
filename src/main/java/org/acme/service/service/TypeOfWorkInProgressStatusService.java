package org.acme.service.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.acme.persistance.entity.TypeOfWorkInProgressStatusEntity;
import org.acme.persistance.repository.TypeOfWorkInProgressStatusRepository;
import org.acme.service.dto.TypeOfWorkInProgressStatusDto;

import java.util.List;


@ApplicationScoped
public class TypeOfWorkInProgressStatusService {
    private final TypeOfWorkInProgressStatusRepository statusRepository;

    public TypeOfWorkInProgressStatusService() {
        this.statusRepository = new TypeOfWorkInProgressStatusRepository();
    }

    public TypeOfWorkInProgressStatusService(TypeOfWorkInProgressStatusRepository statusRepository) {
        this.statusRepository = statusRepository;
    }

    @Transactional
    public TypeOfWorkInProgressStatusEntity create(String name, String description) {
        String cleanName = requireNonBlank(name, "Status name is required");
        if (!statusRepository.findByName(cleanName).isEmpty()) {
            throw new IllegalArgumentException("Status already exists: " + cleanName);
        }

        TypeOfWorkInProgressStatusEntity entity = new TypeOfWorkInProgressStatusEntity();
        entity.setName(cleanName);
        entity.setDescription(requireNonBlank(description, "Status description is required"));
        statusRepository.persist(entity);
        return entity;
    }

    @Transactional
    public TypeOfWorkInProgressStatusDto createDto(TypeOfWorkInProgressStatusDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Status data is required");
        }
        return TypeOfWorkInProgressStatusDto.fromEntity(create(dto.name(), dto.description()));
    }

    @Transactional
    public TypeOfWorkInProgressStatusEntity getById(int id) {
        TypeOfWorkInProgressStatusEntity entity = statusRepository.find("id", id).firstResult();
        if (entity == null) {
            throw new NotFoundException("Work in progress status not found with id: " + id);
        }
        return entity;
    }

    @Transactional
    public TypeOfWorkInProgressStatusDto getByIdDto(int id) {
        return TypeOfWorkInProgressStatusDto.fromEntity(getById(id));
    }

    @Transactional
    public List<TypeOfWorkInProgressStatusEntity> getAll() {
        return statusRepository.listAll();
    }

    @Transactional
    public List<TypeOfWorkInProgressStatusDto> getAllDto() {
        return getAll().stream().map(TypeOfWorkInProgressStatusDto::fromEntity).toList();
    }

    @Transactional
    public TypeOfWorkInProgressStatusEntity findRequiredByName(String name) {
        List<TypeOfWorkInProgressStatusEntity> results = statusRepository.findByName(name);
        if (results.isEmpty()) {
            throw new IllegalStateException("Required status not found in DB: " + name);
        }
        return results.get(0);
    }

    @Transactional
    public TypeOfWorkInProgressStatusEntity updateDescription(int id, String description) {
        TypeOfWorkInProgressStatusEntity entity = getById(id);
        entity.setDescription(requireNonBlank(description, "Status description is required"));
        return entity;
    }

    @Transactional
    public TypeOfWorkInProgressStatusDto updateDescriptionDto(int id, String description) {
        return TypeOfWorkInProgressStatusDto.fromEntity(updateDescription(id, description));
    }

    @Transactional
    public void delete(int id) {
        TypeOfWorkInProgressStatusEntity entity = getById(id);
        statusRepository.delete(entity);
    }

    @Transactional
    public List<TypeOfWorkInProgressStatusEntity> findByName(String name) {
        return statusRepository.findByName(name);
    }

    @Transactional
    public List<TypeOfWorkInProgressStatusDto> findByNameDto(String name) {
        return findByName(name).stream().map(TypeOfWorkInProgressStatusDto::fromEntity).toList();
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
