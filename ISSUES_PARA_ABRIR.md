# Registro de incidencias en GitHub

Las incidencias se refieren al SUT del commit [`1581144`](https://github.com/leafar005/catan_VVS/commit/1581144149781f051f2c01fadee64d4807bcbe1c). Los reproductores están incluidos en las pruebas de esta entrega. Los números de este registro coinciden con los motivos de `@Disabled` y `@ArchIgnore` en la suite. Para ejecutar un reproductor de JUnit sin editar el archivo, usar su selector de clase y método entre comillas, por ejemplo

```sh
mvn '-Dtest=PlayerBoardIntegrationTest#constructor_runsWithoutInitializingRunner' \
    '-Djunit.jupiter.conditions.deactivate=org.junit.*DisabledCondition' test
```

## Incidencias existentes actualizadas

### #15 · Reabierta

**Título** · `Location.equals` compara por identidad ubicaciones con las mismas coordenadas

**Etiqueta** · `bug`

**Cuerpo**

Detectado con una prueba de equivalencia de valores contra `1581144`, en `board.Location.equals(Object)`, heredado de `Object`.

Para reproducirlo, crear por separado `new Location(2, 2)` y `new Location(2, 2)` y comparar con `equals`. Se espera `true` porque representan la misma casilla. Se obtiene `false`. `Game.moveRobber` usa esta comparación para rechazar un movimiento a la casilla actual. El test anterior reutilizaba la misma instancia y por eso pasaba aun con el defecto.

Test asociado · `LocationTest.EqualityTests#equals_comparesTwoDistinctInstancesByCoordinates`. [Issue #15](https://github.com/leafar005/catan_VVS/issues/15)

### #16 · Reabierta

**Título** · `Game.buyDevCard` deja la entrega de la carta en manos de la interfaz

**Etiqueta** · `bug`

**Cuerpo**

Detectado por integración entre `Game`, `Deck` y `Player` en `1581144`. El método afectado es `game.Game.buyDevCard(Player)`, líneas 428–443.

Dar al jugador una unidad de mineral, lana y grano, dejar cartas en la baraja y llamar únicamente a `buyDevCard`. Se espera que una compra con código `0` deje una carta adicional en la mano. Se obtiene código `0`, se descuentan los recursos y la mano sigue vacía. La aplicación Swing completa la entrega en `gui.SideBar`, líneas 497–498, al extraer la carta y llamar a `Player.addDevCard`. Centralizar la compra requiere ajustar ese manejador para que la entrega ocurra una sola vez. La prueba anterior solo verificaba `Deck.isEmpty()`.

Test asociado · `GameDeckIntegrationTest#buyDevCard_deliversOneCardWithoutAnyGuiCall`. [Issue #16](https://github.com/leafar005/catan_VVS/issues/16)

### #14 · Reclasificada como deuda de estilo

Se corrigió el diagnóstico y la incidencia quedó cerrada como `not planned` con la etiqueta `documentation`. El seguimiento de estilo está en [#42](https://github.com/leafar005/catan_VVS/issues/42) y [#43](https://github.com/leafar005/catan_VVS/issues/43).

**Título** · Actualizar el diagnóstico de CheckStyle de `board`, `game` y `runner`

**Cuerpo**

Ejecutar `mvn checkstyle:check` sobre `1581144` con `sun_checks.xml`. El análisis reproduce 1.097 infracciones en código de producción. `Board.java` aporta 542, `Game.java` 191, `Player.java` 122, `GameRunner.java` 50 y las demás clases de `board` 192. El XML queda en `target/checkstyle-result.xml`.

La descripción original indicaba 3.298 infracciones e incluía `gui`, `lib` y el formato de los tests. El POM excluye `gui` y `lib` desde `041da6c`, y el análisis ejecutado abarca solo `src/`. El objetivo de esta issue es corregir el diagnóstico histórico. Evidencia asociada · informe XML de CheckStyle. [Issue #14](https://github.com/leafar005/catan_VVS/issues/14)

### #22 · Comentario de reproducción publicado

**Título de la issue** · `Board.moveRobber` permite mover el ladrón a una casilla de mar

**Etiqueta** · `bug`

**Comentario** · [Ver en GitHub](https://github.com/leafar005/catan_VVS/issues/22#issuecomment-7322963134)

La misma violación se reproduce vía `game.Game.moveRobber(Player, Location)` en `1581144`. Con una partida válida, invocar el método con `new Location(0, 0)`. Se espera `false` y conservar el ladrón en tierra. Se obtiene `true` y el indicador del ladrón pasa a la casilla de mar. Reproductor adicional · `GameTest.DiceAndRobberTests#moveRobber_rejectsSeaTile`. [Issue #22](https://github.com/leafar005/catan_VVS/issues/22)

## Defectos funcionales publicados

### `baraja-vacia`

**Issue** · [#25](https://github.com/leafar005/catan_VVS/issues/25)

**Título** · `Game.buyDevCard` cobra tres recursos cuando la baraja está vacía

**Etiqueta** · `bug`

**Cuerpo**

Detectado por prueba de frontera de la disponibilidad de cartas en `1581144`. El método afectado es `game.Game.buyDevCard(Player)`, líneas 435–441.

Extraer 25 cartas de la baraja real. Dar al comprador cinco unidades de cada recurso y llamar a `buyDevCard`. Se espera el código `2` y conservar las 25 unidades. Se obtiene el código `2` con 22 unidades, al descontar mineral, lana y grano antes de consultar la baraja.

Test asociado · `GameDeckIntegrationTest#buyDevCard_emptyDeckPreservesTotalResources`.

### `descarte-tipo`

**Issue** · [#26](https://github.com/leafar005/catan_VVS/issues/26)

**Título** · `Game.halfCards` descarta madera aunque la mano no contenga madera

**Etiqueta** · `bug`

**Cuerpo**

Detectado por partición de manos y revisión de `input = 0` en `1581144` (`TodoComment` de CheckStyle y `SF_SWITCH_NO_DEFAULT` de SpotBugs). El método afectado es `game.Game.halfCards()`, líneas 180–205.

Dar a un jugador ocho ladrillos y cero madera. Invocar `halfCards()`. Se espera que descarte cuatro recursos disponibles y siga teniendo cero madera. Se observa madera en `-4` y los ocho ladrillos intactos. El selector fijado a cero hace que se ejecute siempre la rama de madera. Añadir solo un `default` dejaría activo ese selector fijo.

Test asociado · `GameTest.ResourceFlowTests#halfCards_doesNotDiscardUnavailableLumber`. [Reglamento oficial de CATAN](https://www.catan.com/sites/default/files/2021-07/catan-25th-rules_eng-200313.pdf#page=5)

### `descarte-impar`

**Issue** · [#27](https://github.com/leafar005/catan_VVS/issues/27)

**Título** · `Game.halfCards` descarta cinco cartas de una mano de nueve

**Etiqueta** · `bug`

**Cuerpo**

Detectado con la frontera impar 9 en la integración `Game`–`Player` sobre `1581144`. El método afectado es `game.Game.halfCards()`, línea 189.

Dar nueve cartas de madera a un jugador y ejecutar `halfCards()`. Se espera descartar cuatro y conservar cinco. Se descartan cinco y se conservan cuatro. La división entera está aplicada al número de cartas que quedan en la mano.

Test asociado · `GamePlayerFlowIntegrationTest#halfCards_nineCardsKeepsFive`. [Reglamento oficial de CATAN](https://www.catan.com/sites/default/files/2021-07/catan-25th-rules_eng-200313.pdf#page=5)

### `ciudad-vertice-vacio`

**Issue** · [#28](https://github.com/leafar005/catan_VVS/issues/28)

**Título** · `Game.placeCity` lanza `NullPointerException` en un vértice vacío

**Etiqueta** · `bug`

**Cuerpo**

Detectado con la partición de vértices sin dueño sobre `1581144`. El método afectado es `game.Game.placeCity(Player, VertexLocation)`, líneas 475–478.

Crear una partida y llamar a `placeCity` con un jugador y el vértice vacío `(2, 2, 0)`. Se espera `false` según el contrato booleano de colocación. Se lanza `NullPointerException` al llamar a `equals` sobre el propietario nulo.

Test asociado · `GameTest.PlacementTests#placeCity_rejectsUnownedVertex`.

### `ciudad-sin-poblados`

**Issue** · [#29](https://github.com/leafar005/catan_VVS/issues/29)

**Título** · `Game.buyCity` deja al jugador con un número negativo de poblados

**Etiqueta** · `bug`

**Cuerpo**

Detectado por frontera de cero poblados en `1581144`. El método afectado es `game.Game.buyCity(Player)`, líneas 402–419.

Partir de dos poblados iniciales, convertirlos en dos ciudades con `Player.upCity()`, dar dos granos y tres minerales y llamar a `buyCity`. Se espera que el jugador conserve su contador de poblados en cero y que la compra no pueda completarse sin poblado. Se obtiene un contador de `-1` al ejecutar una tercera mejora.

Test asociado · `GameTest.PurchaseTests#buyCity_keepsSettlementCountAtZeroWhenNoneRemain`.

### `comercio-vacio`

**Issue** · [#30](https://github.com/leafar005/catan_VVS/issues/30)

**Título** · `Game.npcTrade` devuelve éxito con una oferta vacía

**Etiqueta** · `bug`

**Cuerpo**

Detectado con el valor frontera de cero recursos ofrecidos en `1581144`. El método afectado es `game.Game.npcTrade(Player, String, ArrayList)`, líneas 269–341.

Solicitar `ORE` y pasar una lista vacía. Se espera un rechazo por ratio inválido con código `2`. Se obtiene `0` sin que tenga lugar un intercambio.

Test asociado · `GameTest.TradeTests#npcTrade_rejectsEmptyOffer`.

### `comercio-compra-invalida`

**Issue** · [#31](https://github.com/leafar005/catan_VVS/issues/31)

**Título** · `Game.npcTrade` descuenta cuatro ladrillos y falla si el recurso solicitado es inválido

**Etiqueta** · `bug`

**Cuerpo**

Detectado por partición de recursos solicitados en `1581144`. El método afectado es `game.Game.npcTrade(Player, String, ArrayList)`, líneas 331–339.

Dar cuatro ladrillos al jugador sin puerto, ofrecerlos todos y solicitar `"INVALID"`. Se espera rechazar con código `2` y conservar la oferta. Se descuentan los cuatro ladrillos, el saldo queda en 0 y se lanza `NullPointerException` al intentar consultar la cantidad del tipo inexistente.

Test asociado · `GameTest.TradeTests#npcTrade_rejectsUnknownResourceToBuy`, que comprueba el rechazo por código. Una reproducción directa comprobó por separado el saldo después de la excepción.

### `comercio-oferta-invalida`

**Issue** · [#32](https://github.com/leafar005/catan_VVS/issues/32)

**Título** · `Game.npcTrade` lanza `NullPointerException` con un recurso desconocido en la oferta

**Etiqueta** · `bug`

**Cuerpo**

Detectado por partición de recursos ofrecidos en `1581144`. El método afectado es `game.Game.npcTrade(Player, String, ArrayList)`, líneas 269–341, con el fallo al descontar en la línea 332.

Ofrecer una lista de cuatro cadenas `"INVALID"` y solicitar `ORE`. Se espera rechazo por oferta inválida con código `2`. Se lanza `NullPointerException` al leer el saldo de un recurso desconocido. La comprobación de fondos solo cuenta los cinco recursos reconocidos y la oferta alcanza igualmente la fase de cobro.

Test asociado · `GameTest.TradeTests#npcTrade_rejectsUnknownResourceOffered`.

### `carretera-ajena`

**Issue** · [#33](https://github.com/leafar005/catan_VVS/issues/33)

**Título** · `Road.setOwner` añade una carretera a la lista de un jugador al que rechaza como dueño

**Etiqueta** · `bug`

**Cuerpo**

Detectado mediante la transición de carretera libre a carretera con dueño en `1581144`. El método afectado es `board.Road.setOwner(Player)`, líneas 30–34.

Asignar una carretera a Alicia e invocar `setOwner(Bob)` sobre la misma carretera. Se espera que siga perteneciendo a Alicia y que Bob no reciba la carretera. El dueño sigue siendo Alicia, pero la carretera también aparece en `Bob.getRoads()`.

Test asociado · `RoadTest#setOwner_doesNotAddRoadToRejectedOwnersList`.

### `gran-ejercito`

**Issue** · [#34](https://github.com/leafar005/catan_VVS/issues/34)

**Título** · `Player.setHasLargestArmy` aplica una bonificación de un PV donde corresponden dos

**Etiqueta** · `bug`

**Cuerpo**

Detectado por transición de estados y contraste con el reglamento en `1581144`. El método afectado es `game.Player.setHasLargestArmy(Boolean)`, líneas 212–217.

Con un jugador de dos PV, ejecutar `setHasLargestArmy(true)`. Se esperan cuatro PV y se obtienen tres. Para probar la retirada de forma independiente, establecer la bonificación, registrar el saldo y ejecutar `setHasLargestArmy(false)`. Se espera una reducción de dos PV y se observa una reducción de uno. Ambas direcciones afectan al mismo valor de la bonificación.

Tests asociados · `PlayerTest.KnightsAndLargestArmyTests#setHasLargestArmy_awardsTwoVictoryPoints` y `#setHasLargestArmy_revokesTwoVictoryPoints`. [Reglamento oficial de CATAN](https://www.catan.com/sites/default/files/2021-07/catan-25th-rules_eng-200313.pdf#page=5)

### `consulta-carta-nula`

**Issue** · [#35](https://github.com/leafar005/catan_VVS/issues/35)

**Título** · `Player.hasCard(null)` lanza `NullPointerException` con la mano poblada

**Etiqueta** · `bug`

**Cuerpo**

Detectado con un caso de valor nulo al revisar el arreglo de comparaciones de SpotBugs en `b0b7d42`. Reproducido en `1581144`. El método afectado es `game.Player.hasCard(String)`, línea 267.

Añadir `new DevCard("Progress", "Monopoly")` y llamar a `hasCard(null)`. Se espera `false` porque ninguna carta coincide con la consulta. Se lanza `NullPointerException` al evaluar `str.equals`. Con la misma carta de subtipo no nulo, el caso devolvía `false` antes de `b0b7d42`.

Test asociado · `PlayerTest.DevelopmentCardsTests#hasCard_nullQueryDoesNotMatch`.

### `retirada-carta-nula`

**Issue** · [#36](https://github.com/leafar005/catan_VVS/issues/36)

**Título** · `Player.removeCard(null)` lanza `NullPointerException` con la mano poblada

**Etiqueta** · `bug`

**Cuerpo**

Detectado con un caso de valor nulo al revisar `b0b7d42`, que corrigió comparaciones señaladas por SpotBugs. Reproducido en `1581144`. El método afectado es `game.Player.removeCard(String)`, línea 276.

Añadir `new DevCard("Progress", "Monopoly")` e invocar `removeCard(null)`. Se espera que termine y la mano conserve su carta. Se lanza `NullPointerException` al evaluar `str.equals`. Con ese subtipo no nulo, la operación terminaba sin cambios antes de `b0b7d42`.

Test asociado · `PlayerTest.DevelopmentCardsTests#removeCard_nullQueryPreservesHand`.

### `saldo-recurso-desconocido`

**Issue** · [#37](https://github.com/leafar005/catan_VVS/issues/37)

**Título** · `Player.hasResources` considera disponible un recurso desconocido

**Etiqueta** · `bug`

**Cuerpo**

Detectado por partición de tipos de recurso al revisar los oráculos de `PlayerTest` en `1581144`. El método afectado es `game.Player.hasResources(ArrayList)`, líneas 234–256.

Crear un jugador sin recursos y consultar `hasResources(new ArrayList<>(List.of("GOLD")))`. Se espera `false` porque la lista solicita un recurso que el jugador no posee. Se obtiene `true` porque la operación ignora los elementos fuera de los cinco tipos válidos y termina comparando cantidades cero.

Test asociado · `PlayerTest.ResourceManagementTests#hasResources_rejectsUnknownResourceInCost`.

### `turno-anterior`

**Issue** · [#38](https://github.com/leafar005/catan_VVS/issues/38)

**Título** · `GameRunner.prevPlayer` usa el índice `-1` al retroceder desde el primer jugador

**Etiqueta** · `bug`

**Cuerpo**

Detectado por frontera inferior del índice de turnos en `1581144`. El método afectado es `runner.GameRunner.prevPlayer()`, líneas 50–53.

Inicializar cuatro jugadores con `index = 0` y retroceder una vez. Se espera que el jugador actual pase al índice 3. Se obtiene `IndexOutOfBoundsException: Index -1 out of bounds for length 4`.

Test asociado · `GameRunnerTest#prevPlayer_wrapsFromFirstToLast`.

### `turno-tres`

**Issue** · [#39](https://github.com/leafar005/catan_VVS/issues/39)

**Título** · `GameRunner.nextPlayer` intenta acceder al cuarto jugador en una partida de tres

**Etiqueta** · `bug`

**Cuerpo**

Detectado por frontera superior del índice en una partida válida de tres jugadores, en `1581144`. El método afectado es `runner.GameRunner.nextPlayer()`, líneas 45–48.

Inicializar tres jugadores con `index = 2` y avanzar una vez. Se espera volver al índice 0. Se obtiene `IndexOutOfBoundsException: Index 3 out of bounds for length 3` porque el módulo usa el literal 4.

Test asociado · `GameRunnerTest#nextPlayer_wrapsFromThirdToFirstWithThreePlayers`.

### Mejora de una ciudad existente

**Issue** · [#46](https://github.com/leafar005/catan_VVS/issues/46)

Con una `City` propia ya colocada en `(2,2,0)`, `Game.placeCity` devuelve `true`. Se espera `false` porque la operación solo puede mejorar un poblado. El reproductor es `GameTest.PlacementTests#placeCity_rejectsAlreadyUpgradedCity`.

### Comercio 4:1 con puerto genérico

**Issue** · [#47](https://github.com/leafar005/catan_VVS/issues/47)

Tras obtener un puerto 3:1 con un poblado en `(5,4,0)`, ofrecer cuatro ladrillos por un mineral devuelve `2`. Se espera `0` porque el intercambio 4:1 con el banco sigue disponible. El reproductor es `TradeIntegrationTest#npcTrade_acceptsBankRatioWithGenericPort`.

## Incidencias derivadas de herramientas

### `puertos-editables`

**Issue** · [#40](https://github.com/leafar005/catan_VVS/issues/40)

**Título** · `Player.getPorts` permite activar un puerto desde el array devuelto

**Etiqueta** · `bug`

**Cuerpo**

Detectado por SpotBugs `EI_EXPOSE_REP` y confirmado con una prueba unitaria en `1581144`. El método afectado es `game.Player.getPorts()`, línea 301.

Crear un jugador sin puertos, obtener el array con `getPorts()` y escribir `true` en la posición 0. Se espera que el jugador siga sin puerto genérico hasta que se registre mediante `addPort(0)`. Una segunda llamada a `getPorts()` devuelve la posición 0 activada; el código externo modificó el array interno.

Test asociado · `PlayerTest.PortsManagementTests#getPorts_doesNotAllowUnregisteredPortToBeActivated`.

### `layout-nullcheck`

**Issue** · [#41](https://github.com/leafar005/catan_VVS/issues/41)

**Título** · `GraphPaperLayout.getLargestCellSize` comprueba el componente nulo después de consultar la tabla

**Etiqueta** · `bug`

**Cuerpo**

Detectado por SpotBugs `RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE` en `1581144`. El método afectado es `lib.GraphPaperLayout.getLargestCellSize(Container, boolean)`, líneas 219–223.

Ejecutar `mvn spotbugs:check` y localizar el aviso en `target/spotbugsXml.xml`. La revisión estática muestra que `compTable` es un `Hashtable`, que rechaza claves nulas. Se espera que la comprobación de nulidad preceda a la consulta si su finalidad es tolerar un componente nulo. Se obtiene la consulta primero y la comprobación de nulidad después. Con el uso normal de `Container.getComponent(i)` para índices válidos, el componente devuelto se espera no nulo. El hallazgo señala la incoherencia de la comprobación defensiva del código de terceros.

Evidencia asociada · alerta SpotBugs en `GraphPaperLayout.java:221`.

### `todo-comercio`

**Issue** · [#42](https://github.com/leafar005/catan_VVS/issues/42)

**Título** · Actualizar el TODO de validación de ratios en `Game.npcTrade`

**Etiqueta** · `bug` (hallazgo de mantenimiento)

**Cuerpo**

Detectado por CheckStyle `TodoComment` en `1581144`. El método afectado es `game.Game.npcTrade(Player, String, ArrayList)`, línea 273.

Ejecutar `mvn checkstyle:check` y buscar el `TodoComment` de la línea 273. El comentario actual indica que falta comprobar ratios y puertos. Las ramas siguientes ya distinguen 2:1, 3:1 y 4:1. Se espera que el comentario refleje el estado implementado o que se retire; se obtiene un TODO que describe como pendiente una parte ya cubierta.

Evidencia asociada · alerta en `target/checkstyle-result.xml` y `TradeIntegrationTest#npcTrade_rejectsOffersOneUnitBelowApplicableRatio`.

### `limites-magicos`

**Issue** · [#43](https://github.com/leafar005/catan_VVS/issues/43)

**Título** · Dar nombre a los límites de piezas en las compras de `Game`

**Etiqueta** · `bug` (hallazgo de mantenimiento)

**Cuerpo**

Detectado por CheckStyle `MagicNumber` en `1581144`. Las comparaciones afectadas están en `game.Game.buyRoad` (356), `buySettlement` (382) y `buyCity` (410).

Ejecutar `mvn checkstyle:check` y localizar los literales 15, 5 y 4 en `target/checkstyle-result.xml`. Se espera que los tres máximos de piezas se identifiquen por su significado en reglas de dominio. Se obtienen comparaciones con números sin nombre. El cambio puede conservar los límites actuales.

Tests asociados · `GameTest.PurchaseTests#buyRoad_checksExactCapacity`, `#buySettlement_checksExactCapacity` y `#buyCity_checksExactCapacity`.

### `ciclos-paquetes`

**Issue** · [#44](https://github.com/leafar005/catan_VVS/issues/44)

**Título** · Eliminar ciclos entre paquetes de producción para poder activar la regla de ArchUnit

**Etiqueta** · `bug`

**Cuerpo**

Detectado con ArchUnit en `1581144`. Regla afectada: `ArchitectureTest.productionPackagesShouldBeFreeOfCycles`. Quitar temporalmente `@ArchIgnore` de esa regla y ejecutar `mvn -Dtest=ArchitectureTest test`.

Se espera un grafo de paquetes acíclico. Se observan los ciclos directos `board ↔ game` (`Board` y `Game`), `game ↔ runner` (`Game` y `GameRunner`) y `gui ↔ runner` (`SideBar` y `GameRunner`), además de recorridos que combinan dependencias. El objetivo es activar esta regla tras romper las dependencias circulares de producción.

Test asociado · `ArchitectureTest#productionPackagesShouldBeFreeOfCycles`.
