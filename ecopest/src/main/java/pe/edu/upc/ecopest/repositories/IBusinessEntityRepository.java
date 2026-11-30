package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface IBusinessEntityRepository extends JpaRepository<BusinessEntity, Long> {
    List<BusinessEntity> findByType(String type);

    @Query(value = "SELECT be.company_name, COUNT(u.id_user) " +
            "FROM business_entities be LEFT JOIN users u ON be.id_business_entity = u.id_business_entity " +
            "GROUP BY be.company_name", nativeQuery = true)
    List<Object[]> countUsersByCompany();

    @Query("SELECT e FROM BusinessEntity e WHERE e.idBusinessEntity = :companyId")
    List<BusinessEntity> listForCompany(Long companyId);

    @Query("SELECT e FROM BusinessEntity e WHERE e.idBusinessEntity = :companyId AND e.type = :type")
    List<BusinessEntity> listByTypeForCompany(Long companyId, String type);

    @Query("SELECT e FROM BusinessEntity e WHERE e.idBusinessEntity = :companyId AND e.idBusinessEntity = :id")
    Optional<BusinessEntity> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT be.company_name, COUNT(u.id_user) " +
            "FROM business_entities be LEFT JOIN users u ON be.id_business_entity = u.id_business_entity " +
            "WHERE be.id_business_entity = :companyId " +
            "GROUP BY be.company_name", nativeQuery = true)
    List<Object[]> countUsersByCompanyForCompany(Long companyId);
}
