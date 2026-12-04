package com.yitzel;

import java.util.Arrays;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class Main {

    static {
        System.setProperty("sun.java2d.noddraw", "true");
        System.setProperty("sun.java2d.opengl", "false");
    }

    private static final String DIRBASE = "src/test/resources/";

    public static void main(String[] args) throws Exception {
        
        String file = "test.anit";
        
        CharStream in = CharStreams.fromFileName(DIRBASE + file);
        yitzelLexer lexer = new yitzelLexer(in);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        yitzelParser parser = new yitzelParser(tokens);
        yitzelParser.ProgramContext tree = parser.program();

        try {
            SwingUtilities.invokeAndWait(() -> {
                TreeViewer viewer = new TreeViewer(Arrays.asList(parser.getRuleNames()), tree);
                JFrame frame = new JFrame("Árbol Sintáctico - " + file);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.add(new JScrollPane(viewer));
                frame.setSize(1000, 800);
                frame.setVisible(true);
            });
        } catch (Exception e) {
           System.err.println("Error al abrir el árbol sintáctico: " + e.getMessage());
        }

        yitzelCustomVisitor visitor = new yitzelCustomVisitor();

        visitor.visit(tree);


    }
}