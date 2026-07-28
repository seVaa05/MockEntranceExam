package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.UserDto;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.exception.UserAlreadyExistsException;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.services.UserService;

import java.util.List;
import java.util.function.Function;

public abstract class UserServiceImpl<E extends User, D extends UserDto>
        implements UserService<D> {

    private final JpaRepository<E, Long> repository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;
    private final Function<E, D> toDto;
    private final Function<D, E> toEntity;

    protected UserServiceImpl(
            JpaRepository<E, Long> repository,
            UserRepository userRepository,
            EntityManager entityManager,
            Function<E, D> toDto,
            Function<D, E> toEntity
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
        this.toDto = toDto;
        this.toEntity = toEntity;
    }

    @Override
    @Transactional
    public D createUserDto(D userDto) {
        ensureEmailIsAvailable(userDto.getEmail(), null);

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
        ensureEmailIsAvailable(updatedUser.getEmail(), userId);
        E saved = repository.saveAndFlush(toEntity.apply(updatedUser));
        return toDto.apply(saved);
    }

    private void ensureEmailIsAvailable(String email, Long currentUserId) {
        userRepository.findByEmail(email)
                .filter(existingUser -> currentUserId == null || !existingUser.getId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new UserAlreadyExistsException(email);
                });
    }
}
