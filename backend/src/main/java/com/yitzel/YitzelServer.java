
package com.yitzel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class YitzelServer {

    private static final int PUERTO = 8080;
    private static final int LIMITE_CODIGO = 65536;
    private static final int LIMITE_SALIDA = 65536;
    private static final int TIEMPO_MAXIMO = 5;

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", PUERTO), 0
        );

        server.createContext("/api/estado", exchange -> {
            if (!exchange.getRequestMethod().equals("GET")) {
                responder(exchange, 405, "Metodo no permitido", false);
                return;
            }

            responder(exchange, 200,
                "Servidor YITZEL funcionando", false);
        });

        server.createContext("/api/ejecutar", exchange -> {

            configurarCORS(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equals("POST")) {
                responder(exchange, 405,
                    "Metodo no permitido", true);
                return;
            }

            try {
                byte[] datos = leerLimitado(
                    exchange.getRequestBody(), LIMITE_CODIGO
                );

                String codigo = new String(
                    datos, StandardCharsets.UTF_8
                );

                if (codigo.trim().isEmpty()) {
                    responder(exchange, 400,
                        "El codigo esta vacio", true);
                    return;
                }

                ejecutarCodigo(exchange, codigo);

            } catch (IOException e) {
                responder(exchange, 413,
                    "Codigo demasiado grande o invalido", true);
            }
        });

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("Servidor YITZEL iniciado");
        System.out.println(
            "http://127.0.0.1:8080/api/estado"
        );
    }

    private static void ejecutarCodigo(
        HttpExchange exchange, String codigo
    ) throws IOException {

        String java = Paths.get(
            System.getProperty("java.home"),
            "bin", "java"
        ).toString();

        String classpath = System.getProperty("java.class.path");

        
        ProcessBuilder pb = new ProcessBuilder(
            java,
            "-Dfile.encoding=UTF-8",
            "-Dstdout.encoding=UTF-8",
            "-Dstderr.encoding=UTF-8",
            "-cp",
            classpath,
            "com.yitzel.YitzelExecutor"
        );


        pb.redirectErrorStream(true);

        Process proceso = null;
        ExecutorService lector = Executors.newSingleThreadExecutor();
        Future<byte[]> salidaFutura = null;

        try {
            proceso = pb.start();

            final Process procesoActual = proceso;

            salidaFutura = lector.submit(() ->
                leerLimitado(
                    procesoActual.getInputStream(),
                    LIMITE_SALIDA
                )
            );

            try (OutputStream entrada = proceso.getOutputStream()) {
                entrada.write(
                    codigo.getBytes(StandardCharsets.UTF_8)
                );
            }

            boolean terminado = proceso.waitFor(
                TIEMPO_MAXIMO, TimeUnit.SECONDS
            );

            if (!terminado) {
                proceso.destroyForcibly();

                responder(exchange, 408,
                    "Tiempo maximo de ejecucion excedido (5 segundos)",
                    true);
                return;
            }

            String salida = new String(
                salidaFutura.get(2, TimeUnit.SECONDS),
                StandardCharsets.UTF_8
            );

            boolean correcto = proceso.exitValue() == 0;

            responder(exchange, 200, salida, !correcto);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responder(exchange, 500,
                "Ejecucion interrumpida", true);

        } catch (Exception e) {
            responder(exchange, 500,
                "Error al ejecutar YITZEL: " + e.getMessage(),
                true);

        } finally {
            if (proceso != null && proceso.isAlive()) {
                proceso.destroyForcibly();
            }
            if (salidaFutura != null) {
                salidaFutura.cancel(true);
            }
            lector.shutdownNow();
        }
    }

    private static byte[] leerLimitado(
        InputStream entrada, int limite
    ) throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] bloque = new byte[4096];
        int leidos;

        while ((leidos = entrada.read(bloque)) != -1) {
            if (buffer.size() + leidos > limite) {
                throw new IOException("Limite excedido");
            }
            buffer.write(bloque, 0, leidos);
        }

        return buffer.toByteArray();
    }

    private static void configurarCORS(HttpExchange exchange) {
        String origen = exchange.getRequestHeaders()
            .getFirst("Origin");

        if ("http://127.0.0.1:5500".equals(origen)
            || "http://localhost:5500".equals(origen)
            || "http://127.0.0.1:5501".equals(origen)
            || "http://localhost:5501".equals(origen)) {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", origen
            );
        }

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Methods", "GET, POST, OPTIONS"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Headers", "Content-Type"
        );
    }

    private static void responder(
        HttpExchange exchange,
        int estado,
        String mensaje,
        boolean error
    ) throws IOException {

        String json = "{"
            + "\"ok\":" + (!error) + ","
            + "\"resultado\":\"" + escaparJSON(mensaje) + "\""
            + "}";

        byte[] datos = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(estado, datos.length);

        try (OutputStream salida = exchange.getResponseBody()) {
            salida.write(datos);
        }
    }

    private static String escaparJSON(String texto) {
        StringBuilder resultado = new StringBuilder();

        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"':
                    resultado.append("\\\"");
                    break;
                case '\\':
                    resultado.append("\\\\");
                    break;
                case '\n':
                    resultado.append("\\n");
                    break;
                case '\r':
                    resultado.append("\\r");
                    break;
                case '\t':
                    resultado.append("\\t");
                    break;
                default:
                    if (c < 32) {
                        resultado.append(
                            String.format("\\u%04x", (int) c)
                        );
                    } else {
                        resultado.append(c);
                    }
            }
        }

        return resultado.toString();
    }
}
