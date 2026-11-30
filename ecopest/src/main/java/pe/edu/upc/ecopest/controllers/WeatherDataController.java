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
import pe.edu.upc.ecopest.dtos.AverageWeatherDTO;
import pe.edu.upc.ecopest.dtos.ForecastDayDTO;
import pe.edu.upc.ecopest.dtos.WeatherDataDTO;
import pe.edu.upc.ecopest.entities.BusinessEntity;
import pe.edu.upc.ecopest.entities.WeatherData;
import pe.edu.upc.ecopest.exceptions.ResourceNotFoundException;
import pe.edu.upc.ecopest.servicesinterfaces.IBusinessEntityService;
import pe.edu.upc.ecopest.servicesinterfaces.IWeatherDataService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/weather-data")
public class WeatherDataController {
    private final IWeatherDataService weatherDataService;
    private final IBusinessEntityService businessEntityService;
    private final ModelMapper modelMapper;

    public WeatherDataController(IWeatherDataService weatherDataService, IBusinessEntityService businessEntityService, ModelMapper modelMapper) {
        this.weatherDataService = weatherDataService;
        this.businessEntityService = businessEntityService;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar datos meteorológicos", description = "Obtiene una lista general de todos los registros meteorológicos. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping
    public ResponseEntity<List<WeatherDataDTO>> list(@RequestParam(required = false) Long businessEntityId) {
        List<WeatherData> rows = businessEntityId == null ? weatherDataService.list() : weatherDataService.listByBusinessEntity(businessEntityId);
        return ResponseEntity.ok(rows.stream().map(this::toDto).toList());
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Registrar datos meteorológicos", description = "Crea un nuevo registro meteorológico asociado a una entidad de negocio. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"date\":\"2026-11-29\",\"temperature\":24,\"humidity\":76,\"source\":\"MANUAL\",\"businessEntityId\":1}")))
    @PostMapping
    public ResponseEntity<WeatherDataDTO> register(@Valid @RequestBody WeatherDataDTO dto) {
        BusinessEntity businessEntity = businessEntityService.findById(dto.getBusinessEntityId())
                .orElseThrow(() -> new IllegalArgumentException("Business entity not found"));
        WeatherData weatherData = modelMapper.map(dto, WeatherData.class);
        weatherData.setBusinessEntity(businessEntity);
        if (weatherData.getDate() == null) {
            weatherData.setDate(java.time.LocalDate.now(java.time.ZoneId.of("America/Lima")));
        }
        if (weatherData.getSource() == null || weatherData.getSource().isBlank()) {
            weatherData.setSource("OpenWeather");
        }
        weatherDataService.insert(weatherData);
        WeatherDataDTO responseDTO = toDto(weatherData);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(weatherData.getIdWeatherData()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Obtener datos meteorológicos por ID", description = "Retorna el detalle de un registro meteorológico según su ID. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<WeatherDataDTO> findById(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        WeatherData weatherData = weatherDataService.findById(id).orElseThrow(() -> new ResourceNotFoundException("Weather data not found"));
        return ResponseEntity.ok(toDto(weatherData));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Actualizar datos meteorológicos", description = "Actualiza temperatura, humedad, fecha, fuente o empresa de un registro existente. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"idWeatherData\":1,\"date\":\"2026-11-29\",\"temperature\":24,\"humidity\":76,\"source\":\"MANUAL\",\"businessEntityId\":1}")))
    @PutMapping
    public ResponseEntity<WeatherDataDTO> update(@Valid @RequestBody WeatherDataDTO dto) {
        WeatherData existing = weatherDataService.findById(dto.getIdWeatherData())
                .orElseThrow(() -> new ResourceNotFoundException("Weather data not found with id: " + dto.getIdWeatherData()));
        existing.setTemperature(dto.getTemperature());
        existing.setHumidity(dto.getHumidity());
        existing.setSource(dto.getSource());
        weatherDataService.update(existing);
        return ResponseEntity.ok(toDto(existing));
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Eliminar datos meteorológicos", description = "Elimina un registro meteorológico según su ID. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "204", description = "Eliminación completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        weatherDataService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Weather data not found"));
        weatherDataService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ApiResponse(responseCode = "409", description = "Registro duplicado o vinculado a otros datos")
    @Operation(summary = "Simular datos meteorológicos", description = "Genera registros con temperatura y humedad aleatorias para una empresa, uno por día hacia atrás desde hoy. Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "201", description = "Registros simulados creados")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @PostMapping("/simulate")
    public ResponseEntity<List<WeatherDataDTO>> simulate(@Parameter(description = "Identificador de la empresa", example = "1") @RequestParam Long businessEntityId,
                                                         @Parameter(description = "Cantidad de días", example = "3") @RequestParam(defaultValue = "1") int days) {
        if (days < 1 || days > 30) {
            throw new IllegalArgumentException("Days must be between 1 and 30");
        }
        BusinessEntity businessEntity = businessEntityService.findById(businessEntityId)
                .orElseThrow(() -> new ResourceNotFoundException("Business entity not found"));
        List<WeatherDataDTO> items = weatherDataService.simulateDays(businessEntity, days).stream()
                .map(item -> modelMapper.map(item, WeatherDataDTO.class)).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(items);
    }

    @ApiResponse(responseCode = "502", description = "Proveedor externo indisponible o sin configurar")
    @Operation(summary = "Sincronizar clima real (Open-Meteo)", description = "Consulta la API externa Open-Meteo y guarda la temperatura y humedad actuales como un registro con source OPEN-METEO. Si no se envian latitud y longitud, usa la ubicacion guardada en la empresa (o Lima si la empresa no tiene). Acceso: ADMIN, SUPERVISOR, TESTER. Pueden operar sobre cualquier empresa.")
    @ApiResponse(responseCode = "200", description = "Registro meteorológico sincronizado")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @ApiResponse(responseCode = "404", description = "Registro relacionado o solicitado no encontrado")
    @PostMapping("/sync")
    public ResponseEntity<WeatherDataDTO> sync(@Parameter(description = "Identificador de la empresa", example = "1") @RequestParam Long businessEntityId,
                                               @Parameter(description = "Latitud en grados decimales", example = "-12.0464") @RequestParam(required = false) Double latitude,
                                               @Parameter(description = "Longitud en grados decimales", example = "-77.0428") @RequestParam(required = false) Double longitude) {
        BusinessEntity businessEntity = businessEntityService.findById(businessEntityId)
                .orElseThrow(() -> new ResourceNotFoundException("Business entity not found"));
        // La ubicacion sale de la empresa; si no tiene, se usa Lima
        double lat = latitude != null ? latitude : (businessEntity.getLatitude() != null ? businessEntity.getLatitude() : -12.0464);
        double lon = longitude != null ? longitude : (businessEntity.getLongitude() != null ? businessEntity.getLongitude() : -77.0428);
        WeatherData weatherData = weatherDataService.syncCurrent(businessEntity, lat, lon);
        return ResponseEntity.ok(modelMapper.map(weatherData, WeatherDataDTO.class));
    }

    @ApiResponse(responseCode = "502", description = "Proveedor externo indisponible o sin configurar")
    @Operation(summary = "Pronostico con riesgo de plaga (Open-Meteo)", description = "Consulta el pronostico de varios dias a la API externa Open-Meteo y calcula un riesgo de plaga por dia: suma 1 punto si la humedad es 70% o mas, otro si es 80% o mas, otro si la temperatura media esta entre 20 y 32 grados y otro si llueve 1 mm o mas. 3 o mas puntos es ALTO, 2 es MEDIO y menos es BAJO. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE recibe el pronóstico de la ubicación de su empresa, con Lima por defecto. Sin empresa, recibe una lista vacía.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/forecast")
    public ResponseEntity<List<ForecastDayDTO>> forecast(@Parameter(description = "Latitud en grados decimales", example = "-12.0464") @RequestParam(defaultValue = "-12.0464") double latitude,
                                                         @Parameter(description = "Longitud en grados decimales", example = "-77.0428") @RequestParam(defaultValue = "-77.0428") double longitude,
                                                         @Parameter(description = "Cantidad de días", example = "3") @RequestParam(defaultValue = "5") int days) {
        if (days < 1 || days > 7) {
            throw new IllegalArgumentException("Days must be between 1 and 7");
        }
        List<ForecastDayDTO> items = weatherDataService.forecast(latitude, longitude, days).stream().map(day -> {
            ForecastDayDTO dto = new ForecastDayDTO();
            dto.setDate(day.date());
            dto.setTemperatureMax(day.temperatureMax());
            dto.setTemperatureMin(day.temperatureMin());
            dto.setPrecipitation(day.precipitation());
            dto.setHumidity(day.humidity());
            dto.setPestRisk(weatherDataService.pestRisk(day));
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Filtrar datos meteorológicos por ID de empresa", description = "Obtiene la lista de registros meteorológicos pertenecientes a una entidad de negocio. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "400", description = "Datos o parámetros inválidos")
    @GetMapping("/by-business-entity")
    public ResponseEntity<List<WeatherDataDTO>> findByBusinessEntity(@Parameter(description = "Identificador de la empresa", example = "1") @RequestParam Long businessEntityId) {
        return ResponseEntity.ok(weatherDataService.listByBusinessEntity(businessEntityId).stream().map(item -> modelMapper.map(item, WeatherDataDTO.class)).toList());
    }

    @Operation(summary = "Promedio de clima por empresa", description = "Calcula el promedio de temperatura y humedad agrupado por entidad de negocio, redondeado a 2 decimales. Acceso: ADMIN, SUPERVISOR, TESTER, CLIENTE. CLIENTE solo recibe datos de su empresa. Si no tiene empresa, recibe una lista vacía o 404 para consultas por ID.")
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @ApiResponse(responseCode = "401", description = "Sesión ausente o inválida")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @GetMapping("/averages")
    public ResponseEntity<List<AverageWeatherDTO>> averages() {
        List<AverageWeatherDTO> items = weatherDataService.averageWeatherByBusinessEntity().stream().map(item -> {
            AverageWeatherDTO dto = new AverageWeatherDTO();
            dto.setName((String) item[0]);
            dto.setAvgTemperature(item[1] == null ? 0.0 : round2(((Number) item[1]).doubleValue()));
            dto.setAvgHumidity(item[2] == null ? 0.0 : round2(((Number) item[2]).doubleValue()));
            return dto;
        }).toList();
        return ResponseEntity.ok(items);
    }

    private WeatherDataDTO toDto(WeatherData row) {
        WeatherDataDTO dto = modelMapper.map(row, WeatherDataDTO.class);
        BusinessEntity company = row.getBusinessEntity();
        dto.setCompanyName(company.getCompanyName());
        dto.setBusinessEntity(new WeatherDataDTO.Company(company.getIdBusinessEntity(), company.getName(), company.getCompanyName()));
        return dto;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}