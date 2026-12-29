# Reglas de backup de Android

El manifiesto conserva `android:allowBackup="false"` y referencia ambos esquemas: `backup_rules.xml` para Android 11/API 30 y anteriores, y `data_extraction_rules.xml` para Android 12/API 31 y posteriores. Cada esquema excluye explícitamente los nueve dominios respaldables documentados por Android. El esquema nuevo repite la cobertura en cloud y `device-transfer`; ninguno contiene inclusiones.

`python3 scripts/check-backup-rules.py` parsea los XML y valida referencias, cobertura y ausencia de permisos o componentes nuevos. También exige el rechazo de cuatro configuraciones sintéticas incompletas o mal formadas. La compilación offline comprueba recursos y manifiesto fusionado.

Fuentes: [Android Auto Backup](https://developer.android.com/identity/data/autobackup), [Android 12: cambios en backup](https://developer.android.com/about/versions/12/behavior-changes-12).

Estas reglas y comprobaciones describen la configuración declarada. No acreditan el comportamiento de cada fabricante, backup/restore real ni cumplimiento jurídico; revisar los dominios si el proyecto añade almacenamiento.
