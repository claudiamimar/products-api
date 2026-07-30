# API de Productos y Precios Históricos

Esta es la implementación de una API que permite gestionar productos y sus precios históricos. Cada producto puede tener múltiples precios a lo largo del tiempo, pero solo un precio puede estar vigente para una misma fecha.

## Decisiones Técnicas y Justificación de Tecnologías

### 1. Spring Data JPA en favor de `JdbcClient`
Todas las operaciones transaccionales y de persistencia utilizan **`JdbcClient`** (Spring 6.1+). Esto significa:
- Cero *overhead* de proxies (LazyLoadingExceptions).
- Máxima eficiencia de memoria.
- Mapeos explícitos ultra-rápidos mediante RowMappers manuales.
- SQL afinado directamente a los índices de PostgreSQL.

### 2. Arquitectura Hexagonal
En contraste a arquitecturas por capas acopladas, se creó una separación absoluta donde:
- **`com.mango.products.domain`**: Contiene únicamente las reglas de negocio como `Producto` y `Precio`.
- **`com.mango.products.application`**: Casos de uso orquestadores.
- **`com.mango.products.infrastructure`**: Aloja Controladores, DTOs con `@JsonProperty` y Adaptadores Jdbc (Persistencia).

### 3. Rendimiento y Supuestos de Concurrencia
Para garantizar que nunca exista un precio solapado en escenarios de alta concurrencia, la orquestación está blindada con transacciones `@Transactional(isolation = Isolation.SERIALIZABLE)`. Al usar JDBC estándar, limitamos explícitamente las transacciones a esta serialización, garantizando integridad sin candados pesados dependientes de Hibernate.

### 4. Versión de Spring

Para el desarrollo de este servicio se optó por la versión **Spring Boot 3.5.3** en lugar de la versión **4.1.0**. Esta decisión responde a los siguientes criterios técnicos y de mantenibilidad:

1. **Madurez y Estabilidad del Ecosistema 3.x:**
    * Spring Boot 3.5.x representa una versión altamente madura y consolidada del ecosistema Spring Framework 6.x.

2. **Compatibilidad con Librerías y Herramientas:**
    * La mayoría de plugins de construcción (Maven/Gradle), herramientas de análisis estático (SonarQube, Jacoco) y starters empresariales de terceros cuentan con soporte nativo y comprobado para la rama 3.x, minimizando inconsistencias.

3. **Soporte Ideal con Java 21 LTS:**
    * Spring Boot 3.5.3 ofrece un soporte nativo, probado y libre de regresiones para **Java 21 LTS** (Virtual Threads, Records, Pattern Matching), cubriendo todas las capacidades técnicas requeridas por la arquitectura del proyecto sin necesidad de asumir el riesgo de adopción temprana de una nueva versión mayor (4.x).

## Ejecución (Docker Compose)

El proyecto está diseñado para desplegarse mediante contenedores optimizados.

1. **Abre una terminal y ejecuta:**
```bash
docker-compose up --build
```
2. **Healthchecks garantizados:** La API iniciará únicamente cuando PostgreSQL de la señal verde de conexión.
3. El frontend de Swagger y la App estarán expuestas en puerto `8080`.

## Interacción y Swagger UI

Para interactuar con la API a través de la interfaz gráfica OpenAPI, dirígete a:

**http://localhost:8080/swagger-ui/index.html**

## Pruebas Automatizadas

El sistema fue desarrollado para contar con pruebas consistentes:
1. **Pruebas de Componente (Unitarias)** con Mockito asegurando el aislamiento del dominio.
2. **Pruebas End-to-End (E2E)** con `RestAssured`.

```bash
./gradlew clean test
```

## Pruebas de Rendimiento (k6)

Se encuentra provisto un script de k6 para someter a carga extrema la inserción de precios utilizando usuarios virtuales en la carpeta `/performance`:
```bash
docker compose -f docker-compose.perf.yml up --build
```
*(Es necesario levantar primero la aplicación).*