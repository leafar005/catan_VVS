# Informe de Práctica · Validación y Verificación de Software (VVS)

Medición local del 1 de diciembre de 2026 con OpenJDK 21.0.8, Maven 3.9.11 y macOS aarch64. El código de producción corresponde al commit [`1581144`](https://github.com/leafar005/catan_VVS/commit/1581144149781f051f2c01fadee64d4807bcbe1c). Los resultados corresponden a las pruebas y la configuración incluidas en esta entrega.

## 1. Pruebas

`mvn clean test` terminó con **658 casos registrados, 625 ejecutados, 0 fallos, 0 errores y 33 omitidos**. Los casos parametrizados y repetidos aportan una entrada por invocación. En jqwik, cada propiedad aporta una entrada y el log registra aparte sus intentos, modo de generación y semilla.

| Familia | Registrados | Ejecutados | Omitidos |
|---|---:|---:|---:|
| Unidad, `board`, `game` y `runner` | 570 | 544 | 26 |
| Integración funcional | 71 | 65 | 6 |
| ArchUnit | 11 | 10 | 1 |
| JETM | 6 | 6 | 0 |
| **Total** | **658** | **625** | **33** |

### Unidad funcional

- Un archivo por clase de `board`, `game` y `runner` que contiene lógica probada. `CityTest`, `SettlementTest` y `RoadTest` comprueban su comportamiento específico, y `StructureTest` usa una instancia mínima de la clase abstracta para la asignación de dueño, ubicación y tipo. `TileTest`, `DevCardTest` y los tres tests de ubicaciones comprueban sus constructores y accesores. `DeckTest` comprueba la composición sin depender del orden y agota la baraja en los límites 24–26.
- `GameTest` reúne los anteriores `GameUnitTest` y `GamePurchaseTest`. El primero tenía 14 métodos `@Test` en la base. Se emplea Mockito para delegación a `Board`, cambios del ladrón y consultas a `Deck`. Las compras comprueban cada recurso, los contadores iniciales de dos piezas, los límites exactos 4/5 poblados, 14/15 carreteras y 3/4 ciudades. Los casos de victoria cubren 9, 10 y 11 puntos, empate y la posición del ganador tras el barajado.
- `BoardTest` separa las dimensiones de las matrices, tipo, propietario e indicador del ladrón. En `placeStructure` comprueba la exclusión por distancia incluso con el vecino ocupado en las filas 0 y 6. `GameRunnerTest` comprueba avance, retroceso, límites del acceso por índice y estado del ganador. La preparación por reflexión guarda y restaura el estado estático de `runner.GameRunner`.
- El análisis del árbol sintáctico contó **432 métodos JUnit/jqwik, cada uno con una aserción o verificación Mockito**. El log de jqwik registró 16 propiedades, 13 en modo `RANDOMIZED`. Los generadores comprueban multiplicidad y conservación de recursos, cantidades en ambos jugadores, coordenadas y composición de barajas independientes. También se mantienen casos finitos exhaustivos.

### Integración funcional

| Suite | Registrados | Escenarios |
|---|---:|---|
| `PlayerBoardIntegrationTest` | 40 | Colocación, producción, ciudad, ladrón, compras, 9/10 PV, empate y reproductores del ganador en posición 0 y del arranque sin lanzador |
| `GameDeckIntegrationTest` | 8 | Compra con coste exacto, cobro con baraja vacía, entrega de la GUI y nombres de subtipos comprobados con cartas reales |
| `TradeIntegrationTest` | 16 | Puertos obtenidos por colocación real, ratios 2:1, 3:1 y 4:1, y comercio bilateral con fondos suficientes e insuficientes. El reproductor de 4:1 con puerto genérico está en [#47](https://github.com/leafar005/catan_VVS/issues/47) |
| `GamePlayerFlowIntegrationTest` | 7 | Descarte con 7, 8 y 9 cartas y monopolio en partidas de tres y cuatro jugadores |

La suite de integración de la base tenía 35 casos. Los colaboradores de integración son instancias reales. La prueba activa que reproduce la secuencia de entrega de la interfaz llama a `draw()` y `addDevCard()` de forma explícita. El reproductor de [#16](https://github.com/leafar005/catan_VVS/issues/16) omite esas llamadas y comprueba la entrega desde el contrato de compra.

### Arquitectura

ArchUnit ejecutó diez reglas de capas, dependencias directas, visibilidad, jerarquía y convención `*Test`. `ImportOption.OnlyIncludeTests` limita la regla de nomenclatura a clases compiladas de pruebas. `support` contiene las dos utilidades de preparación y medición. La regla directa `gameShouldNotDependOnGui` pasa con `GameRunner` en `runner`. Las dependencias indirectas siguen siendo observables mediante la regla de ciclos.

Al activar la regla `slices().matching("(*)..").should().beFreeOfCycles()` en una copia temporal se produjo un único fallo entre las diez reglas de `ArchitectureTest`. ArchUnit mostró cinco recorridos. Tres son ciclos directos (`board ↔ game`, `game ↔ runner` y `gui ↔ runner`) y dos combinan paquetes a través de `runner` y `gui`. La incidencia de ciclos incluye la reproducción. [#44](https://github.com/leafar005/catan_VVS/issues/44)

## 2. Resultados de las herramientas

| Comando | Resultado | Evidencia |
|---|---|---|
| `mvn clean test` | Éxito. 658 casos, 0 fallos y 33 omitidos | `target/surefire-reports/` y `target/site/jacoco/` |
| `mvn pitest:mutationCoverage` | Éxito. Resumen y estados en la sección PIT | `target/pit-reports/index.html` y `target/pit-reports/mutations.xml` |
| `mvn spotbugs:check` | Código de salida 1 por 31 avisos reportados | `target/spotbugsXml.xml` |
| `mvn checkstyle:check` | Código de salida 1 por 1.097 infracciones | `target/checkstyle-result.xml` |

### JaCoCo 0.8.13

El numerador es lo cubierto. Un guion indica que la clase carece de ramas en bytecode.

| Clase | Instrucciones | Ramas | Líneas | Métodos |
|---|---:|---:|---:|---:|
| `board.Board` | 2.282/3.750 (60,9 %) | 285/460 (62,0 %) | 240/402 (59,7 %) | 20/24 (83,3 %) |
| `board.City` | 20/20 | — | 6/6 | 2/2 |
| `board.Deck` | 120/120 | 8/8 | 18/18 | 3/3 |
| `board.DevCard` | 24/24 | — | 10/10 | 4/4 |
| `board.EdgeLocation` | 11/11 | — | 4/4 | 2/2 |
| `board.Location` | 15/15 | — | 6/6 | 3/3 |
| `board.Road` | 45/45 | 2/2 | 16/16 | 7/7 |
| `board.Settlement` | 25/25 | — | 6/6 | 2/2 |
| `board.Structure` | 31/31 | 2/2 | 12/12 | 7/7 |
| `board.Tile` | 77/77 | — | 24/24 | 10/10 |
| `board.VertexLocation` | 11/11 | — | 4/4 | 2/2 |
| `game.Game` | 919/954 (96,3 %) | 113/118 (95,8 %) | 183/190 (96,3 %) | 19/19 |
| `game.Player` | 608/608 | 73/74 (98,6 %) | 133/133 | 33/33 |
| `runner.GameRunner` | 59/108 (54,6 %) | — | 16/24 (66,7 %) | 9/11 (81,8 %) |
| `runner.GameRunner$1` | 0/13 (0,0 %) | — | 0/4 (0,0 %) | 0/2 (0,0 %) |
| **Total** | **4.247/5.812 (73,1 %)** | **483/664 (72,7 %)** | **678/858 (79,0 %)** | **123/131 (93,9 %)** |

**Justificación de los bloques parciales**

- `Board` acumula **162 líneas ausentes** en `findLongestRoad` (44), `findAdjacentRoads` (57), `findAdjacentRoadsDFS` (32) y `roadConnectsToOther` (29). El caso vacío y los fallos iniciales tienen reproductores aislados. Ejecutarlos fuera de la suite verde evita incorporar como comportamiento esperado las excepciones de [#17](https://github.com/leafar005/catan_VVS/issues/17) y [#18](https://github.com/leafar005/catan_VVS/issues/18), que impiden ejercitar el recorrido completo. Las otras 240 líneas sí se cubren. Quedan diez ramas de `checkPort`, entre ellas orientaciones que fallan la comprobación de vecinos antes de llegar al método, como `(5,6,0)`, y un salto del `switch` del constructor para filas fuera de 1–5. Los 18 vértices de puerto se ejercitan por la API pública.
- La rama de salida de la espiral de `Board` depende de que el desierto caiga en la última casilla. La revisión cubrió 285 ramas de `Board` al observar esa salida. La medición previa cubrió 284. El SUT de ambas ejecuciones es el mismo y las muestras son independientes. El desglose es una lectura de `jacoco.csv` y `jacoco.xml` de la ejecución final.
- Las 35 instrucciones de bytecode, siete líneas y cinco ramas pendientes de `Game` están en `halfCards`. `input = 0` fuerza la variante de madera. Los casos 1–4 y la salida implícita de `switch` quedan sin ejecutar mediante la API. La suite activa alcanza los 19 métodos. Se registró una incidencia para el descarte de un recurso inexistente y otra para el descarte impar. [#26](https://github.com/leafar005/catan_VVS/issues/26) · [#27](https://github.com/leafar005/catan_VVS/issues/27)
- En `Player` queda sin ejecutar en la suite verde la rama que ignora un tipo de recurso desconocido. Su reproductor se ejecuta por separado. [#37](https://github.com/leafar005/catan_VVS/issues/37)
- En `GameRunner` se ejecutan los ocho métodos de estado y el inicializador estático. Quedan el constructor implícito, sin uso para una clase con API estática, y `main` con su `Runnable` anónimo, que crea la ventana Swing en el hilo de eventos.
- JaCoCo y CheckStyle concentran el alcance en el código de producción `board`, `game` y `runner`. `gui` contiene el flujo de Swing y requiere una estrategia de UI. `lib` contiene código de layout de Oracle. PIT usa las mismas tres áreas como objetivos de mutación. SpotBugs mantiene un alcance de bytecode de producción más amplio porque puede inspeccionar Swing y layout sin levantar la interfaz.

### PIT 1.15.3

La medición de PIT de la entrega analizó 14 clases de `board`, `game` y `runner`. La revisión de incidencias añade dos reproductores desactivados a esa suite. Sus pruebas candidatas se seleccionan por `board.*Test`, `game.*Test`, `integration.*Test` y `runner.*Test`. El resumen registra 4.722 invocaciones de pruebas contra mutantes. El XML conserva los estados y los tests que causaron cada eliminación.

| Archivo | Mutantes | `KILLED` | `TIMED_OUT` | `MEMORY_ERROR` | `SURVIVED` | `NO_COVERAGE` |
|---|---:|---:|---:|---:|---:|---:|
| `Board.java` | 472 | 291 | 0 | 0 | 4 | 177 |
| `City.java` | 4 | 4 | 0 | 0 | 0 | 0 |
| `Deck.java` | 11 | 10 | 0 | 0 | 1 | 0 |
| `DevCard.java` | 2 | 2 | 0 | 0 | 0 | 0 |
| `EdgeLocation.java` | 1 | 1 | 0 | 0 | 0 | 0 |
| `Location.java` | 2 | 2 | 0 | 0 | 0 | 0 |
| `Road.java` | 6 | 6 | 0 | 0 | 0 | 0 |
| `Settlement.java` | 4 | 3 | 0 | 0 | 1 | 0 |
| `Structure.java` | 4 | 4 | 0 | 0 | 0 | 0 |
| `Tile.java` | 5 | 5 | 0 | 0 | 0 | 0 |
| `VertexLocation.java` | 1 | 1 | 0 | 0 | 0 | 0 |
| `Game.java` | 195 | 176 | 5 | 3 | 3 | 8 |
| `Player.java` | 89 | 87 | 0 | 0 | 2 | 0 |
| `GameRunner.java` | 13 | 12 | 0 | 0 | 0 | 1 |
| **Total** | **809** | **604** | **5** | **3** | **11** | **186** |

PIT cuenta los cinco tiempos agotados y los tres errores de memoria entre los **612 detectados**. La puntuación global es **612/809 (75,6 %, redondeada al 76 % por PIT)**. `Test Strength` se calcula sobre los 623 mutantes cubiertos y da **612/623 (98,2 %)**. En `Game.java` son **184/195 (94,4 %)** de mutación global y **184/187 (98,4 %)** de Test Strength, frente a los 28 supervivientes y 76,7 % de Test Strength de la base.

Los cinco `TIMED_OUT` y los tres `MEMORY_ERROR` aparecen en procesos que ejecutan mutantes de `Game`. Cuatro tiempos agotados corresponden a cambios que pueden impedir que progrese el descarte de `halfCards`. En cuatro bucles de `takeCard`, negar las condiciones puede provocar inserciones indefinidas en la lista de recursos, con un tiempo agotado y tres errores de memoria en esta ejecución. La suite base de PIT completó sus comprobaciones antes de generar estos resultados.

Las dos mutaciones de frontera de `Board.placeStructure` en 279 y 297 están `KILLED` por los vecinos ocupados de las filas 6 y 0. En `Game` se eliminaron las fronteras de constructor y compras, las variantes de dados de la línea 87 y el retorno cero de la línea 90. Los tres descuentos de `buyDevCard` están comprobados de forma independiente. Los ocho mutantes sin cobertura de `Game` están en las cuatro ramas de descarte inaccesibles. El mutante sin cobertura de `GameRunner` pertenece al arranque.

**Interpretación de los 11 supervivientes**

- **Cinco equivalentes en el dominio observado.** `Settlement.java:17` puede omitir `setType(0)` porque el campo `int` de `Structure` ya comienza en cero. En `Board.java:51` la fila extra entra al `switch` sin ejecutar ningún caso y vuelve a asignar la misma referencia al ladrón. En `Board.java:101`, la frontera inclusiva compara un índice par con un límite impar. El mutante aritmético del mismo sitio permite una vuelta adicional, que termina en la comprobación de los 18 números asignados antes de acceder al array. En `Game.java:67` el mutante puede sustituir el segundo candidato por otro de igual puntuación. La única observación posterior de ese candidato es su puntuación.
- **Cuatro mutantes de barajado.** Sobreviven las supresiones de `Collections.shuffle` de `Board.java:46`, `Deck.java:32`, `Game.java:36` y `Game.java:144`. Los oráculos verifican composición, validez, transferencia y posiciones controladas. La diferencia residual es la distribución del orden o de la selección entre ejecuciones.
- **Dos ligados a un defecto existente.** Los cambios de signo en `Player.java:214` y `216` alteran los puntos al perder u obtener Gran Ejército. Los oráculos correctos de ambos cambios de estado están desactivados hasta que el SUT aplique dos puntos. Las pruebas activas comprueban el indicador y los casos sin transición. [#34](https://github.com/leafar005/catan_VVS/issues/34)

### SpotBugs 4.8.2

El informe XML registró **0 High y 31 Medium**. La distribución es 7 en `board`, 6 en `game`, 3 en `runner`, 13 en `gui` y 2 en `lib`. El núcleo y el lanzador suman 16 de 31. Los hallazgos de representación mutable incluyen 11 `EI_EXPOSE_REP`, 7 `EI_EXPOSE_REP2` y tres avisos de exposición estática.

- `EI_EXPOSE_REP` en `Player.getPorts` se reprodujo al activar un puerto mediante el array devuelto. Este defecto no requiere una partida. Las demás exposiciones de objetos compartidos se deben valorar según los contratos de sus llamadores.
- `SF_SWITCH_NO_DEFAULT` apunta al `switch` de `Game.halfCards`. El defecto ejecutable es el selector fijado a cero, que puede producir madera negativa. Un `default` por sí solo no cambia esa rama.
- `RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE` en `GraphPaperLayout.java:221` señala que `Hashtable.get(c)` sucede antes de comprobar `c != null`. El uso habitual de `Container.getComponent(i)` con índices válidos entrega un componente. Se registró como hallazgo estático sobre la comprobación defensiva del layout.
- La corrección histórica de [#1](https://github.com/leafar005/catan_VVS/issues/1) cambió comparaciones a `str.equals(...)` en `b0b7d42`. Con una mano poblada y un subtipo no nulo, los casos `hasCard(null)` y `removeCard(null)` ahora fallan con NPE. Cada método tiene su propia incidencia y reproductor. [#35](https://github.com/leafar005/catan_VVS/issues/35) · [#36](https://github.com/leafar005/catan_VVS/issues/36)

### CheckStyle 9.3

`sun_checks.xml` registró **1.097 infracciones** en `src/`. `Board` aporta 542, `Game` 191, `Player` 122, `GameRunner` 50 y las demás clases de `board` 192. Los grupos más frecuentes fueron `LineLength` (248), `JavadocStyle` (123), `MagicNumber` (115), `FinalParameters` (113) y `RegexpSingleline` (101).

Se conserva el alcance de producción de la medición base para comparar el mismo conjunto de fuentes. `includeTestSourceDirectory` sigue desactivado. ArchUnit verifica la convención de nombres de las suites y el análisis sintáctico verificó el número de aserciones. CheckStyle reportó tres `TodoComment` en `Game` (181, 273 y 478). El TODO de `findLongestRoad` en `Board.java:495` carece de dos puntos y no figura entre esos tres resultados. El TODO del comercio y los límites sin nombre de las tres compras de piezas se siguen por separado. [#42](https://github.com/leafar005/catan_VVS/issues/42) · [#43](https://github.com/leafar005/catan_VVS/issues/43)

## 3. Requisitos no funcionales · JETM

Cada requisito usa 100 invocaciones de calentamiento sin contar y 300 muestras registradas. El promedio y máximo provienen de `Aggregate`, obtenido con `EtmMonitor.render`. Los datos para las operaciones que modifican el tablero se preparan fuera de la ventana medida. Todos los umbrales son presupuestos de regresión de latencia local en memoria. Una trama de 60 Hz da unos 16,7 ms como referencia para las acciones de turno y los límites reservan tiempo para el resto del trabajo de interfaz. La creación del tablero tiene un presupuesto más amplio porque se ejecuta al iniciar una partida.

| RNF | Escenario medido | Umbral sobre la media | Media JETM | Máximo observado | Justificación |
|---|---|---:|---:|---:|---|
| 01 | Crear tablero, barajar losetas, asignar números y reservar estructuras | < 50 ms | 0,021037 ms | 2,072416 ms | Arranque de partida con asignaciones de memoria |
| 02 | Repartir recursos en una tirada productiva con dos poblados | < 5 ms | 0,002791 ms | 0,005916 ms | Operación frecuente de turno que recorre casillas y vértices |
| 03 | Colocar un poblado con carretera propia adyacente | < 5 ms | 0,001534 ms | 0,020917 ms | Presupuesto para una decisión local de conectividad y distancia |
| 04 | Colocar una carretera conectada a un poblado propio | < 5 ms | 0,000911 ms | 0,035250 ms | Presupuesto para validar conexión y registrar propiedad |
| 05 | Tirar dados, comprar carretera, colocarla y evaluar `over()` en una partida real de tres jugadores | < 10 ms | 0,002891 ms | 0,047750 ms | Presupuesto acumulado para varias operaciones de dominio en el turno |
| 06 | Cambiar dos ladrillos por mineral mediante un puerto real 2:1 | < 5 ms | 0,005364 ms | 0,048959 ms | Presupuesto para validar y aplicar una transacción de comercio |

`BoardPerformanceTest` cubre RNF-01 a RNF-04. `GameIntegrationPerformanceTest` cubre RNF-05 y RNF-06. RNF-05 usa jugadores nuevos para cada muestra y evita alcanzar el límite de carreteras durante la medición. El máximo se registra como contexto y el criterio de aceptación es la media. Estas pruebas miden memoria local y el coste de las operaciones concretas, con 300 muestras en esta máquina.

## 4. Incidencias y reproducción

### Incidencias con número en GitHub

| Issue | Estado consultado | Discrepancia y reproducción |
|---|---|---|
| [#1](https://github.com/leafar005/catan_VVS/issues/1) | Cerrada | Comparaciones de recursos y cartas corregidas en `b0b7d42`. Los dos casos nulos posteriores se registran por separado. |
| [#2](https://github.com/leafar005/catan_VVS/issues/2) | Cerrada | La dependencia directa de `game` hacia `gui` desapareció tras mover `GameRunner` a `runner`. La regla activa la controla. |
| [#11](https://github.com/leafar005/catan_VVS/issues/11) | Abierta | `Board.placeCity` conserva la instancia `Settlement`. `BoardTest#city_structureBecomesCityInstance`. |
| [#12](https://github.com/leafar005/catan_VVS/issues/12) | Abierta | El constructor de `Game` falla si `GameRunner.players` está vacío. `PlayerBoardIntegrationTest#constructor_runsWithoutInitializingRunner`. |
| [#13](https://github.com/leafar005/catan_VVS/issues/13) | Abierta | `winningPlayer` devuelve `null` con un ganador único en la posición 0. `PlayerBoardIntegrationTest.GameOverAndWinnerTests#winningPlayer_findsWinnerAtFirstIndexAfterShuffle`. |
| [#14](https://github.com/leafar005/catan_VVS/issues/14) | Cerrada como no planificada | Diagnóstico corregido. El TODO y los números mágicos se siguen en [#42](https://github.com/leafar005/catan_VVS/issues/42) y [#43](https://github.com/leafar005/catan_VVS/issues/43). |
| [#15](https://github.com/leafar005/catan_VVS/issues/15) | Reabierta | Dos instancias `new Location(2, 2)` no se comparan por valor. `LocationTest.EqualityTests#equals_comparesTwoDistinctInstancesByCoordinates`. |
| [#16](https://github.com/leafar005/catan_VVS/issues/16) | Reabierta | El pago en `Game` no entrega la carta. `SideBar` sí completa la secuencia. `GameDeckIntegrationTest#buyDevCard_deliversOneCardWithoutAnyGuiCall`. |
| [#17](https://github.com/leafar005/catan_VVS/issues/17) | Abierta | `findLongestRoad` accede a `get(size())`. `BoardTest#longest_singleRoadOrientation0_isOne`. |
| [#18](https://github.com/leafar005/catan_VVS/issues/18) | Abierta | `findAdjacentRoads` consulta orientación 0 fija. `BoardTest#longest_singleRoadOrientation1_isOne`. |
| [#19](https://github.com/leafar005/catan_VVS/issues/19) | Abierta | Un jugador sin carreteras obtiene longitud 1. `BoardTest#longest_noRoads_isZero`. |
| [#20](https://github.com/leafar005/catan_VVS/issues/20) | Abierta | `distributeResources(0)` lanza NPE al consultar el tipo de una casilla de mar. `BoardTest#distribute_roll0_doesNotThrow`. |
| [#21](https://github.com/leafar005/catan_VVS/issues/21) | Abierta | `placeStructureNoRoad` permite un poblado en un vértice rodeado de mar. `BoardTest#noRoad_seaVertex_returnsFalse`. |
| [#22](https://github.com/leafar005/catan_VVS/issues/22) | Abierta | Se puede mover el ladrón al mar por `Board` y por `Game`. `BoardTest#moveRobber_seaTile_returnsFalse` y `GameTest#moveRobber_rejectsSeaTile`. [Comentario con la reproducción](https://github.com/leafar005/catan_VVS/issues/22#issuecomment-7322963134). |
| [#23](https://github.com/leafar005/catan_VVS/issues/23) | Abierta | `placeRoad` atraviesa un poblado rival. `BoardTest#road_cannotPassThroughRivalSettlement`. |

Las incidencias históricas de PIT y JETM incluyen el enlace al cambio de pruebas y el alcance de su verificación. El mutante equivalente de `Settlement` queda aclarado en [#6](https://github.com/leafar005/catan_VVS/issues/6). [#7](https://github.com/leafar005/catan_VVS/issues/7) · [#8](https://github.com/leafar005/catan_VVS/issues/8) · [#9](https://github.com/leafar005/catan_VVS/issues/9)

### Incidencias publicadas desde la auditoría

Se abrieron 22 incidencias, que incluyen 18 discrepancias funcionales con reproductor, un hallazgo sobre ciclos de dependencias, un hallazgo estático del layout y dos tareas de estilo. El registro conserva las técnicas y los pasos de reproducción. [Registro de incidencias](ISSUES_PARA_ABRIR.md)

| Issue | Hallazgo |
|---|---|
| [#25](https://github.com/leafar005/catan_VVS/issues/25) | Game.buyDevCard cobra tres recursos cuando la baraja está vacía |
| [#26](https://github.com/leafar005/catan_VVS/issues/26) | Game.halfCards descarta madera aunque la mano no contenga madera |
| [#27](https://github.com/leafar005/catan_VVS/issues/27) | Game.halfCards descarta cinco cartas de una mano de nueve |
| [#28](https://github.com/leafar005/catan_VVS/issues/28) | Game.placeCity lanza NullPointerException en un vértice vacío |
| [#29](https://github.com/leafar005/catan_VVS/issues/29) | Game.buyCity deja al jugador con un número negativo de poblados |
| [#30](https://github.com/leafar005/catan_VVS/issues/30) | Game.npcTrade devuelve éxito con una oferta vacía |
| [#31](https://github.com/leafar005/catan_VVS/issues/31) | Game.npcTrade descuenta cuatro ladrillos y falla si el recurso solicitado es inválido |
| [#32](https://github.com/leafar005/catan_VVS/issues/32) | Game.npcTrade lanza NullPointerException con un recurso desconocido en la oferta |
| [#33](https://github.com/leafar005/catan_VVS/issues/33) | Road.setOwner añade una carretera a la lista de un jugador al que rechaza como dueño |
| [#34](https://github.com/leafar005/catan_VVS/issues/34) | Player.setHasLargestArmy aplica una bonificación de un PV donde corresponden dos |
| [#35](https://github.com/leafar005/catan_VVS/issues/35) | Player.hasCard(null) lanza NullPointerException con la mano poblada |
| [#36](https://github.com/leafar005/catan_VVS/issues/36) | Player.removeCard(null) lanza NullPointerException con la mano poblada |
| [#37](https://github.com/leafar005/catan_VVS/issues/37) | Player.hasResources considera disponible un recurso desconocido |
| [#38](https://github.com/leafar005/catan_VVS/issues/38) | GameRunner.prevPlayer usa el índice -1 al retroceder desde el primer jugador |
| [#39](https://github.com/leafar005/catan_VVS/issues/39) | GameRunner.nextPlayer intenta acceder al cuarto jugador en una partida de tres |
| [#40](https://github.com/leafar005/catan_VVS/issues/40) | Player.getPorts permite activar un puerto desde el array devuelto |
| [#41](https://github.com/leafar005/catan_VVS/issues/41) | GraphPaperLayout.getLargestCellSize comprueba el componente nulo después de consultar la tabla |
| [#42](https://github.com/leafar005/catan_VVS/issues/42) | Actualizar el TODO de validación de ratios en Game.npcTrade |
| [#43](https://github.com/leafar005/catan_VVS/issues/43) | Dar nombre a los límites de piezas en las compras de Game |
| [#44](https://github.com/leafar005/catan_VVS/issues/44) | Eliminar ciclos entre paquetes de producción para poder activar la regla de ArchUnit |
| [#46](https://github.com/leafar005/catan_VVS/issues/46) | Game.placeCity acepta mejorar una ciudad que ya existe |
| [#47](https://github.com/leafar005/catan_VVS/issues/47) | Game.npcTrade rechaza el intercambio 4:1 al tener un puerto 3:1 |

Se ejecutaron los **32 métodos con `@Disabled` uno por uno**, desactivando `DisabledCondition` y seleccionando un único método por invocación en una copia de pruebas. En cada ejecución Surefire registró un caso y el fallo o error descrito. El `@ArchIgnore` de ciclos se levantó por separado y falló solo esa regla. La suite normal conserva las 33 omisiones.

Para repetir un reproductor de una clase anidada sin cambiar el código se puede usar el selector de Surefire. Tras la comprobación, `mvn clean test` regenera la evidencia de la suite verde.

```sh
mvn '-Dtest=PlayerBoardIntegrationTest$GameOverAndWinnerTests#winningPlayer_findsWinnerAtFirstIndexAfterShuffle' \
    '-Djunit.jupiter.conditions.deactivate=org.junit.*DisabledCondition' test
```
