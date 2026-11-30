package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.PestType;
import java.util.List;
import java.util.Optional;

@Repository
public interface IPestTypeRepository extends JpaRepository<PestType, Long> {
    List<PestType> findByRiskLevel(String riskLevel);

    @Query("SELECT e FROM PestType e WHERE EXISTS (SELECT i FROM Incident i WHERE i.pestType = e AND i.inspection.businessEntity.idBusinessEntity = :companyId)")
    List<PestType> listForCompany(Long companyId);

    @Query("SELECT e FROM PestType e WHERE EXISTS (SELECT i FROM Incident i WHERE i.pestType = e AND i.inspection.businessEntity.idBusinessEntity = :companyId) AND e.riskLevel = :riskLevel")
    List<PestType> listByRiskLevelForCompany(Long companyId, String riskLevel);

    @Query("SELECT e FROM PestType e WHERE EXISTS (SELECT i FROM Incident i WHERE i.pestType = e AND i.inspection.businessEntity.idBusinessEntity = :companyId) AND e.idPestType = :id")
    Optional<PestType> findByIdForCompany(Long companyId, Long id);
}
