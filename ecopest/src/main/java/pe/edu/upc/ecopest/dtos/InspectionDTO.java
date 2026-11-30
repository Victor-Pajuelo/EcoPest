package pe.edu.upc.ecopest.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public class InspectionDTO {
    private Long idInspection;
    private LocalDate inspectionDate;
    @Pattern(regexp = "Scheduled|Completed|Cancelled|PROGRAMADA|REALIZADA|CANCELADA", message = "Invalid status")
    private String status;
    @NotBlank(message = "The observations are required")
    private String observations;
    @NotNull(message = "The business entity id is required")
    private Long businessEntityId;
    @NotNull(message = "The user id is required")
    private Long userId;

    public Long getIdInspection() { return idInspection; }
    public void setIdInspection(Long idInspection) { this.idInspection = idInspection; }
    public LocalDate getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(LocalDate inspectionDate) { this.inspectionDate = inspectionDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public Long getBusinessEntityId() { return businessEntityId; }
    public void setBusinessEntityId(Long businessEntityId) { this.businessEntityId = businessEntityId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String businessEntityName;

    public String getBusinessEntityName() { return businessEntityName; }
    public void setBusinessEntityName(String businessEntityName) { this.businessEntityName = businessEntityName; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String userName;

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
