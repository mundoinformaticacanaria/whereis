# Whereis

## QA vigente — decisión expresa 22/12/2026

**[Enmienda de QA único](docs/decisiones/G-02-codex-local-wsl-retirada-servidor.md):** una label/rol QA; Chat/Work para documentación/requisitos/evidencia existente, CODEX WSL local para compilación y pruebas benignas/validación técnica, con sesión y copia distintas del programador y sin participación como autor. SUPERSEDED la restricción posterior que reserva toda QA de código CODEX solo al chat; se mantiene prohibida la autorrevisión. PROPIETARIO conserva aceptación funcional en dispositivos reales. Solo Dot invoca ante handoff único inequívoco; sin recurrencias separadas ni duplicados, modelo económico bajo y sin ampliar permisos. Checkout QA separado/CLI presentes no prueban SDK, sandbox ni ejecución. E0 y gates intactos; sin GCP, código, CI, infraestructura o merge por esta decisión.


## Estado vigente del medio — 22/12/2026

**[Decisión expresa: CODEX local WSL y retirada del servidor](docs/decisiones/G-02-codex-local-wsl-retirada-servidor.md).** CODEX en Ubuntu WSL local dedicado, separado de CRM y fuera de OneDrive, es la vía prevista **solo en preparación**. Google Cloud y el servidor anterior quedan retirados como vías operativas WHEREIS; **PROGRAMADOR-LINUX no disponible ni asignable**. No reabrir SSH ni activar/migrar su runner. Se conserva historia, identidades y evidencias; las referencias anteriores a utilizar ese servidor quedan SUPERSEDED. Las menciones posteriores a selección, arranque o disponibilidad del ejecutor remoto se leen como historia; esta decisión prevalece sobre ellas para el medio vigente. Un clon limpio y CLI presentes no acreditan sandbox, permisos Git dentro de CODEX, toolchain Android, red/dependencias, QA ni permiso para código. Mantener gates #28/#24/#41/#42 y E0; sin cambios de infraestructura/CI, implementación, proveedor, gasto o merge. Siguiente TECH LEAD en #28/#93 para verificar el medio y bootstrap #186.


Proyecto Android para compartir y consultar ubicaciones de dispositivos autorizados. **Fase actual: definición funcional, seguridad y arquitectura; desarrollo del producto todavía no autorizado.**

GitHub es la fuente de verdad: [repositorio](https://github.com/mundoinformaticacanaria/whereis). Las issues completas (incluidos comentarios) y documentos vigentes de `main` prevalecen sobre chats, notas locales y ejemplos.

## Primeros pasos para cualquier agente

1. Lee [AGENTS.md](AGENTS.md), [estado del proyecto](docs/estado-proyecto.md) y [criterios de desarrollo](docs/criterios-desarrollo.md).
2. Lee el [playbook de orquestación](docs/orquestacion/README.md) y [G-02](docs/decisiones/G-02-orquestacion-qwen-codex-chatgpt.md).
3. Lee tu documento [contexto de rol](docs/onboarding-roles.md) y todas las issues/PR relacionadas con la tarea.
4. Ejecuta únicamente la siguiente acción autorizada; si faltan permiso, contexto, decisiones, accesos o pruebas, informa `BLOQUEADO` a TECH LEAD.

## Equipo y cola

| Rol (label exacta) | Ejecuta |
|---|---|
| PROPIETARIO | Persona propietaria |
| FUNCIONAL | ChatGPT conversacional |
| TECH LEAD o issue sin label de rol | ChatGPT Tech Lead activo |
| ARQUITECTO | ChatGPT dedicado e independiente de TECH LEAD y de QA de su propio trabajo (decisión #37) |
| PROGRAMADOR | PROGRAMADOR-LINUX o CODEX según campo `Ejecutor autorizado` de la issue |
| QA | Codex o ChatGPT **independiente del autor** |

**No se asignan issues a modelos mediante labels propias.** Cada issue ejecutable tiene una sola label de siguiente rol. En `PROGRAMADOR` se requiere `Ejecutor autorizado: PROGRAMADOR-LINUX` o `Ejecutor autorizado: CODEX`. Sin labels de rol = responsabilidad del Tech Lead.

## Guías listas para entregar

- [PROGRAMADOR-LINUX](docs/orquestacion/programador-linux.md) — ejecutor Linux con modelo configurable
- [Codex Programador / QA independiente cuando proceda](docs/orquestacion/codex.md)
- [Chats ChatGPT Funcional / Tech Lead / Arquitecto dedicado / QA independiente](docs/orquestacion/chatgpt-roles.md)

## Desarrollo y calidad

El circuito técnico es `TECH LEAD → PROGRAMADOR → QA independiente → TECH LEAD`. El Programador no hace merge ni ocupa otra tarea por iniciativa propia. QA debe verificar la PR y el commit exacto y devolver `APTO`, `DEFECTOS` o `BLOQUEADO`. Para código Codex, QA debe ser un chat ChatGPT independiente, no el Codex que programó.

**No desarrollar** antes de aprobar el baseline funcional y arquitectónico del incremento, resolver bloqueos de seguridad/privacidad (incluidos [#24](https://github.com/mundoinformaticacanaria/whereis/issues/24)) y completar los gates necesarios del [bootstrap](docs/bootstrap-proyecto.md).

## Referencias

- [G-01 (histórica)](docs/decisiones/G-01-gobernanza-minima-cinco-roles.md) y [G-02 (orquestación vigente)](docs/decisiones/G-02-orquestacion-qwen-codex-chatgpt.md).
- [Arquitectura](docs/arquitectura.md) — pendiente de baseline aprobado.
- [Decisiones funcionales](docs/decisiones-funcionales/) — revisar issues y PR abiertas antes de asumir integración.
- [Configuración GitHub](docs/configuracion-github.md) — accesos, labels, protecciones, CI y logs se verifican por separado; ningún secreto en el repositorio.
