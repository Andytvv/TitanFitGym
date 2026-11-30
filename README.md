# Titan Fit Gym – Sistema de gestión de socios, membresías y control de ingreso

Trabajo final del curso **Algoritmos y Estructuras de Datos** – Universidad Tecnológica del Perú (UTP).

- **Autor:** Andy Ericson Julca Pajuelo
- **Docente:** Anselmo Aniceto Valenzuela Zegarra
- **Sección:** 34773 – Presencial
- **Lenguaje:** Java (Swing) · IDE NetBeans

![Menú principal](docs/02_menu.png)

## Descripción

Sistema de escritorio para el gimnasio Titan Fit Gym (Lima) que reemplaza el registro manual en cuadernos y hojas de cálculo. Permite registrar socios, vender y renovar membresías con boleta, controlar el ingreso en recepción validando automáticamente la membresía y generar reportes.

## Estructuras de datos y algoritmos

| Estructura / algoritmo | Uso en el sistema | Complejidad |
|---|---|---|
| `ListaEnlazada<T>` | Padrón de socios, pagos y asistencias | agregar O(1), eliminar O(n) |
| `ArbolSocios` (ABB) | Búsqueda de socios por DNI | O(log n) en promedio |
| `ColaIngreso<T>` (FIFO) | Fila de socios en recepción | encolar / desencolar O(1) |
| `PilaHistorial<T>` (LIFO) | Historial de operaciones | apilar / desapilar O(1) |
| QuickSort | Ordenar socios por apellidos | O(n log n) promedio |
| Inserción | Reporte de vencimientos | O(n²) peor caso |
| Búsqueda binaria | Buscar socio por apellidos | O(log n) |

## Estructura del proyecto

```
TitanFitGym/
├── src/
│   ├── Imagenes/    → logo e ilustración (diseñados en Canva)
│   ├── Modelo/      → estructuras de datos y clases del negocio
│   ├── Vista/       → ventanas Swing
│   └── Principal/   → P_Principal (método main)
├── docs/            → capturas y diagrama de clases
└── nbproject/       → configuración de NetBeans
```

![Diagrama de clases](docs/diagrama_clases.png)

## Cómo ejecutarlo

1. En NetBeans: **File → Open Project** y seleccionar la carpeta `TitanFitGym`.
2. Ejecutar la clase principal `Principal.P_Principal` (F6).

Desde la terminal (Java 8 o superior):

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
cp -r src/Imagenes build/classes/
java -cp build/classes Principal.P_Principal
```

### Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | Administrador |
| recepcion | recep123 | Recepcionista |

Al ejecutarlo por primera vez, el sistema carga 8 socios de ejemplo con sus pagos para la demostración. Los datos se guardan en archivos de texto, por lo que se conservan al cerrar y volver a abrir el sistema.

## Capturas

| Login | Socios |
|---|---|
| ![Login](docs/01_login.png) | ![Socios](docs/03_socios.png) |

| Pagos y boleta | Control de ingreso (cola) |
|---|---|
| ![Pagos](docs/05_pagos.png) | ![Ingreso](docs/06_ingreso.png) |

| Vencimientos | Recaudación por plan |
|---|---|
| ![Vencimientos](docs/07_vencimientos.png) | ![Gráfico](docs/08_grafico.png) |
