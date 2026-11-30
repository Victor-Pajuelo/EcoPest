package pe.edu.upc.ecopest.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import pe.edu.upc.ecopest.dtos.SpeciesDTO;
import pe.edu.upc.ecopest.dtos.PestIdentifyRequestDTO;
import pe.edu.upc.ecopest.dtos.PestIdentifyResponseDTO;
import pe.edu.upc.ecopest.dtos.PestTypeDTO;
import pe.edu.upc.ecopest.entities.PestType;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IPestIdentifyService;
import pe.edu.upc.ecopest.servicesinterfaces.IPestTypeService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pest-types")
public class PestTypeController {
    private final IPestTypeService service;
    private final ModelMapper modelMapper;
    private final IPestIdentifyService identifyService;

    public PestTypeController(IPestTypeService service, ModelMapper modelMapper, IPestIdentifyService identifyService) {
        this.service = service;
        this.modelMapper = modelMapper;
        this.identifyService = identifyService;
    }

    @Operation(summary = "Listar tipos de plaga", description = "Devuelve el listado de tipos de plaga. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<PestTypeDTO>> list(@Parameter(description = "Filtra por nivel de riesgo") @RequestParam(required = false) String riskLevel) {
        return ResponseEntity.ok((riskLevel == null ? service.list() : service.listByRiskLevel(riskLevel)).stream().map(item -> modelMapper.map(item, PestTypeDTO.class)).toList());
    }

    @Operation(summary = "Registrar tipos de plaga", description = "Crea un registro de tipos de plaga. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"name\":\"Hormiga argentina\",\"riskLevel\":\"MEDIO\",\"description\":\"Actividad observada en almacén\"}")))
    @PostMapping
    public ResponseEntity<PestTypeDTO> register(@Valid @RequestBody PestTypeDTO dto) {
        PestType pestType = modelMapper.map(dto, PestType.class);
        service.insert(pestType);
        PestTypeDTO responseDTO = modelMapper.map(pestType, PestTypeDTO.class);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(pestType.getIdPestType()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @ApiResponse(responseCode = "502", description = "Proveedor externo indisponible o sin configurar")
    @Operation(summary = "Buscar especies (iNaturalist)", description = "Consulta la API externa iNaturalist por nombre comun o cientifico y devuelve hasta 8 especies con su foto y enlace a Wikipedia. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. La búsqueda consulta un catálogo público independiente de los datos de EcoPest.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/species")
    public ResponseEntity<List<SpeciesDTO>> searchSpecies(@Parameter(description = "Nombre científico o común de la especie", example = "Linepithema humile") @RequestParam String q) {
        List<SpeciesDTO> items = service.searchSpecies(q).stream().map(taxon -> {
            SpeciesDTO dto = new SpeciesDTO();
            dto.setId(taxon.id());
            dto.setScientificName(taxon.scientificName());
            dto.setCommonName(taxon.commonName());
            dto.setRank(taxon.rank());
            dto.setPhotoUrl(taxon.photoUrl());
            dto.setWikipediaUrl(taxon.wikipediaUrl());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Consultar detalle de tipos de plaga", description = "Devuelve por identificador el registro de tipos de plaga. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<PestTypeDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        PestType pestType = service.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pest type not found"));
        return ResponseEntity.ok(modelMapper.map(pestType, PestTypeDTO.class));
    }

    @Operation(summary = "Actualizar tipos de plaga", description = "Modifica un registro de tipos de plaga. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idPestType\":1,\"name\":\"Hormiga argentina\",\"riskLevel\":\"MEDIO\",\"description\":\"Actividad observada en almacén\"}")))
    @PutMapping
    public ResponseEntity<PestTypeDTO> update(@Valid @RequestBody PestTypeDTO dto) {
        PestType existing = service.findById(dto.getIdPestType())
                .orElseThrow(() -> new ResourceNotFoundException("Pest type not found with id: " + dto.getIdPestType()));
        existing.setName(dto.getName());
        existing.setRiskLevel(dto.getRiskLevel());
        existing.setDescription(dto.getDescription());
        service.update(existing);
        return ResponseEntity.ok(modelMapper.map(existing, PestTypeDTO.class));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar tipos de plaga", description = "Elimina por identificador el registro de tipos de plaga. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        service.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pest type not found"));
        try {
            service.delete(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The record is still referenced", ex);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar plagas por riesgo", description = "Devuelve los tipos de plaga del nivel de riesgo indicado. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-risk")
    public ResponseEntity<List<PestTypeDTO>> findByRisk(@Parameter(description = "Nivel de riesgo de la plaga", example = "MEDIO") @RequestParam String riskLevel) {
        return ResponseEntity.ok(service.listByRiskLevel(riskLevel).stream().map(item -> modelMapper.map(item, PestTypeDTO.class)).toList());
    }

    @ApiResponse(responseCode = "429", description = "Límite de solicitudes alcanzado")
    @ApiResponse(responseCode = "502", description = "Proveedor externo indisponible o sin configurar")
    @Operation(summary = "Identificar una plaga", description = "Envía una descripción o una imagen al servicio de identificación. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"text\":\"Insectos pequeños en una hilera junto a la puerta\"}")))
    @PostMapping("/identify")
    public ResponseEntity<PestIdentifyResponseDTO> identify(@Valid @RequestBody PestIdentifyRequestDTO request) {
        return ResponseEntity.ok(new PestIdentifyResponseDTO(identifyService.identify(request)));
    }
}
