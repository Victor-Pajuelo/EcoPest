package pe.edu.upc.ecopest.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.ecopest.security.CompanyAccess;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.ecopest.entities.Incident;
import pe.edu.upc.ecopest.repositories.IIncidentRepository;
import pe.edu.upc.ecopest.servicesinterfaces.IIncidentService;
import java.util.List;
import java.util.Optional;

@Service
public class IncidentServiceImplement implements IIncidentService {
    private final IIncidentRepository repository;
    private final CompanyAccess companyAccess;

    public IncidentServiceImplement(IIncidentRepository repository, CompanyAccess companyAccess) {
        this.repository = repository;
        this.companyAccess = companyAccess;
    }

    @Override
    public void insert(Incident incident) {
        repository.save(incident);
    }

    @Override
    public List<Incident> list() {
        return companyAccess.read(() -> repository.findAll(),
                repository::listForCompany, List.of());
    }

    @Override
    public List<Incident> listByBusinessEntity(Long businessEntityId) {
        return companyAccess.read(() -> repository.findByInspection_BusinessEntity_IdBusinessEntity(businessEntityId),
                companyId -> repository.listByBusinessEntityForCompany(companyId, businessEntityId), List.of());
    }

    @Override
    public Optional<Incident> findById(Long id) {
        return companyAccess.read(() -> repository.findById(id),
                companyId -> repository.findByIdForCompany(companyId, id), Optional.empty());
    }

    @Override
    public void update(Incident incident) {
        repository.save(incident);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<Object[]> countIncidentsByPestType() {
        return companyAccess.read(repository::countIncidentsByPestType, repository::countIncidentsByPestTypeForCompany, List.of());
    }

    @Override
    public List<Object[]> countIncidentsByRiskLevel() {
        return companyAccess.read(repository::countIncidentsByRiskLevel, repository::countIncidentsByRiskLevelForCompany, List.of());
    }

    @Override
    public List<Incident> findByPestNameAndCompany(String pestName, String companyName) {
        return companyAccess.read(() -> repository.findIncidentsByPestNameAndCompany(pestName, companyName),
                companyId -> repository.findByPestNameAndCompanyForCompany(companyId, pestName, companyName), List.of());
    }

    @Override
    @Transactional
    public void deleteByBusinessEntity(Long businessEntityId) {
        repository.deleteByInspection_BusinessEntity_IdBusinessEntity(businessEntityId);
    }
}
