# Pruebas funcionales

Pruebas de caja negra hechas ejecutando la aplicación desde la consola, como lo haría un usuario. Cada caso comprueba un criterio de aceptación de los requerimientos (FR) o una situación excepcional del enunciado.

**Datos base.** Cada caso empieza con el programa recién abierto. Cuando hacen falta datos previos se registran estos:

- Clientes: `V-1` Ana Pérez y `J-2` Comercial El Sol.
- Productos: `P1` Café (2.50), `P2` Harina (3.00) y `P3` Arroz (1.10).
- Pedido `PED-001` de `V-1` con `P1` × 4 y `P2` × 2 (subtotal 16.00), cuando el caso lo indica.

## Casos de prueba

### Clientes y productos

| Caso | FR | Qué se hizo | Resultado esperado |
|---|---|---|---|
| PF-01 | FR-01 | Registrar el cliente `V-1` | "Cliente registrado: V-1 - Ana Pérez" |
| PF-02 | FR-01 | Registrar otra vez el identificador `V-1` y listar | Se rechaza: "Ya existe un cliente con el identificador V-1". La lista tiene un solo cliente |
| PF-03 | FR-01 | Registrar un cliente sin identificador y otro sin nombre | Se rechazan los dos con un mensaje de dato inválido |
| PF-04 | FR-01 | Listar clientes | Aparecen los dos clientes registrados |
| PF-05 | FR-02 | Registrar productos con precio `2,50` y `1.75` | Se registran los dos; el precio se acepta con coma o con punto |
| PF-06 | FR-02 | Registrar otra vez el código `P1` | Se rechaza: "Ya existe un producto con el código P1" |
| PF-07 | FR-02 | Registrar productos con precio `0`, `-5`, `NaN` e `Infinity` | Se rechazan todos: "El precio debe ser un número mayor que cero". La lista queda vacía |
| PF-08 | FR-02 | Escribir `abc` como precio | "Debe ingresar un número" y se vuelve a pedir el precio |
| PF-09 | FR-02 | Listar productos | Aparecen los tres productos con su precio |

### Pedidos y cálculos

| Caso | FR | Qué se hizo | Resultado esperado |
|---|---|---|---|
| PF-10 | FR-03 | Crear un pedido para el cliente inexistente `V-99` | Se rechaza: "No existe un cliente con el identificador V-99". No se crea ningún pedido |
| PF-11 | FR-03 | Crear dos pedidos y ver el segundo | Se crean `PED-001` y `PED-002` en estado CREADO, vacíos y con total 0.00 |
| PF-12 | FR-04, FR-06 | Agregar `P1` × 4 y `P2` × 2 a `PED-001` | Líneas 10.00 y 6.00; subtotal 16.00 |
| PF-13 | FR-04 | Agregar el producto inexistente `P9`; agregar a un pedido inexistente | "No existe un producto con el código P9"; "No existe un pedido con el identificador PED-999" |
| PF-14 | FR-04 | Agregar con cantidad `0`, `-3` y `dos` | Se rechazan 0 y -3 ("La cantidad debe ser mayor que cero"); con `dos` se vuelve a pedir la cantidad |
| PF-15 | FR-04 | Agregar otra vez `P1` a `PED-001` | Se rechaza: "El producto P1 ya está en el pedido PED-001". El subtotal sigue en 16.00 |
| PF-16 | FR-05, FR-06 | Eliminar `P1` de `PED-001` | El producto deja de estar en el pedido; subtotal 6.00 |
| PF-17 | FR-05 | Eliminar `P3`, que no está en el pedido | Se rechaza: "El producto P3 no está en el pedido PED-001" |
| PF-18 | FR-07, FR-08 | Elegir retiro en establecimiento | Entrega 0.00; total 16.00 |
| PF-19 | FR-07, FR-08 | Elegir entrega estándar | Entrega 5.00; total 21.00 |
| PF-20 | FR-07, FR-08 | Elegir entrega express | Entrega 10.80 (10 + 5 % de 16.00); total 26.80 |
| PF-21 | FR-07, FR-08 | Cambiar de express a estándar y eliminar `P2` | El total pasa de 26.80 a 21.00 y luego a 15.00 |
| PF-22 | FR-07 | Elegir una opción de modalidad que no existe | "Opción no válida."; el pedido sigue sin modalidad |

### Estados del pedido

| Caso | FR | Qué se hizo | Resultado esperado |
|---|---|---|---|
| PF-23 | FR-09 | Confirmar un pedido vacío | Se rechaza: el pedido está vacío |
| PF-24 | FR-09 | Confirmar `PED-001` sin modalidad | Se rechaza: debe seleccionar una modalidad de entrega |
| PF-25 | FR-09 | Confirmar `PED-001` con entrega express y confirmarlo otra vez | "Pedido PED-001 confirmado. Total a pagar: 26.80"; la segunda vez se rechaza |
| PF-26 | FR-04, FR-05, FR-07 | En un pedido confirmado: agregar, eliminar y cambiar la modalidad | Se rechazan las tres: "No se puede modificar un pedido en estado CONFIRMADO" |
| PF-27 | FR-10 | Procesar un pedido CREADO; confirmarlo y procesarlo dos veces | Se rechaza procesar en CREADO; se procesa una vez; la segunda vez se rechaza |
| PF-28 | FR-10 | En un pedido procesado: agregar, confirmar y cancelar | Se rechazan las tres operaciones |
| PF-29 | FR-11 | Cancelar un pedido CREADO | "Pedido PED-001 cancelado."; su estado pasa a CANCELADO |
| PF-30 | FR-11 | Cancelar un pedido CONFIRMADO | Se rechaza: "No se puede cancelar un pedido en estado CONFIRMADO". Sigue CONFIRMADO |
| PF-31 | FR-11 | En un pedido cancelado: cancelar, confirmar, procesar y eliminar un producto | Se rechazan todas las operaciones |

### Consultas y robustez

| Caso | FR | Qué se hizo | Resultado esperado |
|---|---|---|---|
| PF-32 | FR-12 | Buscar `PED-001` y `PED-999` | Se muestra el detalle de `PED-001`; para `PED-999`: "No existe un pedido con el identificador PED-999" |
| PF-33 | FR-12 | Ver todos los pedidos | Aparecen los dos pedidos con cliente, estado y total |
| PF-34 | FR-12 | Ver los pedidos de `V-1` y de `V-99` | Solo los pedidos de Ana Pérez; para `V-99`: cliente inexistente |
| PF-35 | FR-12 | Ver los pedidos de `J-2`, que no tiene pedidos | "El cliente J-2 no tiene pedidos." |
| PF-36 | FR-12 | Ver los pedidos CONFIRMADOS y los CANCELADOS | Solo `PED-001` en CONFIRMADO; "No hay pedidos en estado CANCELADO." |
| PF-37 | FR-12 | Hacer todas las consultas y volver a buscar `PED-001` | El pedido sigue igual: las consultas no modifican nada |
| PF-38 | NFR-09 | Escribir opciones que no existen y texto en el menú | "Opción no válida." o "Debe ingresar un número entero."; el menú sigue funcionando |
| PF-39 | NFR-09 | Terminar la entrada sin elegir "Salir" | "No hay más datos de entrada." y el programa termina normalmente |

En todos los casos el programa siguió funcionando después de cada error (NFR-09).

## Errores encontrados y corregidos

| Caso | Problema encontrado | Corrección |
|---|---|---|
| PF-05 | Un precio escrito con coma (`2,50`) no se aceptaba | `LectorConsola` acepta la coma como separador decimal |
| PF-07 | `NaN` e `Infinity` se aceptaban como precio, porque la comparación `precio <= 0` no los detecta | `Producto` también rechaza los valores que no son un número |
| PF-13 | Al agregar o eliminar productos de un pedido inexistente, el aviso aparecía después de pedir el producto y la cantidad | El menú de pedidos busca el pedido antes de pedir los demás datos |
| PF-39 | Si la entrada se acababa sin elegir "Salir", el programa terminaba mostrando una excepción | `Main` atrapa la `NoSuchElementException` y cierra ordenadamente |
| Todos | Los mensajes de error no se distinguían fácilmente del resto de la salida | Los mensajes de error empiezan con "Error" e indican el tipo |

Después de las correcciones, los 39 casos dieron el resultado esperado.
