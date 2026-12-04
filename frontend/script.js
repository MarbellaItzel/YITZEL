// YITZEL: interfaz web conectada a la API Java local.
const pages = [...document.querySelectorAll('.page')];
const links = [...document.querySelectorAll('[data-page]')];
function updateRoute() {
  const hash = location.hash.replace('#','');
  const current = ['inicio','aprende','editor'].includes(hash) ? hash : 'inicio';
  pages.forEach(page => page.classList.toggle('active',page.id === current));
  links.forEach(link => { const selected = link.dataset.page === current;link.classList.toggle('active',selected);if(selected)link.setAttribute('aria-current','page');else link.removeAttribute('aria-current'); });
  window.scrollTo(0,0);
}
window.addEventListener('hashchange',updateRoute);
updateRoute();

// Lecciones basadas en la gramática ANTLR4 proporcionada por el equipo.
// Ejemplos contrastados con la gramática y el Visitor que compartió el equipo.
// Los ejemplos deben validarse contra la API Java durante la revisión final.
const lessons = {
  introduccion: {
    title:'Introducción a YITZEL',
    description:'YITZEL es un lenguaje diseñado para expresar operaciones de almacén e inventario. Su gramática permite declarar variables, evaluar condiciones, repetir instrucciones y definir procesos.',
    detail:'Un programa contiene cero o más instrucciones o declaraciones de procesos. La extensión del proyecto es .anit. Para mostrar resultados se usa report <- expresión.',
    code:'label bienvenida <- "Bienvenido a YITZEL"\nreport <- bienvenida'
  },
  sintaxis: {
    title:'Sintaxis y bloques',
    description:'Las instrucciones no necesitan punto y coma. Los bloques comienzan con (: y terminan con :). Las condiciones usan los delimitadores -> ;) y ;).',
    detail:'Los paréntesis normales ( ) se usan para agrupar expresiones o para pasar argumentos a procesos; no son los mismos que los delimitadores de bloque.',
    code:'units cajas <- 12\ncheck -> ;) cajas > 0 ;) (:\n    report <- "Hay cajas"\n:)',
  },
  tipos: {
    title:'Tipos de datos',
    description:'YITZEL admite units (entero), price (decimal), label (texto) y status (booleano). Los valores booleanos literales se escriben available y empty.',
    detail:'Ejemplos: 20 es un entero; 19.50 es un decimal; "Almacén" es texto; available representa verdadero y empty representa falso.',
    code:'units cantidad <- 20\nprice costo <- 19.50\nlabel articulo <- "Teclado"\nstatus activo <- available\nreport <- articulo',
  },
  variables: {
    title:'Variables y asignaciones',
    description:'Declara una variable con tipo, nombre y <- seguido de una expresión. Para cambiar su valor posteriormente basta con usar nombre <- expresión.',
    detail:'Los identificadores empiezan con una letra y pueden continuar con letras, números o guion bajo. La gramática distingue mayúsculas y minúsculas.',
    code:'units inventario <- 10\ninventario <- inventario + 5\nreport <- inventario',
  },
  operadores: {
    title:'Operadores y expresiones',
    description:'YITZEL admite +, -, *, /, comparaciones <, >, ==, <= y >=, y paréntesis para agrupar. El Visitor también concatena texto usando +.',
    detail:'Con números enteros, la división devuelve un entero. El Visitor detecta divisiones entre cero. No se han definido los operadores lógicos &&, || ni !.',
    code:'units unidades <- 4 + 3 * 2\nreport <- unidades\nreport <- unidades >= 10\nreport <- "Stock: " + unidades',
  },
  decisiones: {
    title:'Decisiones: check y otherwise',
    description:'check evalúa una expresión y ejecuta un bloque cuando se cumple la condición. otherwise define el bloque alternativo y es opcional.',
    detail:'Escritura: check -> ;) condición ;) (: instrucciones :) otherwise (: instrucciones :). No se usan llaves { }.',
    code:'units cajas <- 7\ncheck -> ;) cajas > 5 ;) (:\n    report <- "Inventario suficiente"\n:) otherwise (:\n    report <- "Reponer inventario"\n:)',
  },
  monitor: {
    title:'Repeticiones: monitor',
    description:'monitor tiene una condición que se evalúa para repetir un bloque, de forma similar a un ciclo while.',
    detail:'Es importante que el programa actualice la variable de control dentro del ciclo para evitar una ejecución indefinida.',
    code:'units contador <- 1\nmonitor -> ;) contador <= 3 ;) (:\n    report <- contador\n    contador <- contador + 1\n:)',
  },
  scan: {
    title:'Repeticiones: scan',
    description:'scan recorre los elementos de un valor iterable. Tu Visitor permite recorrer también cadenas de texto, carácter por carácter.',
    detail:'Escritura: scan elemento en coleccion (: instrucciones :). La colección que se recorre debe estar declarada previamente; la variable de iteración es asignada automáticamente por scan.',
    code:'label codigo <- "ABC"\nscan letra en codigo (:\n    report <- letra\n:)',
    warning:'El Visitor admite recorrer los caracteres de una cadena. Este ejemplo se puede comprobar con la API Java.'
  },
  salida: {
    title:'Salida: report',
    description:'La instrucción report <- expresión permite solicitar la salida de una expresión. La gramática no define una instrucción para leer datos del teclado.',
    detail:'El Visitor limpio imprime únicamente el valor de la expresión. La API Java devuelve la salida real para mostrarla en la consola web.',
    code:'label producto <- "Mouse"\nunits unidades <- 8\nreport <- producto\nreport <- unidades',
  },
  procesos: {
    title:'Procesos, argumentos y deliver',
    description:'Un proceso se declara con process nombre(parámetros) => (: ... :). Sus parámetros llevan tipo; la llamada se escribe nombre(argumentos).',
    detail:'deliver ->> expresión expresa el retorno de un valor. La gramática permite invocar un proceso como instrucción o dentro de una expresión.',
    code:'process duplicar(units n) => (:\n    deliver ->> n * 2\n:)\nunits resultado <- duplicar(5)\nreport <- resultado',
  }
};
const lessonKeys=Object.keys(lessons);
let selectedLesson='introduccion';
let exampleCode='';
const input=document.getElementById('code-input');
const output=document.getElementById('console-output');
const fileLabel=document.getElementById('editor-filename');
const status=document.getElementById('editor-status');
const sampleSelect=document.getElementById('sample-select');
function setFileName(name){fileLabel.textContent='▤   '+name;}
function setStatus(message){status.textContent=message;}
function setCode(code,name='programa.anit'){
 input.value=code;setFileName(name);setStatus('● Código cargado · listo para ejecutar');
}
function escapeHTML(text){return text.replace(/[&<>"']/g,ch=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));}
function highlight(code){
 return code.split(/("[^"\r\n]*")/g).map((segment,i)=>{
   if(i%2) return '<span class="tok-string">'+escapeHTML(segment)+'</span>';
   return escapeHTML(segment).replace(/\b(check|otherwise|monitor|scan|en|process|deliver|report)\b/g,'<span class="tok-keyword">$1</span>')
    .replace(/\b(units|price|label|status)\b/g,'<span class="tok-type">$1</span>')
    .replace(/\b(available|empty)\b/g,'<span class="tok-bool">$1</span>')
    .replace(/\b([0-9]+(?:\.[0-9]+)?)\b/g,'<span class="tok-number">$1</span>');
 }).join('');
}

function showLesson(key){
  selectedLesson=key;
  const lesson=lessons[key];
  const position=lessonKeys.indexOf(key);
  document.querySelectorAll('.lesson').forEach(b=>b.classList.toggle('active',b.dataset.lesson===key));
  document.getElementById('lesson-index').textContent=`LECCIÓN ${String(position+1).padStart(2,'0')}`;
  document.getElementById('lesson-title').textContent=lesson.title;
  document.getElementById('lesson-description').textContent=lesson.description;
  document.getElementById('lesson-detail').textContent=lesson.detail;
  document.getElementById('lesson-code').innerHTML=highlight(lesson.code);
  document.getElementById('lesson-warning').textContent=lesson.warning || 'Ejemplo basado en la gramática y el Visitor originales. Presiona «Probar código» para ejecutarlo mediante Java.';
  document.getElementById('try-example').textContent=lesson.sampleOnly?'Ver sintaxis en el editor →':'▶ Probar código en el editor';
  document.getElementById('lesson-progress').textContent=`${position+1} / ${lessonKeys.length}`;
  document.getElementById('prev-lesson').disabled=position===0;
  document.getElementById('next-lesson').disabled=position===lessonKeys.length-1;
  exampleCode=lesson.code;
}
document.querySelectorAll('.lesson').forEach(b=>b.addEventListener('click',()=>showLesson(b.dataset.lesson)));
document.getElementById('prev-lesson').addEventListener('click',()=>showLesson(lessonKeys[lessonKeys.indexOf(selectedLesson)-1]));
document.getElementById('next-lesson').addEventListener('click',()=>showLesson(lessonKeys[lessonKeys.indexOf(selectedLesson)+1]));
document.getElementById('try-example').addEventListener('click',()=>{setCode(exampleCode,selectedLesson+'.anit');sampleSelect.value=selectedLesson;location.hash='#editor';input.focus();});
showLesson('introduccion');
for(const [key,lesson] of Object.entries(lessons)){
 const option=document.createElement('option');option.value=key;option.textContent=lesson.title;sampleSelect.appendChild(option);
}
sampleSelect.addEventListener('change',()=>{
 if(!sampleSelect.value)return;
 setCode(lessons[sampleSelect.value].code,sampleSelect.value+'.anit');
 input.focus();
});
document.getElementById('import-btn').addEventListener('click',()=>document.getElementById('file-input').click());
document.getElementById('file-input').addEventListener('change',async event=>{
 const file=event.target.files?.[0];if(!file)return;
 if(!file.name.toLowerCase().endsWith('.anit')){
   setStatus('⚠ Solo se admiten archivos .anit');event.target.value='';return;
 }
 try{
   if(file.size>1024*1024){setStatus('⚠ Archivo demasiado grande (máximo 1 MB)');return;}
   setCode(await file.text(),file.name);
   sampleSelect.value='';setStatus('✓ Archivo importado: '+file.name);
 }catch(e){setStatus('⚠ No se pudo leer el archivo');}
 finally{event.target.value='';}
});
document.getElementById('export-btn').addEventListener('click',()=>{
 const name=fileLabel.textContent.replace('▤','').trim();
 const safeName=/^[a-zA-Z0-9_\-.]+\.anit$/.test(name)?name:'programa.anit';
 const url=URL.createObjectURL(new Blob([input.value],{type:'text/plain;charset=utf-8'}));
 const anchor=document.createElement('a');anchor.href=url;anchor.download=safeName;document.body.appendChild(anchor);anchor.click();anchor.remove();
 setTimeout(()=>URL.revokeObjectURL(url),1000);
 setStatus('✓ Archivo exportado: '+safeName);
});
document.getElementById('clear-btn').addEventListener('click',()=>{
 input.value='';output.textContent='';sampleSelect.value='';setFileName('programa.anit');setStatus('● Editor limpio');input.focus();
});
document.getElementById('clear-console').addEventListener('click',()=>{output.textContent='';setStatus('● Consola limpia');});
document.getElementById('copy-btn').addEventListener('click',async()=>{
 try{await navigator.clipboard.writeText(input.value);setStatus('✓ Código copiado');}
 catch(e){input.focus();input.select();setStatus('Selecciona y copia con Ctrl+C');}
});
input.addEventListener('input',()=>setStatus('● Cambios sin ejecutar')); 
input.addEventListener('keydown',event=>{
 if(event.key==='Tab'){
   event.preventDefault();const start=input.selectionStart;
   input.setRangeText('    ',start,input.selectionEnd,'end');
 }
});
// Ejecutar siempre en Java (ANTLR4 + Visitor); nunca simular en JavaScript.
const runButton = document.getElementById('run-btn');
const API_URL = 'http://127.0.0.1:8080/api/ejecutar';
runButton.addEventListener('click', async () => {
  const codigo = input.value;
  if (!codigo.trim()) {
    output.textContent = 'Escribe código YITZEL antes de ejecutar.';
    setStatus('⚠ El editor está vacío');
    return;
  }
  if (new TextEncoder().encode(codigo).length > 65536) {
    output.textContent = 'El código supera el límite de 64 KB de la API.';
    setStatus('⚠ Código demasiado grande');
    return;
  }

  runButton.disabled = true;
  runButton.textContent = '⏳ Ejecutando…';
  output.textContent = '';
  setStatus('● Ejecutando en Java…');
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 12000);
  try {
    const response = await fetch(API_URL, {
      method: 'POST',
      headers: {'Content-Type': 'text/plain; charset=utf-8'},
      body: codigo,
      signal: controller.signal
    });
    const data = await response.json();
    if (typeof data.resultado !== 'string' || typeof data.ok !== 'boolean') {
      throw new Error('La API devolvió una respuesta inesperada.');
    }
    output.textContent = data.resultado || (data.ok ? '' : 'No se recibió detalle del error.');
    setStatus(data.ok ? '✓ Programa ejecutado con Java' : '⚠ Error en la ejecución');
  } catch (e) {
    if (e.name === 'AbortError') {
      output.textContent = 'La solicitud tardó demasiado. Revisa el servidor Java.';
    } else if (e instanceof TypeError) {
      output.textContent = 'No se pudo conectar con la API Java. Comprueba que YitzelServer esté ejecutándose en http://127.0.0.1:8080 y que Live Server use el puerto 5500.';
    } else {
      output.textContent = 'Error de comunicación: ' + e.message;
    }
    setStatus('⚠ No se completó la ejecución');
  } finally {
    clearTimeout(timeout);
    runButton.disabled = false;
    runButton.textContent = '▶ Ejecutar';
  }
});
