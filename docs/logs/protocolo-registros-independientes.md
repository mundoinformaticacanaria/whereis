# Protocolo propuesto de registros independientes por acto — #38

## Estado y autoridad
Decisión material de Xerach30/12/2026 12:07:37 Canary: [autorización8220368705](https://github.com/mundoinformaticacanaria/whereis/issues/38#issuecomment-8220368705), respuesta a8193729882. **Preparación autorizada; NO ACTIVADO, sin merge autorizado.** Sustituye como propuesta la escritura futura de logs compartidos; no habilita otro método para publicar una operación rechazada.

El APTO previo de PR#190 cubre29406f2, no este protocolo. Hasta validar independientemente y registrar transición explícita, no crear eventos ni reintentar escrituras históricas rechazadas. Logs existentes no se editan, renombran, migran, truncan, normalizan ni copian a nuevos archivos.

## Corte verificable propuesto
Snapshot leído en ops/logs commit **f0a6cfc64ae2ca9c857536f0229a078f8ee67093**:
| Rol | Blob legado | Entradas |
|---|---|---:|
| tech-lead | `cdd4736afc811feddbe968e513458468b768078d` | 138 |
| qa | `21c4e7a145ae54e0fbda82e18a06e3391b2d1edf` | 107 |
| programador | `1b8ce81efc2f88595b9d2441cb26f699be898c98` | 27 |
| arquitecto | `f136806a121412a9eae078001bb2f52ea6d384f0` | 76 |
| funcional | `8e4be1247c63d94e489dea89d5dbe5e983094c0e` | 32 |

Cada path legado es docs/logs/<rol>.log en ese commit. Es un corte documental fijado, **no congelación operativa ya aplicada**. Antes de activar, comparar cada vivo con su corte. Divergencia implica STOP/reconciliación explícita y nuevo corte verificable revisado; no ignorar sufijos ni reconstruirlos. La actividad TL de preparación posterior a este snapshot debe incluirse en ese cotejo final. No habilitar consulta que pierda actos posteriores al snapshot.

## Formato y creación futura
Únicas rutas nuevas propuestas en ops/logs:
`docs/logs/events/<rol>/<id-intervencion>/<id-acto>.json`.
Un fichero por acto INICIO, FIN, CORRECCION o TRANSICION; IDs únicos seguros para ruta, sin datos personales. Comprobar inexistencia y duplicados antes de crear por API normal create_file, sin operación de actualización ni borrado. Colisión, rechazo o estado incierto ⇒ STOP, consultar resultado antes de cualquier siguiente acción; no otra ruta/ID como workaround.

JSON UTF-8 mínimo: version=1; timestamp_utc; timestamp_canary; issue; role; intervention_id; act_id; type; result factual; evidence (URLs/SHA mínimos); references para corrección/transición. INICIO y FIN son ficheros diferentes con mismo intervention_id. Hora actual UTC/Atlantic/Canary con T, segundos, offset correcto e igualdad de instantes, validación completa previa. No secretos, rutas privadas, coordenadas o identificadores de dispositivos.

Corrección: nuevo acto referenciando el anterior, nunca modificarlo. Cada rol registra únicamente su propia actividad. Inmutabilidad contractual: **no WORM, lock ni enforcement demostrados**. No cambiar permisos para fingir esas garantías. Tras creación, verificar contenido/SHA por commit inmutable antes de trabajo sustantivo; FIN solo cuando termina de verdad.

## Vista y concurrencia
Unión lógica del legado en commits de corte efectivos y eventos nuevos, sin copiar historia a un índice mutable. Identidad de origen (blob/línea o path de evento) evita duplicados; ordenar vista por UTC e ID determinista sin reordenar archivos. Conservar todos los registros; últimas100 solo para consulta habitual. Buscar además todos los actos del ID/issue activo aunque estén fuera de ventana. Formato histórico inválido conserva evidencia; ambigüedad de coordinación ⇒ STOP.

Mantener label única de rol y30min: INICIO sin cierre menor30min bloquea solape; FIN real emparejado permite siguiente ciclo; vencimiento no fabrica FIN. IDs únicos evitan sobreescritura, **no dos INICIO simultáneos**. Releer estado/labels/eventos antes de crear y trabajar; duplicidad o concurrencia detectada ⇒ detener y conciliar por TL, sin índice compartido ni resolver por mera etiqueta.

## Transición explícita pendiente
1. QA documental independiente revisa protocolo, corte y conservación; no ejecuta QA#191 ni eventos piloto como sustituto del dictamen.
2. TL concilia dictamen y estado vivo, fija/revalida cortes finales por rol con commit/blob y deja registro explícito del inicio del nuevo régimen y responsabilidades. Ninguna activación por existencia de esta PR; merge también requiere autorización separada.
3. Solo tras validación y conciliación, cada rol podrá crear su primer acto real con revisión normal. Si la creación se deniega, STOP; no volver a logs compartidos ni usar API alternativa.
4. Legados quedan solo lectura por contrato desde corte efectivo. No eliminar archivos ni reconstruir entradas recortadas antiguas.

## Caso QA#191 — no cierre retrospectivo
Legado QA snapshot21c4e7a145ae54e0fbda82e18a06e3391b2d1edf,107entradas, INICIO29/12 17:03:51Z, id qa-20261229T170351Z-186-pr191, **sin FIN**. [APTO técnico](https://github.com/mundoinformaticacanaria/whereis/pull/191#issuecomment-8193427034) existe; cierre operativo NO ACREDITADO por rechazo de update_file. No reintentar FIN, otra ruta para ese FIN, ni actuar en nombre de QA.

Después de validación independiente y transición autorizada, **QA** podrá proponer un acto TRANSICION con hora actual que referencie ID/legado/dictamen/rechazo y declare “actuación detenida, cierre operativo no acreditado”; no FIN ni fecha de terminación inventada, no nueva evaluación técnica. TL concilia esa evidencia antes de nuevo trabajo sustantivo #186. No iniciar nuevo trabajo por el mero transcurso30min; no borrar el pendiente histórico. Si la anotación se rechaza, STOP y devolución, no otro intento encubierto.

## Límites
No activar eventos ahora, código producto, permisos, infraestructura, CI artificial, merge, E0, datos, pruebas de dispositivo o repetición QA técnica. Reducir consumo mediante una decisión consolidada y actos pequeños, sin prometer aprobación automática de cada creación.
