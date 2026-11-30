package pe.edu.upc.ecopest.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.ecopest.entities.WeatherData;
import java.util.List;
import java.util.Optional;

@Repository
public interface IWeatherDataRepository extends JpaRepository<WeatherData, Long> {

    // Método original
    List<WeatherData> findByBusinessEntity_IdBusinessEntity(Long businessEntityId);

    // Borrado por ID de BusinessEntity
    void deleteByBusinessEntity_IdBusinessEntity(Long businessEntityId);

    // Consulta corregida navegando a través de BusinessEntity
    @Query("SELECT DISTINCT w FROM WeatherData w " +
            "JOIN w.businessEntity be " +
            "WHERE be.idBusinessEntity IN (" +
            "    SELECT i.inspection.businessEntity.idBusinessEntity FROM Incident i " +
            "    WHERE i.pestType.name = :pestName" +
            ")")
    List<WeatherData> findWeatherByPestType(@Param("pestName") String pestName);

    @Query(value = "SELECT be.company_name, AVG(w.temperature), AVG(w.humidity) " +
            "FROM business_entities be LEFT JOIN weather_data w ON be.id_business_entity = w.id_business_entity " +
            "WHERE EXISTS (SELECT 1 FROM weather_data) GROUP BY be.company_name", nativeQuery = true)
    List<Object[]> averageWeatherByBusinessEntity();

    @Query("SELECT e FROM WeatherData e WHERE e.businessEntity.idBusinessEntity = :companyId")
    List<WeatherData> listForCompany(Long companyId);

    @Query("SELECT e FROM WeatherData e WHERE e.businessEntity.idBusinessEntity = :companyId AND e.businessEntity.idBusinessEntity = :businessEntityId")
    List<WeatherData> listByBusinessEntityForCompany(Long companyId, Long businessEntityId);

    @Query("SELECT e FROM WeatherData e WHERE e.businessEntity.idBusinessEntity = :companyId AND EXISTS (SELECT i FROM Incident i WHERE i.inspection.businessEntity = e.businessEntity AND i.pestType.name = :pestName)")
    List<WeatherData> findWeatherByPestTypeForCompany(Long companyId, String pestName);

    @Query("SELECT e FROM WeatherData e WHERE e.businessEntity.idBusinessEntity = :companyId AND e.idWeatherData = :id")
    Optional<WeatherData> findByIdForCompany(Long companyId, Long id);

    @Query(value = "SELECT be.company_name, AVG(w.temperature), AVG(w.humidity) " +
            "FROM business_entities be LEFT JOIN weather_data w ON be.id_business_entity = w.id_business_entity " +
            "WHERE be.id_business_entity = :companyId AND w.id_weather_data IS NOT NULL " +
            "GROUP BY be.company_name", nativeQuery = true)
    List<Object[]> averageWeatherByBusinessEntityForCompany(Long companyId);
}
