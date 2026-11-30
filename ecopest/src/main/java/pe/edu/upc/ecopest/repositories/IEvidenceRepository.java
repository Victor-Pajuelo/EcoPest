package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.Evidence;
import java.util.List;
import java.util.Optional;

@Repository
public interface IEvidenceRepository extends JpaRepository<Evidence, Long> {
    boolean existsByFileUrlAndIdEvidenceNot(String fileUrl, Long idEvidence);
    List<Evidence> findByIncident_IdIncident(Long incidentId);

    @Query(value = "SELECT i.description, COUNT(e.id_evidence) " +
            "FROM incidents i LEFT JOIN evidence e ON i.id_incident = e.id_incident " +
            "GROUP BY i.description", nativeQuery = true)
    List<Object[]> countEvidenceByIncident();

    @Query("SELECT e FROM Evidence e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId")
    List<Evidence> listForCompany(Long companyId);

    @Query("SELECT e FROM Evidence e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId AND e.incident.idIncident = :incidentId")
    List<Evidence> listByIncidentForCompany(Long companyId, Long incidentId);

    @Query("SELECT e FROM Evidence e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId AND e.idEvidence = :id")
    Optional<Evidence> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT i.description, COUNT(e.id_evidence) " +
            "FROM incidents i LEFT JOIN evidence e ON i.id_incident = e.id_incident " +
            "WHERE i.id_inspection IN (SELECT id_inspection FROM inspections WHERE id_business_entity = :companyId) " +
            "GROUP BY i.description", nativeQuery = true)
    List<Object[]> countEvidenceByIncidentForCompany(Long companyId);
}
