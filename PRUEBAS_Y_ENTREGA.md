# Pruebas y guía de entrega de YITZEL

## Evidencias de funcionamiento

| # | Evidencia | Resultado observado |
|---|---|---|
| 1 | [Ejecución correcta](evidencias/01-ejecucion-correcta.png) | El programa realiza la operación `10 + 5` y muestra `15`. |
| 2 | [Error semántico](evidencias/02-error-semantico.png) | Detecta incompatibilidad entre `units` y `STRING`. |
| 3 | [Error sintáctico](evidencias/03-error-sintactico.png) | ANTLR4 identifica que falta el delimitador `;)`. |
| 4 | [Error léxico](evidencias/04-error-lexico.png) | ANTLR4 detecta el carácter inválido `@`. |
| 5 | [Ciclo monitor](evidencias/05-ciclo-monitor.png) | Muestra `1`, `2`, `3` y `Ciclo terminado`. |
| 6 | [Ciclo scan](evidencias/06-ciclo-scan.png) | Recorre los caracteres de `A123`. |
| 7 | [Procesos y retorno](evidencias/07-procesos.png) | Muestra `Total de productos: 100`. |
| 8 | [Importación y ejecución](evidencias/08-importacion-y-ejecucion.png) | Se recupera el programa y se ejecuta correctamente. |
| 9 | [Ejemplo del tutorial](evidencias/09-ejemplo-tutorial.png) | Muestra `Bienvenido a YITZEL`. |
| 10 | [Límite de ejecución](evidencias/10-limite-ejecucion.png) | Detecta cuando un programa supera los 5 segundos. |
| 11 | [Recuperación del servidor](evidencias/11-recuperacion-servidor.png) | El servidor ejecuta correctamente otro programa después del límite de tiempo. |

También se comprobó el funcionamiento del botón **Probar código**, que permite cargar ejemplos del tutorial directamente en el editor.

Se realizaron pruebas de importación y exportación de archivos. Queda por confirmar formalmente que el archivo descargado conserva la extensión `.anit`.

## Verificación de las diez lecciones

| N.º | Lección | Resultado |
|---|---|---|
| 01 | Introducción | Aprobada |
| 02 | Sintaxis y bloques | Aprobada: `Hay cajas` |
| 03 | Tipos de datos | Aprobada: `Teclado` |
| 04 | Variables | Aprobada: `15` |
| 05 | Operadores | Aprobada: `10`, `true`, `stock 10` |
| 06 | Condicionales | Aprobada: `Inventario suficiente` |
| 07 | Ciclo monitor | Aprobada: `1`, `2`, `3` |
| 08 | Ciclo scan | Aprobada: `a`, `b`, `c` |
| 09 | Salida con report | Aprobada: `Mouse`, `8` |
| 10 | Procesos y retorno | Aprobada: `10` |

Los ejemplos fueron ejecutados mediante el editor web, utilizando la API Java y el intérprete original desarrollado con ANTLR4 y Visitor.

## Actividades completadas

- [x] Desarrollar los tres módulos: Inicio, Aprende y Editor.
- [x] Integrar el frontend con la API Java.
- [x] Ejecutar las diez lecciones del tutorial.
- [x] Comprobar los errores léxicos, sintácticos y semánticos.
- [x] Probar estructuras de control y procesos.
- [x] Probar importación y exportación de archivos.
- [x] Verificar la visualización móvil a 400 px.
- [x] Incorporar el backend Java actualizado al proyecto.
- [x] Probar el límite de ejecución y la recuperación del servidor.
- [x] Preparar la documentación y las evidencias.

## Verificaciones y entrega pendientes

- [ ] Confirmar la extensión `.anit` del archivo exportado.
- [ ] Comprobar las rutas de `Main.java` desde la carpeta final.
- [ ] Crear el repositorio GitHub y subir el proyecto.
- [ ] Realizar la demostración final ante la maestra.

## Comandos para GitHub

Ejecutar desde la carpeta principal del proyecto:

```bash
git init
git add .
git commit -m "Plataforma educativa YITZEL con API Java"
git branch -M main
git remote add origin URL_REAL_DEL_REPOSITORIO
git push -u origin main
```

Antes de ejecutar `git remote add origin`, sustituir `URL_REAL_DEL_REPOSITORIO` por la dirección del repositorio creado en GitHub.

## Demostración final

1. Presentar la página de Inicio y explicar el propósito de YITZEL.
2. Mostrar el tutorial interactivo y las diez lecciones.
3. Utilizar el botón **Probar código** para abrir un ejemplo en el editor.
4. Ejecutar un programa de Fibonacci, una tabla de multiplicar o una calculadora.
5. Mostrar un error semántico utilizando `units cajas <- "Hola"`.
6. Exportar un archivo `.anit`, limpiar el editor, importarlo nuevamente y ejecutarlo.
7. Explicar cómo la API REST comunica la página web con el intérprete Java.
8. Mostrar que los resultados provienen del Visitor original y no de una simulación en JavaScript.

## Conclusión

La plataforma YITZEL integra una página de presentación, un tutorial interactivo y un editor de código conectado a una API REST desarrollada en Java.

El sistema utiliza el intérprete original basado en ANTLR4 y el patrón Visitor. Las pruebas realizadas demuestran la ejecución de programas, la detección de errores, el funcionamiento de las estructuras de control y la comunicación entre el frontend y el backend.

La plataforma funciona en un entorno local y permite aprender y ejecutar programas escritos en el lenguaje YITZEL.