package pe.edu.upc.ecopest.servicesimplements;

import org.junit.jupiter.api.Test;
import pe.edu.upc.ecopest.clients.OpenMeteoClient.DailyForecast;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherDataServiceImplementTest {
    // pestRisk solo calcula con los datos del dia, por eso no necesita repositorio ni cliente
    private final WeatherDataServiceImplement service = new WeatherDataServiceImplement(null, null, null, org.mockito.Mockito.mock(pe.edu.upc.ecopest.security.CompanyAccess.class));

    @Test
    void humedadAltaTemperaturaCalidaYLluviaDanRiesgoAlto() {
        DailyForecast day = new DailyForecast(LocalDate.now(), 30, 22, 3, 85);
        assertEquals("ALTO", service.pestRisk(day));
    }

    @Test
    void humedadYTemperaturaFavorablesDanRiesgoMedio() {
        DailyForecast day = new DailyForecast(LocalDate.now(), 28, 22, 0, 72);
        assertEquals("MEDIO", service.pestRisk(day));
    }

    @Test
    void climaFrioYSecoDaRiesgoBajo() {
        DailyForecast day = new DailyForecast(LocalDate.now(), 15, 9, 0, 50);
        assertEquals("BAJO", service.pestRisk(day));
    }

    @Test
    void rejectsNonFiniteOrOutOfRangeCoordinatesBeforeCallingProviders() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.forecast(Double.NaN, -77.04, 5));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.syncCurrent(null, -12.04, 181));
    }

    @Test
    void cachesForecastFromFallbackProvider() {
        var openMeteo = org.mockito.Mockito.mock(pe.edu.upc.ecopest.clients.OpenMeteoClient.class);
        var metNo = org.mockito.Mockito.mock(pe.edu.upc.ecopest.clients.MetNoClient.class);
        var forecasts = new WeatherDataServiceImplement(null, openMeteo, metNo, org.mockito.Mockito.mock(pe.edu.upc.ecopest.security.CompanyAccess.class));
        var days = java.util.List.of(new DailyForecast(LocalDate.now(), 30, 22, 3, 85));
        org.mockito.Mockito.when(openMeteo.fetchForecast(-12.04, -77.04, 5))
                .thenThrow(new pe.edu.upc.ecopest.exceptions.ExternalServiceException("Provider unavailable"));
        org.mockito.Mockito.when(metNo.fetchForecast(-12.04, -77.04, 5)).thenReturn(days);
        assertEquals(days, forecasts.forecast(-12.04, -77.04, 5));
        assertEquals(days, forecasts.forecast(-12.04, -77.04, 5));
        org.mockito.Mockito.verify(openMeteo).fetchForecast(-12.04, -77.04, 5);
        org.mockito.Mockito.verify(metNo).fetchForecast(-12.04, -77.04, 5);
    }
}
