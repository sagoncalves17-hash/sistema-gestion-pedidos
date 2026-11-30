# Sistema de Gestión de Pedidos y Entregas

Proyecto final de **Programación Orientada a Objetos** (UCAB).

Aplicación de consola en Java para gestionar los clientes, los productos, los pedidos y las modalidades de entrega de una empresa que comercializa y distribuye productos. Toda la información se guarda en memoria mientras el programa está en ejecución.

> Estado: **en desarrollo**.

## Requisitos

- JDK 17 o superior (probado con Java 21).
- IntelliJ IDEA (opcional: también se puede compilar desde la terminal).

## Estructura prevista

```
src/edu/ucab/app/
├── model/        conceptos del dominio: clientes, productos y pedidos
├── service/      reglas del negocio y coordinación de las operaciones
├── repository/   almacenamiento temporal en memoria
├── exception/    excepciones propias de la aplicación
└── console/      menús y punto de entrada (Main)
```

## Cómo ejecutar

Abrir la carpeta del proyecto en IntelliJ IDEA, configurar el JDK si lo pide y ejecutar la clase `edu.ucab.app.console.Main`.
