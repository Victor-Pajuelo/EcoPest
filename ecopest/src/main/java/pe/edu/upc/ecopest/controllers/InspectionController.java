package pe.edu.upc.ecopest.controllers;

import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.ecopest.dtos.CountDTO;
import pe.edu.upc.ecopest.dtos.InspectionDTO;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.entities.Inspection;
import pe.edu.upc.ecopest.entities.User;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IBusinessEntityService;
import pe.edu.upc.ecopest.servicesinterfaces.IInspectionService;
import pe.edu.upc.ecopest.servicesinterfaces.IUserService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final IInspectionService inspectionService;
    private final IBusinessEntityService businessEntityService;
    private final IUserService userService;
    private final ModelMapper modelMapper;

    public InspectionController(IInspectionService inspectionService, IBusinessEntityService businessEntityService, IUserService userService, ModelMapper modelMapper) {
        this.inspectionService = inspectionService;
        this.businessEntityService = businessEntityService;
        this.userService = userService;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar inspecciones", description = "Obtiene una lista general de todas las inspecciones realizadas. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<InspectionDTO>> list(@Parameter(description = "Filtra por estado de la inspección") @RequestParam(required = false) String status) {
        return ResponseEntity.ok((status == null ? inspectionService.list() : inspectionService.listByStatus(status)).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Registrar inspección", description = "Crea una nueva inspección asociada a una entidad de negocio y un usuario asignado. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"inspectionDate\":\"2026-11-29\",\"observations\":\"Inspección de almacén\",\"status\":\"PROGRAMADA\",\"businessEntityId\":1,\"userId\":1}")))
    @PostMapping
    public ResponseEntity<InspectionDTO> register(@Valid @RequestBody InspectionDTO dto) {
        BusinessEntity businessEntity = businessEntityService.findById(dto.getBusinessEntityId())
                .orElseThrow(() -> new IllegalArgumentException("Business entity not found"));
        User user = userService.findById(dto.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Inspection inspection = modelMapper.map(dto, Inspection.class);
        if (inspection.getInspectionDate() == null) {
            inspection.setInspectionDate(LocalDate.now());
        }
        if (inspection.getStatus() == null) {
            inspection.setStatus("Scheduled");
        }
        inspection.setBusinessEntity(businessEntity);
        inspection.setUser(user);
        inspectionService.insert(inspection);
        InspectionDTO responseDTO = toDto(inspection);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(inspection.getIdInspection()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Obtener inspección por ID", description = "Retorna el detalle de una inspección específica según su ID. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<InspectionDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        Inspection inspection = inspectionService.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inspection not found"));
        return ResponseEntity.ok(toDto(inspection));
    }

    @Operation(summary = "Actualizar inspección", description = "Actualiza el estado, observaciones y fecha de una inspección existente. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idInspection\":1,\"inspectionDate\":\"2026-11-29\",\"observations\":\"Inspección de almacén\",\"status\":\"PROGRAMADA\",\"businessEntityId\":1,\"userId\":1}")))
    @PutMapping
    public ResponseEntity<InspectionDTO> update(@Valid @RequestBody InspectionDTO dto) {
        Inspection existing = inspectionService.findById(dto.getIdInspection())
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found with id: " + dto.getIdInspection()));
        if (dto.getStatus() == null) {
            throw new IllegalArgumentException("The status is required");
        }
        if (existing.getStatus().matches("Cancelled|CANCELADA") && !dto.getStatus().matches("Cancelled|CANCELADA")) {
            throw new IllegalArgumentException("A terminal status cannot be reopened");
        }
        existing.setStatus(dto.getStatus());
        existing.setObservations(dto.getObservations());
        if (dto.getInspectionDate() != null) {
            existing.setInspectionDate(dto.getInspectionDate());
        }
        inspectionService.update(existing);
        return ResponseEntity.ok(toDto(existing));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar inspección por ID", description = "Elimina una inspección específica de la base de datos. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        inspectionService.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inspection not found"));
        try {
            inspectionService.delete(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The record is still referenced", ex);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar inspecciones por estado", description = "Obtiene la lista de inspecciones según su estado actual. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-status")
    public ResponseEntity<List<InspectionDTO>> findByStatus(@Parameter(description = "Estado del registro", example = "PROGRAMADA") @RequestParam String status) {
        return ResponseEntity.ok(inspectionService.listByStatus(status).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Conteo de inspecciones por empresa", description = "Agrupa y cuenta el total de inspecciones registradas por empresa. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/counts")
    public ResponseEntity<List<CountDTO>> count() {
        List<CountDTO> items = inspectionService.countInspectionsByCompany().stream().map(item -> {
            CountDTO dto = new CountDTO();
            dto.setName((String) item[0]);
            dto.setQuantity(((Number) item[1]).doubleValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Obtener inspecciones con incidentes pendientes por empresa (JOIN)", description = "Realiza una consulta JPQL JOIN para obtener inspecciones vinculadas a incidentes según su estado y el nombre de la empresa. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/pending-by-company")
    public ResponseEntity<List<InspectionDTO>> findWithPendingIncidentsByCompany(@Parameter(description = "Estado del incidente", example = "PENDIENTE") @RequestParam String incidentStatus, @Parameter(description = "Nombre de la empresa", example = "Empresa Demo Lima") @RequestParam String companyName) {
        List<InspectionDTO> items = inspectionService.findWithPendingIncidentsByCompany(incidentStatus, companyName).stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(items);
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar inspecciones por estado", description = "Elimina de la base de datos todas las inspecciones filtradas por un estado específico. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @DeleteMapping("/by-status")
    public ResponseEntity<Void> deleteByStatus(@Parameter(description = "Estado del registro", example = "PROGRAMADA") @RequestParam String status) {
        inspectionService.deleteByStatus(status);
        return ResponseEntity.noContent().build();
    }

    private InspectionDTO toDto(Inspection inspection) {
        InspectionDTO dto = modelMapper.map(inspection, InspectionDTO.class);
        dto.setBusinessEntityName(inspection.getBusinessEntity().getName());
        dto.setUserName(inspection.getUser().getName());
        return dto;
    }
}
