package pe.edu.upc.ecopest.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.ecopest.security.CompanyAccess;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.ecopest.entities.Inspection;
import pe.edu.upc.ecopest.repositories.IInspectionRepository;
import pe.edu.upc.ecopest.servicesinterfaces.IInspectionService;
import java.util.List;
import java.util.Optional;

@Service
public class InspectionServiceImplement implements IInspectionService {

    private final IInspectionRepository repository;
    private final CompanyAccess companyAccess;

    public InspectionServiceImplement(IInspectionRepository repository, CompanyAccess companyAccess) {
        this.repository = repository;
        this.companyAccess = companyAccess;
    }

    @Override
    public void insert(Inspection inspection) {
        repository.save(inspection);
    }

    @Override
    public List<Inspection> list() {
        return companyAccess.read(() -> repository.findAll(),
                repository::listForCompany, List.of());
    }

    @Override
    public List<Inspection> listByStatus(String status) {
        return companyAccess.read(() -> repository.findByStatus(status),
                companyId -> repository.listByStatusForCompany(companyId, status), List.of());
    }

    @Override
    public Optional<Inspection> findById(Long id) {
        return companyAccess.read(() -> repository.findById(id),
                companyId -> repository.findByIdForCompany(companyId, id), Optional.empty());
    }

    @Override
    public void update(Inspection inspection) {
        repository.save(inspection);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<Object[]> countInspectionsByCompany() {
        return companyAccess.read(repository::countInspectionsByCompany, repository::countInspectionsByCompanyForCompany, List.of());
    }

    @Override
    public List<Inspection> findWithPendingIncidentsByCompany(String incidentStatus, String companyName) {
        return companyAccess.read(() -> repository.findWithPendingIncidentsByCompany(incidentStatus, companyName),
                companyId -> repository.findWithPendingIncidentsByCompanyForCompany(companyId, incidentStatus, companyName), List.of());
    }

    @Override
    @Transactional
    public void deleteByStatus(String status) {
        repository.deleteByStatus(status);
    }
}
