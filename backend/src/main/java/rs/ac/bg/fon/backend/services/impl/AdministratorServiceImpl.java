package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.AdministratorDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.mapper.AdministratorMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;


@Service
public class AdministratorServiceImpl extends UserServiceImpl<Administrator,AdministratorDto> {
    public AdministratorServiceImpl(AdministratorRepository administratorRepository, EntityManager entityManager) {
        super(
                administratorRepository,
                entityManager,
                AdministratorMapper::mapToAdministratorDto,
                AdministratorMapper::mapToAdministrator
        );
    }
}
