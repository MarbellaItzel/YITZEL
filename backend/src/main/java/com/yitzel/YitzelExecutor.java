
package com.yitzel;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class YitzelExecutor {

    public static void main(String[] args) {

        try {
            // Recibir el código fuente por entrada estándar
            BufferedReader lector = new BufferedReader(
                new InputStreamReader(
                    System.in, StandardCharsets.UTF_8
                )
            );

            StringBuilder codigo = new StringBuilder();
            String linea;

            while ((linea = lector.readLine()) != null) {
                codigo.append(linea).append("\n");
            }

            // Crear el analizador léxico
            yitzelLexer lexer = new yitzelLexer(
                CharStreams.fromString(codigo.toString())
            );

            // Detectar errores léxicos y sintácticos
            BaseErrorListener errores = new BaseErrorListener() {
                @Override
                public void syntaxError(
                    Recognizer<?, ?> recognizer,
                    Object offendingSymbol,
                    int line,
                    int charPositionInLine,
                    String msg,
                    RecognitionException e
                ) {
                    throw new RuntimeException(
                        "Error en línea " + line + ": " + msg
                    );
                }
            };

            lexer.removeErrorListeners();
            lexer.addErrorListener(errores);

            CommonTokenStream tokens =
                new CommonTokenStream(lexer);

            yitzelParser parser = new yitzelParser(tokens);

            parser.removeErrorListeners();
            parser.addErrorListener(errores);

            // Analizar el programa
            yitzelParser.ProgramContext tree = parser.program();

            // Ejecutar con el Visitor original
            yitzelCustomVisitor visitor =
                new yitzelCustomVisitor();

            visitor.visit(tree);

        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
