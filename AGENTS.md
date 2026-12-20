# Nombre del proyecto: biblioteca-api
API REST de una biblioteca (autores y libros) con Spring Boot 4.1, Java 21 y Maven.

## Arquitectura
- Arquitectura en capas con los paquetes: controller, service, repository, model, dto, mapper y exception.
- Persistencia con Spring Data JPA y MySQL. Los repositorios son interfaces que extienden JpaRepository.
- El controlador solo llama al servicio; nunca al repositorio.
- Las peticiones y respuestas usan los records LibroRequest y LibroResponse; nunca se exponen las entidades.

## Base de datos
- Base de datos `biblioteca` en MySQL 8 (usuario `tienda`).
- Las tablas se crean solo con migraciones de Flyway en src/main/resources/db/migration.
- La migración V1__crear_tablas.sql no se modifica.
- `ddl-auto: validate`: las entidades deben coincidir con las tablas.

## Convenciones
- @Getter y @Setter de Lombok en las entidades (no usar @Data); @RequiredArgsConstructor para la inyección por constructor.
- Relaciones @ManyToOne siempre con FetchType.LAZY y @JoinColumn.
- MapStruct para convertir entre las entidades y los DTO.
- Validaciones con Bean Validation y @Valid.
- Trazas con @Slf4j.
- La configuración está en application.yaml.
- @Transactional en el servicio; readOnly = true en las consultas.
- Evitar consultas N+1 con @EntityGraph.
- Paginación y ordenamiento con Pageable (serialización `via_dto`).

## Errores
- Los servicios lanzan RecursoNoEncontradoException (404). No usar ResponseStatusException.
- GlobalExceptionHandler (@RestControllerAdvice) convierte las excepciones en ProblemDetail.
- Errores de validación: 400 con el detalle de cada campo.
- Los controladores no capturan excepciones.

## Reglas de trabajo
- Antes de modificar archivos, explicar el plan y esperar confirmación.
- Revisar el diff de cada cambio antes de aceptarlo.
- Después de cada cambio, compilar con ./mvnw compile.
- Un commit por requerimiento.
