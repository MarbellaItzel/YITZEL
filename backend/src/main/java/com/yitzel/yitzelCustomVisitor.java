package com.yitzel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.antlr.v4.runtime.tree.TerminalNode;

import com.yitzel.yitzelParser.AddSubContext;
import com.yitzel.yitzelParser.AssignmentContext;
import com.yitzel.yitzelParser.AtomContext;
import com.yitzel.yitzelParser.AtomExprContext;
import com.yitzel.yitzelParser.CheckStmtContext;
import com.yitzel.yitzelParser.DeclarationContext;
import com.yitzel.yitzelParser.DeliverStmtContext;
import com.yitzel.yitzelParser.MonitorStmtContext;
import com.yitzel.yitzelParser.MulDivContext;
import com.yitzel.yitzelParser.ParensContext;
import com.yitzel.yitzelParser.ProcessCallContext;
import com.yitzel.yitzelParser.ProcessDeclContext;
import com.yitzel.yitzelParser.ProgramContext;
import com.yitzel.yitzelParser.RelationalContext;
import com.yitzel.yitzelParser.ReportStmtContext;
import com.yitzel.yitzelParser.ScanStmtContext;
import com.yitzel.yitzelParser.StatementContext;

public class yitzelCustomVisitor extends yitzelBaseVisitor<Simbolo> {

    public static class DeliverException extends RuntimeException {
        public final Simbolo valor;
        public DeliverException(Simbolo valor) {
            super("deliver");
            this.valor = valor;
        }
    }

    public final HashMap<String, Simbolo> tablaSimbolos = new HashMap<>();
    public final HashMap<String, ProcessDeclContext> tablaProcesos = new HashMap<>();
    private final ArrayList<HashMap<String, Simbolo>> pilaLocales = new ArrayList<>();

    public void limpiar() {
        tablaSimbolos.clear();
        tablaProcesos.clear();
        pilaLocales.clear();
    }

    private HashMap<String, Simbolo> tablaActual() {
        return pilaLocales.isEmpty() ? tablaSimbolos
                : pilaLocales.get(pilaLocales.size() - 1);
    }

    private Simbolo buscar(String id) {
        Simbolo s = tablaActual().get(id);
        if (s != null) return s;
        for (int i = pilaLocales.size() - 1; i >= 0; i--) {
            s = pilaLocales.get(i).get(id);
            if (s != null) return s;
        }
        return tablaSimbolos.get(id);
    }

    private void asignar(String id, Simbolo valor) {
        if (tablaActual().containsKey(id)) {
            tablaActual().put(id, valor);
        } else {
            for (int i = pilaLocales.size() - 1; i >= 0; i--) {
                if (pilaLocales.get(i).containsKey(id)) {
                    pilaLocales.get(i).put(id, valor);
                    return;
                }
            }
            if (tablaSimbolos.containsKey(id)) {
                tablaSimbolos.put(id, valor);
            } else {
                tablaActual().put(id, valor);
            }
        }
    }

    private Simbolo.TipoDato tipoDesdeToken(String tipoToken, int linea) {
        switch (tipoToken) {
            case "units":  return Simbolo.TipoDato.INT;
            case "price":  return Simbolo.TipoDato.FLOAT;
            case "label":  return Simbolo.TipoDato.STRING;
            case "status": return Simbolo.TipoDato.BOOLEAN;
        }
        throw new RuntimeException("Error en línea " + linea + ": Tipo de dato desconocido.");
    }

    @Override
    public Simbolo visitProgram(ProgramContext ctx) {
        for (ProcessDeclContext p : ctx.processDecl()) {
            tablaProcesos.put(p.ID().getText(), p);
        }
        Simbolo result = null;
        for (StatementContext st : ctx.statement()) {
            result = visit(st);
        }
        return result;
    }

    @Override
    public Simbolo visitProcessDecl(ProcessDeclContext ctx) {
        tablaProcesos.put(ctx.ID().getText(), ctx);
        return null;
    }

    @Override
    public Simbolo visitStatement(StatementContext ctx) {
        if (ctx.declaration()  != null) return visit(ctx.declaration());
        if (ctx.assignment()   != null) return visit(ctx.assignment());
        if (ctx.checkStmt()    != null) return visit(ctx.checkStmt());
        if (ctx.monitorStmt()  != null) return visit(ctx.monitorStmt());
        if (ctx.scanStmt()     != null) return visit(ctx.scanStmt());
        if (ctx.reportStmt()   != null) return visit(ctx.reportStmt());
        if (ctx.deliverStmt()  != null) return visit(ctx.deliverStmt());
        if (ctx.processCall()  != null) return visit(ctx.processCall());
        return null;
    }

    @Override
    public Simbolo visitDeclaration(DeclarationContext ctx) {
        String tipoToken = ctx.type().getText();
        String id = ctx.ID().getText();
        int linea = ctx.getStart().getLine();
        Simbolo.TipoDato tipo = tipoDesdeToken(tipoToken, linea);

        if (tablaActual().containsKey(id) || tablaSimbolos.containsKey(id)) {
            throw new RuntimeException("Error en línea " + linea + ": La variable '" + id + "' ya ha sido declarada.");
        }

        Simbolo valor = visit(ctx.expression());
        if (valor == null) {
            throw new RuntimeException("Error en línea " + linea + ": Expresión nula en declaración.");
        }
        if (valor.tipo != tipo) {
            if (tipo == Simbolo.TipoDato.FLOAT && valor.tipo == Simbolo.TipoDato.INT) {
                valor = new Simbolo(Simbolo.TipoDato.FLOAT, ((Integer) valor.valor).floatValue());
            } else {
                throw new RuntimeException("Error en línea " + linea + ": No se puede declarar variable de tipo " + tipo + " con valor de tipo " + valor.tipo + ".");
            }
        }
        tablaActual().put(id, new Simbolo(tipo, valor.valor));
        return null;
    }

    @Override
    public Simbolo visitAssignment(AssignmentContext ctx) {
        String id = ctx.ID().getText();
        int linea = ctx.getStart().getLine();
        Simbolo valor = visit(ctx.expression());
        Simbolo varDecl = buscar(id);

        if (varDecl == null) {
            throw new RuntimeException("Error en línea " + linea + ": Variable '" + id + "' no declarada.");
        }
        if (valor == null) {
            throw new RuntimeException("Error en línea " + linea + ": Expresión nula en asignación.");
        }
        if (varDecl.tipo != valor.tipo) {
            if (varDecl.tipo == Simbolo.TipoDato.FLOAT && valor.tipo == Simbolo.TipoDato.INT) {
                valor = new Simbolo(Simbolo.TipoDato.FLOAT, ((Integer) valor.valor).floatValue());
            } else {
                throw new RuntimeException("Error en línea " + linea + ": No se puede asignar tipo " + valor.tipo + " a variable de tipo " + varDecl.tipo + ".");
            }
        }
        asignar(id, new Simbolo(varDecl.tipo, valor.valor));
        return valor;
    }

    @Override
    public Simbolo visitCheckStmt(CheckStmtContext ctx) {
        int linea = ctx.getStart().getLine();
        Simbolo cond = visit(ctx.expression());
        // ESTO HACE QUE TRUENE SI NO ES BOOLEANO
        if (cond == null || cond.tipo != Simbolo.TipoDato.BOOLEAN) {
            throw new RuntimeException("Error en línea " + linea + ": La condición de 'check' debe ser booleana.");
        }
        boolean resultado = (Boolean) cond.valor;
        boolean enOtherwise = false;
        
        for (int i = 0; i < ctx.getChildCount(); i++) {
            Object child = ctx.getChild(i);
            if (child instanceof TerminalNode) {
                if (((TerminalNode) child).getSymbol().getType() == yitzelParser.OTHERWISE) {
                    enOtherwise = true;
                }
            } else if (child instanceof StatementContext) {
                if (resultado && !enOtherwise) {
                    visit((StatementContext) child);
                } else if (!resultado && enOtherwise) {
                    visit((StatementContext) child);
                }
            }
        }
        return new Simbolo(Simbolo.TipoDato.BOOLEAN, resultado);
    }

    @Override
    public Simbolo visitMonitorStmt(MonitorStmtContext ctx) {
        int linea = ctx.getStart().getLine();
        while (true) {
            Simbolo cond = visit(ctx.expression());
            // ESTO HACE QUE TRUENE SI NO ES BOOLEANO
            if (cond == null || cond.tipo != Simbolo.TipoDato.BOOLEAN) {
                throw new RuntimeException("Error en línea " + linea + ": La condición de 'monitor' debe ser booleana.");
            }
            if (!(Boolean) cond.valor) break;
            for (StatementContext st : ctx.statement()) {
                visit(st);
            }
        }
        return null;
    }

    @Override
    public Simbolo visitScanStmt(ScanStmtContext ctx) {
        String varIter = ctx.ID(0).getText();
        String coleccion = ctx.ID(1).getText();
        int linea = ctx.getStart().getLine();

        Simbolo col = buscar(coleccion);
        if (col == null) {
            throw new RuntimeException("Error en línea " + linea + ": La colección '" + coleccion + "' no está declarada.");
        }

        Iterable<?> iterable;
        if (col.valor instanceof Iterable) {
            iterable = (Iterable<?>) col.valor;
        } else if (col.valor instanceof String) {
            List<Character> chars = new ArrayList<>();
            for (char c : ((String) col.valor).toCharArray()) chars.add(c);
            iterable = chars;
        } else {
            throw new RuntimeException("Error en línea " + linea + ": '" + coleccion + "' no es una colección iterable.");
        }

        for (Object elem : iterable) {
            Simbolo s;
            if (elem instanceof Integer)      s = new Simbolo(Simbolo.TipoDato.INT, elem);
            else if (elem instanceof Float)   s = new Simbolo(Simbolo.TipoDato.FLOAT, elem);
            else if (elem instanceof Boolean) s = new Simbolo(Simbolo.TipoDato.BOOLEAN, elem);
            else                              s = new Simbolo(Simbolo.TipoDato.STRING, String.valueOf(elem));

            tablaActual().put(varIter, s);
            for (StatementContext st : ctx.statement()) {
                visit(st);
            }
        }
        return null;
    }

    @Override
    public Simbolo visitReportStmt(ReportStmtContext ctx) {
        Simbolo valor = visit(ctx.expression());
        if (valor != null) {
            System.out.println(valor.valor);
        }
        return null;
    }

    @Override
    public Simbolo visitDeliverStmt(DeliverStmtContext ctx) {
        Simbolo valor = visit(ctx.expression());
        throw new DeliverException(valor);
    }

    @Override
    public Simbolo visitProcessCall(ProcessCallContext ctx) {
        String nombre = ctx.ID().getText();
        int linea = ctx.getStart().getLine();
        ProcessDeclContext decl = tablaProcesos.get(nombre);
        
        if (decl == null) {
            throw new RuntimeException("Error en línea " + linea + ": El proceso '" + nombre + "' no ha sido declarado.");
        }

        List<Simbolo> args = new ArrayList<>();
        if (ctx.argList() != null) {
            for (int i = 0; i < ctx.argList().expression().size(); i++) {
                args.add(visit(ctx.argList().expression(i)));
            }
        }

        HashMap<String, Simbolo> local = new HashMap<>();

        if (decl.paramList() != null) {
            List<yitzelParser.ParamContext> params = decl.paramList().param();
            
            if (params.size() != args.size()) {
                throw new RuntimeException("Error en línea " + linea + ": El proceso '" + nombre + "' espera " + params.size() + " argumentos, pero se pasaron " + args.size() + ".");
            }
            for (int i = 0; i < params.size(); i++) {
                yitzelParser.ParamContext p = params.get(i);
                Simbolo.TipoDato tipoParam = tipoDesdeToken(p.type().getText(), linea);
                Simbolo arg = args.get(i);
                
                if (arg.tipo != tipoParam) {
                    if (tipoParam == Simbolo.TipoDato.FLOAT && arg.tipo == Simbolo.TipoDato.INT) {
                        arg = new Simbolo(Simbolo.TipoDato.FLOAT, ((Integer) arg.valor).floatValue());
                    } else {
                        throw new RuntimeException("Error en línea " + linea + ": El parámetro '" + p.ID().getText() + "' espera tipo " + tipoParam + ", pero se pasó " + arg.tipo + ".");
                    }
                }
                local.put(p.ID().getText(), new Simbolo(tipoParam, arg.valor));
            }
        }

        pilaLocales.add(local);
        Simbolo retorno = null;
        try {
            for (StatementContext st : decl.statement()) {
                visit(st);
            }
        } catch (DeliverException de) {
            retorno = de.valor;
        } finally {
            pilaLocales.remove(pilaLocales.size() - 1);
        }
        return retorno;
    }

    @Override
    public Simbolo visitMulDiv(MulDivContext ctx) {
        Simbolo izq = visit(ctx.expression(0));
        Simbolo der = visit(ctx.expression(1));
        String op = ctx.op.getText();
        int linea = ctx.getStart().getLine();

        validarNumericos(izq, der, op, linea);

        boolean esFloat = izq.tipo == Simbolo.TipoDato.FLOAT || der.tipo == Simbolo.TipoDato.FLOAT;

        if (op.equals("*")) {
            if (esFloat) {
                return new Simbolo(Simbolo.TipoDato.FLOAT, ((Number) izq.valor).floatValue() * ((Number) der.valor).floatValue());
            } else {
                return new Simbolo(Simbolo.TipoDato.INT, (Integer) izq.valor * (Integer) der.valor);
            }
        } else {
            if (((Number) der.valor).floatValue() == 0.0f) {
                throw new RuntimeException("Error en línea " + linea + ": División entre cero.");
            }
            if (esFloat) {
                return new Simbolo(Simbolo.TipoDato.FLOAT, ((Number) izq.valor).floatValue() / ((Number) der.valor).floatValue());
            } else {
                return new Simbolo(Simbolo.TipoDato.INT, (Integer) izq.valor / (Integer) der.valor);
            }
        }
    }

    @Override
    public Simbolo visitAddSub(AddSubContext ctx) {
        Simbolo izq = visit(ctx.expression(0));
        Simbolo der = visit(ctx.expression(1));
        String op = ctx.op.getText();
        int linea = ctx.getStart().getLine();

        if (op.equals("+") && (izq.tipo == Simbolo.TipoDato.STRING || der.tipo == Simbolo.TipoDato.STRING)) {
            return new Simbolo(Simbolo.TipoDato.STRING, String.valueOf(izq.valor) + String.valueOf(der.valor));
        }

        validarNumericos(izq, der, op, linea);
        boolean esFloat = izq.tipo == Simbolo.TipoDato.FLOAT || der.tipo == Simbolo.TipoDato.FLOAT;

        if (esFloat) {
            float a = ((Number) izq.valor).floatValue();
            float b = ((Number) der.valor).floatValue();
            return new Simbolo(Simbolo.TipoDato.FLOAT, op.equals("+") ? a + b : a - b);
        } else {
            int a = (Integer) izq.valor;
            int b = (Integer) der.valor;
            return new Simbolo(Simbolo.TipoDato.INT, op.equals("+") ? a + b : a - b);
        }
    }

    @Override
    public Simbolo visitRelational(RelationalContext ctx) {
        Simbolo izq = visit(ctx.expression(0));
        Simbolo der = visit(ctx.expression(1));
        String op = ctx.op.getText();
        int linea = ctx.getStart().getLine();
        boolean resultado;
        
        boolean num1 = izq.tipo == Simbolo.TipoDato.INT || izq.tipo == Simbolo.TipoDato.FLOAT;
        boolean num2 = der.tipo == Simbolo.TipoDato.INT || der.tipo == Simbolo.TipoDato.FLOAT;

        if (num1 && num2) {
            float a = ((Number) izq.valor).floatValue();
            float b = ((Number) der.valor).floatValue();
            switch (op) {
                case "<":  resultado = a <  b; break;
                case ">":  resultado = a >  b; break;
                case "==": resultado = a == b; break;
                case "<=": resultado = a <= b; break;
                case ">=": resultado = a >= b; break;
                default: throw new RuntimeException("Error en línea " + linea + ": Operador desconocido.");
            }
        } else if (izq.tipo == Simbolo.TipoDato.STRING && der.tipo == Simbolo.TipoDato.STRING) {
            int cmp = ((String) izq.valor).compareTo((String) der.valor);
            switch (op) {
                case "<":  resultado = cmp <  0; break;
                case ">":  resultado = cmp >  0; break;
                case "==": resultado = cmp == 0; break;
                case "<=": resultado = cmp <= 0; break;
                case ">=": resultado = cmp >= 0; break;
                default: throw new RuntimeException("Error en línea " + linea + ": Operador desconocido.");
            }
        } else if (izq.tipo == Simbolo.TipoDato.BOOLEAN && der.tipo == Simbolo.TipoDato.BOOLEAN) {
            if (op.equals("==")) {
                resultado = (Boolean) izq.valor == (Boolean) der.valor;
            } else {
                throw new RuntimeException("Error en línea " + linea + ": Operador no permitido para booleanos.");
            }
        } else {
            throw new RuntimeException("Error en línea " + linea + ": No se pueden comparar tipos incompatibles (" + izq.tipo + " y " + der.tipo + ").");
        }

        return new Simbolo(Simbolo.TipoDato.BOOLEAN, resultado);
    }

    @Override
    public Simbolo visitParens(ParensContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public Simbolo visitAtomExpr(AtomExprContext ctx) {
        return visit(ctx.atom());
    }

    @Override
    public Simbolo visitAtom(AtomContext ctx) {
        int linea = ctx.getStart().getLine();
        
        if (ctx.INT() != null) {
            return new Simbolo(Simbolo.TipoDato.INT, Integer.parseInt(ctx.INT().getText()));
        }
        if (ctx.FLOAT() != null) {
            return new Simbolo(Simbolo.TipoDato.FLOAT, Float.parseFloat(ctx.FLOAT().getText()));
        }
        if (ctx.STRING() != null) {
            String texto = ctx.STRING().getText();
            return new Simbolo(Simbolo.TipoDato.STRING, texto.substring(1, texto.length() - 1));
        }
        if (ctx.AVAILABLE() != null) {
            return new Simbolo(Simbolo.TipoDato.BOOLEAN, true);
        }
        if (ctx.EMPTY() != null) {
            return new Simbolo(Simbolo.TipoDato.BOOLEAN, false);
        }
        if (ctx.ID() != null) {
            String nombre = ctx.ID().getText();
            Simbolo s = buscar(nombre);
            if (s == null) {
                throw new RuntimeException("Error en línea " + linea + ": La variable '" + nombre + "' no ha sido declarada.");
            }
            return s;
        }
        if (ctx.processCall() != null) {
            return visit(ctx.processCall());
        }
        return null;
    }

    private void validarNumericos(Simbolo a, Simbolo b, String op, int linea) {
        boolean aNum = a.tipo == Simbolo.TipoDato.INT || a.tipo == Simbolo.TipoDato.FLOAT;
        boolean bNum = b.tipo == Simbolo.TipoDato.INT || b.tipo == Simbolo.TipoDato.FLOAT;
        if (!aNum || !bNum) {
            throw new RuntimeException("Error en línea " + linea + ": La operación '" + op + "' requiere números.");
        }
    }
}