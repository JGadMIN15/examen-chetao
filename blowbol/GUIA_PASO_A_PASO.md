# Guía paso a paso para el examen

Cómo enfrentarte a cualquier modificación de la práctica Blood Bowl: por dónde empezar, cómo construir cada método poco a poco y qué puedes reutilizar siempre.

## 1. Antes de escribir nada: las 5 preguntas

Lee el enunciado y contesta estas preguntas. Con las respuestas ya tienes medio ejercicio hecho.

| # | Pregunta | Ejemplo (contar jugadores de un entrenador) |
|---|---|---|
| 1 | ¿Existe ya un método en el DAO que haga esto? | No → hay que crearlo |
| 2 | ¿Qué archivos toco? | `EntrenadorDAO.java` + `Main.java` |
| 3 | ¿Qué SQL necesito? (pruébalo en DBeaver) | `SELECT COUNT(*) FROM jugador WHERE entrenador_id = 1` |
| 4 | ¿Qué devuelve el método del DAO? | Un número → `int` |
| 5 | ¿Qué método mío se parece más? | `findById` (busca una cosa con un `?`) |

### Regla para saber qué archivos tocar

```text
¿Hace falta un SQL que todavía no tengo?
 ├─ NO → solo Main (llamo a un método que ya existe)
 └─ SÍ → primero el DAO (ahí va TODO el SQL) y después Main
```

Main **nunca** lleva SQL. Solo pide datos, llama al DAO y muestra resultados.

### Orden de trabajo

1. Probar el SQL en DBeaver con valores fijos.
2. Escribir el método del DAO (pasos 1 a 4 de la sección 3).
3. Compilar.
4. Escribir lo de Main (sección 5).
5. Compilar y probar: caso correcto, id que no existe y letras en vez de números.

---

## 2. La cabecera de un método

La cabecera es lo que más bloquea al empezar. Tiene 4 partes:

```java
public    int    contarJugadores   (int entrenadorId)   {
  (1)     (2)         (3)                 (4)
```

| Parte | Significa | Pregunta |
|---|---|---|
| (1) `public` / `private` (+ `static`) | Quién puede usarlo | ¿Lo llama otra clase? |
| (2) Tipo de retorno | Qué devuelve | ¿Qué le entrego a quien me llama? |
| (3) Nombre | Cómo se llama | Un verbo en camelCase |
| (4) Parámetros | Qué datos recibe | ¿Qué necesito saber? Uno por cada `?` del SQL |

### Solo hay DOS cabeceras posibles en este proyecto

| Dónde | Cabecera | Por qué |
|---|---|---|
| **En un DAO** | `public TIPO nombre(parámetros) {` | `public` porque lo llama Main (otra clase). Sin `static` porque se usa con el objeto `entrenadorDAO.` |
| **En Main** | `private static void nombre() {` | `private` porque solo lo usa Main. `static` porque `main` es static. `void` porque solo imprime |

### ¿Qué tipo de retorno pongo?

| Si el método… | Tipo | `return` final (si falla) |
|---|---|---|
| Cambia o borra algo (UPDATE, DELETE) | `boolean` | `return false;` |
| Devuelve varios resultados | `ArrayList<Jugador>` / `ArrayList<Entrenador>` | `return lista;` |
| Busca uno solo | `Jugador` / `Entrenador` | `return null;` |
| Devuelve un número (COUNT, SUM…) | `int` | `return 0;` |
| Solo imprime (los de Main) | `void` | no lleva |

### El nombre

Verbo en camelCase: primera palabra en minúscula y cada palabra nueva en mayúscula. Sin espacios, tildes ni ñ.
Ejemplos: `contarJugadores`, `cambiarRaza`, `findByRaza`, `curar`.

> ⚠️ Cuando llames al método desde Main, el nombre tiene que ser **exactamente igual**, letra por letra y con las mismas mayúsculas.

### Los parámetros

`(tipo nombre, tipo nombre)`. Uno por cada dato que el usuario elige:

- Un id → `(int id)`
- Un texto → `(String raza)`
- Las dos cosas → `(int id, String raza)`
- Nada → `()`

---

## 3. Construir el método del DAO en 4 pasos

No escribas el método de golpe. Hazlo por capas y compila después de cada paso.

### PASO 1 – Cabecera + return provisional

```java
    public int contarJugadores(int entrenadorId) {
        return 0;
    }
```

Pon ya el `return` final de la tabla anterior. Sin él sale el error `missing return statement` (prometes devolver algo y no lo haces).

### PASO 2 – El SQL

Primero en DBeaver con un valor fijo:

```sql
SELECT COUNT(*) FROM jugador WHERE entrenador_id = 1;
```

Cuando funcione, cambia el valor por `?` y mételo en un String:

```java
    public int contarJugadores(int entrenadorId) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";
        return 0;
    }
```

- Entre comillas dobles.
- Sin `;` dentro de las comillas.
- Un `?` por cada dato que el usuario elige.
- Textos fijos en SQL van con comillas simples: `'orco'`. Pero si los elige el usuario, van con `?`.

### PASO 3 – Preparar y rellenar los `?` (siempre igual)

```java
    public int contarJugadores(int entrenadorId) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);

        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

La línea del `try` y el `catch` **se copian siempre tal cual**. Solo piensas los `setX`:

| Lo que metes en el `?` | Método |
|---|---|
| Número entero | `statement.setInt(n, valor);` |
| Texto | `statement.setString(n, valor);` |
| true / false | `statement.setBoolean(n, valor);` |

`n` es la posición del `?` contando **desde 1**, de izquierda a derecha.

```java
String sql = "UPDATE entrenador SET raza = ? WHERE id = ?";
//                                         ↑1           ↑2
statement.setString(1, nuevaRaza);
statement.setInt(2, id);
```

> El `?` es un hueco en un formulario. `setInt(1, entrenadorId)` = "en el hueco 1 pon el valor de entrenadorId". El valor viene de la cabecera del método, que a su vez viene de lo que Main le pasó.

### PASO 4 – Ejecutar y devolver (lo único que varía según el tipo)

Va en la línea vacía debajo de los `setX`. Elige la variante según lo que devuelve tu método:

**4A. Devuelve `boolean` (UPDATE / DELETE):**

```java
            return statement.executeUpdate() > 0;
```

`executeUpdate()` devuelve cuántas filas ha cambiado. `> 0` → true si el id existía.

**4B. Devuelve un número (`int`):**

```java
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
```

**4C. Devuelve uno (`Entrenador` / `Jugador`):**

```java
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return leerEntrenador(resultSet);
                }
            }
```

**4D. Devuelve una lista (`ArrayList`):** necesita además la lista vacía antes del `try` y devolverla al final.

```java
        ArrayList<Entrenador> entrenadores = new ArrayList<>();     // antes del try
        ...
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entrenadores.add(leerEntrenador(resultSet));
                }
            }
        ...
        return entrenadores;                                        // al final
```

### Cómo elegir en el paso 4

| Pregunta | Respuesta |
|---|---|
| ¿`executeUpdate` o `executeQuery`? | UPDATE / DELETE / INSERT sin RETURNING → `executeUpdate`. SELECT → `executeQuery` |
| ¿`if` o `while`? | Una fila (buscar uno, contar) → `if`. Muchas filas (listas) → `while` |
| ¿`getInt(1)` o `getInt("columna")`? | Si la columna no tiene nombre (COUNT, SUM) → por número `getInt(1)`. Si tiene nombre → `getInt("id")` |
| ¿`leerEntrenador` o `leerJugador`? | Según la tabla. En `EntrenadorDAO` → `leerEntrenador`; en `JugadorDAO` → `leerJugador` |

---

## 4. Lo que SIEMPRE se reutiliza y lo que cambia

### Siempre igual (se copia sin pensar)

```java
try (PreparedStatement statement = connection.prepareStatement(sql)) {
    ...
} catch (SQLException sqle) {
    mostrarError(sqle);
}
```

```java
try (ResultSet resultSet = statement.executeQuery()) {      // en los SELECT
    ...
}
```

```java
while (resultSet.next()) {      // listas
if (resultSet.next()) {         // una fila
```

### Lo que cambia

| Línea | Qué cambias |
|---|---|
| Cabecera | Nombre, tipo devuelto y parámetros |
| `String sql` | La consulta |
| `setX` | Un `set` por cada `?` (tipo, posición y variable) |
| Paso 4 | La variante A, B, C o D |
| `return` final | `false` / `0` / `null` / la lista |

### Qué método copiar como base

| Te piden… | Copia de… | Variante |
|---|---|---|
| Cambiar un campo por id | `JugadorDAO.lesionar()` | 4A |
| Cambiar un campo que escribe el usuario | `EntrenadorDAO.cambiarRaza()` (hecho en práctica) | 4A |
| Borrar | `delete()` | 4A |
| Contar / sumar | `findById()` cambiando el return | 4B |
| Buscar uno | `EntrenadorDAO.findById()` | 4C |
| Listar sin filtro del usuario | `findAll()` | 4D |
| Listar con filtro del usuario | `JugadorDAO.findByEntrenador()` | 4D |

**Truco:** no escribas desde cero. Copia el método más parecido, pégalo **debajo** de él (dentro de la clase), cámbiale el nombre y cambia solo las líneas de la tabla de arriba.

---

## 5. Main: 3 sitios y 3 bloques

### Los 3 sitios que se tocan siempre

```java
// (1) En mostrarMenu(), antes de "0. Salir":
System.out.println("10. Contar jugadores de un entrenador");

// (2) En el switch de main(), antes de "case 0":
case 10 -> contarJugadoresEntrenador();

// (3) El método, antes de "// ---------- Lectura de teclado":
private static void contarJugadoresEntrenador() {
    ...
}
```

> ⚠️ El número del menú y el del `case` tienen que coincidir. Y el nombre del `case` tiene que ser igual que el del método.

### Los 3 bloques del método de Main

**Bloque 1 – Pedir datos:**

```java
        listarEntrenadores();                          // o listarTodosLosJugadores()
        int id = leerEntero("Id del entrenador: ");    // para números
        String raza = leerTexto("Raza: ");             // para textos (si hace falta)
```

**Bloque 2 – Comprobar que existe (cuando haga falta):**

```java
        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }
```

¿Cuándo hace falta? Cuando el DAO no te dice si el id existía: listas (vacía puede ser "no existe" o "no tiene nada"), números (0 puede ser "no existe" o "no tiene ninguno"), o cuando quieres usar el nombre en el mensaje. **No** hace falta con UPDATE/DELETE, porque ya devuelven `false` si no existe.

**Bloque 3 – Llamar al DAO y mostrar:** depende de lo que devuelve.

```java
// Devuelve boolean:
        if (entrenadorDAO.cambiarRaza(id, raza)) {
            System.out.println("Raza actualizada.");
        } else {
            System.out.println("No existe ningún entrenador con id " + id);
        }

// Devuelve int:
        int total = entrenadorDAO.contarJugadores(id);
        System.out.println(entrenador.getNombre() + " tiene " + total + " jugadores.");

// Devuelve una lista:
        ArrayList<Jugador> jugadores = jugadorDAO.findByEntrenador(id);
        if (jugadores.isEmpty()) {
            System.out.println("No hay resultados.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
```

### Qué método de Main copiar

| El método del DAO devuelve… | Copia de Main… |
|---|---|
| `boolean` | `lesionarJugador()` |
| Una lista sin pedir nada | `listarEntrenadores()` |
| Una lista pidiendo un id | `listarJugadoresDeEntrenador()` |
| Un número | `listarJugadoresDeEntrenador()` hasta el `return;` y después el bloque 3 de `int` |

---

## 6. Ejemplo completo resuelto: contar jugadores de un entrenador

### Las 5 preguntas

1. ¿Existe ya? No.
2. Archivos: `EntrenadorDAO` + `Main`.
3. SQL: `SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?`
4. Devuelve: `int`.
5. Se parece a: `findById`.

### DAO (EntrenadorDAO.java, dentro de la clase)

```java
    public int contarJugadores(int entrenadorId) {                            // paso 1
        String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";  // paso 2
        try (PreparedStatement statement = connection.prepareStatement(sql)) { // paso 3
            statement.setInt(1, entrenadorId);                                 // paso 3
            try (ResultSet resultSet = statement.executeQuery()) {             // paso 4B
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        } catch (SQLException sqle) {                                          // paso 3
            mostrarError(sqle);
        }
        return 0;                                                              // paso 1
    }
```

### Main.java

```java
// (1) menú
System.out.println("10. Contar jugadores de un entrenador");

// (2) switch
case 10 -> contarJugadoresEntrenador();

// (3) método
    private static void contarJugadoresEntrenador() {
        listarEntrenadores();                                     // bloque 1
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);       // bloque 2
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        int total = entrenadorDAO.contarJugadores(id);            // bloque 3
        System.out.println(entrenador.getNombre() + " tiene " + total + " jugadores.");
    }
```

### El camino de un dato

```text
Usuario escribe 3
  → Main: int id = leerEntero(...)              id = 3
  → Main: entrenadorDAO.contarJugadores(id)     le pasa el 3
  → DAO:  (int entrenadorId)                    entrenadorId = 3
  → DAO:  statement.setInt(1, entrenadorId)     rellena el ? con 3
  → BD:   SELECT COUNT(*) ... WHERE entrenador_id = 3   → devuelve 3
  → DAO:  return resultSet.getInt(1)            devuelve 3 a Main
  → Main: int total = ...                       total = 3
  → Pantalla: "Griff Oberwald tiene 3 jugadores."
```

---

## 7. Llaves e indentación

### La regla

Cada `{` mete lo de dentro **4 espacios más a la derecha**. Cada `}` vuelve al nivel anterior y queda **justo debajo** de la línea que la abrió.

```java
    public int metodo() {                       // 4 espacios
        String sql = "...";                     // 8
        try (...) {                             // 8
            statement.setInt(1, id);            // 12
            try (...) {                         // 12
                if (...) {                      // 16
                    return ...;                 // 20
                }                               // 16  cierra if
            }                                   // 12  cierra try de dentro
        } catch (SQLException sqle) {           // 8   cierra try de fuera
            mostrarError(sqle);                 // 12
        }                                       // 8   cierra catch
        return 0;                               // 8
    }                                           // 4   cierra método
```

### Trucos

- Al escribir una `{`, escribe **enseguida** su `}` debajo y después rellena el interior.
- Cuenta: cuántas `{` abres y cuántas `}` cierras. Tienen que ser las mismas.
- `Shift+Alt+F` coloca la indentación automáticamente, pero **solo si las llaves están bien**. Primero arregla las llaves, después pulsa `Shift+Alt+F`.
- Si una `}` no tiene a nadie encima a su misma altura, falta o sobra alguna.

### Dónde va cada método

```java
public class EntrenadorDAO {         // empieza la clase
    método 1 { }
    método 2 { }
    TU MÉTODO NUEVO { }              // entre otros métodos
    private leerEntrenador { }
    private mostrarError { }
}                                    // termina la clase: NADA después
```

- Nunca un método dentro de otro.
- Nunca después de la última `}` del archivo.
- Lo más cómodo: justo debajo del método que has copiado.

---

## 8. Sintaxis básica que necesitas

| Quiero… | Se escribe |
|---|---|
| Variable número | `int id = 5;` |
| Variable texto | `String nombre = "Pepe";` |
| Lista vacía | `ArrayList<Jugador> jugadores = new ArrayList<>();` |
| Añadir a la lista | `jugadores.add(jugador);` |
| ¿Lista vacía? | `if (jugadores.isEmpty()) {` |
| Recorrer lista | `for (Jugador jugador : jugadores) {` |
| Comparar números | `if (id == 5) {` |
| Comparar textos | `if (texto.equals("S")) {` (nunca `==` con texto) |
| ¿Es null? | `if (entrenador == null) {` |
| Y / O / NO | `&&` / `\|\|` / `!` |
| Salir del método | `return;` |
| Imprimir | `System.out.println("Texto " + variable);` |
| Leer número | `int id = leerEntero("Mensaje: ");` |
| Leer texto | `String texto = leerTexto("Mensaje: ");` |
| Llamar al DAO | `entrenadorDAO.metodo(dato1, dato2)` |

### Reglas que siempre fallan

- Cada sentencia termina en `;`. Las líneas que abren `{` (`if`, `for`, `try`, cabecera) **no** llevan `;`.
- Textos de Java con comillas dobles `"..."`. Textos dentro del SQL con comillas simples `'...'`.
- Los índices de los `?` y de las columnas empiezan en **1**, no en 0.

---

## 9. Errores típicos y qué hacer

| Error del compilador | Qué significa | Solución |
|---|---|---|
| `missing return statement` | El método promete devolver algo y no hay `return` en algún camino | Añadir el `return` final (`false`, `0`, `null`, la lista) |
| `cannot find symbol` | Llamas a algo que no existe con ese nombre | Revisar que el nombre sea idéntico; comprobar que el método existe en el DAO |
| `class, interface, enum, or record expected` | Has escrito código fuera de la clase | Mover el método antes de la última `}` del archivo |
| `illegal start of expression` | Falta una `}` antes (Java cree que el método anterior no ha terminado) | Contar llaves del método anterior |
| `';' expected` | Falta un `;` | Mirar la línea indicada y la anterior |
| `method ... is already defined` | Dos métodos con el mismo nombre y parámetros | Cambiar el nombre del que copiaste |
| `incompatible types` | Devuelves un tipo distinto al de la cabecera | Revisar el tipo de retorno |

| Error al ejecutar | Qué significa | Solución |
|---|---|---|
| `No value specified for parameter 1` | Hay un `?` sin `setX` | Añadir el `set` que falta |
| `The column index is out of range` | Más `setX` que `?`, o empezar en 0 | Contar los `?` y empezar en 1 |
| `syntax error at or near ...` | El SQL está mal escrito | Probarlo en DBeaver |
| `column "xxx" does not exist` | Nombre de columna mal escrito | Mirarlo en DBeaver |
| `No results were returned by the query` | `executeQuery` con un UPDATE/DELETE | Usar `executeUpdate` |
| El cambio "no hace nada" | No se ha recompilado | Ejecutar con `run.bat` o ▶ |
| La opción no aparece en el menú | Falta la línea en `mostrarMenu()` | Revisar los 3 sitios de Main |

---

## 10. Checklist final

Antes de decir "ya está", repasa:

- El SQL funciona en DBeaver.
- El método del DAO está **dentro de la clase** y no dentro de otro método.
- La cabecera del DAO es `public` y la de Main `private static void`.
- Hay un `setX` por cada `?`, empezando en 1.
- `executeUpdate` para UPDATE/DELETE, `executeQuery` para SELECT.
- `if` para una fila, `while` para varias.
- Hay `return` al final del método del DAO.
- El nombre del método es idéntico en el DAO y en la llamada desde Main.
- El número del menú coincide con el del `case`.
- Las llaves están equilibradas y la indentación es de 4 en 4.
- Compila y lo has probado: caso correcto, id que no existe y letras.


public  ????  nombre(int id) {
    String sql = "????";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        ????
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return ????;
}