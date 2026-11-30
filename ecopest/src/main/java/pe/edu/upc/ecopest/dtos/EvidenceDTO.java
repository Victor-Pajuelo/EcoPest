package pe.edu.upc.ecopest.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class EvidenceDTO {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String companyName;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    private Long idEvidence;
    @NotBlank(message = "The file URL is required")
    private String fileUrl;
    @NotBlank(message = "The file type is required")
    @Pattern(regexp = "(?i:Image|Video|Document|Imagen|Documento|PDF)")
    private String fileType;
    private LocalDateTime uploadDate;
    @NotNull(message = "The incident id is required")
    private Long incidentId;

    public Long getIdEvidence() { return idEvidence; }
    public void setIdEvidence(Long idEvidence) { this.idEvidence = idEvidence; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public LocalDateTime getUploadDate() { return uploadDate; }
    public void setUploadDate(LocalDateTime uploadDate) { this.uploadDate = uploadDate; }
    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String fileName;

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String incidentDescription;

    public String getIncidentDescription() { return incidentDescription; }
    public void setIncidentDescription(String incidentDescription) { this.incidentDescription = incidentDescription; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String incidentStatus;

    public String getIncidentStatus() { return incidentStatus; }
    public void setIncidentStatus(String incidentStatus) { this.incidentStatus = incidentStatus; }
}
