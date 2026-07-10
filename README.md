# Repaso Frontend — CS2031 DBP

> Material de repaso personal de Patch. Cubre la **Etapa 1** (frontend "vanilla") completa y **React** completo.
> Úsalo para releer y reforzar. Cada tema tiene: idea central, ejemplo clave, reglas de oro y errores comunes.

---

## ÍNDICE

**Etapa 1 — Frontend vanilla**
1. Arquitectura Cliente-Servidor
2. HTML (esencial para el curso)
3. CSS — Box Model
4. CSS — Flexbox
5. TailwindCSS
6. JavaScript — Variables y tipos
7. JavaScript — Funciones
8. JavaScript — Arrays, objetos y `.map()`
9. El DOM y los eventos
10. TypeScript
11. Async / await (Promesas)
12. Manejo de errores (try/catch)
13. Axios y consumo de APIs

**Etapa 2 — React**
14. Qué es React y por qué existe
15. Crear proyecto con Vite y estructura
16. Componentes y JSX
17. Props
18. Eventos (onClick, onChange, onSubmit)
19. useState (estado)
20. useEffect
21. Lifting State Up
22. Context API
23. Custom Hooks
24. Ciclo de vida de componentes

---

# ETAPA 1 — FRONTEND VANILLA

---

## 1. Arquitectura Cliente-Servidor

**Idea central:** son TRES piezas, no dos.
- **Cliente** (navegador, app, Postman): pide recursos.
- **Servidor** (tu Spring Boot): procesa y responde.
- **Base de datos** (PostgreSQL): vive detrás del servidor.

El ciclo es siempre **request → response** sobre HTTP. El servidor nunca habla primero: es **reactivo**, espera un request y solo entonces actúa.

**Regla de oro:** el cliente solo habla con el servidor; el servidor es el único que habla con la base de datos. Esa frontera es sagrada.

**Error común:** creer que el cliente puede leer la BD directamente. No puede: debe pedírselo al servidor vía la API.

---

## 2. HTML (lo esencial para el curso)

HTML = estructura, no comportamiento. Un `<button>` solo no hace nada sin JavaScript.

**Lo que importa aquí:**
- Formularios: `<form>`, `<input type="text|email|password|number">`, `<textarea>`, `<button>`.
- Atributos clave: `id` (único por página, como una primary key), `name`, `class` (repetible).
- Label conectado a input:
  ```html
  <label for="email">Email:</label>
  <input type="email" id="email">
  ```
  El `for` del label debe coincidir con el `id` del input.

**Ojo React:** en React, `class` → `className` y `for` → `htmlFor` (porque son palabras reservadas de JS).

**Reglas de oro:**
- `id` = un elemento único. `class` = varios elementos que comparten estilo.
- HTML estructura, CSS viste, JS da comportamiento.

---

## 3. CSS — Box Model

Todo elemento es una caja con 4 capas (de adentro hacia afuera):
1. **content** — el contenido real (texto/imagen). Tamaño con `width`/`height`.
2. **padding** — espacio interno (entre contenido y borde).
3. **border** — el borde.
4. **margin** — espacio externo (separa de otros elementos).

**La distinción clave:** `padding` = espacio POR DENTRO. `margin` = espacio POR FUERA.

```css
.tarjeta {
  width: 300px;
  padding: 20px;            /* 20px en los 4 lados */
  border: 2px solid black;
  margin: 16px;
}
/* valores por lado: padding: arriba derecha abajo izquierda (sentido reloj) */
padding: 10px 20px;         /* 10 arriba/abajo, 20 izq/der */
```

**box-sizing: border-box** — hace que `width` incluya padding y border (más intuitivo).
```css
* { box-sizing: border-box; }
```
Sin él: `width:200px` + `padding:25px` + `border:5px` = 260px de ancho total.
Con él: mide 200px exactos. Tailwind lo aplica automáticamente.

**Error común:** confundir padding con margin. "Texto pegado al borde" = padding. "Separar de otro elemento" = margin.

---

## 4. CSS — Flexbox

Sistema para acomodar elementos DENTRO de un contenedor. **El padre organiza, el hijo obedece.**

Se activa con `display: flex` en el **contenedor padre**.

Dos ejes:
- **Eje principal** (main): por defecto horizontal.
- **Eje cruzado** (cross): perpendicular, por defecto vertical.

Propiedades (van en el CONTENEDOR):
- `flex-direction: row | column` — dirección del eje principal.
- `justify-content` — alinea en el eje PRINCIPAL (`center`, `flex-start`, `flex-end`, `space-between`).
- `align-items` — alinea en el eje CRUZADO (`center`, `flex-start`, `flex-end`).
- `gap` — espacio entre hijos.

**El patrón estrella — centrar en medio de la pantalla:**
```css
.contenedor {
  display: flex;
  justify-content: center;   /* centro horizontal */
  align-items: center;       /* centro vertical */
  height: 100vh;             /* IMPRESCINDIBLE para centrar vertical */
}
```

**Errores comunes:**
1. Poner flex en el hijo en vez del padre.
2. Olvidar el `height` (sin alto, `align-items: center` no tiene dónde centrar).
3. Confundir `justify-content` con `align-items`.

---

## 5. TailwindCSS

Tailwind = CSS escrito como clases utilitarias directamente en el HTML. Cada clase = una o dos líneas de CSS que ya conoces.

| Tailwind | CSS |
|----------|-----|
| `flex` | `display: flex;` |
| `justify-center` | `justify-content: center;` |
| `items-center` | `align-items: center;` |
| `h-screen` / `min-h-screen` | `height: 100vh` / `min-height` |
| `p-6` | `padding: 24px;` |
| `m-3` | `margin: 12px;` |
| `border` | `border: 1px solid;` |
| `bg-red-500` | `background-color: (rojo medio);` |
| `rounded-lg` | `border-radius: (grande);` |
| `text-xl` | `font-size: (grande);` |
| `shadow` | `box-shadow: ...;` |

**Espaciado:** cada número × 4 = píxeles. `p-4` = 16px, `p-2` = 8px.
**Colores:** de 50 (claro) a 950 (oscuro). `bg-blue-500` es medio.

**Prefijos de estado y responsive:**
- `hover:bg-blue-700` — aplica al pasar el mouse (`:hover`).
- `md:w-1/2` — aplica en pantallas medianas o más grandes.
- Sintaxis: `prefijo:clase`.

Ejemplo (centrado + estilo):
```html
<div class="flex justify-center items-center h-screen">
  <form class="p-6 rounded-lg shadow-md">...</form>
</div>
```

**Errores comunes:**
1. Un typo en una clase = no hace nada y NO avisa (`justifi-center` ❌). Instala **Tailwind IntelliSense** en VS Code.
2. En HTML puro hace falta compilar Tailwind (CLI). En React con Vite es automático.

---

## 6. JavaScript — Variables y tipos

- `const` — valores que NO cambian. **Tu opción por defecto.**
- `let` — valores que SÍ cambian.
- (`var` está obsoleta, no usar.)

No se declara el tipo (tipado dinámico):
```javascript
const nombre = "Patch";      // string
const edad = 21;             // number (no hay int/double, todo es number)
const activo = true;         // boolean
```

**Comparaciones:** SIEMPRE `===` (compara valor y tipo, estricto). Nunca `==` (causa bugs).

**Template strings (backticks):** insertan variables con `${}` y permiten multilínea.
```javascript
const saludo = `Hola, ${nombre}`;   // "Hola, Patch"
```
Comillas simples `'...'` y dobles `"..."` son idénticas (texto normal). Backticks para interpolar o multilínea.

`console.log()` = imprimir (como `System.out.println()` de Java).

**Errores comunes:**
1. Querer declarar el tipo (`string nombre` ❌). En JS puro es solo `const nombre`.
2. Usar `let` para todo. Usa `const` por defecto.
3. Confundir `=` (asignar) con `===` (comparar).

---

## 7. JavaScript — Funciones

**Forma clásica:**
```javascript
function sumar(a, b) {
  return a + b;
}
```

**Función flecha (arrow):** guarda la función en una const, usa `=>`.
```javascript
const sumar = (a, b) => {
  return a + b;
};
```

**Atajos de la flecha:**
```javascript
const sumar = (a, b) => a + b;   // sin llaves = return implícito
const doble = n => n * 2;         // un parámetro = sin paréntesis
```

**Regla clave:** con llaves `{}` DEBES escribir `return`. Sin llaves, el return es implícito.
```javascript
const malo  = (n) => { n * 2 };        // ❌ devuelve undefined
const bueno = (n) => { return n * 2 }; // ✅
const bueno2 = (n) => n * 2;           // ✅
```

**Error común:** mezclar llaves sin return → devuelve `undefined`.

---

## 8. JavaScript — Arrays, objetos y `.map()`

**Array:** lista de valores. `const cursos = ["DBP", "BD1"];` → `cursos[0]`, `cursos.length`.

**Objeto:** colección de pares clave-valor (como atributos de una clase Java sin la clase).
```javascript
const curso = { id: 1, name: "DBP", isCompleted: true };
console.log(curso.name);   // acceso con punto → "DBP"
```
`.name` es una **propiedad** (dato). Un método sería `.hacer()` (acción, con paréntesis).

**Array de objetos** (lo que devuelve tu backend):
```javascript
const cursos = [
  { id: 1, name: "DBP", isCompleted: true },
  { id: 2, name: "BD1", isCompleted: false }
];
```

**`.map()`** — recorre un array y devuelve un array NUEVO con cada elemento transformado. NO modifica el original.
```javascript
const dobles = [1,2,3].map(n => n * 2);            // [2,4,6]
const nombres = cursos.map(curso => curso.name);   // ["DBP","BD1"]
```

**Distinción CRÍTICA del map:**
- `cursos` (plural) = todo el array.
- `curso` (singular) = cada elemento, dentro del map. Usa SIEMPRE el singular adentro.

En React lo usarás para convertir datos en elementos visuales:
```jsx
cursos.map(curso => <li>{curso.name}</li>)
```

**Errores comunes:**
1. Usar el array (`cursos.name`) en vez del elemento (`curso.name`) dentro del map.
2. Olvidar `return` con llaves dentro del map.
3. Nombre de propiedad mal escrito → `undefined` (respeta mayúsculas: `isCompleted`).

---

## 9. El DOM y los eventos

**DOM** = representación viva de la página en el navegador (árbol de objetos). Existe MIENTRAS la página está cargada, permite que JS lea y modifique la página en tiempo real.

**Seleccionar:**
```javascript
const boton = document.getElementById("miBoton");
```
(Por eso los `id` importan: son la forma de agarrar un elemento.)

**Leer input:** `.value`
```javascript
const valor = document.getElementById("email").value;   // lo que escribió el usuario
```

**Modificar contenido:** `.innerHTML`
```javascript
document.getElementById("titulo").innerHTML = "Nuevo texto";
```

**Diferencia clave:** `.value` para inputs. `.innerHTML` para otros elementos (`<p>`, `<div>`, `<h1>`).

**Eventos:**
```javascript
boton.addEventListener("click", () => {
  console.log("¡clic!");
});
```
Eventos comunes: `"click"`, `"change"`, `"submit"`.

**preventDefault** — evita que el formulario recargue la página al enviarse:
```javascript
form.addEventListener("submit", (e) => {
  e.preventDefault();   // sin esto, la página se recarga y pierde los datos
  // ...
});
```

**Errores comunes:**
1. Olvidar `preventDefault()` en submit → la página parpadea y se recarga.
2. Script antes de que el HTML exista → `getElementById` da `null`. Por eso el `<script>` va al FINAL del body.
3. Confundir `.value` (inputs) con `.innerHTML` (otros elementos).

---

## 10. TypeScript

TypeScript = JavaScript + tipos. Es más estricto: avisa de errores de tipo ANTES de ejecutar. Necesita compilarse a JS (`npx tsc --watch` convierte `.ts` en `.js`).

**Sintaxis: el tipo va DESPUÉS del nombre** (al revés que Java), en minúscula:
```typescript
const nombre: string = "Patch";      // (Java: String nombre)
const edad: number = 21;
const activo: boolean = true;
```

**Funciones tipadas:**
```typescript
function sumar(a: number, b: number): number {   // params y retorno tipados
  return a + b;
}
function mostrar(msg: string): void { ... }       // void = no devuelve nada
```

**Interfaces** — definen la FORMA de un objeto (qué propiedades y de qué tipo). Como los atributos de una clase Java, pero sin lógica ni métodos:
```typescript
interface Estudiante {
  nombre: string;
  edad: number;
  activo: boolean;
}
const alumno: Estudiante = { nombre: "Ana", edad: 20, activo: true };
```
Si falta una propiedad o el tipo no coincide, TypeScript avisa al instante.

**El tipo `any`:** "no me revises". Válido en casos puntuales (como `catch (error: any)`), pero abusar de él elimina la protección de TS. (`unknown` es la alternativa más segura y moderna.)

**Errores comunes:**
1. Poner el tipo antes del nombre (`string nombre` ❌ → `nombre: string` ✅).
2. Abusar de `any`.
3. Olvidar compilar (mantener `tsc --watch` corriendo).

**Casting del DOM** (para que `.value` no dé error):
```typescript
const nombre = (document.getElementById("nombre") as HTMLInputElement).value;
```
`.value` siempre devuelve string → si necesitas número: `Number(edad)`.

---

## 11. Async / await (Promesas)

Pedir algo que TARDA (datos de un servidor) sin congelar el programa.

**Promesa (Promise):** objeto que representa "un valor que llegará en el futuro". Puede resolverse (ok) o rechazarse (falla).

- **`async`** — marca una función como asíncrona. Siempre devuelve una promesa.
- **`await`** — "espera aquí a que la promesa termine y dame el valor final". Pausa solo esa función, no toda la página.
- **`await` solo se usa dentro de una función `async`.** Van juntos.

```typescript
async function obtenerDatos(): Promise<void> {
  const datos = await cargarDatos();   // espera el valor
  console.log(datos);                  // corre DESPUÉS de que llegó
}
```

**Errores comunes:**
1. Olvidar `await` → la variable contiene la promesa sin resolver, no el valor. Al usarla: `undefined`.
2. Usar `await` fuera de `async` → error de sintaxis.
3. Creer que `await` congela toda la página (solo pausa esa función).

---

## 12. Manejo de errores (try/catch)

Red de seguridad: intentas algo riesgoso, y si falla, atrapas el error en vez de que todo se rompa. (Idéntico a Java.)

```typescript
try {
  // código que PODRÍA fallar
} catch (error: any) {
  // qué hacer si falla
}
```

Si algo en el `try` lanza error, se SALTA el resto del try y va directo al `catch`.

**Patrón completo con backend** (el molde de las funciones de Axios):
```typescript
async function obtenerDatos(): Promise<void> {
  try {
    const respuesta = await pedirAlServidor();   // await DENTRO del try
    console.log(respuesta);
  } catch (error: any) {
    console.error("Falló:", error);
  }
}
```

**Errores comunes:**
1. No usar try/catch en peticiones → un fallo del servidor rompe la app.
2. Poner el `await` fuera del try → el error escapa y no se atrapa.
3. `catch` vacío (tragarse el error) → bugs invisibles. Mínimo un `console.error`.

---

## 13. Axios y consumo de APIs

Axios = cliente HTTP basado en promesas. Simplifica pedir datos al backend. Se usa con `async/await`.

Un método por verbo HTTP:
- `axios.get(url)` — leer (GET). Solo URL.
- `axios.post(url, body)` — crear (POST). URL + body.
- `axios.put(url, body)` — actualizar (PUT). URL + body.
- `axios.delete(url)` — eliminar (DELETE). Solo URL.

**Patrón:** GET/DELETE solo URL; POST/PUT llevan body (datos a crear/actualizar).

**La respuesta de Axios:**
```typescript
{
  data: {},      // LOS DATOS (lo que más usarás)
  status: 200,   // código HTTP
  headers: {}
}
```
Los datos reales están en **`response.data`**, no en `response` directamente.

**GET:**
```typescript
export async function axiosGet(): Promise<any> {
  try {
    const response = await axios.get(`${BACKEND_URL}/posts`);
    console.log(response.data);
  } catch (error: any) {
    console.error(error);
  }
}
```

**POST (con interface para el body):**
```typescript
interface PostBody { title: string; body: string; userId: number; }
const postBody: PostBody = { title: 'DBP', body: 'Best Course', userId: 1 };

export async function axiosPost(): Promise<any> {
  try {
    const response = await axios.post(`${BACKEND_URL}/posts`, postBody);
    console.log(response.data);
  } catch (error: any) {
    console.error(error);
  }
}
```

**Errores comunes:**
1. Olvidar `.data` → ves el objeto gigante en vez de los datos limpios.
2. Mandar body en GET/DELETE o no mandarlo en POST/PUT.
3. **CORS:** frontend (`:5173`) y backend (`:8080`) son orígenes distintos; el navegador bloquea salvo que el backend lo autorice. Es un tema del SERVIDOR (Spring Boot), no del cliente.

---

# ETAPA 2 — REACT

---

## 14. Qué es React y por qué existe

React = librería de JavaScript para construir interfaces con **componentes**. NO es un lenguaje nuevo; está construido sobre JS/TS.

**El cambio de mentalidad:**
- Etapa 1 (imperativo): tú manipulas el DOM a mano (`getElementById`, `innerHTML`).
- React (declarativo): describes CÓMO debe verse según los datos, y React actualiza el DOM por ti.

**Dos ideas fundamentales:**
1. **Componentes:** divides la interfaz en piezas reutilizables (Navbar, Formulario, Tarjeta). Como Legos.
2. **Renderizado declarativo:** describes qué mostrar según el estado; React redibuja lo necesario. Usa un **Virtual DOM** (copia en memoria) para ser eficiente.

**Todo lo de la etapa 1 sigue vivo:** funciones → componentes; `.map()` → renderizar listas; eventos → onClick; interfaces → tipar props; Axios → traer datos.

**Error común:** seguir en "modo etapa 1" y usar `getElementById`/`innerHTML` dentro de React. En React casi nunca tocas el DOM directamente.

---

## 15. Crear proyecto con Vite y estructura

**Vite** = empaquetador y servidor de desarrollo rápido. Reemplaza el flujo manual (Tailwind CLI + tsc --watch + Live Server) por un entorno integrado con recarga automática (HMR).

**Crear y arrancar:**
```bash
npm create vite@latest      # elegir: React + TypeScript
cd nombre-proyecto
npm install                 # instala dependencias (obligatorio antes de dev)
npm run dev                 # levanta servidor → http://localhost:5173/
```

**Estructura (lo importante):**
```
src/            → TU código (aquí trabajas)
  App.tsx       → componente principal
  main.tsx      → monta App en el #root del HTML
  index.css     → estilos globales
index.html      → tiene <div id="root"></div>, casi no se toca
vite.config.ts  → config de Vite
```
Flujo: `index.html` (#root) ← `main.tsx` (mete App) ← `App.tsx` (tu app).

**Limpiar el proyecto** — dejar `App.tsx` mínimo:
```tsx
import './App.css'
function App() {
  return ( <>  </> )   // Fragment vacío
}
export default App
```

**Tailwind en React + Vite:**
```bash
npm install tailwindcss @tailwindcss/vite
```
En `vite.config.ts` agregar el plugin; en `index.css` poner `@import "tailwindcss";`.

**Errores comunes:**
1. Olvidar `npm install` antes de `npm run dev`.
2. Buscar dónde escribir código → siempre en `src/`.
3. Elegir JavaScript en vez de TypeScript al crear.

---

## 16. Componentes y JSX

Un componente = una **función que devuelve JSX** (interfaz). El "HTML dentro del JS" es JSX (TSX con TypeScript).

```tsx
function Component() {
  /* código TS */
  return (
    <>
      {/* JSX */}
    </>
  )
}
export default Component;
```

**Reglas fundamentales:**
1. **Nombre en MAYÚSCULA** (`CourseList`). React distingue componentes de etiquetas HTML por la mayúscula.
2. **Devuelve UN solo elemento raíz.** Varios hermanos → envolver en un **Fragment** `<> </>` (agrupa sin agregar nada al HTML).
3. **`export default`** para reutilizarlo.

**JSX no es HTML, es casi HTML:**
- `class` → `className` (class es palabra reservada de JS).
- `for` → `htmlFor` (for es reservada).
- Etiquetas sin cierre se autocierran: `<input />`, `<img />`.

**Insertar JS con llaves `{}`** (la ventana del JSX a JavaScript):
```tsx
function Saludo() {
  const nombre = "Patch";
  return <h1>Hola, {nombre}</h1>
}
```

**Crear y usar un componente:**
```tsx
// src/components/CourseList.tsx
function CourseList() {
  return (
    <>
      <h1 className="text-xl">Course List</h1>
      <ul>
        <li>DBP</li>
        <li>ADA</li>
      </ul>
    </>
  )
}
export default CourseList;
```
```tsx
// App.tsx
import CourseList from './components/CourseList'
function App() {
  return (
    <>
      <CourseList />    {/* se usa como etiqueta, con mayúscula y autocierre */}
    </>
  )
}
export default App;
```

Atajo VS Code: **`rfce`** genera la plantilla del componente. Los componentes viven en `src/components/`.

**Errores comunes:**
1. Olvidar cambiar `class` → `className` (al copiar HTML de la etapa 1).
2. Devolver varios elementos sin envolver (falta el Fragment).
3. Nombrar el componente con minúscula.
4. Olvidar `export default` o el `import`.

---

## 17. Props

Props = datos que un componente **padre** pasa a un componente **hijo**. Son como los **parámetros de una función** (un componente es una función, las props son sus parámetros).

**Pasar** (en el JSX del padre, como atributos):
```tsx
<Course name="DBP" />
```

**Recibir** (en el hijo, con interface para tipar):
```tsx
interface CourseProps {
  name: string;
}
function Course({ name }: CourseProps) {   // desestructuración { name }
  return <li>{name}</li>;                   // usar con llaves {}
}
export default Course;
```

La desestructuración `{ name }` extrae la prop directamente. Equivale a:
```tsx
function Course(props: CourseProps) {
  return <li>{props.name}</li>;
}
```

**Reutilización — un componente, muchos usos:**
```tsx
import Course from "./Course";
function CourseList() {
  return (
    <>
      <Course name="Course1" />
      <Course name="Course2" />
    </>
  );
}
```

**Múltiples props y el tema de comillas vs llaves:**
```tsx
interface CourseProps { name: string; isCompleted: boolean; }
function Course({ name, isCompleted }: CourseProps) {
  return <li>{name} {isCompleted ? "✅" : "❌"}</li>;
}
// uso:
<Course name="DBP" isCompleted={true} />
```
- **String** → comillas: `name="DBP"`.
- **No-string** (boolean, number, variable, objeto) → llaves: `isCompleted={true}`, `edad={20}`.
Las llaves son la ventana a JavaScript.

**Errores comunes:**
1. Olvidar llaves para no-strings (`isCompleted="true"` pasa el texto "true", no el booleano).
2. Nombre de prop no coincide entre padre e hijo.
3. Olvidar tipar las props con interface.
4. **Intentar modificar una prop en el hijo.** Las props son de SOLO LECTURA. Si necesitas algo que cambie → eso es *estado* (useState, próximo tema).

---

## 18. Eventos (onClick, onChange, onSubmit)

En React los eventos van **en el JSX** como atributos en **camelCase**, con la función entre llaves.

```tsx
// Etapa 1: button.addEventListener('click', ...)
// React:
function Button() {
  function handleClick() {
    console.log('clicked!');
  }
  return <button onClick={handleClick}>Click me!</button>;
}
```

**Regla de oro:** se pasa la función SIN paréntesis.
```tsx
<button onClick={handleClick}>    {/* ✅ se ejecuta al hacer clic */}
<button onClick={handleClick()}>  {/* ❌ se ejecuta al renderizar */}
```

**Los tres eventos:**
- `onClick` — al presionar (botones).
- `onChange` — al cambiar un input. Se lee con `e.target.value`:
  ```tsx
  function handleChange(e) { console.log(e.target.value); }
  <input onChange={handleChange} />
  ```
- `onSubmit` — al enviar un formulario. Usa `preventDefault` igual que en la etapa 1:
  ```tsx
  function handleSubmit(e) { e.preventDefault(); /* ... */ }
  <form onSubmit={handleSubmit}> <button type="submit">Enviar</button> </form>
  ```

**Errores comunes:**
1. Pasar la función con paréntesis (`onClick={fn()}`) → se ejecuta al renderizar, no al clic.
2. Escribir el evento en minúscula (`onclick` ❌ → `onClick` ✅).
3. Olvidar `preventDefault()` en `onSubmit`.

---

## 19. useState (estado)

El **estado** es la memoria de un componente: datos que cambian con el tiempo y que, al cambiar, hacen que la pantalla se **redibuje automáticamente**. Una variable normal NO provoca redibujado; el estado sí.

```tsx
import { useState } from 'react';

function Contador() {
  const [count, setCount] = useState(0);   // [valor, funciónParaCambiarlo] = useState(inicial)

  function sumar() {
    setCount(count + 1);   // cambia el estado → React redibuja
  }

  return (
    <div>
      <p>Contador: {count}</p>
      <button onClick={sumar}>Sumar</button>
    </div>
  );
}
```

**Reglas de oro:**
- Para cambiar el estado usa SIEMPRE `setState`, nunca reasignes la variable.
  ```tsx
  count = count + 1;    // ❌ React no se entera
  setCount(count + 1);  // ✅
  ```
- Los hooks se declaran al COMIENZO del componente (nunca dentro de if/bucles).
- El estado NO cambia inmediatamente tras `setState`; se aplica en el siguiente render.

**Passing values vs updater functions.** Cuando el nuevo estado depende del anterior:
```tsx
setAge(age + 1);   // usa valor "congelado"
setAge(age + 1);   // 42 → 43 (ambos usan 42)

setAge(a => a + 1);   // usa el valor más reciente
setAge(a => a + 1);   // 42→43, 43→44 ✅
```
Regla: si el nuevo estado depende del anterior → usa `setAlgo(prev => ...)`.

**Errores comunes:**
1. Modificar el estado directamente (`count = ...`).
2. Esperar que el estado cambie en la misma línea tras `setState`.
3. Declarar useState dentro de if/bucle.
4. Usar una variable normal esperando que actualice la pantalla.

---

## 20. useEffect

Sirve para **sincronizar con sistemas externos** (APIs, temporizadores). Caso estrella: **traer datos del backend cuando el componente aparece.**

```tsx
useEffect(setup, dependencies?);
```

**El array de dependencias controla CUÁNDO corre:**
```tsx
useEffect(() => { /* cada render */ });            // sin array (casi nunca)
useEffect(() => { /* solo al montar */ }, []);      // [] = una vez al aparecer ← el más usado
useEffect(() => { /* al cambiar a o b */ }, [a, b]); // corre cuando a o b cambian
```

**Función de limpieza (cleanup)** — se ejecuta al desmontar:
```tsx
useEffect(() => {
  const timer = setInterval(() => setCount(p => p + 1), 1000);
  return () => { clearInterval(timer); };   // limpieza al desaparecer
}, []);
```

**Patrón para traer datos del backend** (junta TODO: useState + useEffect + async + Axios):
```tsx
function ListaEstudiantes() {
  const [estudiantes, setEstudiantes] = useState([]);

  useEffect(() => {
    async function cargar() {              // async DENTRO (no en el useEffect directo)
      try {
        const res = await axios.get("http://localhost:8080/students");
        setEstudiantes(res.data);
      } catch (error) { console.error(error); }
    }
    cargar();
  }, []);   // [] = solo al aparecer

  return <ul>{estudiantes.map(e => <li key={e.id}>{e.nombre}</li>)}</ul>;
}
```

**Errores comunes:**
1. Olvidar el `[]` cuando quieres "una sola vez" → puede causar BUCLE INFINITO de peticiones.
2. Poner `async` directo en useEffect (`useEffect(async () => ...)` ❌). Define una función async dentro y llámala. Razón: useEffect debe retornar undefined o una función de limpieza, pero async retorna una promesa.
3. Olvidar la limpieza en efectos con timers/suscripciones.

---

## 21. Lifting State Up

Cuando varios componentes necesitan **compartir/coordinar** un dato, ese estado sube al **ancestro común más cercano**.

**Flujo unidireccional:**
- El estado vive en el **padre**.
- Los **valores** bajan a los hijos por props.
- Las **funciones** bajan a los hijos por props (para que pidan cambios).
- Los hijos NO cambian el estado directamente: **avisan al padre** llamando a la función que recibieron.

```tsx
function Padre() {
  const [count, setCount] = useState(0);   // estado vive aquí
  return (
    <div>
      <p>Total: {count}</p>
      <Boton onSumar={() => setCount(count + 1)} etiqueta="A" />
      <Boton onSumar={() => setCount(count + 1)} etiqueta="B" />
    </div>
  );
}

interface BotonProps {
  onSumar: () => void;   // función sin params que no devuelve nada
  etiqueta: string;
}
function Boton({ onSumar, etiqueta }: BotonProps) {
  return <button onClick={onSumar}>{etiqueta}</button>;
}
```

**Regla:** los datos bajan (props), los eventos suben (funciones).

**Errores comunes:**
1. Dejar el estado en cada hijo cuando deberían compartirlo → no se coordinan.
2. Que el hijo intente modificar el estado del padre directamente (debe usar la función recibida).
3. Subir el estado demasiado arriba (usa el ancestro común MÁS CERCANO).

---

## 22. Context API

Evita el **prop drilling** (pasar props por muchos niveles intermedios que no las usan). Permite que un dato esté disponible para cualquier descendiente sin pasarlo manualmente.

**Tres pasos:**

1. **Crear** (fuera del componente):
   ```tsx
   const SomeContext = createContext(defaultValue);
   ```
2. **Proveer** — envolver con el `Provider`:
   ```tsx
   function App() {
     const [theme, setTheme] = useState('light');
     return (
       <SomeContext.Provider value={theme}>
         <Page />
       </SomeContext.Provider>
     );
   }
   ```
3. **Consumir** — con `useContext` en cualquier descendiente:
   ```tsx
   import { useContext } from 'react';
   function MyComponent() {
     const theme = useContext(SomeContext);
   }
   ```

**Los tres pasos:** `createContext` (crear) → `<Context.Provider>` (proveer) → `useContext` (consumir).
El `useState` es solo la FUENTE del valor, no un paso del Context.

**Context vs Lifting State Up:**
- Lifting state up → pocos componentes cercanos (primera opción).
- Context → muchos componentes o muy separados en el árbol.

**Errores comunes:**
1. Usar `useContext` en un componente FUERA del Provider → obtiene el valor por defecto, no el real.
2. Crear el contexto DENTRO del componente (va fuera, a nivel de archivo).
3. Abusar de Context para todo (dificulta rastrear datos).

---

## 23. Custom Hooks

Empaquetar **lógica reutilizable** (que usa otros hooks) para no repetirla. Es una **función que usa hooks** y cuyo nombre **empieza con `use`**.

```tsx
function useOnlineStatus() {          // nombre empieza con "use"
  const [isOnline, setIsOnline] = useState(true);
  useEffect(() => { /* lógica */ }, []);
  return isOnline;                     // devuelve datos, no JSX
}

// Reutilizado en cualquier componente:
function StatusBar() {
  const isOnline = useOnlineStatus();
  return <p>{isOnline ? "Conectado" : "Sin conexión"}</p>;
}
```

Ejemplo útil — hook para traer datos del backend:
```tsx
function useEstudiantes() {
  const [estudiantes, setEstudiantes] = useState([]);
  useEffect(() => {
    async function cargar() {
      try { const res = await axios.get("http://localhost:8080/students"); setEstudiantes(res.data); }
      catch (e) { console.error(e); }
    }
    cargar();
  }, []);
  return estudiantes;
}
```

**Componente vs custom hook:**
- Componente → devuelve **interfaz (JSX)**. Reutiliza interfaz.
- Custom hook → devuelve **datos/lógica**. Reutiliza lógica.

**Errores comunes:**
1. No empezar el nombre con `use`.
2. Confundir custom hook (lógica) con componente (interfaz).
3. Crear un custom hook cuando la lógica solo se usa en un lugar (no hace falta).

---

## 24. Ciclo de vida de componentes

Tres fases, todas manejadas por `useEffect` (no es concepto nuevo, es el nombre formal de lo que hace el array de dependencias):

- **Mounting** (aparece): `useEffect(() => {...}, [])` → una vez al montar. Aquí traes datos por primera vez.
- **Updating** (cambia estado/props): `useEffect(() => {...}, [x])` → cuando `x` cambia.
- **Unmounting** (desaparece): la función de limpieza `return () => {...}` → al desmontar.

```tsx
function Ejemplo() {
  const [count, setCount] = useState(0);

  useEffect(() => { console.log("montado"); }, []);           // MOUNT
  useEffect(() => { console.log("count:", count); }, [count]); // UPDATE

  useEffect(() => {                                            // UNMOUNT (cleanup)
    const timer = setInterval(() => setCount(p => p + 1), 1000);
    return () => clearInterval(timer);
  }, []);

  return <p>{count}</p>;
}
```

**En componentes de función modernos, todo el ciclo de vida se maneja con useEffect** (no hay métodos de ciclo de vida separados; eso era en clases antiguas).

**Errores comunes:**
1. Olvidar la limpieza en el unmount → fugas de memoria.
2. Buscar métodos especiales de ciclo de vida (no existen en componentes de función).

---

## REGLAS DE ORO GENERALES (chuleta rápida)

**Etapa 1:**
- Cliente ↔ servidor ↔ BD. El cliente solo habla con el servidor.
- `const` por defecto, `let` solo si cambia.
- Siempre `===`, nunca `==`.
- Con llaves en arrow function → escribe `return`.
- En `.map()`: usa el singular (cada elemento) adentro, no el array.
- `.value` para inputs, `.innerHTML` para el resto.
- `preventDefault()` en submit para no recargar.
- Tipo después del nombre en TS: `nombre: string`.
- `await` solo dentro de `async`. Sin await → undefined.
- `await` de la petición SIEMPRE dentro del try.
- Los datos de Axios están en `response.data`.

**Etapa 2 (React):**
- Componentes: MAYÚSCULA, un elemento raíz (Fragment), export default.
- En JSX: `className`, `htmlFor`, `{}` para insertar JS.
- `return (` en la MISMA línea (nunca `return` solo y el JSX abajo).
- Props: de solo lectura. Lo que cambia es estado (useState).
- Eventos: función SIN paréntesis (`onClick={fn}`), camelCase.
- Estado: cambia con `setState`, nunca reasignes. Provoca redibujado.
- Si el nuevo estado depende del anterior: `setAlgo(prev => ...)`.
- useEffect `[]` = al montar; `[x]` = cuando x cambia; `return` = limpieza al desmontar.
- Para traer datos del backend: useEffect con `[]` + función async interna + Axios.
- Lifting state up: datos bajan (props), eventos suben (funciones).
- Context: `createContext` (fuera) → `Provider` (envuelve) → `useContext` (consume).
- Custom hooks: nombre empieza con `use`, devuelven datos no JSX.

---

*Repaso completo: Etapa 1 + React entero. Listo para el proyecto final integrador.*
