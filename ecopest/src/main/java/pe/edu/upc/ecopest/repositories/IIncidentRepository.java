package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.Incident;
import java.util.List;
import java.util.Optional;

@Repository
public interface IIncidentRepository extends JpaRepository<Incident, Long> {

    // Método original
    List<Incident> findByInspection_BusinessEntity_IdBusinessEntity(Long businessEntityId);

    // Borrado por ID de BusinessEntity
    void deleteByInspection_BusinessEntity_IdBusinessEntity(Long businessEntityId);

    @Query(value = "SELECT pt.name, COUNT(i.id_incident), pt.risk_level " +
            "FROM pest_types pt JOIN incidents i ON pt.id_pest_type = i.id_pest_type " +
            "GROUP BY pt.name, pt.risk_level ORDER BY COUNT(i.id_incident) DESC, pt.name, pt.risk_level", nativeQuery = true)
    List<Object[]> countIncidentsByPestType();

    @Query(value = "SELECT pt.risk_level, COUNT(i.id_incident) " +
            "FROM pest_types pt JOIN incidents i ON pt.id_pest_type = i.id_pest_type " +
            "GROUP BY pt.risk_level ORDER BY COUNT(i.id_incident) DESC, pt.risk_level", nativeQuery = true)
    List<Object[]> countIncidentsByRiskLevel();

    // JPQL ajustado exactamente a los campos idIncident, pestType e inspection de la entidad Incident
    @Query("SELECT i FROM Incident i " +
            "JOIN i.pestType pt " +
            "JOIN i.inspection insp " +
            "JOIN insp.businessEntity be " +
            "WHERE pt.name = :pestName AND be.companyName = :companyName")
    List<Incident> findIncidentsByPestNameAndCompany(@Param("pestName") String pestName,
                                                     @Param("companyName") String companyName);

    @Query("SELECT e FROM Incident e WHERE e.inspection.businessEntity.idBusinessEntity = :companyId")
    List<Incident> listForCompany(Long companyId);

    @Query("SELECT e FROM Incident e WHERE e.inspection.businessEntity.idBusinessEntity = :companyId AND e.inspection.businessEntity.idBusinessEntity = :businessEntityId")
    List<Incident> listByBusinessEntityForCompany(Long companyId, Long businessEntityId);

    @Query("SELECT e FROM Incident e WHERE e.inspection.businessEntity.idBusinessEntity = :companyId AND e.pestType.name = :pestName AND e.inspection.businessEntity.companyName = :companyName")
    List<Incident> findByPestNameAndCompanyForCompany(Long companyId, String pestName, String companyName);

    @Query("SELECT e FROM Incident e WHERE e.inspection.businessEntity.idBusinessEntity = :companyId AND e.idIncident = :id")
    Optional<Incident> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT pt.name, COUNT(i.id_incident), pt.risk_level " +
            "FROM pest_types pt JOIN incidents i ON pt.id_pest_type = i.id_pest_type " +
            "WHERE i.id_inspection IN (SELECT id_inspection FROM inspections WHERE id_business_entity = :companyId) " +
            "GROUP BY pt.name, pt.risk_level ORDER BY COUNT(i.id_incident) DESC, pt.name, pt.risk_level", nativeQuery = true)
    List<Object[]> countIncidentsByPestTypeForCompany(Long companyId);

    @Query(value = "SELECT pt.risk_level, COUNT(i.id_incident) " +
            "FROM pest_types pt JOIN incidents i ON pt.id_pest_type = i.id_pest_type " +
            "WHERE i.id_inspection IN (SELECT id_inspection FROM inspections WHERE id_business_entity = :companyId) " +
            "GROUP BY pt.risk_level ORDER BY COUNT(i.id_incident) DESC, pt.risk_level", nativeQuery = true)
    List<Object[]> countIncidentsByRiskLevelForCompany(Long companyId);
}
