package pe.edu.upc.ecopest.servicesimplements;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.upc.ecopest.clients.GeminiClient;
import pe.edu.upc.ecopest.entities.*;
import pe.edu.upc.ecopest.exceptions.ExternalServiceException;
import pe.edu.upc.ecopest.repositories.IRecommendationRepository;
import pe.edu.upc.ecopest.servicesinterfaces.IWeatherDataService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecommendationServiceImplementTest {
    private IRecommendationRepository repository;
    private IWeatherDataService weather;
    private GeminiClient gemini;
    private RecommendationServiceImplement service;
    private Incident incident;

    @BeforeEach
    void setup() {
        repository = mock(IRecommendationRepository.class);
        weather = mock(IWeatherDataService.class);
        gemini = mock(GeminiClient.class);
        service = new RecommendationServiceImplement(repository, weather, gemini, mock(pe.edu.upc.ecopest.security.CompanyAccess.class));
        BusinessEntity company = new BusinessEntity();
        company.setIdBusinessEntity(1L); company.setName("Empresa de prueba"); company.setType("ALMACEN");
        Inspection inspection = new Inspection(); inspection.setBusinessEntity(company);
        incident = new Incident(); incident.setInspection(inspection); incident.setDescription("Insectos en cajas");
        incident.setIncidentDate(LocalDate.now(ZoneId.of("America/Lima"))); incident.setStatus("PENDIENTE");
        when(gemini.generate(anyString(), anyString())).thenReturn("Propuesta para revision: limpiar y realizar seguimiento.");
    }

    private WeatherData reading(String source, LocalDate date, double temperature) {
        WeatherData item = new WeatherData(); item.setSource(source); item.setDate(date);
        item.setTemperature(temperature); item.setHumidity(70.0); return item;
    }

    @Test
    void ignoresSimulatedOldAndFutureWeather() {
        LocalDate today = LocalDate.now(ZoneId.of("America/Lima"));
        when(weather.listByBusinessEntity(1L)).thenReturn(List.of(
                reading("SIMULATED", today, 99), reading("OPEN-METEO", today.minusDays(20), 10),
                reading("OPEN-METEO", today.plusDays(1), 33)));
        Recommendation result = service.generateWithAI(incident);
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(gemini).generate(anyString(), prompt.capture());
        assertTrue(prompt.getValue().contains("No hay clima real reciente"));
        assertFalse(prompt.getValue().contains("99.0"));
        assertEquals("IA", result.getOrigin()); assertEquals("PENDIENTE", result.getStatus());
        verify(repository).save(result);
    }

    @Test
    void includesDateAndSourceOfRecentRealWeather() {
        LocalDate today = LocalDate.now(ZoneId.of("America/Lima"));
        when(weather.listByBusinessEntity(1L)).thenReturn(List.of(reading("MET-NORWAY", today, 23)));
        service.generateWithAI(incident);
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(gemini).generate(anyString(), prompt.capture());
        assertTrue(prompt.getValue().contains(today.toString()));
        assertTrue(prompt.getValue().contains("MET-NORWAY"));
        assertTrue(prompt.getValue().contains("No es una medicion en tiempo real"));
    }

    @Test
    void doesNotSaveARecommendationWhenGeminiFails() {
        when(weather.listByBusinessEntity(1L)).thenReturn(List.of());
        when(gemini.generate(anyString(), anyString())).thenThrow(new ExternalServiceException("No answer"));
        assertThrows(ExternalServiceException.class, () -> service.generateWithAI(incident));
        verify(repository, never()).save(any());
    }

    @Test
    void capsLongRecommendationsBeforeSaving() {
        when(gemini.generate(anyString(), anyString())).thenReturn("a".repeat(1200));
        incident.setInspection(null);
        Recommendation result = service.generateWithAI(incident);
        assertEquals(990, result.getDescription().length());
        assertTrue(result.getDescription().endsWith("..."));
        verify(repository).save(result);
        verifyNoInteractions(weather);
    }
}
