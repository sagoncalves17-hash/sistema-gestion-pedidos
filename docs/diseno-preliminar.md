# Diseño preliminar

Primera aproximación al diseño, hecha a partir de los requerimientos y de las historias de usuario. Puede cambiar durante el desarrollo: las decisiones definitivas se documentan en `decisiones-de-diseno.md`.

## 1. Objetos identificados

| Objeto | Qué representa | Responsabilidad principal |
|---|---|---|
| Cliente | Persona o empresa que hace pedidos | Guardar sus datos de identificación |
| Producto | Artículo que vende la empresa | Guardar su código, su descripción y su precio (siempre mayor que cero) |
| Pedido | Solicitud de compra de un cliente | Controlar sus productos, su estado y su modalidad de entrega; calcular el subtotal y el total |
| Línea de pedido | Un producto dentro de un pedido, con su cantidad | Calcular su propio subtotal (precio × cantidad) |
| Estado del pedido | Situación actual del pedido | Puede ser CREADO, CONFIRMADO, PROCESADO o CANCELADO |
| Modalidad de entrega | Forma en que se entrega el pedido | Determinar el costo de entrega |

Clientes, productos y pedidos se identifican por un código único. Por eso tendrán una clase base común (`Entidad`) que guarde ese código y defina cuándo dos objetos son iguales.

## 2. Reglas del negocio

- Los identificadores de clientes, productos y pedidos no se repiten.
- El precio de un producto y la cantidad solicitada deben ser mayores que cero.
- Un pedido solo puede crearse para un cliente registrado.
- Un producto no puede aparecer dos veces en el mismo pedido.
- Los productos y la modalidad de entrega solo se modifican mientras el pedido está en estado CREADO.
- Para confirmar un pedido debe tener al menos un producto y una modalidad de entrega.
- Solo un pedido CREADO puede cancelarse; solo un pedido CONFIRMADO puede procesarse.
- El total (subtotal + costo de entrega) se calcula cada vez que se consulta, en lugar de guardarse, para que nunca quede desactualizado.

## 3. Ciclo de vida del pedido

```mermaid
stateDiagram-v2
    [*] --> CREADO : crear pedido
    CREADO --> CONFIRMADO : confirmar
    CREADO --> CANCELADO : cancelar
    CONFIRMADO --> PROCESADO : procesar
    PROCESADO --> [*]
    CANCELADO --> [*]
```

## 4. Organización en paquetes

| Paquete | Contenido |
|---|---|
| `model` | Clases del dominio: `Entidad`, `Cliente`, `Producto`, `Pedido`, la línea de pedido y el estado |
| `repository` | Almacenamiento en memoria; un repositorio genérico para no repetir el mismo código en cada tipo de dato |
| `service` | Operaciones del sistema: registrar, buscar, crear pedidos, cambiar su estado, consultar |
| `exception` | Excepciones propias que representan las reglas del negocio incumplidas |
| `console` | Menús, lectura de datos y punto de entrada; no contiene reglas del negocio |

## 5. Diagrama de clases preliminar

```mermaid
classDiagram
    class Entidad {
        <<abstract>>
        -String id
        +getId() String
    }
    class Cliente {
        -String nombre
        -String telefono
    }
    class Producto {
        -String descripcion
        -double precio
    }
    class Pedido {
        -EstadoPedido estado
        +agregarProducto(Producto producto, int cantidad)
        +eliminarProducto(String productoId)
        +calcularSubtotal() double
        +calcularTotal() double
        +confirmar()
        +procesar()
        +cancelar()
    }
    class ItemPedido {
        -int cantidad
        +calcularSubtotal() double
    }
    class EstadoPedido {
        <<enumeration>>
        CREADO
        CONFIRMADO
        PROCESADO
        CANCELADO
    }
    Entidad <|-- Cliente
    Entidad <|-- Producto
    Entidad <|-- Pedido
    Pedido "*" --> "1" Cliente : pertenece a
    Pedido "1" *-- "*" ItemPedido : contiene
    ItemPedido "*" --> "1" Producto
    Pedido --> EstadoPedido
```

## 6. Errores previstos

Todas las excepciones propias heredarán de una misma excepción base. Así la consola podrá atraparlas y seguir funcionando sin cerrar el programa.

| Situación | Excepción prevista |
|---|---|
| Cliente, producto o pedido inexistente | `ClienteNoEncontradoException`, `ProductoNoEncontradoException`, `PedidoNoEncontradoException` |
| Identificador duplicado | `IdentificadorDuplicadoException` |
| Precio, cantidad u otro dato inválido | `DatoInvalidoException` |
| Producto repetido dentro de un pedido | `ProductoRepetidoException` |
| Pedido vacío al confirmar | `PedidoVacioException` |
| Operación no permitida para el estado actual | `OperacionNoPermitidaException` |

## 7. Decisiones pendientes

- **Modalidades de entrega:** la primera versión será simple (una enumeración con los costos). Se revisará en la semana de patrones de diseño cómo permitir modalidades nuevas sin modificar el código existente (FR-07, NFR-06).
- **Reglas de los estados:** en la primera versión estarán dentro de `Pedido`; se revisará si conviene trasladarlas a `EstadoPedido`.
- **Almacenamiento:** se usará un repositorio genérico en memoria basado en `Map`.
