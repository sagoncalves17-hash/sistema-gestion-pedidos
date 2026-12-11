# Decisiones de diseño

Este documento explica las decisiones más importantes del diseño y por qué se tomaron. Cuando se menciona un commit, se indica su título tal como aparece en el historial del repositorio.

## 1. Principios SOLID

### 1.1 Principio de responsabilidad única (SRP)

Cada clase tiene un solo motivo para cambiar.

| Parte del sistema | Su única responsabilidad |
|---|---|
| `console` (menús, `LectorConsola`, `VistaPedidos`) | Leer lo que escribe el usuario y mostrar resultados. No decide ninguna regla del negocio. |
| `service` (`ClienteService`, `ProductoService`, `PedidoService`) | Coordinar las operaciones: buscar el cliente o el producto y pedirle al pedido que aplique sus reglas. |
| `model` (`Pedido`, `Producto`, ...) | Proteger sus propios datos y reglas: un `Producto` no existe con precio inválido y un `Pedido` no acepta productos repetidos. |
| `repository` | Guardar y buscar objetos en memoria. |
| `EstadoPedido` | Saber qué transiciones de estado están permitidas. |

Ejemplos concretos:

- Si cambia la forma de mostrar un pedido en pantalla, solo cambia `VistaPedidos`.
- Las reglas de transición de estados estaban al principio dentro de `Pedido`. En el commit «Refactor: reglas de transición dentro de EstadoPedido» se trasladaron a `EstadoPedido`: así `Pedido` se ocupa de sus productos y su entrega, y cada estado sabe a cuáles puede pasar.

### 1.2 Principio abierto/cerrado (OCP)

El diseño está **abierto a la extensión y cerrado a la modificación** en las modalidades de entrega (FR-07 y NFR-06).

En la primera versión (commit «Modalidades de entrega y cálculo del total») el costo se calculaba con un `switch` dentro de `Pedido`. Agregar una modalidad nueva obligaba a modificar `Pedido`, la enumeración `TipoEntrega` y el menú. Desde el commit «Refactor: modalidades de entrega con el patrón Strategy», para agregar una modalidad nueva basta con crear una clase y registrarla en el catálogo; no se toca ninguna clase existente:

```java
public class EntregaNocturna extends EntregaADomicilio {
    public EntregaNocturna() { super(8.0); }
    public String getCodigo() { return "NOCTURNA"; }
    public String getNombre() { return "Entrega nocturna"; }
    public String getDescripcionCosto() { return "8.00 fijo"; }
    protected double calcularRecargo(double subtotal) { return 0; }
}
// En CatalogoModalidades.conModalidadesPorDefecto():
catalogo.registrar(new EntregaNocturna());
```

### 1.3 Principio de inversión de dependencias (DIP)

Los servicios dependen de la **interfaz** `IRepositorio<T>` y no de la clase concreta `RepositorioEnMemoria<T>`.

En la primera versión cada servicio creaba su propio repositorio con `new RepositorioEnMemoria<>()`. En el commit «Refactor: los servicios reciben sus repositorios por la interfaz» se cambió para que lo reciba en el constructor, y `Main` es quien crea los objetos y los conecta:

```java
IRepositorio<Cliente> repositorioClientes = new RepositorioEnMemoria<>();
ClienteService clienteService = new ClienteService(repositorioClientes);
```

Beneficio: si mañana los datos se guardaran en un archivo o en una base de datos, bastaría con escribir otra clase que implemente `IRepositorio` y pasarla en `Main`; los servicios no cambiarían. Es la misma idea que el ejemplo visto en clase de `UserRegistry`, que recibe un `IStorage` sin saber si guarda en una base de datos o en la nube.

### 1.4 Principio de sustitución de Liskov (LSP)

Cualquier `IModalidadEntrega` puede usarse en un `Pedido` sin que el pedido cambie su comportamiento, y cualquier implementación de `IRepositorio` puede usarse en los servicios. Las subclases cumplen el contrato de su interfaz o clase base.

## 2. Patrón de diseño: Strategy

**Qué patrón:** Strategy (Estrategia).

**Dónde se aplicó:** en el subpaquete `model.entrega`.

| Rol del patrón | Clase |
|---|---|
| Estrategia (interfaz) | `IModalidadEntrega` |
| Estrategias concretas | `RetiroEnEstablecimiento`, `EntregaEstandar`, `EntregaExpress` |
| Contexto (quien usa la estrategia) | `Pedido`, en `calcularCostoEntrega()` |
| Registro de estrategias reconocidas | `CatalogoModalidades` |

```java
// Pedido no sabe qué modalidad tiene: solo le pide el costo
public double calcularCostoEntrega() {
    if (modalidad == null) {
        return 0;
    }
    return modalidad.calcularCosto(calcularSubtotal());
}
```

**Qué problema resolvió:** el costo de entrega depende de la modalidad, y el enunciado exige poder agregar modalidades nuevas sin alterar las existentes.

**Por qué fue preferible frente a una solución más directa:** la solución directa era el `switch` de la primera versión:

```java
switch (tipoEntrega) {
    case RETIRO_EN_ESTABLECIMIENTO: return 0;
    case ESTANDAR: return 5;
    case EXPRESS: return 10 + calcularSubtotal() * 0.05;
    default: return 0;
}
```

| Aspecto | Con `switch` (primera versión) | Con Strategy (versión final) |
|---|---|---|
| Agregar una modalidad | Modificar `Pedido`, `TipoEntrega` y el menú | Crear una clase y registrarla |
| Dónde está cada fórmula | Todas juntas dentro de `Pedido` | Cada una en su propia clase |
| Riesgo de romper lo que ya funciona | Alto: se edita código existente | Bajo: no se toca código existente |
| Responsabilidad de `Pedido` | Conoce todas las tarifas | Solo pide el costo |

**Por qué no se usó el patrón State para los estados:** los cuatro estados son fijos según el enunciado y sus reglas son sencillas. Una enumeración con su tabla de transiciones (`EstadoPedido.puedeCambiarA`) resuelve el problema; crear una clase por estado sería agregar complejidad sin beneficio.

## 3. Herencia e interfaces

| Elemento | Tipo | Por qué |
|---|---|---|
| `Entidad` → `Cliente`, `Producto`, `Pedido` | Clase abstracta | Los tres comparten el identificador, su validación y la igualdad por identificador (`equals` y `hashCode`). No tiene sentido crear una "entidad" suelta. |
| `IModalidadEntrega` | Interfaz | Solo define un contrato: cada modalidad calcula su costo a su manera. |
| `EntregaADomicilio` → `EntregaEstandar`, `EntregaExpress` | Clase abstracta | Las dos cobran un costo fijo más un recargo; el cálculo común está en la clase base y cada una define su recargo con el método abstracto `calcularRecargo`. |
| `IRepositorio<T>` | Interfaz | Contrato de almacenamiento independiente de cómo se guarde. |
| `Menu` → `MenuPrincipal`, `MenuClientes`, `MenuProductos`, `MenuPedidos`, `MenuConsultas` | Clase abstracta | Todos repiten el mismo bucle (mostrar opciones, leer, ejecutar, manejar errores); cada menú solo define sus opciones. |

Criterio usado: **interfaz** cuando solo hace falta un contrato; **clase abstracta** cuando además hay código o datos comunes que reutilizar.

**Polimorfismo:** `Pedido` llama a `modalidad.calcularCosto(...)` sin saber qué modalidad es, y `Menu.mostrar()` llama a `imprimirOpciones()` y `ejecutarOpcion(...)`, que cada menú implementa de forma distinta.

## 4. Genéricos

- `IRepositorio<T extends Entidad>` y `RepositorioEnMemoria<T extends Entidad>`: una sola implementación sirve para clientes, productos y pedidos. Sin genéricos habría que escribir tres repositorios casi idénticos o trabajar con `Object` y conversiones de tipo.
- La restricción `T extends Entidad` garantiza que todo lo que se guarda tiene `getId()`, que es la clave del `Map`.
- `Optional<T> buscarPorId(...)` evita devolver `null` cuando algo no existe; los servicios lo convierten en una excepción clara con `orElseThrow`.
- `List<T> buscarPor(Predicate<T> criterio)` permite las consultas por cliente y por estado con una expresión lambda, sin escribir un método distinto en el repositorio para cada consulta.

## 5. Estrategia de manejo de excepciones

**Jerarquía propia.** Todas las excepciones del negocio heredan de `SistemaPedidosException`:

```
SistemaPedidosException
├── DatoInvalidoException
├── IdentificadorDuplicadoException
├── EntidadNoEncontradaException
│   ├── ClienteNoEncontradoException
│   ├── ProductoNoEncontradoException
│   └── PedidoNoEncontradoException
└── PedidoException
    ├── ProductoRepetidoException
    ├── ProductoNoEnPedidoException
    ├── OperacionNoPermitidaException
    ├── PedidoVacioException
    └── ModalidadNoSeleccionadaException
```

**Situaciones excepcionales del enunciado y cómo se representan:**

| Situación (sección 8 del enunciado) | Excepción |
|---|---|
| Cliente inexistente | `ClienteNoEncontradoException` |
| Producto inexistente | `ProductoNoEncontradoException` |
| Pedido inexistente | `PedidoNoEncontradoException` |
| Identificador duplicado | `IdentificadorDuplicadoException` |
| Producto repetido dentro de un pedido | `ProductoRepetidoException` |
| Precio inválido, cantidad inválida, dato vacío | `DatoInvalidoException` |
| Pedido vacío al confirmar | `PedidoVacioException` |
| Pedido sin modalidad de entrega al confirmar | `ModalidadNoSeleccionadaException` |
| Eliminar un producto que no está en el pedido | `ProductoNoEnPedidoException` |
| Operación no permitida para el estado actual, intento de cancelar un pedido confirmado, pedido ya procesado, pedido cancelado | `OperacionNoPermitidaException` |

Las cuatro situaciones de la última fila son casos de una misma regla: la operación no está permitida en el estado actual del pedido. Por eso comparten una excepción y el mensaje indica la operación y el estado (por ejemplo, "No se puede cancelar un pedido en estado CONFIRMADO"). Crear una clase por cada combinación de operación y estado multiplicaría las clases sin cambiar la forma de manejarlas.

**Verificadas (checked).** Heredan de `Exception`, así el compilador obliga a manejar cada error del negocio o a declararlo con `throws`. Esto evita olvidar un caso y que el programa se cierre por un error recuperable (NFR-09).

**Dónde se lanzan (`throw`):**
- En el **modelo**, las reglas propias de cada objeto: precio o cantidad inválidos, producto repetido, operación no permitida por el estado, pedido vacío.
- En los **servicios**, lo que depende de los datos guardados: identificador duplicado y registros inexistentes.
- Los métodos de servicio que pueden fallar de varias formas declaran `throws SistemaPedidosException` y lanzan la subclase específica, como el ejemplo de clase en que `retirar(...)` declara `InventarioException` y lanza `StockInsuficienteException`.

**Dónde se atrapan (`catch`):** en un solo lugar, `Menu.ejecutarConManejoDeErrores`. Primero las excepciones específicas y al final la general:

```java
try {
    ejecutarOpcion(opcion);
} catch (EntidadNoEncontradaException e) {
    System.out.println("Error (no encontrado): " + e.getMessage());
} catch (DatoInvalidoException e) {
    System.out.println("Error (dato inválido): " + e.getMessage());
} catch (SistemaPedidosException e) {
    System.out.println("Error (operación rechazada): " + e.getMessage());
}
```

Un error cancela solo la operación actual y el menú sigue funcionando.

**Errores de escritura del usuario:** si se escribe texto donde se espera un número, `LectorConsola` atrapa la `NumberFormatException` y vuelve a pedir el dato.

**Fin de la entrada:** si la entrada se acaba antes de elegir "Salir" (por ejemplo, cuando los datos vienen de un archivo), `Scanner` lanza `NoSuchElementException`. `Main` la atrapa y el programa termina ordenadamente en lugar de mostrar el error.

No todo se resuelve con excepciones: lo que se puede comprobar con un `if` sencillo (por ejemplo, que una opción del menú esté en rango) se valida directamente.

**Evolución:** la primera versión del modelo (commit «Modelo de clientes y productos») usaba `IllegalArgumentException`. En el commit «Excepciones propias para el registro» se reemplazó por excepciones propias para que cada error exprese qué regla del negocio se incumplió.

## 6. Otras decisiones

- **El total no se guarda.** `calcularTotal()` suma el subtotal y el costo de entrega cada vez que se consulta. Así nunca queda desactualizado al cambiar productos o modalidad (FR-08).
- **Productos del pedido en un `Map`.** La clave es el código del producto, lo que impide repetirlo (FR-04). Se usa `LinkedHashMap` para conservar el orden en que se agregaron.
- **Encapsulamiento.** Los atributos son privados y los que no cambian son `final`. `Pedido.getItems()` devuelve una lista de solo lectura: los productos solo cambian a través de los métodos del pedido, que aplican las reglas.
- **Identificadores de pedidos.** Los asigna `PedidoService` (PED-001, PED-002, ...); los de clientes y productos los escribe el usuario.
- **Montos con `double`.** Se usa `double` por simplicidad y los montos se muestran redondeados a dos decimales. Un sistema de facturación real usaría `BigDecimal` para evitar errores de redondeo, pero la facturación está fuera del alcance del proyecto.
- **Subpaquete `model.entrega`.** Agrupa la familia de modalidades de entrega, que crece de forma independiente al resto del modelo.
