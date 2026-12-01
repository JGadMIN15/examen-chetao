## 8. Qué reutilizar, pasos y consejos

Todo lo que ya tienes escrito en la práctica y puedes aprovechar para crear métodos nuevos, más los pasos y consejos para el examen.

### 8.1 Métodos que YA EXISTEN y puedes llamar sin escribir nada

Antes de crear algo, mira si ya lo tienes. Estos métodos se pueden **llamar directamente**:

| Método | Dónde está | Qué hace | Cómo se llama |
|---|---|---|---|
| `leerTexto(mensaje)` | Main | Pide un texto no vacío | `String raza = leerTexto("Raza: ");` |
| `leerEntero(mensaje)` | Main | Pide un número (repite si escribes letras) | `int id = leerEntero("Id: ");` |
| `listarEntrenadores()` | Main | Imprime todos los entrenadores | `listarEntrenadores();` |
| `listarTodosLosJugadores()` | Main | Imprime todos los jugadores | `listarTodosLosJugadores();` |
| `findById(id)` | EntrenadorDAO | Devuelve el entrenador o `null` | `entrenadorDAO.findById(id)` |
| `findAll()` | los dos DAO | Devuelve la lista completa | `jugadorDAO.findAll()` |
| `findByEntrenador(id)` | JugadorDAO | Jugadores de un entrenador | `jugadorDAO.findByEntrenador(id)` |
| `delete(id)` | los dos DAO | Borra; `true` si existía | `jugadorDAO.delete(id)` |
| `lesionar(id)` | JugadorDAO | Pone herido = TRUE | `jugadorDAO.lesionar(id)` |
| `leerEntrenador(rs)` | EntrenadorDAO (privado) | Convierte una fila en Entrenador | dentro del DAO: `leerEntrenador(resultSet)` |
| `leerJugador(rs)` | JugadorDAO (privado) | Convierte una fila en Jugador | dentro del DAO: `leerJugador(resultSet)` |
| `mostrarError(e)` | los dos DAO (privado) | Imprime el error de la BD | dentro del `catch` |

> Si lo que te piden se puede hacer solo con estos métodos, **no hace falta tocar el DAO**: solo Main.

### 8.2 Bloques del DAO que se copian siempre

Son piezas sueltas. Un método nuevo se monta **juntando piezas**.

**Pieza 1 – Preparar + capturar error** (en TODOS los métodos)

```java
try (PreparedStatement statement = connection.prepareStatement(sql)) {
    // aquí van las piezas 2 y 3
} catch (SQLException sqle) {
    mostrarError(sqle);
}
```

Sacada de: cualquier método del DAO (por ejemplo `lesionar`).

**Pieza 2 – Rellenar los `?`** (una línea por cada `?`)

```java
statement.setInt(1, id);            // número
statement.setString(2, texto);      // texto
statement.setBoolean(3, valor);     // true/false
```

**Pieza 3 – Ejecutar** (elige UNA según lo que devuelve el método)

```java
// 3A · boolean (UPDATE / DELETE)         → sacada de lesionar() / delete()
return statement.executeUpdate() > 0;

// 3B · int (COUNT, SUM...)               → hecha en el ejercicio de contar
try (ResultSet resultSet = statement.executeQuery()) {
    if (resultSet.next()) {
        return resultSet.getInt(1);
    }
}

// 3C · un objeto                         → sacada de findById()
try (ResultSet resultSet = statement.executeQuery()) {
    if (resultSet.next()) {
        return leerEntrenador(resultSet);
    }
}

// 3D · una lista                         → sacada de findByEntrenador()
try (ResultSet resultSet = statement.executeQuery()) {
    while (resultSet.next()) {
        lista.add(leerJugador(resultSet));
    }
}
```

**Pieza 4 – Lista vacía** (solo si devuelves una lista; va ANTES del `try`)

```java
ArrayList<Jugador> jugadores = new ArrayList<>();
```

**Pieza 5 – Return final** (después del `catch`)

```java
return false;    // boolean
return 0;        // int
return null;     // objeto
return lista;    // lista
```

### 8.3 Cómo se montan las piezas

| Tipo de método | Piezas | Ejemplo en tu código |
|---|---|---|
| Cambiar / borrar | 1 + 2 + 3A + 5 | `lesionar`, `delete` |
| Contar / sumar | 1 + 2 + 3B + 5 | ejercicio de contar |
| Buscar uno | 1 + 2 + 3C + 5 | `findById` |
| Listar con filtro | 4 + 1 + 2 + 3D + 5 | `findByEntrenador` |
| Listar sin filtro | 4 + 1 + 3D + 5 (sin pieza 2) | `findAll` |

### 8.4 Bloques de Main que se copian siempre

**Los 3 sitios:**

```java
System.out.println("N. Texto de la opción");     // mostrarMenu(), antes de "0. Salir"
case N -> nombreMetodo();                         // switch, antes de "case 0"
private static void nombreMetodo() { }            // antes de "Lectura de teclado"
```

**Pedir datos** → sacado de `lesionarJugador()`:

```java
listarEntrenadores();
int id = leerEntero("Id del entrenador: ");
String texto = leerTexto("Texto: ");
```

**Comprobar que existe** → sacado de `listarJugadoresDeEntrenador()`:

```java
Entrenador entrenador = entrenadorDAO.findById(id);
if (entrenador == null) {
    System.out.println("No existe ningún entrenador con id " + id);
    return;
}
```

**Mostrar resultado si el DAO devuelve boolean** → sacado de `lesionarJugador()`:

```java
if (entrenadorDAO.metodo(id)) {
    System.out.println("Hecho.");
} else {
    System.out.println("No existe ningún entrenador con id " + id);
}
```

**Mostrar resultado si devuelve una lista** → sacado de `listarEntrenadores()`:

```java
ArrayList<Jugador> jugadores = jugadorDAO.metodo(id);
if (jugadores.isEmpty()) {
    System.out.println("No hay resultados.");
}
for (Jugador jugador : jugadores) {
    System.out.println(jugador);
}
```

**Mostrar resultado si devuelve un número:**

```java
int total = entrenadorDAO.metodo(id);
System.out.println(entrenador.getNombre() + " tiene " + total + " jugadores.");
```

### 8.5 Mapa rápido: ¿de qué método copio?

| Me piden… | DAO: copio… | Main: copio… |
|---|---|---|
| Cambiar un dato (curar, cambiar raza, posición…) | `lesionar()` | `lesionarJugador()` |
| Borrar | `delete()` | parte de `eliminar()` |
| Listar con filtro (heridos, por raza, por posición…) | `findByEntrenador()` | `listarEntrenadores()` o `listarJugadoresDeEntrenador()` |
| Buscar uno | `findById()` | `listarJugadoresDeEntrenador()` hasta el `return;` |
| Contar | `findById()` cambiando la pieza 3 por la 3B | `listarJugadoresDeEntrenador()` + mostrar número |
| Algo que ya existe en el DAO | nada | solo Main |

### 8.6 Pasos a seguir en el examen

1. **Lee el enunciado dos veces** y subraya qué tiene que pedir, qué tiene que hacer y qué tiene que mostrar.
2. **Contesta las 5 preguntas**: ¿existe ya? ¿qué archivos? ¿qué SQL? ¿qué devuelve? ¿a qué se parece?
3. **Prueba el SQL en DBeaver** con valores fijos hasta que salga bien.
4. **DAO – cabecera + return** (pieza 5). Compila.
5. **DAO – el SQL** con `?`. Compila.
6. **DAO – piezas 1 y 2** (try/catch y los `set`). Compila.
7. **DAO – pieza 3** (ejecutar). Compila.
8. **Main – los 3 sitios** con el método vacío. Compila.
9. **Main – rellenar el método**: pedir, comprobar y mostrar. Compila.
10. **Prueba 3 casos**: uno correcto, un id que no existe y letras en vez de números.

### 8.7 Consejos

- **Compila después de cada paso.** Si sale un error, sabes que está en lo último que has escrito. Si lo escribes todo de golpe, no sabrás dónde buscar.
- **No escribas desde cero.** Copia el método más parecido, pégalo justo debajo y cámbiale el nombre lo primero de todo.
- **Al escribir `{`, escribe ya su `}`.** Después rellenas el interior. Así no se te olvida cerrar ninguna.
- **El nombre del método, idéntico en los dos sitios.** Si en el DAO es `contarJugadores`, en Main tiene que ser `contarJugadores`, con las mismas mayúsculas.
- **Un `set` por cada `?`.** Cuenta los `?` del SQL y cuenta los `set`: tienen que coincidir. Empieza en 1.
- **El SQL siempre en el DAO, nunca en Main.** Si escribes SQL en Main funcionará, pero rompes el patrón DAO de tu práctica.
- **Lee la línea que indica el error.** El compilador dice el archivo y la línea. Mira esa línea y la de encima.
- **Si te bloqueas, escribe solo la cabecera y el return.** Con eso ya compila y has empezado; después vas añadiendo piezas.
- **No toques `ConexionBD`, `ConfiguracionXML` ni `config.xml`.** Nada de lo que te pidan los necesita.
- **Explica en voz alta lo que haces.** En la entrevista se valora que entiendas el código. Di qué pieza estás poniendo y por qué: "esto es un SELECT de una fila, así que uso `executeQuery` con `if`".
- **Indenta de 4 en 4.** Al final, selecciona el método y pulsa `Shift+Alt+F`, pero solo cuando las llaves estén bien.
- **Si algo "no hace nada" al ejecutar,** seguramente no has recompilado o falta la línea en el menú o el `case`.
