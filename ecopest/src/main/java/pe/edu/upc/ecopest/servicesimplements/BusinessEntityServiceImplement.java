package pe.edu.upc.ecopest.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.ecopest.security.CompanyAccess;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.repositories.IBusinessEntityRepository;
import pe.edu.upc.ecopest.servicesinterfaces.IBusinessEntityService;
import java.util.List;
import java.util.Optional;

@Service
public class BusinessEntityServiceImplement implements IBusinessEntityService {
    private final IBusinessEntityRepository repository;
    private final CompanyAccess companyAccess;

    public BusinessEntityServiceImplement(IBusinessEntityRepository repository, CompanyAccess companyAccess) {
        this.repository = repository;
        this.companyAccess = companyAccess;
    }

    @Override
    public void insert(BusinessEntity businessEntity) {
        repository.save(businessEntity);
    }

    @Override
    public List<BusinessEntity> list() {
        return companyAccess.read(() -> repository.findAll(),
                repository::listForCompany, List.of());
    }

    @Override
    public List<BusinessEntity> listByType(String type) {
        return companyAccess.read(() -> repository.findByType(type),
                companyId -> repository.listByTypeForCompany(companyId, type), List.of());
    }

    @Override
    public Optional<BusinessEntity> findById(Long id) {
        return companyAccess.read(() -> repository.findById(id),
                companyId -> repository.findByIdForCompany(companyId, id), Optional.empty());
    }

    @Override
    public void update(BusinessEntity businessEntity) {
        repository.save(businessEntity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<Object[]> countUsersByCompany() {
        return companyAccess.read(repository::countUsersByCompany, repository::countUsersByCompanyForCompany, List.of());
    }
}
