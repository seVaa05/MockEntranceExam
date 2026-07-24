package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.UserDto;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.services.UserService;

import java.util.List;
import java.util.function.Function;

public abstract class UserServiceImpl<E extends User, D extends UserDto>
        implements UserService<D> {

    private final JpaRepository<E, Long> repository;
    private final EntityManager entityManager;
    private final Function<E, D> toDto;
    private final Function<D, E> toEntity;

    protected UserServiceImpl(
            JpaRepository<E, Long> repository,
            EntityManager entityManager,
            Function<E, D> toDto,
            Function<D, E> toEntity
    ) {
        this.repository = repository;
        this.entityManager = entityManager;
        this.toDto = toDto;
        this.toEntity = toEntity;
    }

    @Override
    @Transactional
    public D createUserDto(D userDto) {
        try {
            entityManager.createNativeQuery("SET @allow_user_insert = 1").executeUpdate();
            E saved = repository.saveAndFlush(toEntity.apply(userDto));
            return toDto.apply(saved);
        } finally {
            entityManager.createNativeQuery("SET @allow_user_insert = NULL").executeUpdate();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public D getUserById(Long userId) {
        return repository.findById(userId)
                .map(toDto)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<D> getAllUser() {
        return repository.findAll()
                .stream()
                .map(toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public D updateUser(Long userId, D updatedUser) {
        if (!repository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + userId);
        }

        updatedUser.setId(userId);
        E saved = repository.saveAndFlush(toEntity.apply(updatedUser));
        return toDto.apply(saved);
    }
}
