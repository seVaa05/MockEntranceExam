package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.AdministratorDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.mapper.AdministratorMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.UserRepository;


@Service
public class AdministratorServiceImpl extends UserServiceImpl<Administrator,AdministratorDto> {
    private final AdministratorRepository administratorRepository;

    public AdministratorServiceImpl(
            AdministratorRepository administratorRepository,
            UserRepository userRepository,
            EntityManager entityManager
    ) {
        super(
                administratorRepository,
                userRepository,
                entityManager,
                AdministratorMapper::mapToAdministratorDto,
                AdministratorMapper::mapToAdministrator
        );
        this.administratorRepository = administratorRepository;
    }

    @Override
    public AdministratorDto createUserDto(AdministratorDto userDto) {
        userDto.setEmployeeNum(administratorRepository.findMaxEmployeeNum() + 1);
        return super.createUserDto(userDto);
    }
}
