package rs.ac.bg.fon.backend.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;

import java.util.Locale;

@Component
public class SpringSecurityCurrentUserProvider implements CurrentUserProvider {

    @Override
    public String getEmail() {
        return getAuthentication().getName();
    }

    @Override
    public boolean hasRole(String role) {
        String requiredAuthority = role.startsWith("ROLE_")
                ? role.toUpperCase(Locale.ROOT)
                : "ROLE_" + role.toUpperCase(Locale.ROOT);

        return getAuthentication().getAuthorities()
                .stream()
                .anyMatch(authority -> requiredAuthority.equals(authority.getAuthority()));
    }

    private Authentication getAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Access denied.");
        }
        return authentication;
    }
}
