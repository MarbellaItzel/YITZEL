# YITZEL — Plataforma de aprendizaje y ejecución de programas

**Asignatura:** Lenguajes y Autómatas II  
**Proyecto:** Plataforma web para el lenguaje YITZEL (`.anit`)  
**Entorno de entrega:** ejecución local.

## Descripción

YITZEL es un lenguaje de programación orientado a operaciones relacionadas con almacenes e inventarios. La plataforma permite aprender sus instrucciones y escribir programas que se interpretan mediante el **intérprete original Java, ANTLR4 y Visitor**. Su interfaz conserva tres módulos:

1. **Inicio:** presentación del lenguaje, características y accesos a tutorial y editor.
2. **Aprende:** diez lecciones con explicaciones y ejemplos, enlazadas al editor por «Probar código».
3. **Editor:** entrada de código, ejecución real por API Java, consola, importación/exportación `.anit`, limpieza y ejemplos.

## Arquitectura

```text
Navegador (HTML/CSS/JS, Live Server :5500)
        | HTTP POST /api/ejecutar (texto UTF-8)
        v
YitzelServer.java (API HTTP local :8080)
        | proceso Java independiente / límite de ejecución
        v
YitzelExecutor.java (entrada estándar)
        | Lexer + Parser (ANTLR4 4.9.2)
        v
yitzelCustomVisitor.java + Simbolo.java (intérprete original)
        | salida report / errores
        v
Respuesta JSON {"ok": boolean, "resultado": string} -> consola web
```

`GET /api/estado` permite verificar la disponibilidad del servidor.

## Tecnologías

- Frontend: HTML5, CSS3 y JavaScript sin framework adicional.
- Backend: Java (JDK 23 usado en las pruebas del equipo), servidor HTTP del módulo `jdk.httpserver`.
- Intérprete: ANTLR4 4.9.2, patrón Visitor y Maven.
- Desarrollo y control de versiones: Visual Studio Code, Live Server y Git/GitHub.

## Estructura del proyecto

```text
YITZEL/
├── frontend/                   # index.html, styles.css, script.js
├── backend/                    # Proyecto Maven, API e intérprete Java
│   ├── pom.xml
│   └── src/main/
│       ├── antlr4/com/yitzel/yitzel.g4
│       └── java/com/yitzel/
│           ├── Main.java
│           ├── Simbolo.java
│           ├── yitzelCustomVisitor.java
│           ├── YitzelServer.java
│           └── YitzelExecutor.java
├── evidencias/
├── README.md
└── PRUEBAS_Y_ENTREGA.md
```


**Proyecto completo:** Este repositorio incluye el frontend,
el backend Java, la gramática ANTLR4, el Visitor original,
la API REST, la documentación y las evidencias de pruebas.

La plataforma fue probada en un entorno local utilizando
Visual Studio Code, Java y Live Server.

## Instalación y ejecución local (Windows)

1. Instala un JDK compatible (se probó con JDK 23), Maven y VS Code con Live Server.
2. Abre la carpeta **backend** como proyecto Maven. Comprueba que `pom.xml` conserve ANTLR4 4.9.2 y tenga configurado el compilador con `release` 17 y el módulo `jdk.httpserver` conforme a tu versión funcional.
3. Inicia la clase `com.yitzel.YitzelServer` desde VS Code y mantenla ejecutándose.
4. Verifica en el navegador `http://127.0.0.1:8080/api/estado` que responda «Servidor YITZEL funcionando».
5. Abre `frontend/index.html` con **Live Server**, en `http://127.0.0.1:5500` (o `http://localhost:5500`).
6. Abre **Editor**, escribe:

```text
units cajas <- 10
report <- cajas + 5
```

7. Pulsa **Ejecutar**. La consola web debe mostrar `15`.

**Nota:** El frontend envía `text/plain; charset=utf-8`, aunque la respuesta de la API es JSON. Si Live Server usa otro puerto, será necesario ajustar los orígenes autorizados en `YitzelServer.configurarCORS()`.

## Funcionalidades del lenguaje documentadas

- `units` (entero), `price` (decimal), `label` (texto), `status` (booleano).
- `available` y `empty` como literales booleanos.
- Asignación `<-`, operadores `+`, `-`, `*`, `/`, `<`, `>`, `==`, `<=`, `>=`.
- Condiciones `check` / `otherwise`; repetición `monitor`; recorrido `scan`.
- Procesos `process`, argumentos y retorno `deliver ->>`; salida `report <-`.
- No se define una instrucción para entrada por teclado ni operadores lógicos `&&`/`||` en la gramática compartida.

## Adaptaciones técnicas para la web

El intérprete del lenguaje y su gramática se conservan; el equipo eliminó mensajes **de depuración** para que la salida normal corresponda a `report`. Se creó `YitzelExecutor` para leer el código por entrada estándar y comunicar errores de análisis/ejecución. Se añadió `YitzelServer` para recibir código fuente mediante HTTP, iniciar el ejecutor en un proceso separado y regresar el resultado o error como JSON. La API tiene una restricción de 5 segundos por ejecución y controles básicos sobre tamaño de entrada/salida.

Estas adaptaciones son de integración: no sustituyen la gramática ni implementan una simulación de resultados en JavaScript. Las capturas en `evidencias/` muestran pruebas realizadas en la máquina del equipo.

## Seguridad y límites

El servidor está configurado para uso **local** en `127.0.0.1:8080`. El límite de 5 segundos es una mitigación básica, no un sandbox completo; no publicar la API ni exponerla a usuarios externos sin medidas adicionales de aislamiento y recursos. Los resultados pueden contener salidas previas a un error semántico, como se observó en pruebas.

## Evidencias y validación

Se verificaron las diez lecciones del tutorial mediante
la ejecución de sus ejemplos en el editor web de YITZEL.
También se realizaron pruebas de errores léxicos,
sintácticos y semánticos, estructuras de control,
procesos, comunicación con la API Java y límite
de ejecución.
Se comprobó la visualización responsiva del editor
en una ventana de 400 píxeles de ancho.

## Equipo de desarrollo

**Proyecto:** YITZEL — Plataforma de aprendizaje y ejecución de programas

**Asignatura:** Lenguajes y Autómatas II

**Integrantes:**
- Roman Valdovinos Marbella Itzel
- Villa Diaz Ana Yuritzi


**Docente:** Nuñez Gonzales Alma Lilia

**Fecha:** 03 de Diciembre de 2026

## Repositorio

El código fuente completo de YITZEL se encuentra disponible en este repositorio de GitHub.