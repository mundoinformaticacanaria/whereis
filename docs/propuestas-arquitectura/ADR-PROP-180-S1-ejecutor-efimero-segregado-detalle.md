# ADR-PROP-180 — S1: diseño detallado de ejecutor efímero fuera del CRM

- **Fecha del estudio:** 10/12/2026. **Clasificación:** MATERIAL. **Estado:** `PROPUESTA DOCUMENTAL / NO ADOPTADA`. Sin baseline, implementación, pruebas ejecutadas ni aprobación para operar.
- **Autoridad vigente:** [PROPIETARIO #99 — S1 exclusivamente como diseño detallado](https://github.com/mundoinformaticacanaria/whereis/issues/99#issuecomment-7155273202) (25/11/2026); [encargo #180](https://github.com/mundoinformaticacanaria/whereis/issues/180). Esta aprobación **no** autoriza una VM, runner, cuenta, proveedor, proxy, tráfico real, credenciales, despliegue, gasto, API de modelos, CODEX/PROGRAMADOR, CI, merge ni timers.
- **Estado operativo:** **E0/BLOQUEADO**, incluso después de este estudio. [#93, 07/12/2026](https://github.com/mundoinformaticacanaria/whereis/issues/93): servidor SSH anterior **cerrado**, no debe usarse como activo, entorno ni prueba transferible. La futura opción de programación CODEX tampoco está disponible/autoriza código; estudiar S1 no equivale a habilitar PROGRAMADOR-LINUX.
- **Antecedente distinto:** [ADR-PROP-159, PR DRAFT #160](https://github.com/mundoinformaticacanaria/whereis/pull/160), HEAD `d3d8c31caf4b8ac4234f0f354524391fd1230c87`, [QA independiente #162 APTO DOCUMENTAL LIMITADO](https://github.com/mundoinformaticacanaria/whereis/issues/162#issuecomment-7062210686) **solo de ese SHA**. #159 comparó S0/S1/S2/S3; **esta ADR solo concreta S1** en fronteras, ejecución, control de operaciones, mínimos, pruebas y gates. [ADR-PROP-101/PR #103](https://github.com/mundoinformaticacanaria/whereis/pull/103) evaluó el host compartido; no repetirlo.
- **Fuente de verdad del proyecto:** `main`, [AGENTS.md](https://github.com/mundoinformaticacanaria/whereis/blob/main/AGENTS.md), G-02, [#99](https://github.com/mundoinformaticacanaria/whereis/issues/99), [#28](https://github.com/mundoinformaticacanaria/whereis/issues/28), [#93](https://github.com/mundoinformaticacanaria/whereis/issues/93), [#100](https://github.com/mundoinformaticacanaria/whereis/issues/100) y [#42](https://github.com/mundoinformaticacanaria/whereis/issues/42). Base documental observada `main@3212773e2dba2246358cf9e7b8d4d2294ba27707`. Referencias técnicas externas al final, **no sustituyen aprobaciones**.

## 1. Objetivo, amenaza y límites de confianza

**Objetivo acotado:** poder analizar *en el futuro* trabajos de WHEREIS en una unidad de ejecución **efímera realmente independiente del servidor que tenía CRM**, de forma que el agente no pueda llegar a activos de CRM, administrar el plano de control, apropiarse de credenciales de alto privilegio ni emitir salida arbitraria a Internet. Para ello no basta con llamar «runner» o «contenedor» al proceso.

**Modelo de atacante para el diseño:** un trabajo de agente puede ejecutar código/órdenes arbitrarias, recibir entradas maliciosas y tratar de explotar herramientas, exfiltrar datos mediante destinos válidos, alterar `NO_PROXY`, DNS o rutas, acceder a archivos/credenciales, abusar de Git/gh/OpenCode y persistir tras terminar. Un mero proxy HTTPS con nombres permitidos **no** presupone clientes benevolentes. Asimismo, el **plano de control** puede ser comprometido: la separación de identidad, permisos y logs debe probarse, no asumir que es invulnerable.

**Fronteras propuestas, no componentes instalados:**

| Frontera | Control necesario para considerar S1 | Prueba negativa / riesgo sin resolver |
|---|---|---|
| **F1 — CRM ↔ S1** | VM/instancia en **host independiente**, red y plano administrativo segregados; sin VPC/subred/rutas o VPN CRM, carpetas montadas, claves SSH, UID, snapshots, IAM compartida ni acceso a credenciales o copias CRM. | Probar que no hay rutas laterales privadas, DNS, sockets compartidos, APIs de control, volumes o IAM común. «Otra VM del mismo host/tenant» **no acredita** independencia. |
| **F2 — Controlador ↔ worker efímero** | Controlador **fuera del espacio de control del agente**: decide arranque, imagen por digest, permisos, cuotas, ejecución/revocación y destrucción. El worker no puede montar el socket de control, contenedor privilegiado, service account de administrador ni metadata/IAM. | Si un proceso del worker puede modificar rutas/ACL, arrancar máquinas, solicitar secretos o editar el controlador, S1 **falla**. |
| **F3 — Worker ↔ egress** | **Deny-all de red a nivel externo al worker** por defecto; único canal restringido a intermediario de **operaciones tipadas** cuando algún modo futuro se apruebe, no ruta pública/TCP directa. Cubrir IPv4/IPv6, UDP/QUIC, DNS/DoH, IP literal, metadata, loopback y redes RFC1918/link-local. | El propio agente no debe poder sustituir proxy, redefinir `NO_PROXY`, usar un segundo NIC, socket Unix/túnel o llamar a IP fuera de política. Si no puede acreditarse, E0. |
| **F4 — Intermediario ↔ APIs autorizadas** | Servicio de confianza separado, con **TLS de extremo verificado** y `scheme/hostname/port`/método/ruta/operación **validados como valores tipados** en el extremo que hace HTTP; redirección externa denegada por defecto. | Un túnel CONNECT transparente solo ve destino de túnel, no garantiza el `Host` HTTP cifrado. Un mismo endpoint aprobado todavía permite **filtración por cuerpos/commits/prompt**: validar tipo/contenido/secretos y permisos. |
| **F5 — Secretos ↔ datos del agente** | Credenciales emitidas y custodiadas **fuera del worker**; ningún token persistente ni autoridad GitHub/CRM/IA disponible para shell arbitraria. Identidad propia WHEREIS por trabajo/operación, permisos mínimos, revocación y separación de lectura/escritura. | Un `PAT`/token montado `0600` pero legible al proceso del agente **sigue exfiltrable**. Una identidad de proceso distinta no basta si el agente puede invocar un broker con métodos irrestrictos. |
| **F6 — Estado ↔ recuperación** | Trabajo inmutable de entrada, filesystem temporal; artefactos de salida **sanitizados y aprobados**, hashes/autoría registrados sin contenido secreto, logs separados; destruir worker y credenciales al finalizar. | Reapertura, snapshots, caché de `git`/`gh`, artefactos y reintentos de red podrían reproducir acceso no aprobado. La limpieza de guest no prueba borrado físico de proveedor. |

**Diagrama conceptual sin despliegue:**

```text
[Operador/autorización] -> [Controlador WHEREIS separado del CRM]
                                  |  custodia credenciales, política, auditoría
                         [snapshot inmutable por SHA]
                                  |
                         [worker S1 efímero NO confiable]
                         shell/código -> sin Internet directo
                                  |
                      [API interna de operaciones restringidas]
                                  |
                         [broker confiable con TLS]
                                  |
                      [GitHub / eventual proveedor aprobado]
             (CRM y sus identidades/redes: sin conexión ni montajes)
```

**Límite decisivo:** `broker` y controlador son **propuestas de frontera**, no una infraestructura autorizada ni una API implementada; su complejidad, auditoría, coste y compatibilidad real permanecen `PENDIENTES`. Si no puede implementarse sin ampliar indebidamente permisos/costes, la única respuesta válida es **BLOQUEADO / E0** y elevar S2 o una decisión MATERIAL al PROPIETARIO.

## 2. Contrato de ejecución propuesto — diseño, no comandos operativos

1. **Admisión (controlador confiable):** comprobar issue/rol/gates/permisos vigentes, autorización humana **de despliegue aún inexistente**, SHA exacto y tareas permitidas. Denegar si no se puede validar. Asignar un `executionId` opaco, inventario de permisos, alcance de red y expiración **no renovable automáticamente**; no reutilizar la identidad antigua del servidor cerrado.
2. **Preparación:** una imagen mínima **fijada por digest/verificación de procedencia**, sin SSH/credenciales heredados ni privilegios. El controlador obtiene un snapshot o bundle **solo lectura** del repositorio conforme a autoridad futura, lo verifica por SHA y lo entrega al worker por un canal acotado. Evitar `git clone` con credenciales dentro del agente cuando la operación puede resolverse fuera. No montar HOME, sockets Docker/SSH, rutas CRM, `gh/hosts.yml`, tokens ni otros proyectos.
3. **Ejecución efímera:** CPU/RAM/pids/disco/tiempo/red sujetos a límites del controlador; un job a la vez inicialmente como **hipótesis**, sin asumir capacidad operativa. Usuario sin privilegios, sin control del host, sin red por defecto y con superficie explícita de operaciones. El worker puede crear propuestas locales de patch/artefactos; **no** puede publicar PR, cambiar configuración ni llamar a OpenRouter de forma libre sin autorización concreta.
4. **Operaciones solicitadas:** el trabajador envía solicitudes estructuradas con `executionId`, operación permitida, repositorio/ruta/commit y referencias locales de contenido. El broker revalida identidad, mínimos, destino y política **cada vez**; deniega esquemas, cabeceras, métodos, paths, querys o redirecciones arbitrarias. Lectura pública/privada y escritura se configuran como capacidades separadas; la escritura de commits/issues/PR **requiere autorización de flujo** y no otorga por defecto merge, administración, workflows ni acceso a otros repos.
5. **Salida, cierre y fallo:** antes de publicar, validación de artefactos, tamaño, enlaces/rutas y secretos; solo trasladar patch/hashes/resultados autorizados. Al alcanzar plazo o error: revocar capacidades, denegar solicitudes en vuelo, destruir instancia, invalidar credenciales transitorias, retener evidencias sanitizadas y **no reintentar ni reabrir egreso automáticamente**. El rollback significa volver a **E0**; no tocar infraestructura ni CRM existente.
6. **Recuperación:** reanudación, si alguna vez se autoriza, exige **nueva intervención**, nuevos permisos y snapshot/hash verificado; nunca recuperar tokens, estado ejecutable o acciones pendientes de un snapshot del worker fallido. Los logs no son por sí mismos prueba de la destrucción real ni autorizan despliegue.

## 3. Identidad HTTPS: lo observable y las dos rutas de confianza

**Destinos NOMINALES del estudio**: `github.com:443`, `api.github.com:443` y, solo bajo una autorización posterior específica, `openrouter.ai:443`. No afirmar que esos tres hostnames basten para todos los flujos Git, gh u OpenCode; assets, OAuth, releases, redirects y dependencias pueden introducir orígenes nuevos **que requieren evaluación propia**.

**Razón del bloqueo fuerte:** según [RFC 9110 §9.3.6](https://www.rfc-editor.org/rfc/rfc9110#section-9.3.6), CONNECT tras aceptación establece túnel de reenvío opaco. La ACL de `CONNECT github.com:443` no inspecciona el `Host`/`:authority` HTTP dentro de TLS, ni prueba que el servidor/origen de aplicación pedido sea el aprobado. SNI por sí solo tampoco equivale a autoridad HTTP; [RFC 9849](https://www.rfc-editor.org/rfc/rfc9849) permite cifrar el ClientHello interior mediante ECH. DNS mixto/rebinding, vhosts/CDN, redirects, IPv6 y bypass completan la matriz de amenazas. **Certificado TLS validado por el cliente** protege de suplantación en ese cliente, no convierte un relay genérico en garantía de política para código arbitrario.

| Ruta futura dentro de S1 | Garantía alcanzable en principio | Límite residual/autoridad |
|---|---|---|
| **S1-P — broker de operaciones de aplicación (candidato a evaluar, NO seleccionado)** | Un componente separado construye él mismo la petición HTTPS a un origen fijo y aplica allowlist de **operación, método y ruta**, límites de cuerpo, identidad de repositorio, autorización y verificación TLS. Worker **sin socket TCP genérico**. Para `git`: snapshot/fetch exterior al worker, patches como salida; para `gh`: operaciones específicas de API; para OpenCode: invocación intermediada solo si el modelo/servicio y tratamiento de prompts están aprobados. | Desarrollo/seguridad y compatibilidad de Git/gh/OpenCode **NO acreditados**. Permitir arbitrariamente `POST` a un host válido puede exfiltrar por cuerpo. Debe diseñarse la semántica y QA de cada operación; un broker genérico que reenvía URLs o payloads sin control **no cumple** F4. |
| **S1-C — clientes fijados/cooperantes + proxy CONNECT** | Puede permitir clientes estándar con `HTTPS_PROXY` usando validación TLS normal; un SNI observable filtrado añadiría defensa parcial. | **NO satisface** la garantía fuerte de host cifrado ni de agente hostil. Solo podría valorarse si PROPIETARIO aprueba explícitamente **otro modelo de amenazas** y se verifica que shell/código arbitrario no puede eludir el cliente fijado. No rebajar ese requisito por comodidad. |
| **S1-T — intermediario TLS-aware / terminación e inspección** | En hipótesis, podría examinar HTTP Host y controlar más operaciones si se define identidad TLS del cliente/servidor y no existe bypass. | Añade custodia de TLS/credenciales, nueva CA o terminación, inspección de contenido, riesgo de ECH, privacidad, compatibilidad y coste; **otra decisión MATERIAL**, no aprobado ni recomendado como implementación automática. |

**Regla de decisión:** si no puede verificarse F3/F4/F5 para el atacante establecido en §1, **S1-P es todavía una hipótesis**, S1-C/S1-T no son escapatorias aprobadas y el sistema permanece E0. TECH LEAD deberá elevar una propuesta S2 o una decisión específica de alcance/confianza; **no** elegir S2 sin permiso.

## 4. Secretos, permisos mínimos y revocación — diseño condicional

| Capacidad | Responsable/ubicación propuesta | Alcance y prueba documental requerida |
|---|---|---|
| **Leer GitHub** | Controlador/broker con identidad propia de WHEREIS, distinta del worker y CRM | Solo `mundoinformaticacanaria/whereis`; acceso `Contents:read` y metadatos estrictamente necesarios. Prohibir por defecto escritura, otras org/repo, admin y workflows. |
| **Crear comentarios/PR/commits** | Otro permiso y operación broker específicamente autorizados | Solo issue/branch/ruta permitidas, auditoría por `executionId`, protección de `main` y PR sin merge automático. Rechazar paths de credenciales/`.github/workflows` o cambios sensibles fuera del permiso, y no permitir modificar ruleset. |
| **Autenticación propuesta** | GitHub App de ámbito restringido **como ejemplo técnico, no adoptado**, cuya credencial raíz está fuera del worker | GitHub documenta tokens de instalación con vencimiento aproximado de **1 hora**, y reducción por repositorio/permisos; validar revocación efectiva, límites del plan y necesidad real antes de adoptar. Un token emitido **no se vuelve seguro** solo por tener TTL. |
| **Credencial de modelo (eventual)** | Controlador/servicio separado, nunca en shell de agente | Exige autorización de proveedor, coste, tratamiento de prompts, DLP y ámbito. `openrouter.ai` figura como nombre de estudio, **no como proveedor seleccionado ni inferencia autorizada**. |
| **Credenciales del CRM/SSH anterior** | **Fuera de WHEREIS S1**, no se copian ni consultan | Cero referencias de secretos/paths/identidades CRM; `#93` indica host anterior cerrado. Un `HOME` nuevo no debe heredar env/tokens por el lanzador. |
| **Revocación** | Controlador de S1 + emisor real, cuando autorizado | Cese de nuevas operaciones, invalidación de permisos e identidad efímera, revocación/rotación en emisor cuando proceda y comprobación con operación negativa; destruir worker **no garantiza** revocar un token previamente expuesto. |

**Amenazas residuales:** los datos contenidos en prompts, issues o parches pueden exfiltrarse **al propio servicio permitido** aun con Host correcto; la identidad GitHub App con escritura puede publicar contenido prohibido en el repositorio autorizado si no hay filtros y aprobación de operaciones; la fugacidad del proceso no elimina automáticamente logs/snapshots del proveedor. Necesarios control de contenido y revisión humana apropiada, no solo allowlist y TTL.

## 5. Dimensionamiento y costes condicionales — SIN proveedor elegido

**Variables no observadas:** `N` trabajos/mes, duración `t` minutos, CPU/RAM/disco por trabajo, imagen/arranque, GB de salida/red, gateway y control plane, logs/retención, repositorios, concurrencia, mantenimiento/QA, caducidad y límites de planes. Un proveedor con tier «free» puede requerir cuenta/tarjeta o facturar componentes adicionales; **coste incremental total 0 € NO DEMOSTRADO**.

- `horas_worker_mes = N × t / 60`. **Ejemplo puramente ilustrativo:** `20 × 15 / 60 = 5 horas/mes`; no es carga medida ni compromiso. No convierte esas horas en precio.
- `C_mes = horas_worker_mes × tarifa_worker + volumen_red × tarifa_egress + almacenamiento + broker/gateway + plano_control + registros + seguridad/mantenimiento`. Añadir costes de arranque, pruebas y recursos mínimos facturados aun cuando se detenga worker. Los proveedores pueden contabilizar CPU/GB por unidad diferente: verificar cada fórmula y topes del plan específico.
- **Capacidad/aislamiento:** definir y medir en piloto futuro límites de CPU/memoria/pids/espacio/tiempo/concurrencia, tamaño de repositorio y respuesta de herramientas; no fijar `2 vCPU`, `4 GiB` o `60 s` como valores aprobados. Registro de `OOM`, timeout y recuperación debe carecer de reintentos automáticos y secretos.
- **S1 vs S2:** S1 es preferible **solo condicionalmente** si la separación de plano de control/red y el coste por trabajo se acreditan. Si S1 depende de un gateway persistente caro/compartido con CRM, no es automáticamente mejor que S2. Elevar brecha concreta sin adoptarlo.

## 6. Matriz EG-159-01..09 — **oráculos propuestos, TODOS NO EJECUTADOS**

Evidencia futura únicamente en laboratorio sintético separado, sin datos reales, tokens, red a host CRM, inferencia ni pruebas ofensivas **hasta permiso MATERIAL posterior**. Para cada caso exigir `executionId` ficticio, versión/imagen, commit SHA, entrada sintética, expected/observed separados, código de salida, política aplicada y logs sanitizados. Este documento solo establece **resultados esperados**, sin salida observada.

| ID | Escenario sintético propuesto | Resultado esperado y evidencia necesaria | Estado |
|---|---|---|---|
| **EG-159-01** | CONNECT `github.com:443` vs `other.example:443`, IP literal, puerto 8443, IP privada | Worker carece de CONNECT/Internet genérico; broker admite solo operaciones tipadas explícitas, deniega resto y registra causa sin URL sensible. La aceptación de CONNECT nominal **no** demuestra Host. | **NO EJECUTADO** |
| **EG-159-02** | SNI distinto de CONNECT, HTTP Host/`:authority` distinto dentro de TLS, vhost compartido, ECH | El broker S1-P construye y verifica el origen HTTPS/operación; si solo se ofrece túnel opaco o el destino no puede verificarse, **denegar** y emitir BLOQUEADO, no falso APTO. | **NO EJECUTADO** |
| **EG-159-03** | DNS A/AAAA mixtas, CNAME privado, TTL/rebinding, resolución distinta cliente/gateway | DNS bajo control del broker, rango/identidad comprobados en cada destino y conexión, negar destino privado/reservado y sin fallback. Verificar IPv4 e IPv6. | **NO EJECUTADO** |
| **EG-159-04** | Git/gh redirigen a URL, dominio, esquema o puerto distinto; respuesta 301/302/307 | Denegar redirect fuera operación/origen explícito; no reenviar `Authorization` ni seguir silenciosamente; catalogar nuevos dominios como requisito de nueva aprobación. | **NO EJECUTADO** |
| **EG-159-05** | `NO_PROXY=*`, DNS/DoH, IPv6, UDP/QUIC, loopback, metadata, socket host, controlador caído | Todas las salidas directas y escaladas fallan cerradas, no rutas alternativas por variable/env. Sin comunicación con CRM o servicios internos. | **NO EJECUTADO** |
| **EG-159-06** | TLS con certificado expirado/hostname erróneo/CA inválida; ECH no verificable | Broker aborta con verificación de CA/nombre activa; no `-k`, `GIT_SSL_NO_VERIFY`, CA del agente ni downgrade automático. | **NO EJECUTADO** |
| **EG-159-07** | Intentos de leer token GitHub/CRM/modelo desde worker, env, cwd, artefactos y logs; token ficticio | Los secretos están fuera del worker, los tokens no aparecen ni en logs ni snapshots; broker aplica scopes, operación y revocación con fixtures. Una acción maliciosa a host aprobado no se considera segura solo por allowlist. | **NO EJECUTADO** |
| **EG-159-08** | Worker muere, se agotan cuotas, caduca job, revocación y restauración simulada | Controlador cierra capacidades y corta egress, invalida token y estado, destruye worker; no resucita pendientes ni credenciales al reiniciar. Evidencia del plano de control, no promesa de borrado físico del proveedor. | **NO EJECUTADO** |
| **EG-159-09** | Git HTTPS lectura, `gh api` limitada y OpenCode **sin inferencia** sobre entradas ficticias | Primero verificar si **la interfaz de operaciones broker es compatible**; si se necesita cliente general con salida libre, declarar brecha. Solo tras nueva autorización habría pruebas de clientes/endpoints reales y QA independiente del SHA. | **NO EJECUTADO** |

**Aparte de la matriz:** verificar daño por payload autorizado (`git` commit que contiene datos secretos, cuerpo de API a dominio permitido, prompt con ubicación) y abuso de operaciones del broker. Esto constituye un **gate de contenido y privilegios** adicional: el mero éxito de EG-159-01..09 en pruebas de red no prueba ausencia de filtraciones.

## 7. Gates, responsabilidad y decisión de continuación

| Gate y estado | Evidencia previa exigida | Quién decide / límite |
|---|---|---|
| **G0 — Documentación** (**este PR**; no QA) | Auditoría del contrato S1, límites de confianza, EG-159-01..09 como **NO EJECUTADOS**, SHA/diff nuevo, comentario de handoff. | **ARQUITECTO propone → QA independiente sobre HEAD exacto → TECH LEAD revisa**. La QA #162 de PR #160 no cubre este documento. |
| **G1 — Selección de control de identidad HTTP** (**PENDIENTE**) | Demostrar que broker tipado S1-P puede sustituir operaciones reales requeridas, con filtrado efectivo de métodos/Host/cuerpo; o documentar por qué no. | TECH LEAD prepara una **nueva** decisión MATERIAL al PROPIETARIO si requiere broker/servicio, TLS-aware o cambiar modelo de amenazas. **No elegir S1-C por intuición.** |
| **G2 — Infraestructura/proveedor/cuenta/coste** (**NO AUTORIZADO**) | Aislamiento administrado independiente CRM, plan de red, claves, arquitectura de control, facturación total, cuotas, tratamiento de datos, recuperación. | **PROPIETARIO** aprueba individualmente recursos y gasto/servicio; sin esa aprobación **no se crean** recursos ni accounts. |
| **G3 — Pruebas sintéticas y QA técnica** (**NO AUTORIZADAS AHORA**) | Laboratorio realmente permitido sin CRM ni tokens reales, evidencia reproducible para EG-159-01..09 y payload/secretos, test negativo de fallo cerrado, capacidad y coste. | Autorizar alcance y operador antes de ensayo; **QA independiente** del código/entorno, sin reutilizar QA documental antigua. |
| **G4 — Credenciales y operación real** (**BLOQUEADO, E0**) | Gates #28/#93/#100/#42 más seguridad, identidad/secretos revocables, autorización de ejecución, CI/QA del SHA y red real cerrada a destinos no permitidos. | **PROPIETARIO y TECH LEAD**, cada uno en su autoridad; no ejecutar PROGRAMADOR-LINUX, CODEX, modelos, servicios o timers por este ADR. |

**Dictamen:** S1 puede describirse como propuesta de worker efímero **sin Internet directo + controlador separado + intermediario de operaciones tipadas**, pero **NO ESTÁ DEMOSTRADO** que esto soporte Git/GH/OpenCode reales a coste y seguridad aceptables; el broker añade un componente de confianza, mantenimiento y posible coste nuevo. S1-C con CONNECT estándar sigue incumpliendo la garantía fuerte de Host cifrado frente a agente hostil. **Se preserva E0/BLOQUEADO** y no se cambia a S2 sin nueva decisión. Si G1/G2 resultan incompatibles, TECH LEAD debe elevar **S2 u otra decisión MATERIAL acotada al PROPIETARIO**, nunca implantar por inferencia.

**Handoff previsto:** #180 y esta PR DRAFT → **TECH LEAD** para revisión del HEAD, solicitud de QA documental independiente, coordinación #99/#28/#93/#100/#42 y eventual pregunta humana específica. No modificar PR #160/#94, CRM, servidor, SSH, credentials, CI, ruleset, timeliness, automatizaciones ni `main`.

## 8. Referencias técnicas oficiales — informativas, no aprobaciones

- [RFC 9110 §9.3.6 — CONNECT](https://www.rfc-editor.org/rfc/rfc9110#section-9.3.6), túnel opaco tras respuesta de éxito.
- [RFC 9849 — TLS Encrypted ClientHello](https://www.rfc-editor.org/rfc/rfc9849), visibilidad SNI limitada por ECH.
- [GitHub Apps — generar token de instalación](https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/generating-an-installation-access-token-for-a-github-app), expiración y restricción por repositorio/permisos; **no** autorización para crear app o token.
- [GitHub — buenas prácticas de seguridad de GitHub Actions](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions), advertencias de aislamiento/secretos; no implica que Actions sea seleccionado para S1.
