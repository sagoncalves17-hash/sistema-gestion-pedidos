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
