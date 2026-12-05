# Historias de usuario

Sistema de Gestión de Pedidos y Entregas.

Las historias se derivan de los requerimientos funcionales del enunciado (FR-01 a FR-12). El usuario principal es el **operador** de la empresa: la persona que registra clientes y productos y gestiona los pedidos desde la consola.

## HU-01 — Registrar clientes

**Como** operador de la empresa
**quiero** registrar a los clientes con su cédula o RIF, su nombre y su teléfono
**para** poder asociarles pedidos y encontrarlos cuando los necesite.

**Criterios de aceptación:**
- Un cliente con identificador y nombre válidos queda registrado.
- No se puede registrar un cliente con un identificador que ya existe; el sistema informa que está duplicado.
- No se puede registrar un cliente sin identificador o sin nombre.
- El teléfono es opcional.

## HU-02 — Registrar productos

**Como** operador de la empresa
**quiero** registrar los productos con un código, una descripción y un precio
**para** poder incluirlos en los pedidos.

**Criterios de aceptación:**
- Un producto con código, descripción y precio mayor que cero queda registrado.
- No se puede registrar un producto con un código que ya existe.
- No se puede registrar un producto con precio cero o negativo.
- Un producto inválido no se incorpora al sistema.

## HU-03 — Consultar clientes y productos

**Como** operador de la empresa
**quiero** ver la lista de clientes y de productos registrados
**para** comprobar qué datos tengo disponibles antes de armar un pedido.

**Criterios de aceptación:**
- Se muestran todos los clientes con su identificador y su nombre.
- Se muestran todos los productos con su código, su descripción y su precio.
- Si no hay registros, el sistema lo indica con un mensaje.

## HU-04 — Crear un pedido

**Como** operador de la empresa
**quiero** crear un pedido para un cliente registrado
**para** empezar a cargar lo que el cliente quiere comprar.

**Criterios de aceptación:**
- No se puede crear un pedido para un cliente que no existe.
- Cada pedido recibe un identificador único asignado por el sistema (PED-001, PED-002, ...).
- Todo pedido nuevo comienza en estado CREADO.
- Un pedido recién creado puede estar vacío.

## HU-05 — Agregar productos a un pedido

**Como** operador de la empresa
**quiero** agregar productos a un pedido indicando la cantidad
**para** registrar lo que el cliente solicita.

**Criterios de aceptación:**
- El producto debe estar registrado previamente.
- La cantidad debe ser mayor que cero.
- Un mismo producto no puede agregarse dos veces al mismo pedido; el sistema rechaza la operación e informa el motivo.
- Solo se pueden agregar productos mientras el estado del pedido lo permita.

## HU-06 — Retirar productos y conocer el subtotal

**Como** operador de la empresa
**quiero** quitar productos de un pedido y ver su subtotal
**para** corregir el pedido antes de confirmarlo y saber cuánto suman los productos.

**Criterios de aceptación:**
- No se puede eliminar un producto que no está en el pedido.
- Un pedido confirmado, procesado o cancelado no permite eliminar productos.
- El producto eliminado deja de formar parte del pedido y el subtotal se actualiza.
- El subtotal es la suma de precio × cantidad de cada producto; un pedido vacío tiene subtotal 0.

## HU-07 — Elegir la modalidad de entrega y conocer el total

**Como** operador de la empresa
**quiero** seleccionar cómo se entregará el pedido y ver el total a pagar
**para** informar al cliente el costo final.

**Criterios de aceptación:**
- Solo se pueden elegir las modalidades reconocidas: retiro en establecimiento (sin costo), entrega estándar (5) y entrega express (10 + 5 % del subtotal).
- La modalidad elegida determina el costo de entrega.
- Mientras el pedido esté en estado CREADO se puede cambiar la modalidad.
- El total es subtotal + costo de entrega y se actualiza al cambiar los productos o la modalidad.

## HU-08 — Confirmar un pedido

**Como** operador de la empresa
**quiero** confirmar un pedido completo
**para** que pase a preparación y ya no se modifique.

**Criterios de aceptación:**
- Un pedido vacío no puede confirmarse.
- Un pedido sin modalidad de entrega no puede confirmarse.
- Un pedido cancelado, procesado o ya confirmado no puede confirmarse.
- Al confirmarse, el pedido pasa a estado CONFIRMADO y deja de aceptar cambios.

## HU-09 — Procesar un pedido

**Como** encargado de despacho
**quiero** marcar como procesado un pedido confirmado
**para** dejar constancia de que ya fue preparado para su entrega.

**Criterios de aceptación:**
- Solo un pedido CONFIRMADO puede procesarse.
- Un pedido procesado no puede procesarse de nuevo.
- Un pedido procesado no admite cambios en sus productos ni en su modalidad de entrega.

## HU-10 — Cancelar un pedido

**Como** operador de la empresa
**quiero** cancelar un pedido que todavía no fue confirmado
**para** descartarlo si el cliente se arrepiente.

**Criterios de aceptación:**
- Un pedido en estado CREADO puede cancelarse.
- Un pedido CONFIRMADO o PROCESADO no puede cancelarse.
- Un pedido ya CANCELADO no puede cancelarse otra vez.
- Un pedido cancelado no puede confirmarse ni procesarse.

## HU-11 — Consultar pedidos

**Como** supervisor de ventas
**quiero** consultar los pedidos por identificador, por cliente, por estado o todos juntos
**para** hacer seguimiento a las ventas.

**Criterios de aceptación:**
- Se puede buscar un pedido por su identificador; si no existe, el sistema lo informa.
- Se pueden listar todos los pedidos, los de un cliente y los que están en un estado determinado.
- Consultar no modifica ningún pedido.
- Los resultados muestran la información vigente (estado y total actuales).

## HU-12 — Recibir mensajes claros ante errores

**Como** operador de la empresa
**quiero** que el sistema me explique por qué una operación no se pudo realizar, sin cerrarse
**para** corregir el dato y seguir trabajando.

**Criterios de aceptación:**
- Ante un dato inválido, un registro inexistente o una regla del negocio incumplida, el sistema muestra un mensaje que explica el motivo.
- Una operación fallida no modifica la información.
- El programa sigue funcionando después de un error.
- Si se escribe texto donde se espera un número, el sistema vuelve a pedir el dato.

## Trazabilidad con los requerimientos

| Historia | Requerimientos |
|---|---|
| HU-01 Registrar clientes | FR-01 |
| HU-02 Registrar productos | FR-02 |
| HU-03 Consultar clientes y productos | FR-01, FR-02 |
| HU-04 Crear un pedido | FR-03 |
| HU-05 Agregar productos a un pedido | FR-04 |
| HU-06 Retirar productos y conocer el subtotal | FR-05, FR-06 |
| HU-07 Elegir la modalidad de entrega y conocer el total | FR-07, FR-08 |
| HU-08 Confirmar un pedido | FR-09 |
| HU-09 Procesar un pedido | FR-10 |
| HU-10 Cancelar un pedido | FR-11 |
| HU-11 Consultar pedidos | FR-12 |
| HU-12 Recibir mensajes claros ante errores | Sección 8, NFR-09 |
