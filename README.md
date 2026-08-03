# Aplicación del Clima — Spring Boot

Aplicación REST en **Java 17 + Spring Boot 3** que consulta el clima actual
de una o varias ciudades usando la API pública de [OpenWeatherMap](https://openweathermap.org/api).

## Contenido del proyecto

| Requisito solicitado | Dónde está implementado |
|---|---|
| Llamada API funcional | `WeatherService.getWeatherByCity()` usa `RestTemplate` para consumir OpenWeatherMap |
| Manejo de errores | `WeatherServiceException` + `GlobalExceptionHandler` cubren ciudad no encontrada, API key inválida, timeout, errores del proveedor, etc. |
| Funcionalidad avanzada | (1) **Caché en memoria** por ciudad (`@Cacheable`) y (2) **consulta de varias ciudades** en un solo endpoint, tolerando fallos parciales |
| Pruebas | `WeatherServiceTest`, `WeatherServiceCacheIntegrationTest` y `WeatherControllerTest` (6 pruebas en total) |
| Documentación | Este README + comentarios Javadoc en cada clase |
| Seguridad y ética | Ver sección [Seguridad, licencias y uso responsable](#seguridad-licencias-y-uso-responsable) |

## Requisitos previos

- Java 17 o superior
- Maven (o el wrapper de Maven, si se agrega)
- Una API key gratuita de OpenWeatherMap: <https://home.openweathermap.org/users/sign_up>
- IntelliJ IDEA (Community o Ultimate)

## Cómo abrir el proyecto en IntelliJ

1. `File` → `Open...` → selecciona la carpeta `weather-app` (la que contiene `pom.xml`).
2. IntelliJ detectará que es un proyecto Maven e importará las dependencias automáticamente.
3. Espera a que termine la indexación/descarga de dependencias.

## Configurar la API key (¡nunca la escribas directamente en el código!)

En IntelliJ:

1. `Run` → `Edit Configurations...`
2. Selecciona (o crea) la configuración `WeatherAppApplication`.
3. En **Environment variables**, agrega:
   ```
   OPENWEATHER_API_KEY=tu_clave_aqui
   ```
4. Aplica y ejecuta.

Desde terminal (alternativa):

```bash
export OPENWEATHER_API_KEY=tu_clave_aqui      # Linux/Mac
mvn spring-boot:run
```

```powershell
$env:OPENWEATHER_API_KEY="tu_clave_aqui"      # Windows PowerShell
mvn spring-boot:run
```

Si la variable no está configurada, la aplicación no falla al arrancar,
pero cualquier consulta al clima devuelve un error `503` explicando que
el servicio no está configurado (en vez de un `NullPointerException` o un
mensaje críptico).

## Ejecutar la aplicación

Desde IntelliJ: clic derecho sobre `WeatherAppApplication.java` → `Run`.

Desde terminal:

```bash
mvn spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

## Endpoints

### Clima de una ciudad

```
GET /api/weather/{ciudad}
```

Ejemplo:

```bash
curl http://localhost:8080/api/weather/Bogota
```

```json
{
  "city": "Bogota",
  "country": "CO",
  "temperature": 18.5,
  "feelsLike": 17.9,
  "humidity": 70,
  "description": "nubes dispersas"
}
```

### Clima de varias ciudades (funcionalidad avanzada)

```
GET /api/weather?cities=Bogota,Medellin,CiudadQueNoExiste
```

Las ciudades que fallan no interrumpen la respuesta; se devuelve su error
individual en el mismo JSON:

```json
{
  "Bogota": { "city": "Bogota", "temperature": 18.5, "...": "..." },
  "Medellin": { "city": "Medellin", "temperature": 22.0, "...": "..." },
  "CiudadQueNoExiste": { "error": "No se encontro la ciudad: CiudadQueNoExiste" }
}
```

### Respuesta ante error (ciudad inexistente, sin conexión, etc.)

```json
{
  "timestamp": "2026-08-03T12:00:00Z",
  "status": 404,
  "message": "No se encontro la ciudad: Atlantida"
}
```

## Ejecutar las pruebas

Desde IntelliJ: clic derecho sobre la carpeta `src/test/java` → `Run Tests`.

Desde terminal:

```bash
mvn test
```

Pruebas incluidas:

- `WeatherServiceTest`: respuesta exitosa, ciudad no encontrada, timeout de
  red, ciudad vacía, tolerancia a fallos parciales en consultas múltiples.
- `WeatherServiceCacheIntegrationTest`: confirma que la caché evita llamar
  repetidamente a la API externa para la misma ciudad.
- `WeatherControllerTest`: verifica los códigos HTTP y el formato JSON de
  respuestas exitosas y de error a nivel de controlador (MockMvc).

Ninguna prueba llama a la API real de OpenWeatherMap: todas usan un
`RestTemplate` simulado (`Mockito`), por lo que no requieren conexión a
internet ni una API key válida para ejecutarse.

## Seguridad, licencias y uso responsable

- **Manejo de credenciales**: la API key se lee exclusivamente desde la
  variable de entorno `OPENWEATHER_API_KEY` (nunca queda hardcodeada en el
  código ni en `application.properties`). Se recomienda además agregar
  `application-local.properties` a `.gitignore` si en algún momento se
  usan perfiles con secretos.
- **No exposición de detalles internos**: `GlobalExceptionHandler` nunca
  devuelve al cliente el stack trace ni el mensaje crudo de excepciones
  inesperadas; solo se registra en el log del servidor.
- **Timeouts configurados**: el `RestTemplate` tiene timeouts de conexión
  y lectura (5s) para evitar que una API externa caída o lenta bloquee
  hilos del servidor indefinidamente (protección básica ante fallos de
  terceros / denegación de servicio accidental).
- **Rate limiting del proveedor**: OpenWeatherMap limita las llamadas por
  minuto en su plan gratuito; la caché implementada ayuda a respetar ese
  límite y evita abuso accidental de la cuota.
- **Licencia y datos de terceros**: este código es de ejemplo educativo y
  puede reutilizarse libremente (por ejemplo, bajo licencia MIT — agrega
  un archivo `LICENSE` si publicas el repositorio). Los datos meteorológicos
  provienen de OpenWeatherMap y están sujetos a sus propios [términos de
  uso](https://openweathermap.org/terms) y límites de la API gratuita.
- **Uso responsable de código generado por IA**: partes de este proyecto
  fueron generadas con asistencia de IA (Claude, de Anthropic) como punto
  de partida educativo. Antes de usarlo en producción se recomienda:
  revisar manualmente la lógica de negocio y manejo de errores, ejecutar
  un análisis de dependencias (`mvn dependency-check` o similar) para
  detectar vulnerabilidades conocidas, y no asumir que el código generado
  está libre de errores solo por compilar y pasar las pruebas incluidas.

## Estructura del proyecto

```
weather-app/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/weatherapp/
    │   │   ├── WeatherAppApplication.java
    │   │   ├── config/AppConfig.java
    │   │   ├── controller/WeatherController.java
    │   │   ├── exception/
    │   │   │   ├── ErrorResponse.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── WeatherServiceException.java
    │   │   ├── model/
    │   │   │   ├── OpenWeatherMapResponse.java
    │   │   │   └── WeatherData.java
    │   │   └── service/WeatherService.java
    │   └── resources/application.properties
    └── test/java/com/example/weatherapp/
        ├── controller/WeatherControllerTest.java
        └── service/
            ├── WeatherServiceCacheIntegrationTest.java
            └── WeatherServiceTest.java
```

## Posibles mejoras futuras

- Persistir la caché en Redis para compartirla entre varias instancias.
- Agregar autenticación (API key propia) para proteger nuestros endpoints.
- Internacionalización de mensajes de error.
- Frontend simple (HTML/JS o React) que consuma esta API.
