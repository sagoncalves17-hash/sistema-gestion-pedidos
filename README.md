# Sistema de Gestión de Pedidos y Entregas

Proyecto final de **Programación Orientada a Objetos** (UCAB).

Aplicación de consola en Java para gestionar los clientes, los productos, los pedidos y las modalidades de entrega de una empresa que comercializa y distribuye productos. Toda la información se guarda en memoria mientras el programa está en ejecución.

## Integrantes

| Integrante | Responsabilidad principal |
|---|---|
| Roberto Ferrer | Historias de usuario (HU-01 a HU-05) y modelo de dominio |
| Gabriel Freay | Diseño preliminar, excepciones, estados, consultas y DIP en servicios |
| Raymond Hannawi | Historias de usuario (HU-06 a HU-12), PedidoService y patrón Strategy |
| Samuel Goncalves | Estructura inicial, repositorio genérico, consola, pruebas, diagramas y documentación |

## Requisitos

- JDK 17 o superior (probado con Java 21).
- No usa bibliotecas externas.

## Cómo compilar y ejecutar

### Con IntelliJ IDEA

1. Elegir **File > Open** y abrir la carpeta del proyecto.
2. Si IntelliJ indica que falta el JDK, configurarlo en **File > Project Structure > Project > SDK** (versión 17 o superior).
3. Abrir `src/edu/ucab/app/console/Main.java` y ejecutar el método `main` con el botón **Run**.

### Desde la terminal

En la carpeta del proyecto (los mismos comandos sirven en Windows, macOS y Linux):

```
javac -encoding UTF-8 -d out -sourcepath src src/edu/ucab/app/console/Main.java
java -cp out edu.ucab.app.console.Main
```

El primer comando compila todas las clases en la carpeta `out`; el segundo inicia la aplicación.

## Uso

Menú principal:

```
1. Clientes      Registrar y listar clientes
2. Productos     Registrar y listar productos
3. Pedidos       Crear pedidos, agregar y eliminar productos, elegir la modalidad
                 de entrega, ver el detalle, confirmar, procesar y cancelar
4. Consultas     Buscar un pedido, ver todos, ver los de un cliente o por estado
5. Cargar datos de ejemplo
0. Salir
```

- Los clientes se identifican por su cédula o RIF y los productos por un código que escribe el usuario. Los pedidos reciben un identificador automático: `PED-001`, `PED-002`, ...
- Los precios aceptan punto o coma decimal (`2.50` o `2,50`).
- Si una operación no se puede realizar, el programa muestra un mensaje que empieza con "Error", explica el motivo y sigue funcionando.

### Datos de ejemplo

La opción 5 del menú principal carga datos para probar el sistema sin escribirlos a mano. Solo se puede usar cuando todavía no hay datos registrados.

- Clientes: `V-12345678` Ana Pérez, `V-23456789` Luis Gómez y `J-30123456-7` Comercial El Sol C.A.
- Productos: `P001` a `P005`.
- Un pedido en cada estado: `PED-001` CREADO, `PED-002` CONFIRMADO, `PED-003` PROCESADO y `PED-004` CANCELADO.

Ejemplo de recorrido: cargar los datos de ejemplo (5), entrar en Pedidos (3), ver el detalle de `PED-001` (5), confirmarlo (6) y luego, en Consultas (4), ver los pedidos por estado (4).

## Estructura del proyecto

```
src/edu/ucab/app/
├── model/          conceptos del dominio y sus reglas
│   └── entrega/    modalidades de entrega (patrón Strategy)
├── service/        coordinación de las operaciones del sistema
├── repository/     almacenamiento temporal en memoria
├── exception/      excepciones propias del negocio
└── console/        menús, lectura de datos y punto de entrada (Main)
docs/               documentación del proyecto
```

| Paquete | Responsabilidad | Componentes principales |
|---|---|---|
| `model` | Representa los conceptos del dominio y protege sus reglas: precio válido, producto no repetido en un pedido, transiciones de estado permitidas. | `Entidad`, `Cliente`, `Producto`, `Pedido`, `ItemPedido`, `EstadoPedido` |
| `model.entrega` | Modalidades de entrega; cada una calcula su propio costo. Es un subpaquete porque forma una familia de clases que crece por separado. | `IModalidadEntrega`, `EntregaADomicilio`, `CatalogoModalidades` |
| `service` | Coordina las operaciones: busca clientes y productos, evita identificadores duplicados y le pide al pedido que aplique sus reglas. | `ClienteService`, `ProductoService`, `PedidoService` |
| `repository` | Guarda y recupera los objetos en memoria. | `IRepositorio<T>`, `RepositorioEnMemoria<T>` |
| `exception` | Excepciones propias que indican qué regla del negocio se incumplió. | `SistemaPedidosException` y sus subclases |
| `console` | Interacción con el usuario: menús, lectura de datos y presentación de resultados. No contiene reglas del negocio. | `Main`, `Menu` y sus subclases, `LectorConsola`, `VistaPedidos`, `DatosDeEjemplo` |

**Flujo de una operación.** Al confirmar un pedido, `MenuPedidos` lee el identificador y llama a `PedidoService.confirmarPedido`. El servicio busca el pedido en el repositorio y llama a `Pedido.confirmar()`, que verifica el estado, los productos y la modalidad de entrega. Si alguna regla no se cumple, el pedido lanza una excepción que `Menu` atrapa y muestra como mensaje de error; si todo está bien, el pedido pasa a CONFIRMADO y el menú muestra el total a pagar.

## Documentación

- [Historias de usuario](docs/historias-de-usuario.pdf)
- [Diseño preliminar](docs/diseno-preliminar.pdf)
- [Diagrama de clases](docs/diagrama-de-clases.pdf)
- [Decisiones de diseño](docs/decisiones-de-diseno.pdf)
- [Pruebas funcionales](docs/pruebas-funcionales.pdf)
- [Documento final del proyecto](docs/Documento_Final.docx)
