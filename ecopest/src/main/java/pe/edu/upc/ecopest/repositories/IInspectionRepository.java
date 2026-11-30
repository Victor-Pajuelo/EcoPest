package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.Inspection;
import java.util.List;
import java.util.Optional;

@Repository
public interface IInspectionRepository extends JpaRepository<Inspection, Long> {

    // Método original
    List<Inspection> findByStatus(String status);

    // Borrado por estado
    void deleteByStatus(String status);

    @Query(value = "SELECT be.company_name, COUNT(i.id_inspection) " +
            "FROM business_entities be JOIN inspections i ON be.id_business_entity = i.id_business_entity " +
            "GROUP BY be.company_name ORDER BY COUNT(i.id_inspection) DESC, be.company_name", nativeQuery = true)
    List<Object[]> countInspectionsByCompany();

    // Consulta corregida navegando desde Incident hacia Inspection y BusinessEntity
    @Query("SELECT DISTINCT i.inspection FROM Incident i " +
            "JOIN i.inspection.businessEntity be " +
            "WHERE i.status = :incidentStatus AND be.companyName = :companyName")
    List<Inspection> findWithPendingIncidentsByCompany(@Param("incidentStatus") String incidentStatus,
                                                       @Param("companyName") String companyName);

    @Query("SELECT e FROM Inspection e WHERE e.businessEntity.idBusinessEntity = :companyId")
    List<Inspection> listForCompany(Long companyId);

    @Query("SELECT e FROM Inspection e WHERE e.businessEntity.idBusinessEntity = :companyId AND e.status = :status")
    List<Inspection> listByStatusForCompany(Long companyId, String status);

    @Query("SELECT e FROM Inspection e WHERE e.businessEntity.idBusinessEntity = :companyId AND e.businessEntity.companyName = :companyName AND EXISTS (SELECT i FROM Incident i WHERE i.inspection = e AND i.status = :incidentStatus)")
    List<Inspection> findWithPendingIncidentsByCompanyForCompany(Long companyId, String incidentStatus, String companyName);

    @Query("SELECT e FROM Inspection e WHERE e.businessEntity.idBusinessEntity = :companyId AND e.idInspection = :id")
    Optional<Inspection> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT be.company_name, COUNT(i.id_inspection) " +
            "FROM business_entities be JOIN inspections i ON be.id_business_entity = i.id_business_entity " +
            "WHERE be.id_business_entity = :companyId " +
            "GROUP BY be.company_name ORDER BY COUNT(i.id_inspection) DESC, be.company_name", nativeQuery = true)
    List<Object[]> countInspectionsByCompanyForCompany(Long companyId);
}
