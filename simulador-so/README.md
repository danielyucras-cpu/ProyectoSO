# Simulador de SO: planificación de procesos y memoria

Proyecto en **Java 17+** con **Swing** (sin librerías externas).
Simula procesos con PCB, planificación (FCFS, SJF, Round Robin con prioridades),
paginación por demanda con reemplazo (FIFO, LRU), E/S e interrupciones.

## Compilar y ejecutar

```bash
# desde la carpeta del proyecto
javac -encoding UTF-8 -d out $(find src -name "*.java")     # Linux / Mac / Git Bash
java -cp out Main
```

En Windows (CMD/PowerShell):

```bat
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
java -cp out Main
```

Prueba de cálculos (sin interfaz):

```bash
java -cp out pruebas.PruebaCalculos
```

## Estructura y responsables

| Paquete | Qué contiene | Integrante |
|---|---|---|
| `modelo/` | Proceso, PCB, EstadoProceso, Frame, Pagina, TablaPaginas, Interrupcion, OperacionES, Configuracion | 1 (los de memoria e interrupciones: 2 y 3) |
| `procesos/` | GestorProcesos (incluye largo plazo), ColaListos | 1 |
| `procesos/` | Planificador, FCFS, SJF, RoundRobinPrioridad, Dispatcher, GestorInterrupciones | 2 |
| `memoria/` | MemoriaRAM, GestorMemoria, GestorPaginacion, FirstFit, ReemplazoPaginas, FIFO, LRU | 3 |
| `interfaz/` | VentanaPrincipal, PanelIngreso, PanelConfiguracion, PanelSimulacion, PanelProcesos, PanelPCB, PanelMemoria, PanelLineaTiempo, PanelInterrupciones | 4 |
| `util/` | Colores | 4 |
| `simulacion/` | MotorSimulacion (reloj lógico y orden de cada tick) | 5 |
| `estadisticas/` | Estadisticas (espera, retorno, respuesta, contadores) | 1 / 5 |
| `pruebas/` | PruebaCalculos | 5 |

## Reglas del juego (para no pisarnos)

1. **No cambiar las firmas** de métodos públicos sin avisar al grupo.
2. Cada quien trabaja en su rama (`integranteN-tema`) y toca solo sus archivos.
3. `git pull` antes de empezar; commits pequeños; pull request a `main` con revisión de otro integrante.
4. Si le piden código a una IA: pasarle las clases de `modelo/` como contexto y decirle que no cambie las firmas.
5. Antes de subir: compilar y correr `PruebaCalculos`.

## Decisiones de diseño

- **1 tick = 1 unidad de tiempo.** El cambio de contexto no consume tiempo.
- **Prioridad:** menor número = mayor prioridad.
- **Largo plazo:** un proceso pasa de NUEVO a LISTO si ya llegó, hay cupo (grado de multiprogramación) y cabe en la RAM.
- **Memoria:** paginación por demanda; cada tick de CPU referencia una página (60% la misma, 30% la siguiente, 10% salto aleatorio, con semilla fija).
- **Fallo de página:** el proceso se bloquea N ticks (configurable; 0 = sin penalización).
- **E/S:** se define como "al ejecutar X unidades de CPU, hacer lectura/escritura de duración D".
- **Quantum en vivo:** se puede cambiar durante la simulación; aplica desde el siguiente despacho.

## Ideas para ampliar

- SJF expropiativo (SRTF).
- Guardar/cargar procesos desde un archivo.
- Exportar estadísticas a CSV.
- Tests con JUnit.
