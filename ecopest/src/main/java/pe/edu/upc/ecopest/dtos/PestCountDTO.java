package pe.edu.upc.ecopest.dtos;

public class PestCountDTO extends CountDTO {
    private String riskLevel;

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}
