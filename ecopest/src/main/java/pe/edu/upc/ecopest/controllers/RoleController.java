package pe.edu.upc.ecopest.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.ecopest.dtos.RoleDTO;
import pe.edu.upc.ecopest.dtos.RoleInsertDTO;
import pe.edu.upc.ecopest.entities.Role;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IRoleService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final IRoleService service;
    private final ModelMapper modelMapper;

    public RoleController(
            IRoleService service,
            ModelMapper modelMapper
    ) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar roles", description = "Devuelve el listado de roles. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<RoleDTO>> list(@Parameter(description = "Filtra por estado activo") @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok((active == null ? service.list() : service.listByActive(active)).stream().map(item -> modelMapper.map(item, RoleDTO.class)).toList());
    }

    @Operation(summary = "Registrar roles", description = "Crea un registro de roles. Acceso: ADMIN.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"name\":\"DEMOSTRACION\",\"description\":\"Rol de ejemplo\",\"active\":true}")))
    @PostMapping
    public ResponseEntity<RoleDTO> register(@Valid @RequestBody RoleInsertDTO dto) {
        Role role = modelMapper.map(dto, Role.class);
        try {
            service.insert(role);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The role name already exists", ex);
        }
        RoleDTO responseDTO = modelMapper.map(role, RoleDTO.class);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(role.getIdRole()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Consultar detalle de roles", description = "Devuelve por identificador el registro de roles. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<RoleDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        Role role = service.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        return ResponseEntity.ok(modelMapper.map(role, RoleDTO.class));
    }

    @Operation(summary = "Actualizar roles", description = "Modifica un registro de roles. Acceso: ADMIN.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idRole\":1,\"name\":\"DEMOSTRACION\",\"description\":\"Rol de ejemplo\",\"active\":true}")))
    @PutMapping
    public ResponseEntity<RoleDTO> update(@Valid @RequestBody RoleInsertDTO dto) {
        Role existing = service.findById(dto.getIdRole())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + dto.getIdRole()));
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setActive(dto.isActive());
        try {
            service.update(existing);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The role name already exists", ex);
        }
        return ResponseEntity.ok(modelMapper.map(existing, RoleDTO.class));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar roles", description = "Elimina por identificador el registro de roles. Acceso: ADMIN.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        service.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        try {
            service.delete(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The record is still referenced", ex);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar por estado", description = "Devuelve los registros con el estado solicitado. Acceso: ADMIN, SUPERVISOR, TESTER.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/status")
    public ResponseEntity<List<RoleDTO>> findByStatus(@Parameter(description = "Estado activo del rol", example = "true") @RequestParam boolean active) {
        return ResponseEntity.ok(service.listByActive(active).stream().map(item -> modelMapper.map(item, RoleDTO.class)).toList());
    }
}
