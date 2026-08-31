package rs.ac.bg.fon.backend.services;

public interface CurrentUserProvider {
    String getEmail();

    boolean hasRole(String role);
}
