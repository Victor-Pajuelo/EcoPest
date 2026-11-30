package pe.edu.upc.ecopest.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserDTO {
    private Long idUser;

    @NotBlank(message = "The user name is required")
    private String name;

    @NotBlank(message = "The email is required")
    @Email(message = "The email format is invalid")
    private String email;

    // Al editar, una clave vacia conserva la existente. El controlador valida las claves nuevas.
    @Size(max = 100, message = "The password must not exceed 100 characters")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private boolean active;

    @NotNull(message = "The role id is required")
    private Long roleId;

    @NotNull(message = "The business entity id is required")
    private Long businessEntityId;

    // Getters y Setters (asegúrate de mantenerlos aquí abajo)
    public Long getIdUser() { return idUser; }
    public void setIdUser(Long idUser) { this.idUser = idUser; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public Long getBusinessEntityId() { return businessEntityId; }
    public void setBusinessEntityId(Long businessEntityId) { this.businessEntityId = businessEntityId; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String role;

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String businessEntity;

    public String getBusinessEntity() { return businessEntity; }
    public void setBusinessEntity(String businessEntity) { this.businessEntity = businessEntity; }
}
