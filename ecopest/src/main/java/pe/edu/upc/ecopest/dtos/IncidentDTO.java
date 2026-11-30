package pe.edu.upc.ecopest.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class IncidentDTO {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String companyName;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    private Long idIncident;
    private LocalDate incidentDate;
    @NotBlank(message = "The description is required")
    private String description;
    @Pattern(regexp = "Open|InProgress|Resolved|Closed|PENDIENTE|EN_PROCESO|RESUELTO|CERRADO", message = "Invalid status")
    private String status;
    @NotNull(message = "The inspection id is required")
    private Long inspectionId;
    @NotNull(message = "The pest type id is required")
    private Long pestTypeId;

    public Long getIdIncident() { return idIncident; }
    public void setIdIncident(Long idIncident) { this.idIncident = idIncident; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getInspectionId() { return inspectionId; }
    public void setInspectionId(Long inspectionId) { this.inspectionId = inspectionId; }
    public Long getPestTypeId() { return pestTypeId; }
    public void setPestTypeId(Long pestTypeId) { this.pestTypeId = pestTypeId; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String pestTypeName;

    public String getPestTypeName() { return pestTypeName; }
    public void setPestTypeName(String pestTypeName) { this.pestTypeName = pestTypeName; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String riskLevel;

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String inspectionStatus;

    public String getInspectionStatus() { return inspectionStatus; }
    public void setInspectionStatus(String inspectionStatus) { this.inspectionStatus = inspectionStatus; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate inspectionDate;

    public LocalDate getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(LocalDate inspectionDate) { this.inspectionDate = inspectionDate; }
}
