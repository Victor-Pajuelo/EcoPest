package pe.edu.upc.ecopest.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public class RecommendationDTO {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String companyName;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public record IncidentSummary(Long idIncident, String description, String status) {}
    public record ResponsibleSummary(Long idUser, String name) {}

    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private IncidentSummary incident;
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private ResponsibleSummary responsibleUser;
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String responsibleUserName;

    public IncidentSummary getIncident() { return incident; }
    public void setIncident(IncidentSummary incident) { this.incident = incident; }
    public ResponsibleSummary getResponsibleUser() { return responsibleUser; }
    public void setResponsibleUser(ResponsibleSummary user) { this.responsibleUser = user; }
    public String getResponsibleUserName() { return responsibleUserName; }
    public void setResponsibleUserName(String name) { this.responsibleUserName = name; }

    private Long idRecommendation;
    @NotBlank(message = "The recommendation description is required")
    private String description;
    @Pattern(regexp = "AUTOMATICO|MANUAL|IA", message = "The recommendation origin must be AUTOMATICO, MANUAL or IA")
    private String origin;
    private LocalDateTime generationDate;
    @Pattern(regexp = "PENDIENTE|EN_PROCESO|APLICADA|DESCARTADA|Pending|InProgress|Applied|Discarded", message = "Invalid recommendation status")
    private String status;
    @NotNull(message = "The incident id is required")
    private Long incidentId;
    private Long responsibleUserId;

    public Long getIdRecommendation() { return idRecommendation; }
    public void setIdRecommendation(Long idRecommendation) { this.idRecommendation = idRecommendation; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public LocalDateTime getGenerationDate() { return generationDate; }
    public void setGenerationDate(LocalDateTime generationDate) { this.generationDate = generationDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    public Long getResponsibleUserId() { return responsibleUserId; }
    public void setResponsibleUserId(Long responsibleUserId) { this.responsibleUserId = responsibleUserId; }
}
