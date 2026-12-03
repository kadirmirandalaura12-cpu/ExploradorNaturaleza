# Explorador de Naturaleza y Clima

App Android (Kotlin + Jetpack Compose + Material3) del Segundo Parcial de Programación III (UPB, Ing. Johnn Hidalgo).
Grupo 2: Explorador de naturaleza y clima.

## Qué hace

- **Pantalla Explorador:** muestra el clima actual de La Paz (temperatura, humedad y viento) y la lista de razas de perros.
- **Pantalla Animales:** muestra 10 datos curiosos de gatos (guardados en Room para verlos sin internet) y la lista de razas con un corazón para marcarlas como favoritas. Las favoritas se guardan en Room y no se pierden al cerrar la app.

Cada pantalla tiene 3 estados: cargando, error con botón Reintentar y datos.

## APIs

| API | baseUrl | Ruta | Uso |
|---|---|---|---|
| Open-Meteo | `https://api.open-meteo.com/` | `v1/forecast` | Clima actual de La Paz |
| Dog CEO | `https://dog.ceo/api/` | `breeds/list/all` | Razas y subrazas de perros |
| Cat Facts | `https://catfact.ninja/` | `facts?limit=10` | Datos curiosos de gatos |

Cada API tiene su propia baseUrl, por eso se usa `FabricaRetrofit.crear(baseUrl)` con un solo `OkHttpClient` compartido.

## Arquitectura (MVVM)

```
Screen --collectAsState--> ViewModel --> Repository --> DataSource --> Service (Retrofit) --> API
                                              \--> DAO (Room) --> ExploradorDatabase
```

- 3 DataSources y 2 repositorios. `DogCeoDataSource` se comparte entre los dos repositorios.
- `ExploradorRepository` = OpenMeteoDataSource + DogCeoDataSource.
- `AnimalesRepository` = DogCeoDataSource + CatFactsDataSource + Room (favoritos y caché).
- Los repositorios devuelven `Resultado.Exito` / `Resultado.Error` y atrapan `HttpException`, `IOException` y `Exception`, relanzando `CancellationException`.
- Fuente única de verdad para los datos de gatos: la pantalla siempre lee de Room y la API solo llena Room.

### Diagrama de clases

![Diagrama de clases](docs/diagrama-clases.png)

```mermaid
classDiagram
    direction LR

    class FabricaRetrofit {
        <<object>>
        -clienteHttp: OkHttpClient
        +crear(baseUrl: String) Retrofit
    }
    class RetrofitClient {
        <<object>>
        +openMeteo: OpenMeteoService
        +dogCeo: DogCeoService
        +catFacts: CatFactsService
    }
    class OpenMeteoService {
        <<interface>>
        +obtenerClima(latitud: Double, longitud: Double, actual: String, zonaHoraria: String) ClimaResponseDto
    }
    class DogCeoService {
        <<interface>>
        +obtenerRazas() RazasResponseDto
    }
    class CatFactsService {
        <<interface>>
        +obtenerDatos(limite: Int) DatosGatoResponseDto
    }

    class ClimaResponseDto {
        <<DTO>>
        +timezone: String
        +current: ClimaActualDto
    }
    class ClimaActualDto {
        <<DTO>>
        +time: String
        +temperatura: Double
        +humedad: Int
        +viento: Double
    }
    class RazasResponseDto {
        <<DTO>>
        +message: Map of String to List~String~
        +status: String
    }
    class DatosGatoResponseDto {
        <<DTO>>
        +data: List~DatoGatoDto~
    }
    class DatoGatoDto {
        <<DTO>>
        +fact: String
        +length: Int
    }

    class OpenMeteoDataSource {
        <<DataSource>>
        -api: OpenMeteoService
        +obtenerClima() ClimaResponseDto
    }
    class DogCeoDataSource {
        <<DataSource>>
        -api: DogCeoService
        +obtenerRazas() RazasResponseDto
    }
    class CatFactsDataSource {
        <<DataSource>>
        -api: CatFactsService
        +obtenerDatos(limite: Int) DatosGatoResponseDto
    }

    class ExploradorRepository {
        <<Repository>>
        -openMeteo: OpenMeteoDataSource
        -dogCeo: DogCeoDataSource
        +obtenerClima() Resultado~Clima~
        +obtenerRazas() Resultado~List~Raza~~
    }
    class AnimalesRepository {
        <<Repository>>
        -dogCeo: DogCeoDataSource
        -catFacts: CatFactsDataSource
        -favoritoDao: RazaFavoritaDao
        -cacheDao: DatoGatoCacheDao
        +observarDatosGato() Flow~List~DatoGato~~
        +hayDatosGuardados() Boolean
        +actualizarDatosGato() Resultado~Int~
        +obtenerRazas() Resultado~List~Raza~~
        +observarFavoritos() Flow~List~String~~
        +agregarFavorito(nombre: String)
        +quitarFavorito(nombre: String)
    }
    class Resultado~T~ {
        <<sealed>>
    }
    class Exito~T~ {
        +datos: T
    }
    class Error {
        +mensaje: String
    }

    class Clima {
        <<model>>
        +temperatura: Double
        +humedad: Int
        +viento: Double
        +hora: String
    }
    class Raza {
        <<model>>
        +nombre: String
        +subrazas: List~String~
    }
    class DatoGato {
        <<model>>
        +texto: String
        +longitud: Int
    }

    class RazaFavoritaEntity {
        <<Entity razas_favoritas>>
        +nombre: String PK
        +agregadoEn: Long
    }
    class DatoGatoCacheEntity {
        <<Entity datos_gato_cache>>
        +texto: String PK
        +longitud: Int
    }
    class RazaFavoritaDao {
        <<Dao>>
        +observarNombres() Flow~List~String~~
        +insertar(favorito: RazaFavoritaEntity)
        +eliminarPorNombre(nombre: String)
    }
    class DatoGatoCacheDao {
        <<Dao>>
        +observarTodos() Flow~List~DatoGatoCacheEntity~~
        +contar() Int
        +insertarTodos(datos: List~DatoGatoCacheEntity~)
    }
    class ExploradorDatabase {
        <<Database v1>>
        +razaFavoritaDao() RazaFavoritaDao
        +datoGatoCacheDao() DatoGatoCacheDao
        +obtener(context: Context) ExploradorDatabase
    }

    class ExploradorUiState {
        <<UiState>>
        +cargando: Boolean
        +clima: Clima?
        +razas: List~Raza~
        +error: String?
    }
    class AnimalesUiState {
        <<UiState>>
        +cargando: Boolean
        +datosGato: List~DatoGato~
        +razas: List~Raza~
        +favoritos: List~String~
        +error: String?
    }
    class EstadoRed {
        <<private>>
        +cargando: Boolean
        +error: String?
        +razas: List~Raza~
    }
    class ExploradorViewModel {
        <<ViewModel>>
        -repositorio: ExploradorRepository
        -_uiState: MutableStateFlow~ExploradorUiState~
        +uiState: StateFlow~ExploradorUiState~
        +cargar()
    }
    class AnimalesViewModel {
        <<AndroidViewModel>>
        -repositorio: AnimalesRepository
        -_estadoRed: MutableStateFlow~EstadoRed~
        +uiState: StateFlow~AnimalesUiState~
        +cargar()
        +alternarFavorito(nombre: String)
    }
    class ExploradorScreen {
        <<Composable>>
    }
    class AnimalesScreen {
        <<Composable>>
    }

    RetrofitClient --> FabricaRetrofit : usa
    RetrofitClient --> OpenMeteoService : crea
    RetrofitClient --> DogCeoService : crea
    RetrofitClient --> CatFactsService : crea
    OpenMeteoService ..> ClimaResponseDto
    ClimaResponseDto *-- ClimaActualDto
    DogCeoService ..> RazasResponseDto
    CatFactsService ..> DatosGatoResponseDto
    DatosGatoResponseDto *-- DatoGatoDto

    OpenMeteoDataSource --> OpenMeteoService
    DogCeoDataSource --> DogCeoService
    CatFactsDataSource --> CatFactsService

    ExploradorRepository --> OpenMeteoDataSource
    ExploradorRepository --> DogCeoDataSource
    AnimalesRepository --> DogCeoDataSource
    AnimalesRepository --> CatFactsDataSource
    AnimalesRepository --> RazaFavoritaDao
    AnimalesRepository --> DatoGatoCacheDao
    ExploradorRepository ..> Resultado
    AnimalesRepository ..> Resultado
    Resultado <|-- Exito
    Resultado <|-- Error
    ExploradorRepository ..> Clima
    ExploradorRepository ..> Raza
    AnimalesRepository ..> Raza
    AnimalesRepository ..> DatoGato

    ExploradorDatabase *-- RazaFavoritaDao
    ExploradorDatabase *-- DatoGatoCacheDao
    RazaFavoritaDao ..> RazaFavoritaEntity
    DatoGatoCacheDao ..> DatoGatoCacheEntity

    ExploradorViewModel --> ExploradorRepository
    ExploradorViewModel --> ExploradorUiState
    AnimalesViewModel --> AnimalesRepository
    AnimalesViewModel --> ExploradorDatabase : obtener()
    AnimalesViewModel --> EstadoRed
    AnimalesViewModel --> AnimalesUiState
    ExploradorScreen --> ExploradorViewModel : collectAsState
    AnimalesScreen --> AnimalesViewModel : collectAsState
```

### Base de datos (Room, `explorador.db`, versión 1)

![Diagrama de base de datos](docs/diagrama-bd.png)

```mermaid
erDiagram
    razas_favoritas {
        TEXT nombre PK "NOT NULL"
        INTEGER agregadoEn "NOT NULL"
    }
    datos_gato_cache {
        TEXT texto PK "NOT NULL"
        INTEGER longitud "NOT NULL"
    }
```

- `razas_favoritas`: decisiones del usuario; nunca se borran solas.
- `datos_gato_cache`: copia de lo último que llegó de Cat Facts; se puede reconstruir desde la API.
- Son tablas independientes (sin relación) a propósito: la caché se puede borrar sin perder los favoritos.

## Versiones y decisiones técnicas

| Herramienta | Versión |
|---|---|
| AGP | 9.5.3 (Kotlin integrado) |
| Kotlin | 2.2.10 |
| Retrofit / converter-gson | 2.9.0 |
| OkHttp logging-interceptor | 4.11.0 |
| Coroutines | 1.7.1 |
| Room | 2.8.5 con KSP 2.3.6 |
| Navigation Compose | 2.9.6 |

- **KSP en lugar de kapt:** el manual usa Room 2.6.1 con kapt sobre Kotlin 1.9 y AGP 8. Este proyecto usa AGP 9, cuyo Kotlin integrado no es compatible con el plugin kapt, por eso Room se procesa con KSP. Entity, DAO, Database, Flow y suspend se escriben igual que en el manual; solo cambia `kapt(...)` por `ksp(...)`.
- **Base de datos en versión 1:** las dos tablas se crean juntas, por eso no hace falta migración.
- **Fuente única de verdad:** los datos de gatos se muestran siempre desde Room; la API solo llena la caché.

## Cómo probar sin internet

1. Abrir la app con internet y entrar a **Animales** (se guardan los 10 datos de gatos).
2. Marcar algunas razas como favoritas con el corazón.
3. Activar el modo avión y cerrar la app.
4. Abrir de nuevo: los datos de gatos y las favoritas siguen visibles; aparece el error con **Reintentar** para las razas.
5. Para ver la base de datos: View → Tool Windows → App Inspection → Database Inspector → `explorador.db`.

## Estructura del proyecto

```
app/src/main/java/com/upb/exploradornaturaleza/
├── MainActivity.kt
├── data/
│   ├── remote/   DTOs, Services, DataSources, FabricaRetrofit, RetrofitClient
│   ├── local/    Entities, DAOs, ExploradorDatabase
│   ├── ExploradorRepository.kt
│   ├── AnimalesRepository.kt
│   └── Mapeadores.kt
├── model/        Clima, Raza, DatoGato
├── util/         Resultado
└── ui/
    ├── explorador/   ExploradorScreen, ExploradorViewModel
    ├── animales/     AnimalesScreen, AnimalesViewModel
    ├── components/   MensajeDeError
    └── navigation/   AppNavigation
```

## Cómo ejecutar

1. Clonar: `git clone https://github.com/kadirmirandalaura12-cpu/ExploradorNaturaleza.git`
2. Abrir la carpeta en Android Studio y esperar el Sync de Gradle.
3. Ejecutar con ▶ Run en un emulador con internet (API 24 o superior).
4. Ninguna de las 3 APIs necesita API key.

## Evidencia de IA

La conversación completa con la IA está en la carpeta `scripts/`.