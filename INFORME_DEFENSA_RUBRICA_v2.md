# Informe crítico de defensa por rúbrica · Validación y Verificación de Software (VVS)

Auditoría del 1 de diciembre de 2026. La base es el commit `1581144`, con **45/100** en la evaluación estricta anterior. La estimación local tras los cambios es **90/100**. La proyección sube a **95–100/100** una vez publicadas y actualizadas las issues, según cómo se valore su historial. [Informe de práctica](INFORME.md) · [Textos para GitHub](ISSUES_PARA_ABRIR.md)

## Criterio 1 · Probas de unidade dinámicas funcionais de caixa negra (xUnit)

### 1. Puntuación actual vs. proyectada

Base **0/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

Hay archivos propios para las clases de dominio y el estado del lanzador. `GameTest` y la integración ejercitan los 19 métodos que JaCoCo registra para `Game`. Las compras prueban 4/5 poblados y 14/15 carreteras. Se añadieron subtipos de cartas, coordenadas, recursos, turnos y datos generados mediante jqwik. El análisis sintáctico contó 430 métodos de prueba JUnit/jqwik con una aserción o verificación cada uno. [Informe de práctica, pruebas](INFORME.md#1-pruebas)

### 3. Decisiones de diseño y trade-offs

Mockito aísla retornos de `Board`, consultas a `Deck` y cambios observables del ladrón. La reflexión prepara el estado estático exigido por el constructor y restaura los campos al terminar. Las propiedades usan recursos, cantidades y coordenadas aleatorias. El punto de entrada Swing del lanzador queda fuera del alcance de unidad.

### 4. Preguntas difíciles

1. ¿Cómo demuestras que probaste 15 carreteras si el jugador empieza con dos?
2. ¿Cómo distingues una propiedad aleatoria de una enumeración?
3. ¿Por qué un test del constructor necesita preparar `GameRunner`?

### 5. Cómo defenderlo

Mostrar el contador real usado en cada frontera. Abrir la salida de jqwik y señalar `generation = RANDOMIZED`, el número de intentos y la semilla. Activar el reproductor de #12 para demostrar la dependencia estática que motiva la preparación. [Issue #12](https://github.com/leafar005/catan_VVS/issues/12)

## Criterio 2 · Probas de unidade estáticas funcionais de caixa branca (SpotBugs)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

`mvn spotbugs:check` analiza bytecode de producción y registra 0 High y 31 Medium. Hay 16 avisos en núcleo y lanzador, 13 en `gui` y 2 en `lib`. `EI_EXPOSE_REP` en `Player.getPorts` dio lugar a un test fallido por mutación externa del array. Se comprobaron también el selector fijo de `halfCards` y los dos fallos con argumentos nulos posteriores a `b0b7d42`. [Resultados de SpotBugs](INFORME.md#spotbugs-482)

### 3. Decisiones de diseño y trade-offs

Se conserva la visibilidad de Swing y del layout en el análisis estático. El resultado de la herramienta y el impacto observable se contrastan por separado. El hallazgo RCN de `GraphPaperLayout` corresponde a una comprobación defensiva evaluada tarde y el uso ordinario suministra un componente válido.

### 4. Preguntas difíciles

1. ¿Qué aviso de severidad media pudiste reproducir como un fallo observable?
2. ¿Añadir un `default` resolvería el descarte de madera?
3. ¿Por qué incluir `lib` en SpotBugs si JaCoCo lo excluye?

### 5. Cómo defenderlo

Mostrar la activación del puerto con una escritura en el array devuelto, seguida de una lectura del jugador. Explicar que `input = 0` sigue forzando madera aunque exista `default`. El análisis de bytecode alcanza layout y Swing sin ejecutar una ventana.

## Criterio 3 · Probas de unidade estáticas non funcionais de caixa branca (CheckStyle)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **5/10** · proyección **10/10** tras registrar los hallazgos.

### 2. Auditoría técnica

La ejecución con `sun_checks.xml` produjo 1.097 infracciones. El XML registra 115 `MagicNumber` y tres `TodoComment` en `Game`. La cifra de #14 y el alcance que describe se contrastaron con `041da6c` y la ejecución actual. Los borradores detallan dos tareas concretas de mantenimiento. [Resultados de CheckStyle](INFORME.md#checkstyle-93) · [Reclasificación de #14](ISSUES_PARA_ABRIR.md#14--reclasificar-como-deuda-de-estilo)

### 3. Decisiones de diseño y trade-offs

Se conserva el mismo alcance de producción para que el total sea comparable con la línea base. El formateo de `test/` queda fuera del comando. La convención de nombres de pruebas tiene una regla propia de ArchUnit.

### 4. Preguntas difíciles

1. ¿Qué configuración explica el total de 1.097 y qué fuentes lo componen?
2. ¿Qué tarea concreta propusiste a partir de `MagicNumber`?
3. ¿Figura el TODO de `Board.findLongestRoad` entre las alertas medidas?

### 5. Cómo defenderlo

Abrir `target/checkstyle-result.xml`, mostrar que las rutas empiezan en `src/` y sumar 542, 191, 122, 50 y 192. Señalar los límites sin nombre de carretera, poblado y ciudad. El TODO de `Board` carece de los dos puntos que detectó esta configuración en `Game`.

## Criterio 4 · Probas de integración dinámicas funcionais de caixa negra

### 1. Puntuación actual vs. proyectada

Base **0/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

Cuatro suites específicas registran 70 casos, con 65 activos y cinco reproductores desactivados. La integración usa `Board`, `Deck` y `Player` reales. Se comprueba comercio marítimo basado en puertos obtenidos por colocación, comercio entre jugadores, entrega de cartas, descarte par e impar y monopolio en partidas de tres y cuatro jugadores. [Inventario de integración](INFORME.md#integración-funcional)

### 3. Decisiones de diseño y trade-offs

Los ratios se prueban activando puertos a través del tablero. Los nombres `Road building` y `Year of plenty` se comprueban extrayendo cartas de la baraja y usándolas en la mano del jugador. Los tests del ladrón comprueban el saldo del receptor cuando la víctima está vacía.

### 4. Preguntas difíciles

1. ¿El puerto 2:1 está simulado o lo otorga `Board`?
2. Si la compra devuelve éxito, ¿cómo llega realmente la carta a la mano?
3. ¿Qué distingue las tres entradas 7, 8 y 9 en el descarte?

### 5. Cómo defenderlo

Mostrar la colocación en `(4,1,0)` y la transacción de dos ladrillos por mineral. Comparar el flujo de `SideBar` con el reproductor sin interfaz de #16. En el descarte, 7 conserva la mano, 8 conserva cuatro y 9 debería conservar cinco. [Issue #16](https://github.com/leafar005/catan_VVS/issues/16)

## Criterio 5 · Probas de integración dinámicas estruturais de caixa branca (ArchUnit)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

Diez reglas activas cubren capas, dependencias, visibilidad, jerarquía, abstracción y nomenclatura. La regla de ciclos permanece marcada con `@ArchIgnore`. Su activación aislada produjo cinco recorridos, incluidos los ciclos directos `board ↔ game`, `game ↔ runner` y `gui ↔ runner`. [Evidencia de arquitectura](INFORME.md#arquitectura)

### 3. Decisiones de diseño y trade-offs

La revisión de capas importa clases de producción. La convención de nombres importa clases de test con `OnlyIncludeTests` y deja fuera la infraestructura del paquete `support`. La regla activa de `game` hacia `gui` verifica dependencias directas. La regla de ciclos expone el acoplamiento indirecto de los paquetes.

### 4. Preguntas difíciles

1. ¿Cómo pueden pasar las capas y existir un ciclo con la GUI?
2. ¿Qué hacía que una regla de independencia estuviera obsoleta?
3. ¿Cómo evita ArchUnit tratar `GameRunner` como clase de test?

### 5. Cómo defenderlo

Seguir `Game → GameRunner → GameWindow`. La primera flecha cruza a `runner` y la llamada a Swing parte del lanzador. Mostrar el resultado de la regla de ciclos activada y la importación `OnlyIncludeTests` de la regla de nombres.

## Criterio 6 · Probas de sistema dinámicas non funcionais de caixa branca (JETM)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

`BoardPerformanceTest` cubre cuatro requisitos de unidad y `GameIntegrationPerformanceTest` cubre dos flujos integrados. Cada prueba calienta 100 veces, recoge 300 muestras y verifica `Aggregate.getAverage()` mediante `EtmMonitor.render`. El turno integrado ejecuta tirada, compra, colocación y `over()`. [Resultados RNF-01 a RNF-06](INFORME.md#3-requisitos-no-funcionales--jetm)

### 3. Decisiones de diseño y trade-offs

Las preparaciones de tableros y recursos quedan fuera de las ventanas medidas. Cada turno completo comienza con jugadores nuevos. Los umbrales son presupuestos de regresión para operaciones locales y el máximo observado queda disponible como referencia.

### 4. Preguntas difíciles

1. ¿De dónde sale el valor exacto que compara la aserción?
2. ¿Cómo sabes que la prueba repite una compra viable durante las 300 muestras?
3. ¿Qué parte del turno queda fuera del cronómetro?

### 5. Cómo defenderlo

Enseñar el agregado de JETM y su contador de 300. Mostrar los dos recursos, la carretera libre y el poblado ancla en la preparación de cada partida. Indicar que las operaciones de dominio se miden en memoria con la carga descrita.

## Criterio 7 · Análise de cobertura (JaCoCo)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **10/10** si se acepta la justificación de alcance y bloques inaccesibles · proyección **10/10**.

### 2. Auditoría técnica

La ejecución final midió **73,1 % de instrucciones**, **72,7 % de ramas** y **79,0 % de líneas**. `Game` subió de 50,5 % a 96,3 % de instrucciones. `Board` tiene 162 líneas fuera de cobertura en los cuatro métodos del camino más largo. El informe local desglosa las 15 clases analizadas y sus bloques parciales. [Tabla de JaCoCo](INFORME.md#jacoco-0813)

### 3. Decisiones de diseño y trade-offs

La suite verde ejercita las operaciones alcanzables con contratos válidos. Los reproductores de las excepciones iniciales se ejecutan por separado. Quedan ramas privadas de puertos que dependen de la geometría del tablero y cuatro ramas de descarte bloqueadas por la selección fija, además de la salida implícita del `switch`.

### 4. Preguntas difíciles

1. ¿Por qué `Board` conserva 60,9 % de instrucciones con tantas pruebas?
2. ¿Cómo explicas que dos ejecuciones de `Board` cubran 284 y 285 ramas?
3. ¿Qué métodos de `GameRunner` quedan sin ejecutar?

### 5. Cómo defenderlo

Abrir el HTML en los cuatro métodos del camino más largo y reproducir los bloqueos #17 y #18. Señalar el barajado del desierto y la salida de la espiral. En el lanzador, mostrar los ocho métodos de estado cubiertos y luego el constructor y el trabajo de arranque de Swing. [Issue #17](https://github.com/leafar005/catan_VVS/issues/17) · [Issue #18](https://github.com/leafar005/catan_VVS/issues/18)

## Criterio 8 · Análise de calidade das probas por mutación (PIT)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

PIT generó 809 mutantes. El XML distingue **604 `KILLED`**, cinco `TIMED_OUT`, tres `MEMORY_ERROR`, 11 supervivientes y 186 sin cobertura. PIT informa 76 % de mutación global y 98 % de Test Strength. `Game` pasó de 28 a tres supervivientes y las dos fronteras de `Board.placeStructure` quedaron `KILLED`. El informe explica los equivalentes, los barajados y los dos supervivientes asociados al defecto de Gran Ejército. [Resultados PIT](INFORME.md#pit-1153)

### 3. Decisiones de diseño y trade-offs

Las pruebas activas de unidad e integración forman el conjunto candidato de PIT. Se excluyen rendimiento y arquitectura de esa selección. Los mutantes equivalentes se justifican por flujo alcanzable y efectos observables. Para las operaciones de barajado se declaran los límites de los oráculos independientes del orden.

### 4. Preguntas difíciles

1. ¿Cuál es la diferencia entre cobertura de mutación y Test Strength?
2. ¿Por qué sobrevive quitar `setType(0)` en `Settlement`?
3. ¿Las comparaciones de frontera de `Board.placeStructure` están realmente matadas?

### 5. Cómo defenderlo

Abrir `mutations.xml` y comprobar cada estado. Explicar la inicialización de Java en `Settlement` y mostrar que las pruebas del vecino en la primera y última fila cambian el resultado si PIT desplaza el límite. Mostrar los fallos de tiempo y memoria con su estado propio dentro de los detectados por PIT. [Resultados PIT](INFORME.md#pit-1153)

## Criterio 9 · Informe de discrepancias (issues)

### 1. Puntuación actual vs. proyectada

Base **5/10** · árbol local **5/10** · proyección **5–10/10** tras publicar y actualizar las issues.

### 2. Auditoría técnica

GitHub confirma que #14, #15 y #16 constan como completadas. Los tests actuales de #15 y #16 fallan al activarse y los borradores contienen título, técnica, commit, método, pasos, resultado esperado y obtenido. Se ofrecen identificadores pendientes para los hallazgos todavía sin número. Las issues históricas #1, #6 y #7 agrupan hallazgos y siguen siendo un riesgo si se evalúa el historial completo. [Textos para GitHub](ISSUES_PARA_ABRIR.md)

### 3. Decisiones de diseño y trade-offs

Cada borrador persigue un objetivo. La compra con baraja vacía y la entrega de carta tienen causas y reproducciones propias. Las dos transiciones de Gran Ejército comparten una discrepancia sobre el mismo valor de la bonificación. La publicación y asignación del número dependen de la actualización manual del repositorio remoto.

### 4. Preguntas difíciles

1. ¿Puedes mostrar un fallo real en las issues cerradas #15 y #16?
2. ¿Por qué hay `Issue pendiente` en algunos `@Disabled`?
3. ¿Qué diferencia hay entre el historial de estilo y los nuevos borradores?

### 5. Cómo defenderlo

Ejecutar en aislamiento la comparación de dos instancias y la compra sin llamadas a Swing. Vincular cada motivo pendiente con su borrador local. Mostrar el total actualizado de #14 y los dos objetivos específicos de mantenimiento en sus propios textos.

## Criterio 10 · Efectividade (bugs)

### 1. Puntuación actual vs. proyectada

Base **10/10** · árbol local **10/10** · proyección **10/10**.

### 2. Auditoría técnica

Se comprobaron **30 reproductores funcionales** que corresponden a **28 discrepancias funcionales**. Cada uno produjo su fallo esperado en aislamiento. Cubren reglas de juego, saldos, colocación, cartas, arranque y rotación de jugadores. La regla de ciclos falló de forma independiente y representa un problema estructural adicional. [Incidencias y reproducción](INFORME.md#4-incidencias-y-reproducción)

### 3. Decisiones de diseño y trade-offs

La repetición de un mismo defecto a través de dos entradas públicas mejora la localización, conservando un único objetivo para #22. El conteo funcional usa discrepancias únicas. Los hallazgos de estilo quedan como objetivos de mantenimiento. [Issue #22](https://github.com/leafar005/catan_VVS/issues/22)

### 4. Preguntas difíciles

1. ¿Cómo se pasa de 30 reproductores a 28 discrepancias únicas?
2. ¿Qué defecto tiene una consecuencia directa sobre el resultado de la partida?
3. ¿Qué diferencia hay entre el descarte excesivo y el descarte de un recurso inexistente?

### 5. Cómo defenderlo

Identificar las dos vías para mover el ladrón al mar y las dos transiciones de Gran Ejército. Mostrar un ganador único ignorado por estar en el índice 0 y una compra que pierde materiales con la baraja vacía. Con 9 maderas se aísla el redondeo, y con 8 ladrillos y cero madera se aísla la selección del recurso.

## Tabla resumen final · Escala 10 / 5 / 0

| Criterio | Base `1581144` | Árbol local | Proyección | Evidencia o condición |
|---|---:|---:|---:|---|
| 1 · Unidad | 0 | 10 | 10 | Clases, fronteras, jqwik y Mockito |
| 2 · SpotBugs | 5 | 10 | 10 | Avisos medidos y reproducción de exposición de puertos |
| 3 · CheckStyle | 5 | 5 | 10 | Requiere publicar los hallazgos y actualizar #14 |
| 4 · Integración | 0 | 10 | 10 | 70 casos y cuatro suites |
| 5 · ArchUnit | 5 | 10 | 10 | Diez reglas activas y reproducción de ciclos |
| 6 · JETM | 5 | 10 | 10 | Seis requisitos con lectura de agregados |
| 7 · JaCoCo | 5 | 10 | 10 | Justificación para los bloques por debajo de 100 % |
| 8 · PIT | 5 | 10 | 10 | Refuerzo guiado por mutantes y análisis de estados |
| 9 · Issues | 5 | 5 | 5–10 | Publicación manual y evaluación de incidencias históricas |
| 10 · Efectividad | 10 | 10 | 10 | 30 reproductores, 28 discrepancias funcionales |
| **Total** | **45** | **90** | **95–100** | Estimación de rúbrica, con la justificación de cobertura aceptada |

## Los tres riesgos críticos

1. **Issues sin actualizar.** #14, #15 y #16 conservan sus estados publicados y los hallazgos nuevos siguen en borrador. La evidencia local permite actualizarlos con la numeración real. [Textos para GitHub](ISSUES_PARA_ABRIR.md)
2. **Cobertura parcial de tablero y descarte.** La defensa requiere mostrar los bloqueos concretos de `Board` y el selector fijo de `halfCards` con los informes y reproductores.
3. **Lectura excesiva de los resultados de mutación.** Los límites de tiempo y memoria, las equivalencias y los barajados requieren interpretaciones distintas. Sustentar la interpretación con estados, denominadores y el XML de la ejecución final.
