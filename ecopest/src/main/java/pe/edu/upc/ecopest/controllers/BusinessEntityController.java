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
import pe.edu.upc.ecopest.dtos.BusinessEntityDTO;
import pe.edu.upc.ecopest.dtos.CountDTO;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IBusinessEntityService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/business-entities")
public class BusinessEntityController {
    private final IBusinessEntityService service;
    private final ModelMapper modelMapper;

    public BusinessEntityController(IBusinessEntityService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar empresas", description = "Devuelve el listado de empresas. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<BusinessEntityDTO>> list(@Parameter(description = "Filtra por tipo de entidad") @RequestParam(required = false) String type) {
        List<BusinessEntityDTO> items = (type == null ? service.list() : service.listByType(type)).stream()
                .map(item -> modelMapper.map(item, BusinessEntityDTO.class)).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Registrar empresas", description = "Crea un registro de empresas. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"name\":\"Local de ejemplo\",\"type\":\"EMPRESA\",\"active\":true,\"latitude\":-12.0464,\"longitude\":-77.0428}")))
    @PostMapping
    public ResponseEntity<BusinessEntityDTO> register(@Valid @RequestBody BusinessEntityDTO dto) {
        boolean company = dto.getType().equalsIgnoreCase("Company") || dto.getType().equalsIgnoreCase("EMPRESA");
        boolean establishment = dto.getType().equalsIgnoreCase("Establishment")
                || dto.getType().equalsIgnoreCase("ESTABLECIMIENTO");
        if (establishment && dto.getParentBusinessEntityId() == null) {
            throw new IllegalArgumentException("An establishment requires a parent company");
        }
        BusinessEntity businessEntity = modelMapper.map(dto, BusinessEntity.class);
        if (dto.getParentBusinessEntityId() != null) {
            BusinessEntity parent = service.findById(dto.getParentBusinessEntityId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent business entity not found"));
            if (company) {
                throw new IllegalArgumentException("A company cannot have a parent company");
            }
            businessEntity.setParentBusinessEntity(parent);
            businessEntity.setCompanyName(parent.getCompanyName());
        } else {
            businessEntity.setCompanyName(dto.getName());
        }
        service.insert(businessEntity);
        BusinessEntityDTO responseDTO = modelMapper.map(businessEntity, BusinessEntityDTO.class);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(businessEntity.getIdBusinessEntity()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Consultar detalle de empresas", description = "Devuelve por identificador el registro de empresas. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<BusinessEntityDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        BusinessEntity businessEntity = service.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business entity not found"));
        return ResponseEntity.ok(modelMapper.map(businessEntity, BusinessEntityDTO.class));
    }

    @Operation(summary = "Actualizar empresas", description = "Modifica un registro de empresas. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idBusinessEntity\":1,\"name\":\"Local de ejemplo\",\"type\":\"EMPRESA\",\"active\":true,\"latitude\":-12.0464,\"longitude\":-77.0428}")))
    @PutMapping
    public ResponseEntity<BusinessEntityDTO> update(@Valid @RequestBody BusinessEntityDTO dto) {
        BusinessEntity existing = service.findById(dto.getIdBusinessEntity())
                .orElseThrow(() -> new ResourceNotFoundException("Business entity not found with id: " + dto.getIdBusinessEntity()));
        existing.setName(dto.getName());
        if (!existing.getType().equalsIgnoreCase(dto.getType())) {
            throw new IllegalArgumentException("The business entity type cannot be changed");
        }
        existing.setActive(dto.isActive());
        existing.setLatitude(dto.getLatitude());
        existing.setLongitude(dto.getLongitude());
        service.update(existing);
        return ResponseEntity.ok(modelMapper.map(existing, BusinessEntityDTO.class));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar empresas", description = "Elimina por identificador el registro de empresas. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        service.findById(id).orElseThrow(() -> new ResourceNotFoundException("Business entity not found"));
        try {
            service.delete(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("The record is still referenced", ex);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar empresas por tipo", description = "Devuelve las empresas del tipo indicado. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/types")
    public ResponseEntity<List<BusinessEntityDTO>> findByType(@Parameter(description = "Tipo de empresa", example = "RESTAURANTE") @RequestParam String type) {
        List<BusinessEntityDTO> items = service.listByType(type).stream()
                .map(item -> modelMapper.map(item, BusinessEntityDTO.class)).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Contar empresas por tipo de empresa", description = "Devuelve los totales agrupados por tipo de empresa. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/counts")
    public ResponseEntity<List<CountDTO>> count() {
        List<CountDTO> items = service.countUsersByCompany().stream().map(item -> {
            CountDTO dto = new CountDTO();
            dto.setName((String) item[0]);
            dto.setQuantity(((Number) item[1]).doubleValue());
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }
}
