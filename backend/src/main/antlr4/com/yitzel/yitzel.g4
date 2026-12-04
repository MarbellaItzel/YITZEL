grammar yitzel;                                                        // Nombre de la gramática; debe coincidir con el nombre del archivo .g4

program                                                                // Regla raíz del programa
    : (statement | processDecl)* EOF;                                   // Cero o más instrucciones o procesos, hasta fin de archivo

processDecl                                                            // Regla para declarar un proceso
    : PROCESS ID LPAREN paramList? RPAREN CONNECT LPAREN_BLOCK statement* RPAREN_BLOCK ; // process nombre(params) => (: instrucciones :)

paramList                                                              // Lista de parámetros del proceso
    : param (COMMA param)* ;                                            // Uno o más parámetros separados por coma

param                                                                  // Un parámetro individual
    : type ID;                                                       // Tipo seguido de identificador
    

//  INSTRUCCIONES
statement                                                              
    : declaration                                                      // Puede ser una declaración de variable
    | assignment                                                       // O una asignación
    | checkStmt                                                        // O una decisión check/otherwise
    | monitorStmt                                                      // O un bucle monitor
    | scanStmt                                                         // O un bucle scan
    | reportStmt                                                       // O una salida report
    | deliverStmt                                                      // O un retorno deliver
    | processCall                                                      // O una llamada a proceso
    ;

//  Declaración de variable
declaration                                                          
    : type ID ASSIGN expression                                        // tipo identificador <- expresión
    ;

//  Asignación
//  total_boxes <- total_boxes + 10
assignment                                                            
    : ID ASSIGN expression                                             // identificador <- expresión
    ;

checkStmt                                                              // Regla de decisión if/else
    : CHECK COND_OPEN expression COND_CLOSE LPAREN_BLOCK statement* RPAREN_BLOCK  // check ->;) cond ;) (: instrucciones :)
      (OTHERWISE LPAREN_BLOCK statement* RPAREN_BLOCK)?                // bloque otherwise opcional
    ;

monitorStmt                                                            // Regla de bucle while
    : MONITOR COND_OPEN expression COND_CLOSE LPAREN_BLOCK statement* RPAREN_BLOCK  // monitor ->;) cond ;) (: instrucciones :)
    ;

scanStmt                                                               // Regla de bucle for sobre colección
    : SCAN ID EN ID LPAREN_BLOCK statement* RPAREN_BLOCK               // scan variable en colección (: instrucciones :)
    ;

reportStmt                                                             // Regla de impresión en pantalla
    : REPORT ASSIGN expression                                         // report <- expresión
    ;

deliverStmt                                                            // Regla de retorno de valor
    : DELIVER RETURN expression                                        // deliver ->> expresión
    ;

processCall                                                            // Regla para invocar un proceso
    : ID LPAREN argList? RPAREN                                        // identificador(argumentos opcionales)
    ;

argList                                                                // Lista de argumentos de una llamada
    : expression (COMMA expression)*                                   // Una o más expresiones separadas por coma
    ;

type                                                                   // Regla que agrupa los tipos de dato válidos
    : UNITS                                                            // Tipo entero
    | PRICE                                                            // Tipo flotante
    | LABEL                                                            // Tipo cadena
    | STATUS                                                           // Tipo booleano
    ;

expression                                                             // Regla de expresiones con precedencia
    : expression op=(MUL | DIV) expression        # MulDiv            // Multiplicación y división (mayor precedencia)
    | expression op=(ADD | SUB) expression        # AddSub            // Suma y resta
    | expression op=(LT | GT | EQ | LE | GE) expression  # Relational // Comparaciones relacionales (menor precedencia)
    | LPAREN expression RPAREN                    # Parens            // Paréntesis para agrupar
    | atom                                        # AtomExpr          // Valor atómico
    ;

atom                                                                   // Regla de valores atómicos
    : INT                                                              // Número entero
    | FLOAT                                                            // Número flotante
    | STRING                                                           // Cadena de texto
    | AVAILABLE                                                        // Booleano verdadero
    | EMPTY                                                            // Booleano falso
    | ID                                                               // Identificador de variable
    | processCall                                                      // Llamada a proceso como valor
    ;


//  REGLAS LÉXICAS
// ---- Palabras reservadas ----
CHECK      : 'check';                                                  // Palabra reservada para decisión
OTHERWISE  : 'otherwise';                                              // Palabra reservada para bloque alternativo
MONITOR    : 'monitor';                                                // Palabra reservada para bucle while
SCAN       : 'scan';                                                   // Palabra reservada para bucle for
EN         : 'en';                                                     // Palabra reservada para recorrer colección
UNITS      : 'units';                                                  // Palabra reservada para tipo entero
PRICE      : 'price';                                                  // Palabra reservada para tipo flotante
LABEL      : 'label';                                                  // Palabra reservada para tipo cadena
STATUS     : 'status';                                                 // Palabra reservada para tipo booleano
AVAILABLE  : 'available';                                              // Literal booleano verdadero
EMPTY      : 'empty';                                                  // Literal booleano falso
REPORT     : 'report';                                                 // Palabra reservada para salida
DELIVER    : 'deliver';                                                // Palabra reservada para retorno
PROCESS    : 'process';                                                // Palabra reservada para definir proceso

// ---- Literales booleanos ya cubiertos por AVAILABLE y EMPTY ----
// ---- Operadores y símbolos ----
ASSIGN     : '<-';                                                     // Operador de asignación
RETURN     : '->>';                                                    // Operador de retorno
CONNECT   : '=>';                                                     // Operador de flujo de proceso
COND_OPEN  : '->' [ \t]* ';)';                                                // Apertura de condición (con espacio)
COND_CLOSE : ';)';                                                     // Cierre de condición
LPAREN_BLOCK : '(:';                                                   // Apertura de bloque
RPAREN_BLOCK : ':)';                                                   // Cierre de bloque
LPAREN     : '(';                                                      // Paréntesis izquierdo
RPAREN     : ')';                                                      // Paréntesis derecho
COMMA      : ',';                                                      // Separador de parámetros/argumentos
EQ         : '==';                                                     // Comparación de igualdad
LE         : '<=';                                                     // Comparación menor o igual
GE         : '>=';                                                     // Comparación mayor o igual
LT         : '<';                                                      // Comparación menor que
GT         : '>';                                                      // Comparación mayor que
ADD        : '+';                                                      // Operador suma
SUB        : '-';                                                      // Operador resta
MUL        : '*';                                                      // Operador multiplicación
DIV        : '/';                                                      // Operador división

FLOAT      : [0-9]+ '.' [0-9]+;                                        // Número con punto decimal
INT        : [0-9]+;                                                   // Número entero
STRING     : '"' (~["\r\n])* '"';                                      // Cadena entre comillas dobles sin saltos de línea


ID         : [a-zA-Z][a-zA-Z0-9_]*;                                    // Identificador: letra seguida de letras, dígitos o guion bajo


WS                                                                    
:                                                                     
	[ \t\r\n]+ -> skip                                                 
;