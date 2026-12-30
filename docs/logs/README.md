> **Propuesta material30/12/2026, NO ACTIVADA:** la autorización de registros independientes y su transición están en [protocolo-registros-independientes.md](protocolo-registros-independientes.md). Tras validación independiente y conciliación explícita sustituiría las futuras escrituras compartidas por actos nuevos. El texto anterior de esta PR conserva el régimen de retención autorizado; no autoriza reintentar operaciones rechazadas ni activar el nuevo procedimiento. APTO de SHA anterior no heredable.

# Política de heartbeat por rol — decisión material #38 (25/10/2026)

**Fuente:** [decisión expresa del PROPIETARIO en #38](https://github.com/mundoinformaticacanaria/whereis/issues/38#issuecomment-6395402627). La política documental solo entra en vigor como contrato canónico al integrar la PR correspondiente en `main`; la existencia de la política **no demuestra** que rama, logs o mecanismos de coordinación estén implantados. La [decisión material expresa del PROPIETARIO de 29/12/2026, 09:32:13 Atlantic/Canary](https://github.com/mundoinformaticacanaria/whereis/issues/38#issuecomment-8181080878) autoriza la transición operativa de retención descrita aquí desde su registro: no exige esperar a esta integración para conservar el historial de nuevas escrituras, ni autoriza el merge documental.

## Alcance y almacenamiento

- Heartbeat = **observabilidad y coordinación por issue**, no autorización de trabajo ni exclusión mutua atómica.
- Rama separada: `ops/logs`; fichero por rol/ejecutor realmente activo: `docs/logs/<rol>.log` (por ejemplo `docs/logs/tech-lead.log`). No crear índice global adicional por issue.
- Cada intervención **sobre una issue** registra `INICIO` y `FIN` asociados al mismo ID único de intervención, con número de issue, rol y resultado breve. Conservar **todo el historial disponible por fichero, append-only**; las **100 entradas más recientes son únicamente la ventana de consulta operativa**, no un límite de almacenamiento. No fabricar entradas, reescribir historia ni registrar secretos/datos personales. No reconstruir entradas ya recortadas ni normalizar u ordenar físicamente el legado.
- **Existencia verificada en GitHub:** rama `ops/logs` y ficheros `docs/logs/tech-lead.log`, `qa.log`, `funcional.log` y `arquitecto.log` creados y leídos, según evidencias de #38. **PENDIENTES:** permisos/segregación operativa, concurrencia real, retención, validación integral e integración de esta política en `main`. TECH LEAD coordina sin escribir documentos canónicos directamente en `main`.

## Formato normativo

```text
YYYY-MM-DDTHH:mm:ssZ [Atlantic/Canary YYYY-MM-DDTHH:mm:ss±HH:MM] ROL #<issue> intervencion=<id-unico> INICIO
YYYY-MM-DDTHH:mm:ssZ [Atlantic/Canary YYYY-MM-DDTHH:mm:ss±HH:MM] ROL #<issue> intervencion=<mismo-id> FIN <resultado-breve|NINGUNA|BLOQUEADO>
```

- **UTC** es la referencia temporal; la hora local **Atlantic/Canary** aparece entre corchetes, con zona IANA explícita y offset correcto de invierno/verano. Ambas horas tienen precisión de segundos y corresponden al mismo instante.
- `<id-unico>` identifica inequívocamente la intervención; no reutilizarlo para otra ejecución, incluso del mismo rol/issue.
- Un `FIN` tardío solo cierra el `INICIO` con su **mismo** ID; no cierra otro ciclo. Indicar resultado real y no declarar éxito si una escritura falla.
- Una visita que aborde varias issues usa intervenciones diferenciadas por issue; no inventar un número de issue para un trabajo inexistente.

## Labels de rol y triage

Las labels de rol son `PROPIETARIO`, `FUNCIONAL`, `TECH LEAD`, `ARQUITECTO`, `PROGRAMADOR`, `QA`.

- **Una label de rol** = siguiente responsable único.
- **Cero labels de rol** = responsabilidad de TECH LEAD.
- **Dos o más labels de rol** = error de enrutamiento: **solo TECH LEAD** puede inspeccionar/abordar la issue para resolverlo y dejar un único responsable; otros roles **no** ejecutan trabajo sustantivo hasta la corrección. No inferir autorización de ninguna de las labels en conflicto.

## Coordinación por issue y concurrencia

1. Antes de abordar una issue, leer **el log del rol responsable** en `ops/logs` y localizar la última intervención de **esa issue**. No usar logs de otro rol ni un índice global duplicado.
2. Si hay `INICIO` sin `FIN` del mismo ID y su antigüedad es **menor de 30 minutos** desde el instante UTC de `INICIO`, no solapar trabajo sobre esa issue.
3. Si existe `FIN` emparejado, se puede iniciar una nueva intervención **inmediatamente**, incluso antes de 30 minutos.
4. A los **30 minutos exactos o más** desde `INICIO` sin `FIN`, se considera bloqueada la intervención anterior a efectos de coordinación y se puede retomar con **nuevo** ID, sin `FIN` retroactivo.
5. Procurar intervenciones cohesionadas y acotadas de **menos de 30 minutos**, sin fragmentación artificial; sobrepasar la ventana no renueva exclusividad.
6. Esta comprobación no constituye lock atómico: antes de cualquier mutación verificar de nuevo las precondiciones de la superficie y el HEAD/sha correspondiente; evitar escrituras inseguras ante concurrencia no resuelta.

## Escritura append-only, fallos y automatización

- Antes de escribir, leer el contenido íntegro y SHA vivos; esa lectura técnica permite construir y verificar el CAS y no amplía la ventana rutinaria de consulta. Mantener exactamente todos los bytes originales como prefijo y añadir solo una línea nueva al final con INICIO/FIN real y su ID. No usar recortes de pantalla, resúmenes o copias históricas como contenido de reemplazo.
- Verificar igualdad byte a byte del prefijo, longitud y sufijo esperado; conservar codificación y saltos originales. Si falta newline final, la lectura está truncada o el medio no permite verificar íntegramente bytes y SHA, detenerse sin reparar ni normalizar el fichero. No reutilizar payloads rechazados.
- Enviar una sola escritura con SHA fresco (CAS), sin escrituras paralelas del mismo log. Ante conflicto, detener esa escritura, releer íntegramente y reevaluar concurrencia; nunca sobrescribir con el contenido anterior. Tras éxito, leer por el commit inmutable devuelto y comprobar todo el contenido/prefijo antes de iniciar trabajo sustantivo. FIN usa el mismo procedimiento y solo se registra cuando realmente termina la intervención.
- Para consultar el legado que ya tenga distinto orden físico, construir una vista de las 100 entradas temporalmente más recientes por UTC sin reordenar ni modificar el archivo. Las incidencias de formato siguen siendo evidencia; si impiden determinar ausencia de solape, detenerse y comunicarlo. El tamaño creciente que impida lectura/CAS íntegros es un bloqueo, no permiso para truncar o cambiar de almacenamiento.

- Usar control optimista de versión/SHA para escribir en el fichero de log; ante conflicto releer el contenido más reciente y reintentar conciliando sin borrar entradas ajenas. No hacer escrituras paralelas sobre el mismo fichero.
- Si la lectura/escritura/API/permisos fallan o el estado es incierto, **no fabricar heartbeat** ni declarar persistencia. Informar el fallo cuando sea posible. No realizar mutaciones inseguras sobre la misma superficie sin verificación suficiente; otras inspecciones o tareas seguras pueden continuar.
- **La automatización horaria TECH LEAD de ChatGPT nunca se desactiva, pausa, elimina ni reprograma por fallos de GitHub, logs, ausencia de tareas o bloqueos.** Solo una petición nueva y directa del PROPIETARIO puede autorizar cambiarla.
- Esta automatización de ChatGPT **no es** el timer Linux de PROGRAMADOR: los timers Linux siguen desactivados hasta autorización independiente. Ninguna regla de heartbeat autoriza PROGRAMADOR, código real, servidores, CRM, gasto, proveedores ni baseline.

## Validación parcial y pruebas pendientes

**Ejecutado y documentado en #38 (25/10/2026):** conversión UTC/Atlantic/Canary en los cambios de hora de marzo y octubre de 2026; umbral sintético **29:59** bloquea y **30:00** permite reanudar; GitHub rechazó escritura con blob SHA obsoleto (HTTP 409), sin sobrescribir entradas. La existencia de `ops/logs` y de cuatro ficheros de roles activos se comprobó mediante lectura GitHub. Estas evidencias **no demuestran** coordinación concurrente real.

**Pendiente antes de declarar operatividad:** FIN inmediato y FIN tardío asociados a su intervención; dos labels de rol; dos instancias reales del mismo rol en una issue; escrituras simultáneas con conciliación, conservación append-only y consulta operativa de 100 entradas, fallo de API/permisos y QA independiente del HEAD. **Incidencia histórica observada:** algunas entradas FIN de 25/10/2026 muestran formato Canary malformado (`+NaN:00`); conservarlas como evidencia, no corregirlas retroactivamente y validar formato en las siguientes escrituras. Registrar resultados sanitizados en #38/#28, sin atribuir pruebas no ejecutadas.
