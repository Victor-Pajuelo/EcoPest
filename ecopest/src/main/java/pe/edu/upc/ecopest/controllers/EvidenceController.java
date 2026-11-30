package pe.edu.upc.ecopest.controllers;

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
import pe.edu.upc.ecopest.dtos.CountDTO;
import pe.edu.upc.ecopest.dtos.EvidenceDTO;
import pe.edu.upc.ecopest.entities.Evidence;
import pe.edu.upc.ecopest.entities.Incident;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IEvidenceService;
import pe.edu.upc.ecopest.servicesinterfaces.IIncidentService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/evidence")
public class EvidenceController {
    private final IEvidenceService evidenceService;
    private final IIncidentService incidentService;
    private final ModelMapper modelMapper;

    public EvidenceController(IEvidenceService evidenceService, IIncidentService incidentService, ModelMapper modelMapper) {
        this.evidenceService = evidenceService;
        this.incidentService = incidentService;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar evidencias", description = "Devuelve el listado de evidencias. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<EvidenceDTO>> list(@Parameter(description = "Filtra por identificador de incidente") @RequestParam(required = false) Long incidentId) {
        return ResponseEntity.ok((incidentId == null ? evidenceService.list() : evidenceService.listByIncident(incidentId)).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Registrar evidencias", description = "Crea un registro de evidencias. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"fileUrl\":\"https://example.org/evidencia.jpg\",\"fileType\":\"IMAGEN\",\"incidentId\":1}")))
    @PostMapping
    public ResponseEntity<EvidenceDTO> register(@Valid @RequestBody EvidenceDTO dto) {
        Incident incident = incidentService.findById(dto.getIncidentId()).orElseThrow(() -> new IllegalArgumentException("Incident not found"));
        Evidence evidence = modelMapper.map(dto, Evidence.class);
        evidence.setIncident(incident);
        evidenceService.insert(evidence);
        EvidenceDTO responseDTO = toDto(evidence);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(evidence.getIdEvidence()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Consultar detalle de evidencias", description = "Devuelve por identificador el registro de evidencias. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<EvidenceDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        Evidence evidence = evidenceService.findById(id).orElseThrow(() -> new ResourceNotFoundException("Evidence not found"));
        return ResponseEntity.ok(toDto(evidence));
    }

    @Operation(summary = "Filtrar por incidente", description = "Devuelve los registros vinculados al incidente indicado. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-incident")
    public ResponseEntity<List<EvidenceDTO>> findByIncident(@Parameter(description = "Identificador del incidente", example = "1") @RequestParam Long incidentId) {
        return ResponseEntity.ok(evidenceService.listByIncident(incidentId).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Contar evidencias por tipo de archivo", description = "Devuelve los totales agrupados por tipo de archivo. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/counts")
    public ResponseEntity<List<CountDTO>> count() {
        List<CountDTO> items = evidenceService.countEvidenceByIncident().stream().map(item -> {
            CountDTO dto = new CountDTO();
            dto.setName((String) item[0]);
            dto.setQuantity(((Number) item[1]).doubleValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Actualizar evidencias", description = "Modifica un registro de evidencias. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idEvidence\":1,\"fileUrl\":\"https://example.org/evidencia.jpg\",\"fileType\":\"IMAGEN\",\"incidentId\":1}")))
    @PutMapping
    public ResponseEntity<EvidenceDTO> update(@Valid @RequestBody EvidenceDTO dto) {
        Evidence existing = evidenceService.findById(dto.getIdEvidence())
                .orElseThrow(() -> new ResourceNotFoundException("Evidence not found with id: " + dto.getIdEvidence()));
        Incident incident = incidentService.findById(dto.getIncidentId())
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));
        existing.setFileUrl(dto.getFileUrl());
        existing.setFileType(dto.getFileType());
        existing.setIncident(incident);
        evidenceService.update(existing);
        return ResponseEntity.ok(toDto(existing));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar evidencias", description = "Elimina por identificador el registro de evidencias. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        evidenceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private EvidenceDTO toDto(Evidence item) {
        EvidenceDTO dto = modelMapper.map(item, EvidenceDTO.class);
        String path = item.getFileUrl().split("[?#]", 2)[0];
        dto.setFileName(path.substring(path.lastIndexOf('/') + 1));
        dto.setIncidentDescription(item.getIncident().getDescription());
        dto.setIncidentStatus(item.getIncident().getStatus());
        var incident = item.getIncident();
        if (incident != null && incident.getInspection() != null && incident.getInspection().getBusinessEntity() != null) {
            dto.setCompanyName(incident.getInspection().getBusinessEntity().getCompanyName());
        }
        return dto;
    }
}
