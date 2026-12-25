# #42 — consulta de rechazo histórico para decisión separada

- Fecha: 2026-12-09, UTC / Atlantic/Canary +00:00.
- MATERIAL / PROPUESTA documental; autor lógico TECH LEAD. No autoriza ejecución administrativa, nuevos permisos ni merge.
- Base comprobada: `main@3212773e2dba2246358cf9e7b8d4d2294ba27707`.

## Resultado acotado de esta prueba

Se leyeron #42 y sus 28 comentarios, #167 y su comentario, PR #91 y su diff completo, y QA #92.
No se localizó en esas superficies evidencia verificable de una operación rechazada por la protección de main.
La búsqueda adicional de issues por `repo:mundoinformaticacanaria/whereis "GH013"` devolvió cero resultados;
no demuestra ausencia de rechazos fuera del expediente o del índice de búsqueda.

GET de rama y ruleset #26574343 confirmó configuración: main protegida, ruleset active solo para main,
sin bypass declarado, PR/deletion/non_fast_forward, resolución de conversaciones, 0 aprobaciones nativas
y sin required checks. Esto no acredita enforcement negativo ni revisión independiente efectiva.

GET realmente intentado:
`/repos/mundoinformaticacanaria/whereis/rulesets/rule-suites?ref=refs%2Fheads%2Fmain&rule_suite_result=fail&per_page=100`
devolvió HTTP 403 `Resource not accessible by integration`. No se obtuvieron suites.
No se reintentó con otra identidad ni se ampliaron permisos. Ese 403 corresponde a lectura API,
no a una operación sobre main rechazada por sus reglas. La consulta omitió time_period y por ello
no cubría todo el histórico: no presentar este intento como auditoría histórica completa.

## Único paso nuevo propuesto

Decidir separadamente si un operador designado, con acceso de lectura de reglas YA existente,
debe consultar el historial de evaluaciones de GitHub. No repetir la decisión de proteger main
ni el protocolo general de PR #91. No crear token, cuenta, rama de ensayo o regla para esta consulta.

1. Registrar operador/rol, instante UTC, intervalo y permisos existentes; no publicar credenciales.
2. GET `/repos/mundoinformaticacanaria/whereis/rulesets/rule-suites?ref=refs%2Fheads%2Fmain&time_period=month&rule_suite_result=fail&evaluate_status=active&per_page=100&page=1`.
   Seguir paginación hasta agotarla y registrar sus límites. Un mes no cubre toda la historia.
3. Para cada candidato, GET `/repos/mundoinformaticacanaria/whereis/rulesets/rule-suites/{id}`.
   Conservar URL/ID, ref, fecha, before/after SHA y evaluación pertinente sanitizada.
4. Aceptar únicamente evidencia atribuible a main y a una regla activa, con resultado global fail
   y evaluación fallida identificable. Un evaluate-only, pass o bypass no es rechazo acreditado.
   No extender un rechazo de PR a force-push, borrado, bypass o conversaciones.
5. Si está vacío, inaccesible o fuera del intervalo, registrar NO ACREDITADO con ese alcance.
   Si el detalle no distingue rechazo real de evaluación, mantener NO ACREDITADO.
   Nunca generar un evento mediante push, borrado, merge o prueba artificial.
6. Devolver evidencia a TECH LEAD y revisión independiente antes de cambiar conclusiones de #42.
   Si faltan permisos existentes, detener esta vía; esta propuesta no solicita ampliarlos.

Efecto esperado: lecturas únicamente. Recuperación: ninguna mutación que revertir; ante error, parar
y conservar respuesta sanitizada. Sigue prohibida toda operación que pudiera cambiar main.

## Evidencia y revisión

- [Entrega GET-only #167](https://github.com/mundoinformaticacanaria/whereis/issues/167#issuecomment-7155177501): configuración, enforcement NO ACREDITADO.
- [PR #91](https://github.com/mundoinformaticacanaria/whereis/pull/91), HEAD `15c7c638b878943e57aec7e6a614df266e556afd`, sigue DRAFT.
- [QA #92](https://github.com/mundoinformaticacanaria/whereis/pull/91#issuecomment-6737715012): APTO DOCUMENTAL solo de ese HEAD; no cubre este nuevo documento.
- [GitHub REST: rule suites](https://docs.github.com/en/rest/repos/rule-suites): GET de lista/detalle, filtros y permiso Administration read o Rulesets read.
- Pendiente: QA independiente de este nuevo SHA y decisión separada sobre operador/consulta. No se acredita CI, rechazo real ni gate cerrado.
