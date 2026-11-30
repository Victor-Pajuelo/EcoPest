package pe.edu.upc.ecopest.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.ecopest.dtos.CountDTO;
import pe.edu.upc.ecopest.dtos.UserDTO;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.entities.Role;
import pe.edu.upc.ecopest.entities.User;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IBusinessEntityService;
import pe.edu.upc.ecopest.servicesinterfaces.IRoleService;
import pe.edu.upc.ecopest.servicesinterfaces.IUserService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final IUserService userService;
    private final IRoleService roleService;
    private final IBusinessEntityService businessEntityService;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(IUserService userService, IRoleService roleService, IBusinessEntityService businessEntityService, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.roleService = roleService;
        this.businessEntityService = businessEntityService;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Listar usuarios", description = "Devuelve el listado de usuarios. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<UserDTO>> list(@Parameter(description = "Filtra por identificador de empresa") @RequestParam(required = false) Long businessEntityId) {
        return ResponseEntity.ok((businessEntityId == null ? userService.list() : userService.listByBusinessEntity(businessEntityId)).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Registrar usuarios", description = "Crea un registro de usuarios. Acceso: ADMIN.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"name\":\"Usuario de ejemplo\",\"email\":\"usuario@example.org\",\"password\":\"contraseña-de-ejemplo\",\"active\":true,\"roleId\":1,\"businessEntityId\":1}")))
    @PostMapping
    public ResponseEntity<UserDTO> register(@Valid @RequestBody UserDTO dto) {
        validateNewPassword(dto.getPassword());
        Role role = roleService.findById(dto.getRoleId()).orElseThrow(() -> new IllegalArgumentException("Role not found"));
        BusinessEntity businessEntity = businessEntityService.findById(dto.getBusinessEntityId())
                .orElseThrow(() -> new IllegalArgumentException("Business entity not found"));
        User user = modelMapper.map(dto, User.class);
        user.setRole(role);
        user.setBusinessEntity(businessEntity);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        try {
            userService.insert(user);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The email already exists", ex);
        }
        UserDTO responseDTO = toDto(user);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(user.getIdUser()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Consultar detalle de usuarios", description = "Devuelve por identificador el registro de usuarios. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        User user = userService.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(toDto(user));
    }

    @Operation(summary = "Actualizar usuarios", description = "Modifica un registro de usuarios. Acceso: ADMIN.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idUser\":1,\"name\":\"Usuario de ejemplo\",\"email\":\"usuario@example.org\",\"password\":\"contraseña-de-ejemplo\",\"active\":true,\"roleId\":1,\"businessEntityId\":1}")))
    @PutMapping
    public ResponseEntity<UserDTO> update(@Valid @RequestBody UserDTO dto) {
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            validateNewPassword(dto.getPassword());
        }
        User existing = userService.findById(dto.getIdUser())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getIdUser()));
        Role role = roleService.findById(dto.getRoleId()).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        BusinessEntity businessEntity = businessEntityService.findById(dto.getBusinessEntityId())
                .orElseThrow(() -> new ResourceNotFoundException("Business entity not found"));
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setActive(dto.isActive());
        existing.setRole(role);
        existing.setBusinessEntity(businessEntity);
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        try {
            userService.update(existing);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The email already exists", ex);
        }
        return ResponseEntity.ok(toDto(existing));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar usuarios", description = "Elimina por identificador el registro de usuarios. Acceso: ADMIN.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        userService.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        try {
            userService.delete(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The record is still referenced", ex);
        }
        return ResponseEntity.noContent().build();
    }

    private void validateNewPassword(String password) {
        if (password == null || password.isBlank() || password.length() < 8 || password.length() > 100) {
            throw new IllegalArgumentException("New passwords must be between 8 and 100 characters");
        }
    }

    @Operation(summary = "Filtrar por empresa", description = "Devuelve los registros que corresponden a la empresa indicada. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-business-entity")
    public ResponseEntity<List<UserDTO>> findByBusinessEntity(@Parameter(description = "Identificador de la empresa", example = "1") @RequestParam Long businessEntityId) {
        return ResponseEntity.ok(userService.listByBusinessEntity(businessEntityId).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Contar usuarios por rol", description = "Devuelve los totales agrupados por rol. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/counts-by-role")
    public ResponseEntity<List<CountDTO>> countByRole() {
        List<CountDTO> items = userService.countUsersByRole().stream().map(item -> {
            CountDTO dto = new CountDTO();
            dto.setName((String) item[0]);
            dto.setQuantity(((Number) item[1]).doubleValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    private UserDTO toDto(User user) {
        UserDTO dto = modelMapper.map(user, UserDTO.class);
        dto.setRole(user.getRole() == null ? null : user.getRole().getName());
        dto.setBusinessEntity(user.getBusinessEntity() == null ? null : user.getBusinessEntity().getName());
        return dto;
    }
}
