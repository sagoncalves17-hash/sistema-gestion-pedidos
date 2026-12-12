# Diagrama de clases

Diagrama de clases de la versión final. Para que se pueda leer, se divide en seis vistas: una vista general y una por cada parte del sistema. No se incluyen los getters triviales, los constructores ni los métodos `toString`.

Notación: `+` público, `-` privado, `#` protegido. Los métodos abstractos aparecen en cursiva y los miembros estáticos subrayados. Los atributos que guardan una referencia a otra clase del sistema se muestran como relaciones con el nombre del atributo (por ejemplo, `cliente`, `items`, `estado` y `modalidad` de `Pedido`). Las copias en imagen de cada vista están en la carpeta `img/`.

## 1. Vista general

Clases principales de cada paquete y cómo se relacionan. La consola usa los servicios; los servicios usan los repositorios y el modelo; el modelo no conoce a la consola ni a los servicios. `Main` crea los repositorios, los servicios y el menú principal y los conecta entre sí (en esta vista solo se muestra la creación del menú).

```mermaid
classDiagram
    direction TB
    class Main
    class MenuPrincipal
    class ClienteService
    class ProductoService
    class PedidoService
    class CatalogoModalidades
    class IRepositorio~T~ {
        <<interface>>
    }
    class RepositorioEnMemoria~T~
    class Pedido
    class Cliente
    class ItemPedido
    class Producto
    class IModalidadEntrega {
        <<interface>>
    }

    Main ..> MenuPrincipal : crea
    MenuPrincipal ..> ClienteService : usa
    MenuPrincipal ..> ProductoService : usa
    MenuPrincipal ..> PedidoService : usa
    PedidoService --> ClienteService
    PedidoService --> ProductoService
    PedidoService --> CatalogoModalidades
    PedidoService ..> Pedido : crea y coordina
    ClienteService --> IRepositorio~T~
    ProductoService --> IRepositorio~T~
    PedidoService --> IRepositorio~T~
    IRepositorio~T~ <|.. RepositorioEnMemoria~T~
    Pedido --> Cliente
    Pedido *-- ItemPedido
    ItemPedido --> Producto
    Pedido --> IModalidadEntrega
    CatalogoModalidades o-- IModalidadEntrega
```

## 2. Modelo del dominio

Paquete `model`. `Cliente`, `Producto` y `Pedido` heredan de `Entidad` el identificador y la igualdad por identificador.

```mermaid
classDiagram
    class Entidad {
        <<abstract>>
        -String id
        +getId() String
        +equals(Object obj) boolean
        +hashCode() int
    }
    class Cliente {
        -String nombre
        -String telefono
    }
    class Pedido {
        +agregarProducto(Producto producto, int cantidad) void
        +eliminarProducto(String productoId) void
        +seleccionarModalidad(IModalidadEntrega modalidad) void
        +confirmar() void
        +procesar() void
        +cancelar() void
        +calcularSubtotal() double
        +calcularCostoEntrega() double
        +calcularTotal() double
        +estaVacio() boolean
        +getItems() List~ItemPedido~
        -verificarModificable() void
        -verificarTransicion(EstadoPedido destino, String accion) void
    }
    class Producto {
        -String descripcion
        -double precio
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
        +permiteModificaciones() boolean
        +puedeCambiarA(EstadoPedido destino) boolean
    }
    class IModalidadEntrega {
        <<interface>>
    }

    Pedido "0..*" --> "1" Cliente : cliente
    Pedido "1" *-- "0..*" ItemPedido : items
    ItemPedido "0..*" --> "1" Producto : producto
    Pedido "0..*" --> "1" EstadoPedido : estado
    Pedido "0..*" --> "0..1" IModalidadEntrega : modalidad
    Entidad <|-- Cliente
    Entidad <|-- Producto
    Entidad <|-- Pedido
```

- Un pedido pertenece a un solo cliente; un cliente puede tener muchos pedidos.
- Un pedido se compone de sus líneas (`ItemPedido`): si el pedido desaparece, sus líneas también (composición). Las líneas se guardan en un `Map` cuya clave es el código del producto, por eso un producto no puede repetirse.
- Un pedido tiene como máximo una modalidad de entrega (`0..1`): mientras no se elige, vale `null`.
- `EstadoPedido` contiene las reglas de los estados: si el pedido admite cambios y a qué estados puede pasar.

## 3. Modalidades de entrega (patrón Strategy)

Paquete `model.entrega`. `Pedido` (el contexto) usa una `IModalidadEntrega` (la estrategia) sin saber cuál es. `CatalogoModalidades` guarda las modalidades que el sistema reconoce.

```mermaid
classDiagram
    class Pedido {
        +calcularCostoEntrega() double
    }
    class IModalidadEntrega {
        <<interface>>
        +getCodigo() String
        +getNombre() String
        +getDescripcionCosto() String
        +calcularCosto(double subtotal) double
    }
    class RetiroEnEstablecimiento {
        +String CODIGO$
        +calcularCosto(double subtotal) double
    }
    class EntregaADomicilio {
        <<abstract>>
        -double costoFijo
        +calcularCosto(double subtotal) double
        #calcularRecargo(double subtotal)* double
    }
    class EntregaEstandar {
        +String CODIGO$
        #calcularRecargo(double subtotal) double
    }
    class EntregaExpress {
        +String CODIGO$
        -double PORCENTAJE_RECARGO$
        #calcularRecargo(double subtotal) double
    }
    class CatalogoModalidades {
        +conModalidadesPorDefecto()$ CatalogoModalidades
        +registrar(IModalidadEntrega modalidad) void
        +buscar(String codigo) Optional~IModalidadEntrega~
        +listar() List~IModalidadEntrega~
    }

    Pedido "0..*" --> "0..1" IModalidadEntrega : modalidad
    CatalogoModalidades "1" o-- "0..*" IModalidadEntrega : modalidades
    IModalidadEntrega <|.. RetiroEnEstablecimiento
    IModalidadEntrega <|.. EntregaADomicilio
    EntregaADomicilio <|-- EntregaEstandar
    EntregaADomicilio <|-- EntregaExpress
```

- `RetiroEnEstablecimiento` implementa la interfaz directamente: no cobra nada.
- Las entregas a domicilio comparten el cálculo "costo fijo + recargo" en la clase abstracta `EntregaADomicilio`; cada una define su recargo.
- Para agregar una modalidad nueva se crea una clase que implemente `IModalidadEntrega` (o herede de `EntregaADomicilio`) y se registra en el catálogo.

## 4. Excepciones

Paquete `exception`. Todas son verificadas (heredan de `Exception`) y tienen un constructor que recibe el mensaje.

```mermaid
classDiagram
    direction LR
    class Exception
    class SistemaPedidosException
    class EntidadNoEncontradaException
    class ClienteNoEncontradoException
    class ProductoNoEncontradoException
    class PedidoNoEncontradoException
    class IdentificadorDuplicadoException
    class DatoInvalidoException
    class PedidoException
    class ProductoRepetidoException
    class ProductoNoEnPedidoException
    class OperacionNoPermitidaException
    class PedidoVacioException
    class ModalidadNoSeleccionadaException

    Exception <|-- SistemaPedidosException
    SistemaPedidosException <|-- EntidadNoEncontradaException
    EntidadNoEncontradaException <|-- ClienteNoEncontradoException
    EntidadNoEncontradaException <|-- ProductoNoEncontradoException
    EntidadNoEncontradaException <|-- PedidoNoEncontradoException
    SistemaPedidosException <|-- IdentificadorDuplicadoException
    SistemaPedidosException <|-- DatoInvalidoException
    SistemaPedidosException <|-- PedidoException
    PedidoException <|-- ProductoRepetidoException
    PedidoException <|-- ProductoNoEnPedidoException
    PedidoException <|-- OperacionNoPermitidaException
    PedidoException <|-- PedidoVacioException
    PedidoException <|-- ModalidadNoSeleccionadaException
```

## 5. Servicios y repositorios

Paquetes `service` y `repository`. Los servicios dependen de la interfaz `IRepositorio` y no de la clase concreta (inversión de dependencias).

```mermaid
classDiagram
    class IRepositorio~T~ {
        <<interface>>
        +guardar(T entidad) void
        +buscarPorId(String id) Optional~T~
        +existe(String id) boolean
        +listarTodos() List~T~
        +buscarPor(Predicate~T~ criterio) List~T~
    }
    class RepositorioEnMemoria~T~ {
        -Map~String, T~ datos
    }
    class ClienteService {
        +registrarCliente(String id, String nombre, String telefono) Cliente
        +buscarCliente(String id) Cliente
        +listarClientes() List~Cliente~
    }
    class ProductoService {
        +registrarProducto(String id, String descripcion, double precio) Producto
        +buscarProducto(String id) Producto
        +listarProductos() List~Producto~
    }
    class PedidoService {
        -int ultimoNumero
        +crearPedido(String clienteId) Pedido
        +agregarProducto(String pedidoId, String productoId, int cantidad) void
        +eliminarProducto(String pedidoId, String productoId) void
        +seleccionarModalidad(String pedidoId, String codigoModalidad) void
        +listarModalidades() List~IModalidadEntrega~
        +confirmarPedido(String pedidoId) void
        +procesarPedido(String pedidoId) void
        +cancelarPedido(String pedidoId) void
        +buscarPedido(String id) Pedido
        +listarPedidos() List~Pedido~
        +pedidosDeCliente(String clienteId) List~Pedido~
        +pedidosPorEstado(EstadoPedido estado) List~Pedido~
        -generarId() String
    }
    class CatalogoModalidades
    class Entidad {
        <<abstract>>
    }

    IRepositorio~T~ <|.. RepositorioEnMemoria~T~
    IRepositorio~T~ ..> Entidad : T extends Entidad
    ClienteService --> "1" IRepositorio~T~ : repositorio de Cliente
    ProductoService --> "1" IRepositorio~T~ : repositorio de Producto
    PedidoService --> "1" IRepositorio~T~ : repositorio de Pedido
    PedidoService --> "1" ClienteService
    PedidoService --> "1" ProductoService
    PedidoService --> "1" CatalogoModalidades : catalogo
```

- `IRepositorio<T extends Entidad>` es genérica: cada servicio recibe un repositorio de su propio tipo (`IRepositorio<Cliente>`, `IRepositorio<Producto>`, `IRepositorio<Pedido>`).
- `PedidoService` usa `ClienteService` y `ProductoService` para buscar el cliente y los productos de cada pedido.

## 6. Consola

Paquete `console`. Todos los menús heredan de `Menu`, que tiene el bucle común y el manejo de errores; cada menú solo define sus opciones. Para no repetir las clases de la vista 5, en esta vista las referencias a los servicios se muestran como atributos.

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }
    class Menu {
        <<abstract>>
        -String titulo
        +mostrar() void
        -ejecutarConManejoDeErrores(int opcion) void
        #textoOpcionSalida() String
        #imprimirOpciones()* void
        #ejecutarOpcion(int opcion)* void
    }
    class LectorConsola {
        -Scanner scanner
        +leerTexto(String mensaje) String
        +leerEntero(String mensaje) int
        +leerDecimal(String mensaje) double
    }
    class MenuPrincipal
    class MenuClientes {
        -ClienteService clienteService
    }
    class MenuProductos {
        -ProductoService productoService
    }
    class MenuPedidos {
        -PedidoService pedidoService
    }
    class MenuConsultas {
        -PedidoService pedidoService
    }
    class DatosDeEjemplo {
        -ClienteService clienteService
        -ProductoService productoService
        -PedidoService pedidoService
        +cargar() boolean
        -sistemaVacio() boolean
    }
    class VistaPedidos {
        +mostrarDetalle(Pedido pedido)$ void
        +mostrarLista(List~Pedido~ pedidos, String mensajeSiVacia)$ void
    }

    Main ..> MenuPrincipal : crea
    Menu <|-- MenuPrincipal
    Menu <|-- MenuClientes
    Menu <|-- MenuProductos
    Menu <|-- MenuPedidos
    Menu <|-- MenuConsultas
    Menu --> "1" LectorConsola : lector
    MenuPrincipal *-- "1" MenuClientes
    MenuPrincipal *-- "1" MenuProductos
    MenuPrincipal *-- "1" MenuPedidos
    MenuPrincipal *-- "1" MenuConsultas
    MenuPrincipal *-- "1" DatosDeEjemplo
    MenuPedidos ..> VistaPedidos
    MenuConsultas ..> VistaPedidos
```
