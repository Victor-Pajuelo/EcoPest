package pe.edu.upc.ecopest.controllers;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.Map;

@RestController
public class ApiInfoController {
    @Operation(summary = "Informacion publica de la API", description = "Devuelve el nombre y la información pública del servicio. Acceso: Público.", security = {})
    @ApiResponse(responseCode = "200", description = "Solicitud completada")
    @SecurityRequirements
    @GetMapping({"/", "/api"})
    public Map<String, String> info() {
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return Map.of(
                "aplicacion", "EcoPest API",
                "estado", "Disponible",
                "documentacion", base + "/swagger-ui/index.html",
                "autenticacion", "POST /login con username y password; usar el token Bearer en /api/**",
                "nota", "Los datos del sistema requieren iniciar sesion");
    }
}
