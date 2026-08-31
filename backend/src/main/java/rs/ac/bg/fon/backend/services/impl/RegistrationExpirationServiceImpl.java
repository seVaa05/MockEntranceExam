package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.RegistrationExpirationService;

import java.time.Instant;
import java.util.List;

@Service
public class RegistrationExpirationServiceImpl implements RegistrationExpirationService {

    private final RegistrationRepository registrationRepository;

    public RegistrationExpirationServiceImpl(RegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
    }

    @Override
    @Transactional
    public void expireOverdueRegistrations() {
        List<Registration> expiredRegistrations =
                registrationRepository.findByActiveTrueAndCancellationDateBeforeAndStatusNot(
                        Instant.now(),
                        RegistrationStatus.PAID
                );

        expiredRegistrations.forEach(registration -> {
            registration.setActive(false);
            registration.setStatus(RegistrationStatus.EXPIRED);
        });

        registrationRepository.saveAll(expiredRegistrations);
    }
}
