package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.Recommendation;
import java.util.List;
import java.util.Optional;

@Repository
public interface IRecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByIncident_IdIncident(Long incidentId);

    @Query(value = "SELECT i.description, COUNT(r.id_recommendation) " +
            "FROM incidents i LEFT JOIN recommendations r ON i.id_incident = r.id_incident " +
            "GROUP BY i.description", nativeQuery = true)
    List<Object[]> countRecommendationsByIncident();

    @Query("SELECT e FROM Recommendation e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId")
    List<Recommendation> listForCompany(Long companyId);

    @Query("SELECT e FROM Recommendation e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId AND e.incident.idIncident = :incidentId")
    List<Recommendation> listByIncidentForCompany(Long companyId, Long incidentId);

    @Query("SELECT e FROM Recommendation e WHERE e.incident.inspection.businessEntity.idBusinessEntity = :companyId AND e.idRecommendation = :id")
    Optional<Recommendation> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT i.description, COUNT(r.id_recommendation) " +
            "FROM incidents i LEFT JOIN recommendations r ON i.id_incident = r.id_incident " +
            "WHERE i.id_inspection IN (SELECT id_inspection FROM inspections WHERE id_business_entity = :companyId) " +
            "GROUP BY i.description", nativeQuery = true)
    List<Object[]> countRecommendationsByIncidentForCompany(Long companyId);
}
