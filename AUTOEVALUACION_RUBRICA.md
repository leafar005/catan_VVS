# Autoevaluación del equipo · Validación y Verificación de Software

Nos asignamos **95/100** con las incidencias ya publicadas. Aplicamos la escala **0, 5 o 10** por criterio y tomamos como referencia la valoración de **45/100** del commit `1581144`. El máximo defendible es **100/100** si se da la puntuación completa al criterio 9 al valorar el registro de la entrega. [Informe de práctica](INFORME.md)

| Criterio | Valoración inicial | Nuestra valoración | Máximo defendible |
|---|---:|---:|---:|
| 1 · Pruebas unitarias de caja negra | 0 | 10 | 10 |
| 2 · Análisis funcional estático con SpotBugs | 5 | 10 | 10 |
| 3 · Análisis no funcional estático con CheckStyle | 5 | 10 | 10 |
| 4 · Pruebas de integración de caja negra | 0 | 10 | 10 |
| 5 · Arquitectura con ArchUnit | 5 | 10 | 10 |
| 6 · Rendimiento con JETM | 5 | 10 | 10 |
| 7 · Cobertura con JaCoCo | 5 | 10 | 10 |
| 8 · Mutación con PIT | 5 | 10 | 10 |
| 9 · Informe de discrepancias en GitHub | 5 | 5 | 10 |
| 10 · Efectividad de las pruebas | 10 | 10 | 10 |
| **Total** | **45** | **95** | **100** |

## 1. Pruebas unitarias de caja negra · 10/10

Nos damos 10 porque cada clase del dominio tiene su propio archivo de pruebas y añadimos casos para la lógica de estado de `GameRunner`. Comprobamos clases de entradas válidas e inválidas y fronteras exactas como 4/5 poblados, 14/15 carreteras y 9/10 puntos de victoria. Usamos jqwik para generar entradas aleatorias y Mockito para aislar las colaboraciones de `Game` con `Board` y `Deck`. Revisamos 430 métodos JUnit y jqwik, cada uno con una aserción o verificación. [Pruebas unitarias](INFORME.md#unidad-funcional)

## 2. SpotBugs · 10/10

Nos damos 10 por aplicar la herramienta y convertir hallazgos en comprobaciones reproducibles. SpotBugs registró **0 avisos High y 31 Medium**. A partir de `EI_EXPOSE_REP`, demostramos que se puede activar un puerto modificando el array devuelto por `Player.getPorts()`. Revisamos también el `switch` del descarte y la comprobación de nulidad del layout, documentando el efecto observado de cada aviso. [Resultados de SpotBugs](INFORME.md#spotbugs-482)

## 3. CheckStyle · 10/10

Nos damos 10 porque ejecutamos el análisis, documentamos las **1.097 infracciones** en `src/` y publicamos dos tareas concretas derivadas de `TodoComment` y `MagicNumber`. También corregimos el diagnóstico de #14 y la reclasificamos como no planificada. El análisis conserva el alcance de producción de la medición inicial. [Resultados de CheckStyle](INFORME.md#checkstyle-93) · [#42](https://github.com/leafar005/catan_VVS/issues/42) · [#43](https://github.com/leafar005/catan_VVS/issues/43)

## 4. Pruebas de integración de caja negra · 10/10

Nos damos 10 por probar cuatro grupos de colaboraciones reales con entradas variadas. Registramos **70 casos**, de los cuales 65 se ejecutan en la suite habitual. Probamos, entre otros escenarios, el acceso a puertos mediante colocación y los intercambios 2:1, 3:1 y 4:1. También cubrimos el flujo de cartas, el descarte de 7, 8 y 9 cartas y el monopolio en partidas con tres y cuatro jugadores. [Pruebas de integración](INFORME.md#integración-funcional)

## 5. Arquitectura con ArchUnit · 10/10

Nos damos 10 porque las diez reglas activas comprueban aspectos distintos, como dependencias entre capas, visibilidad, jerarquía y convención de nombres. Al activar la regla de ciclos por separado, ArchUnit detectó cinco recorridos, incluidos los tres ciclos directos entre `board` y `game`, `game` y `runner`, y `gui` y `runner`. El defecto estructural queda respaldado por la regla y su reproducción. [Pruebas de arquitectura](INFORME.md#arquitectura)

## 6. Rendimiento con JETM · 10/10

Nos damos 10 porque definimos seis requisitos medibles para operaciones de unidad e integración. Cada prueba realiza 100 iteraciones de calentamiento y registra 300 muestras. Las seis medias obtenidas de JETM cumplieron sus umbrales, incluido el turno con tirada, compra, colocación y comprobación de fin de partida. Los resultados corresponden al entorno y a la carga descritos en el informe. [Resultados RNF-01 a RNF-06](INFORME.md#3-requisitos-no-funcionales--jetm)

## 7. Cobertura con JaCoCo · 10/10

Nos damos 10 por medir la cobertura por clase y justificar los bloques parciales. La medición obtuvo **73,1 % de instrucciones**, **72,7 % de ramas** y **79,0 % de líneas**. `Game` alcanzó **96,3 % de instrucciones**. La justificación incluye los defectos que impiden completar el recorrido de la carretera más larga, el selector fijo de `halfCards` y el alcance del arranque Swing. El 10 depende de que se acepte esa justificación. [Cobertura por clase](INFORME.md#jacoco-0813)

## 8. Mutación con PIT · 10/10

Nos damos 10 porque usamos los supervivientes para mejorar casos concretos, como las dos fronteras de distancia de `Board.placeStructure` y los máximos de piezas de `Game`. PIT informó **76 % de mutación global** y **98 % de Test Strength**. El informe distingue 604 mutantes eliminados por pruebas, cinco tiempos agotados, tres errores de memoria, 11 supervivientes y 186 sin cobertura. Explicamos los supervivientes ligados a equivalencias, barajados y al defecto de Gran Ejército. [Resultados de PIT](INFORME.md#pit-1153)

## 9. Informe de discrepancias en GitHub · 5/10

Conservamos una valoración prudente de 5 por el historial de incidencias que agrupan varios objetivos. Publicamos 20 incidencias con objetivos concretos, referencias y pasos de reproducción. También reclasificamos #14, reabrimos #15 y #16 y añadimos la reproducción adicional a #22. Si se evalúa el registro de esta entrega, la evidencia permite defender 10. [Registro de incidencias](ISSUES_PARA_ABRIR.md)

## 10. Efectividad de las pruebas · 10/10

Nos damos 10 porque los **30 reproductores funcionales** fallaron individualmente como se esperaba y respaldan **28 discrepancias distintas**. Dos defectos tienen dos reproductores cada uno. Entre los fallos confirmados están ignorar a un ganador, cobrar recursos con la baraja vacía y asignar incorrectamente los puntos del Gran Ejército. En la ejecución habitual pasaron los 625 casos activos, con 31 omisiones documentadas. [Incidencias y reproducción](INFORME.md#4-incidencias-y-reproducción)
