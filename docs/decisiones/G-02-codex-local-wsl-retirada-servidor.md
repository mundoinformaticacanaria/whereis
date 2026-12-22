# G-02 — CODEX local WSL y retirada de la vía servidor

- Decisión MATERIAL expresa del PROPIETARIO: 22/12/2026, 13:40 UTC.
- Fuente viva: [#93](https://github.com/mundoinformaticacanaria/whereis/issues/93) y [#28](https://github.com/mundoinformaticacanaria/whereis/issues/28), cabeceras conciliadas por TECH LEAD.
- Estado: CONFIRMADO para preparar el medio; pendiente de integración documental en main. No autoriza implementación.
- Base revisada: `3212773e2dba2246358cf9e7b8d4d2294ba27707`.

## Decisión y precedencia
La vía prevista para WHEREIS es CODEX en Ubuntu WSL local dedicado al proyecto, separado de CRM y fuera de OneDrive. El servidor remoto anterior y las máquinas de Google Cloud quedan retirados como medios operativos de WHEREIS. PROGRAMADOR-LINUX no está disponible ni es asignable; su identidad se conserva históricamente. No reabrir SSH ni trasladar/reutilizar su runner, scripts, credenciales, configuración, servicios, timers o recovery. Esta decisión no ordena borrar o modificar recursos remotos.

Las referencias a activar, inspeccionar, asignar o recuperar el ejecutor remoto en los documentos anteriores son SUPERSEDED para ese entorno. Se conservan como evidencia histórica, sin convertirlas en instrucciones para WSL. Los roles, una issue por ejecutor, labels y QA independiente de G-02 permanecen; CODEX que implementa no revisa su propia entrega. No hay asignación PROGRAMADOR actual por esta decisión.

## Evidencia de medio, atribución y límites
Dot comunicó haber creado y verificado un clon nuevo de `https://github.com/mundoinformaticacanaria/whereis.git` en el filesystem Linux local dedicado, fuera del área sincronizada y separado del checkout CRM. Reportó main limpio y coincidencia entre HEAD local y consulta remota de main en `3212773e2dba2246358cf9e7b8d4d2294ba27707`; Ubuntu 24.04 WSL, Codex CLI 0.171.0. No se publican rutas personales, identificadores privados ni secretos.

Esta es evidencia atribuida al Dot en el medio autorizado, no ejecución repetida por TECH LEAD ni QA independiente. Según esa entrega no hubo instalaciones ni cambios QA/CRM/otros repos. La presencia de un CLI y un clon no demuestra aislamiento efectivo ni disponibilidad de build Android.

## Condiciones restantes para bootstrap #186
| Condición | Evidencia específica necesaria / autoridad |
|---|---|
| Sesión CODEX y separación | Alcance efectivo de filesystem, procesos y entorno de esa sesión; límites de sandbox y ausencia de acceso ajeno al encargo. Un directorio distinto no prueba separación por sí solo. TECH LEAD coordina evidencia autorizada, sin inspeccionar CRM ni secretos. |
| Git dentro del agente | Lectura del contrato/refs y posibilidad de escribir únicamente rama de tarea y metadatos Git propios cuando se autorice. El clone externo no prueba permisos de .git dentro de Codex. No probar push a main ni modificar protecciones. |
| Toolchain Android | Inventario de herramientas ya presentes: JDK, Gradle/AGP/Kotlin, SDK/Build Tools y compatibilidad por versiones. Confirmar versiones Android de los dos medios sin datos personales; documentar procedencia y dependencias faltantes. No instalar, descargar ni aceptar licencias por inferencia. |
| Red/dependencias | Distinguir consulta Git ya realizada de acceso necesario para build, repositorios/distribuciones y posibles descargas. Cada medio adicional requiere alcance autorizado; no heredar egress, tokens o perfiles del runner retirado. |
| QA y artefacto | Revisor independiente de CODEX, checkout/SHA exacto, build/checks reproducibles y hashes del artefacto en medio permitido. Ninguna QA del servidor o del scanner acredita SDK, APK, Android o aislamiento local. |
| Autoridad para código | #186 solo prepara. PROPIETARIO debe autorizar el incremento/exception de bootstrap concreto; TECH LEAD verifica gates aplicables y después asigna una única issue con label PROGRAMADOR y exactamente `Ejecutor autorizado: CODEX`. No habilitar desde esta PR. |

## Seguridad y estado
CRM, QA y otros repositorios no se modifican. No se cambia identidad del runner antiguo por CODEX ni se migra infraestructura. #180 terminó solo su estudio; S1 no adoptada, E0/BLOQUEADO intacto. #24/#41, #42/CI/enforcement y #28 siguen sin cerrarse por esta decisión. Las pruebas históricas conservan SHA, autor y entorno originales.

Primera beta #186: ambas apps abiertas aprobado, comunicación/ubicación reales como criterio futuro; no autoriza recoger ubicaciones en preparación. Sin adopción de mapa/proveedor, código/build, permisos, licencias, infraestructura, servicios, gasto, integración o release.

Siguiente responsable: TECH LEAD para completar evidencia del medio y expediente de bootstrap, y coordinar QA documental del HEAD de esta PR. Este cambio no modifica política heartbeat ni automatizaciones.
