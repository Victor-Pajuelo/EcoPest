package pe.edu.upc.ecopest.controllers;

import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.ecopest.dtos.CountDTO;
import pe.edu.upc.ecopest.dtos.RecommendationDTO;
import pe.edu.upc.ecopest.entities.Incident;
import pe.edu.upc.ecopest.entities.Recommendation;
import pe.edu.upc.ecopest.entities.User;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IIncidentService;
import pe.edu.upc.ecopest.servicesinterfaces.IRecommendationService;
import pe.edu.upc.ecopest.servicesinterfaces.IUserService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final IRecommendationService recommendationService;
    private final IIncidentService incidentService;
    private final IUserService userService;
    private final ModelMapper modelMapper;
    private final pe.edu.upc.ecopest.security.CompanyAccess companyAccess;

    public RecommendationController(IRecommendationService recommendationService, IIncidentService incidentService, IUserService userService, ModelMapper modelMapper, pe.edu.upc.ecopest.security.CompanyAccess companyAccess) {
        this.recommendationService = recommendationService;
        this.incidentService = incidentService;
        this.userService = userService;
        this.modelMapper = modelMapper;
        this.companyAccess = companyAccess;
    }

    @Operation(summary = "Listar recomendaciones", description = "Devuelve el listado de recomendaciones. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<RecommendationDTO>> list(@RequestParam(required = false) Long incidentId) {
        List<Recommendation> rows = incidentId == null ? recommendationService.list() : recommendationService.listByIncident(incidentId);
        return ResponseEntity.ok(rows.stream().map(this::toDto).toList());
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Registrar recomendaciones", description = "Crea un registro de recomendaciones. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"description\":\"Sellar el acceso al almacén\",\"origin\":\"MANUAL\",\"status\":\"PENDIENTE\",\"incidentId\":1}")))
    @PostMapping
    public ResponseEntity<RecommendationDTO> register(@Valid @RequestBody RecommendationDTO dto) {
        Incident incident = incidentService.findById(dto.getIncidentId()).orElseThrow(() -> new IllegalArgumentException("Incident not found"));
        Recommendation recommendation = modelMapper.map(dto, Recommendation.class);
        recommendation.setIncident(incident);
        recommendation.setGenerationDate(java.time.LocalDateTime.now(java.time.ZoneId.of("America/Lima")));
        if (recommendation.getStatus() == null) {
            recommendation.setStatus("Pending");
        }
        if (recommendation.getOrigin() == null) {
            recommendation.setOrigin("MANUAL");
        }
        if (dto.getResponsibleUserId() != null) {
            User responsibleUser = userService.findById(dto.getResponsibleUserId()).orElseThrow(() -> new ResourceNotFoundException("Responsible user not found"));
            recommendation.setResponsibleUser(responsibleUser);
        }
        recommendationService.insert(recommendation);
        RecommendationDTO responseDTO = toDto(recommendation);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(recommendation.getIdRecommendation()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Consultar detalle de recomendaciones", description = "Devuelve por identificador el registro de recomendaciones. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<RecommendationDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        Recommendation recommendation = recommendationService.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));
        return ResponseEntity.ok(toDto(recommendation));
    }

    @ApiResponse(responseCode = "429", description = "Límite de solicitudes alcanzado")
    @ApiResponse(responseCode = "502", description = "Proveedor externo indisponible o sin configurar")
    @Operation(summary = "Generar recomendación con IA", description = "Toma la incidencia (plaga, riesgo, descripción) y el último clima de la empresa, se los envía a la IA (Gemini) y guarda la recomendación resultante con origin IA. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @PostMapping("/generate")
    public ResponseEntity<RecommendationDTO> generate(@Parameter(description = "Identificador del incidente", example = "1") @RequestParam Long incidentId) {
        Incident incident = incidentService.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        Recommendation recommendation = recommendationService.generateWithAI(incident);
        return ResponseEntity.status(HttpStatus.CREATED).body(modelMapper.map(recommendation, RecommendationDTO.class));
    }

    @Operation(summary = "Filtrar por incidente", description = "Devuelve los registros vinculados al incidente indicado. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-incident")
    public ResponseEntity<List<RecommendationDTO>> findByIncident(@Parameter(description = "Identificador del incidente", example = "1") @RequestParam Long incidentId) {
        return ResponseEntity.ok(recommendationService.listByIncident(incidentId).stream().map(this::toDto).toList());
    }

    @Operation(summary = "Contar recomendaciones por estado", description = "Devuelve los totales agrupados por estado. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/counts")
    public ResponseEntity<List<CountDTO>> count() {
        List<CountDTO> items = recommendationService.countRecommendationsByIncident().stream().map(item -> {
            CountDTO dto = new CountDTO();
            dto.setName((String) item[0]);
            dto.setQuantity(((Number) item[1]).doubleValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }
    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Actualizar recomendaciones", description = "Modifica un registro de recomendaciones. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idRecommendation\":1,\"description\":\"Sellar el acceso al almacén\",\"origin\":\"MANUAL\",\"status\":\"PENDIENTE\",\"incidentId\":1}")))
    @PutMapping
    public ResponseEntity<RecommendationDTO> update(@Valid @RequestBody RecommendationDTO dto) {
        Recommendation existing = recommendationService.findById(dto.getIdRecommendation())
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found with id: " + dto.getIdRecommendation()));
        Incident incident = incidentService.findById(dto.getIncidentId())
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));
        existing.setDescription(dto.getDescription());
        if (dto.getOrigin() != null) {
            existing.setOrigin(dto.getOrigin());
        }
        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }
        existing.setIncident(incident);
        if (dto.getResponsibleUserId() != null) {
            User responsibleUser = userService.findById(dto.getResponsibleUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Responsible user not found"));
            existing.setResponsibleUser(responsibleUser);
        } else {
            existing.setResponsibleUser(null);
        }
        recommendationService.update(existing);
        return ResponseEntity.ok(toDto(existing));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar recomendaciones", description = "Elimina por identificador el registro de recomendaciones. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        Recommendation recommendation = recommendationService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));
        if (!List.of("Pending", "Discarded", "PENDIENTE", "DESCARTADA").contains(recommendation.getStatus())) {
            throw new IllegalArgumentException("Only pending or discarded recommendations can be deleted");
        }
        recommendationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private RecommendationDTO toDto(Recommendation item) {
        RecommendationDTO dto = modelMapper.map(item, RecommendationDTO.class);
        var incident = item.getIncident();
        if (incident != null) {
            dto.setIncident(new RecommendationDTO.IncidentSummary(incident.getIdIncident(), incident.getDescription(), incident.getStatus()));
            dto.setCompanyName(incident.getInspection().getBusinessEntity().getCompanyName());
        }
        User responsible = item.getResponsibleUser();
        if (responsible != null && (!companyAccess.isClient() || companyAccess.clientCompany()
                .filter(company -> responsible.getBusinessEntity() != null
                        && company.getIdBusinessEntity().equals(responsible.getBusinessEntity().getIdBusinessEntity())).isPresent())) {
            dto.setResponsibleUser(new RecommendationDTO.ResponsibleSummary(responsible.getIdUser(), responsible.getName()));
            dto.setResponsibleUserName(responsible.getName());
        } else if (companyAccess.isClient()) {
            dto.setResponsibleUserId(null);
        }
        return dto;
    }
}
