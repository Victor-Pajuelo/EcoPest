package pe.edu.upc.ecopest.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.entities.User;
import pe.edu.upc.ecopest.repositories.IUserRepository;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class CompanyAccess {
    private final IUserRepository users;

    public CompanyAccess(IUserRepository users) {
        this.users = users;
    }

    public boolean isClient() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CLIENTE".equals(authority.getAuthority()));
    }

    public Optional<BusinessEntity> clientCompany() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return users.findByEmail(auth.getName())
                .filter(User::isActive)
                .filter(user -> user.getRole() != null && user.getRole().isActive()
                        && "ROLE_CLIENTE".equals(user.getRole().getName()))
                .map(User::getBusinessEntity);
    }

    public <T> T read(Supplier<T> allCompanies, Function<Long, T> ownCompany, T empty) {
        if (!isClient()) {
            return allCompanies.get();
        }
        return clientCompany().map(BusinessEntity::getIdBusinessEntity).map(ownCompany).orElse(empty);
    }
}
