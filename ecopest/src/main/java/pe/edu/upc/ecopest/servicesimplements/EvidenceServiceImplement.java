package pe.edu.upc.ecopest.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.ecopest.security.CompanyAccess;
import pe.edu.upc.ecopest.entities.Evidence;
import pe.edu.upc.ecopest.repositories.IEvidenceRepository;
import pe.edu.upc.ecopest.servicesinterfaces.IEvidenceService;
import java.util.List;
import java.util.Optional;

@Service
public class EvidenceServiceImplement implements IEvidenceService {
    private final IEvidenceRepository repository;
    private final CompanyAccess companyAccess;

    public EvidenceServiceImplement(IEvidenceRepository repository, CompanyAccess companyAccess) {
        this.repository = repository;
        this.companyAccess = companyAccess;
    }

    @Override
    public void insert(Evidence evidence) {
        repository.save(evidence);
    }

    @Override
    public List<Evidence> list() {
        return companyAccess.read(() -> repository.findAll(),
                repository::listForCompany, List.of());
    }

    @Override
    public List<Evidence> listByIncident(Long incidentId) {
        return companyAccess.read(() -> repository.findByIncident_IdIncident(incidentId),
                companyId -> repository.listByIncidentForCompany(companyId, incidentId), List.of());
    }

    @Override
    public Optional<Evidence> findById(Long id) {
        return companyAccess.read(() -> repository.findById(id),
                companyId -> repository.findByIdForCompany(companyId, id), Optional.empty());
    }

    @Override
    public List<Object[]> countEvidenceByIncident() {
        return companyAccess.read(repository::countEvidenceByIncident, repository::countEvidenceByIncidentForCompany, List.of());
    }

    @Override
    public void update(Evidence evidence) {
        repository.save(evidence);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Long id) {
        Evidence evidence = repository.findById(id)
                .orElseThrow(() -> new pe.edu.upc.ecopest.exceptions.ResourceNotFoundException("Evidence not found"));
        if (repository.existsByFileUrlAndIdEvidenceNot(evidence.getFileUrl(), id)) {
            throw new IllegalArgumentException("The file is referenced by another evidence record");
        }
        repository.delete(evidence);
    }
}
