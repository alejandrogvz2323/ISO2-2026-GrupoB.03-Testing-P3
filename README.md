# ISO2-2026-GrupoB.03-Testing-P3

Ingeniería del Software II, curso 2026-27. Parte de testing, **Problema 3: recomendaciones de riego para invernaderos**.

| Paso | Responsable |
|---|---|
| Paso 1. Implementación del programa | **Pareja 3**: Alejandro y Roberto |
| Paso 2. Diseño de casos de prueba (ejercicio teórico) | **Pareja 1**: Ana y Carlos |
| Paso 3. Implementación de las pruebas en JUnit | Pareja 2 |

El código está en la rama `develop`.

## Cómo compilar y ejecutar

Requisitos: Java 17 o superior y Maven 3.

```bash
mvn clean package          # compila, ejecuta los tests y genera el jar
java -jar target/ISO2-2026-GrupoB.03-Testing-P3-1.0.0.jar
```

También se puede ejecutar con `mvn compile exec:java`.

Informes de pruebas (cuando existan tests en `src/test/java`):

- Surefire: `target/surefire-reports/`
- JaCoCo: `target/site/jacoco/index.html` (se genera en la fase `test`)

## Estructura

```
src/main/java/es/uclm/iso2/riego/
├── Main.java                         Punto de entrada, monta las dependencias
├── dominio/                          Lógica de negocio (no depende de la interfaz)
│   ├── LecturaSensores.java          Datos de entrada, validados en el constructor
│   ├── RecomendadorRiego.java        Reglas de riego: recomendar(LecturaSensores)
│   ├── Recomendacion.java            Enumerado con las 7 recomendaciones posibles
│   ├── LecturaInvalidaException.java
│   ├── HumedadInvalidaException.java
│   ├── TemperaturaInvalidaException.java
│   └── HoraInvalidaException.java
└── ui/                               Interfaz por línea de comandos
    ├── Consola.java                  Interfaz de lectura/escritura
    ├── ConsolaEstandar.java          Implementación con teclado y pantalla
    ├── LectorDatos.java              Lee y convierte números, s/n y horas
    ├── AplicacionRiego.java          Controlador: pide datos y muestra el resultado
    ├── EntradaInvalidaException.java
    └── FinDeEntradaException.java
```

Principios SOLID aplicados para facilitar las pruebas:

- **Responsabilidad única:** validar los datos (`LecturaSensores`), decidir (`RecomendadorRiego`), leer y convertir texto (`LectorDatos`) y coordinar (`AplicacionRiego`) están en clases distintas.
- **Inversión de dependencias:** `AplicacionRiego` y `LectorDatos` dependen de la interfaz `Consola`, no de `System.in`/`System.out`. En los tests se puede usar `new ConsolaEstandar(new ByteArrayInputStream(...), new PrintStream(...))` o una implementación propia de `Consola`.
- **Dominio desacoplado de la interfaz:** el paquete `dominio` no importa nada de `ui`.

## Unidad principal a probar

```java
Recomendacion RecomendadorRiego.recomendar(LecturaSensores lectura) throws LecturaInvalidaException
```

### Datos de entrada (`LecturaSensores`)

| Variable | Tipo | Valores válidos | Si no es válido |
|---|---|---|---|
| humedad | double (%) | [0, 100] | `HumedadInvalidaException` |
| temperatura | double (ºC) | [-40, 60] | `TemperaturaInvalidaException` |
| previsionLluvia | boolean | true / false | — |
| hora | LocalTime | cualquier hora no nula | `HoraInvalidaException` |

`NaN` también se rechaza en humedad y temperatura. Si se llama a `recomendar(null)` se lanza `LecturaInvalidaException`.

### Pseudocódigo

```
recomendar(lectura):
    si lectura es nula -> lanzar LecturaInvalidaException
    franja <- 12:00 <= hora < 16:00

    si humedad > 60 Y temperatura < 5                          -> DRENAJE_EMERGENCIA
    si franja Y humedad < 10                                   -> RIEGO_CRITICO
    si humedad < 40 Y lluvia                                   -> NO_REGAR
    si humedad < 20 Y temperatura > 25 Y NO lluvia             -> si franja: POSPONER_RIEGO, si no: RIEGO_INTENSO
    si humedad >= 20 Y humedad <= 40 Y temperatura > 25 Y NO lluvia
                                                               -> si franja: POSPONER_RIEGO, si no: RIEGO_LIGERO
    en otro caso                                               -> SIN_ACCION
```

## Decisiones de diseño (ambigüedades del enunciado)

1. **Rangos físicos de los datos.** La humedad es un porcentaje, así que se limita a [0, 100]. Para la temperatura se toma [-40, 60] ºC, que es el rango habitual de los sensores ambientales comerciales. Fuera de esos rangos la lectura se considera errónea y se lanza una excepción al construir `LecturaSensores`, como sugiere el enunciado.
2. **Lluvia.** El enunciado habla de "previsión de lluvia en las próximas 24 horas" y de "lluvia inminente". Se modelan como un único dato booleano: hay o no hay previsión de lluvia en las próximas 24 horas.
3. **Límites entre reglas de humedad.**
   - Riego Intenso: humedad < 20 %.
   - Riego Ligero: 20 % ≤ humedad ≤ 40 % ("entre el 20 % y el 40 %", ambos incluidos), así no queda ningún hueco con la regla anterior.
   - No Regar: humedad < 40 % (estricto, tal como dice el enunciado). Por tanto, con humedad = 40 % y lluvia no se aplica ninguna regla y el resultado es Sin Acción, que en la práctica tampoco riega.
   - Drenaje: humedad > 60 % y temperatura < 5 ºC (ambos estrictos).
   - Temperatura alta: > 25 ºC (estricto).
4. **Franja de máxima insolación:** [12:00, 16:00). Las 12:00 están dentro y las 16:00 ya están fuera, para que la franja dure exactamente 4 horas y no se solape con la siguiente.
5. **Prioridad entre reglas.** El enunciado dice que no debe haber ambigüedad, pero algunas reglas pueden cumplirse a la vez. El orden elegido es:
   1. **Drenaje de Emergencia** primero, porque protege las raíces de la congelación y no es un riego, así que la franja horaria no lo pospone. No puede coincidir con ninguna regla de riego, porque todas exigen humedad ≤ 40 %.
   2. **Riego Crítico** después: es una excepción de emergencia (humedad < 10 %) dentro de la franja. Se aplica aunque haya previsión de lluvia, porque el enunciado lo activa "a menos que la humedad sea inferior al 10 %" sin poner más condiciones.
   3. **No Regar** antes que los riegos normales. Las reglas de riego ya exigen que no haya lluvia, así que no se pisan; ponerla antes deja claro que la lluvia manda.
   4. **Riego Intenso / Riego Ligero**, que pasan a **Posponer Riego** si es la franja de 12:00 a 16:00.
6. **Resultado por defecto.** Si no se cumple ninguna regla (por ejemplo, humedad entre 40 y 60 %, o temperatura ≤ 25 ºC sin lluvia) el sistema devuelve **Sin Acción**. El enunciado no dice nada para esos casos y así no se riega sin motivo.
7. **Humedad < 10 % fuera de la franja.** Se aplican las reglas normales: por ejemplo, 5 % con 30 ºC sin lluvia a las 10:00 da Riego Intenso, y 5 % con 20 ºC da Sin Acción. El Riego Crítico solo está definido dentro de la franja.
8. **Posponer Riego** es una recomendación propia (no un mensaje vacío), para que se pueda comprobar en las pruebas.
9. **Excepciones para el control de flujo.** Los datos no válidos generan excepciones comprobadas de dominio (`LecturaInvalidaException` y sus subclases). Los errores de formato al teclear generan `EntradaInvalidaException`, y el cierre de la entrada genera `FinDeEntradaException`. La interfaz captura las dos primeras, muestra el error y vuelve a pedir los datos.

## Ramas

- `main`: versión estable.
- `develop`: desarrollo del código (Paso 1).
- `hotfix`: la usará la pareja que implemente las pruebas en JUnit (Paso 3), como pide el enunciado.
