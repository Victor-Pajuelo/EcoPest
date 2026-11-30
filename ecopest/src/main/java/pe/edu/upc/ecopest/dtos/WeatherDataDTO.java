package pe.edu.upc.ecopest.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class WeatherDataDTO {
    private Long idWeatherData;
    private LocalDate date;
    private Double temperature;
    private Double humidity;
    private String source;
    @NotNull(message = "The business entity id is required")
    private Long businessEntityId;

    public record Company(Long idBusinessEntity, String name, String companyName) {}

    private String companyName;
    private Company businessEntity;

    public LocalDate getRecordDate() { return date; }
    public void setRecordDate(LocalDate recordDate) { if (date == null) date = recordDate; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public Company getBusinessEntity() { return businessEntity; }
    public void setBusinessEntity(Company businessEntity) { this.businessEntity = businessEntity; }

    public Long getIdWeatherData() { return idWeatherData; }
    public void setIdWeatherData(Long idWeatherData) { this.idWeatherData = idWeatherData; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Double getHumidity() { return humidity; }
    public void setHumidity(Double humidity) { this.humidity = humidity; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Long getBusinessEntityId() { return businessEntityId; }
    public void setBusinessEntityId(Long businessEntityId) { this.businessEntityId = businessEntityId; }
}
