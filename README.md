# 🤖 Proyecto 2 - Motor de Inferencia por Resolución

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Instalación y Compilación](#-instalación-y-compilación)
- [Uso del Sistema](#-uso-del-sistema)
- [Componentes Principales](#-componentes-principales)
- [Ejemplos de Uso](#-ejemplos-de-uso)
- [Algoritmos Implementados](#-algoritmos-implementados)
- [Archivos de Salida](#-archivos-de-salida)
- [Símbolos Lógicos](#-símbolos-lógicos)

## ✨ Características

- 🔍 **Parser completo** para lógica de primer orden
- 🔄 **Conversión automática a CNF** (Forma Normal Conjuntiva)
- 🎯 **Algoritmo de unificación** de Robinson
- ⚡ **Motor de resolución** con trazado detallado
- 📊 **Interfaz interactiva** con menú de opciones
- 📝 **Generación de reportes** en archivos de texto
- 🎨 **Símbolos lógicos** correctamente mostrados (¬, ∧, ∨, →, ∀, ∃)

## 📁 Estructura del Proyecto

```
proyecto2_IA/
├── src/ai/resolution/
│   ├── Main.java           # Punto de entrada principal con interfaz de usuario
│   ├── Parser.java         # Analizador sintáctico para fórmulas lógicas
│   ├── CNFConverter.java   # Convertidor a Forma Normal Conjuntiva
│   ├── Unifier.java        # Algoritmo de unificación de Robinson
│   ├── Resolver.java       # Motor de resolución por refutación
│   └── Formulas.java       # Definiciones de clases para fórmulas y términos
├── out/                    # Archivos compilados (.class)
├── cnf_clauses.txt         # Cláusulas CNF generadas
├── trace.txt              # Trazado detallado de resolución
├── cnf_result.txt         # Resultado de conversión CNF
└── README.md              # Este archivo
```

## 🚀 Instalación y Compilación

### Requisitos
- Java 11 o superior
- Compilador `javac`
- Terminal/Consola

### Compilación
```bash
# Compilar todos los archivos
javac -d out src/ai/resolution/*.java

# Ejecutar el programa
java -cp out Main
```

## 🎮 Uso del Sistema

Al ejecutar el programa, se presenta un menú interactivo con las siguientes opciones:

### 1. 🔄 Convertir fórmula a CNF
Convierte fórmulas de lógica de primer orden a Forma Normal Conjuntiva.

**Ejemplo de entrada:**
```
forall x (Estudiante(x) -> Humano(x))
```

**Resultado:**
```
¬Estudiante(x) ∨ Humano(x)
```

### 2. 🔗 Probar algoritmo de Unificación
Prueba el algoritmo de unificación entre dos predicados.

**Ejemplo:**
- Predicado 1: `padre(X,juan)`
- Predicado 2: `padre(pedro,Y)`

**Resultado:**
```
X → pedro
Y → juan
```

### 3. 🎯 Resolución Predefinida
Ejecuta casos de prueba predefinidos:

#### Caso 1: "Marco odia a César"
- **Premisas:**
  - `¬Odia(marco,cesar) ∨ Romano(marco)`
  - `Odia(marco,cesar)`
  - `¬Romano(marco)`
- **Conclusión:** Contradicción (Marco es y no es romano)

#### Caso 2: Teorema del Ancestro
- **Premisas:**
  - `¬padre(X,Y) ∨ ¬padre(Y,Z) ∨ ancestro(X,Z)`
  - `padre(juan,pedro)`
  - `padre(pedro,luis)`
- **Conclusión:** `ancestro(juan,luis)`

#### Caso 3: Teorema del Abuelo
- **Premisas:**
  - `¬parent(X,Y) ∨ ¬parent(Y,Z) ∨ grandparent(X,Z)`
  - `parent(pedro,juan)`
  - `parent(juan,luis)`
- **Conclusión:** `grandparent(pedro,luis)`

### 4. ✏️ Resolución Personalizada
Permite ingresar cláusulas personalizadas para probar.

## 🔧 Componentes Principales

### Parser.java
- **Función:** Analiza fórmulas de lógica de primer orden
- **Características:**
  - Soporte para cuantificadores (`forall`, `exists`)
  - Conectivos lógicos (`->`, `&`, `|`, `~`)
  - Predicados con términos
  - Variables y constantes

### CNFConverter.java
- **Función:** Convierte fórmulas a Forma Normal Conjuntiva
- **Procesos:**
  1. Eliminación de implicaciones (`A → B` → `¬A ∨ B`)
  2. Movimiento de negaciones (De Morgan)
  3. Estandarización de variables
  4. Skolemización
  5. Eliminación de cuantificadores
  6. Distribución de disyunciones

### Unifier.java
- **Función:** Implementa el algoritmo de unificación de Robinson
- **Características:**
  - Unificación de términos y predicados
  - Verificación de ocurrencia (occur check)
  - Aplicación de sustituciones

### Resolver.java
- **Función:** Motor principal de resolución por refutación
- **Características:**
  - Búsqueda sistemática de resolventes
  - Trazado detallado de cada paso
  - Detección de cláusula vacía (contradicción)
  - Organización por iteraciones

## 📊 Ejemplos de Uso

### Ejemplo 1: Conversión CNF
```java
// Entrada
"forall x (Person(x) -> (Likes(x, icecream) | Hates(x, cesar)))"

// Salida CNF
"¬Person(x) ∨ Likes(x, icecream) ∨ Hates(x, cesar)"
```

### Ejemplo 2: Resolución
```
Cláusulas iniciales:
C1: ¬Person(X) ∨ Likes(X, icecream) ∨ Hates(X, cesar)
C2: Person(marco)
C3: ¬Hates(X, cesar) ∨ Enemy(X, cesar)
C4: ¬Likes(X, icecream) ∨ Happy(X)
C5: ¬Happy(marco)

Proceso de resolución:
Paso 1: C1 + C2 → Likes(marco, icecream) ∨ Hates(marco, cesar)
Paso 2: C4 + C5 → ¬Likes(marco, icecream)
Paso 3: Resolvente + ¬Likes(marco, icecream) → Hates(marco, cesar)
...
Resultado: Contradicción encontrada
```

## 🧮 Algoritmos Implementados

### 1. Algoritmo de Unificación de Robinson
```java
public static Map<String, Term> unify(Predicate p1, Predicate p2)
```
- Encuentra la sustitución más general (MGU)
- Maneja variables, constantes y funciones
- Incluye verificación de ocurrencia

### 2. Conversión a CNF
```java
public List<Clause> toCNFClauses(Formula f)
```
- Eliminación sistemática de implicaciones
- Aplicación de leyes de De Morgan
- Distribución de disyunciones sobre conjunciones

### 3. Resolución por Refutación
```java
public boolean resolve()
```
- Búsqueda sistemática de resolventes
- Detección de cláusula vacía
- Trazado completo del proceso

## 📄 Archivos de Salida

### cnf_clauses.txt
Contiene las cláusulas CNF generadas con descripciones detalladas.

### trace.txt
Trazado completo del proceso de resolución:
- Cláusulas iniciales
- Pasos de resolución por iteración
- Sustituciones aplicadas
- Resultado final

### cnf_result.txt
Resultado de la conversión CNF con pasos aplicados.

## 🔤 Símbolos Lógicos

| Símbolo | Significado | Uso en el Sistema |
|---------|-------------|-------------------|
| `¬` | Negación | `¬P(x)` |
| `∧` | Conjunción | `P(x) ∧ Q(x)` |
| `∨` | Disyunción | `P(x) ∨ Q(x)` |
| `→` | Implicación | `P(x) → Q(x)` |
| `∀` | Cuantificador universal | `∀x P(x)` |
| `∃` | Cuantificador existencial | `∃x P(x)` |

## 🎯 Casos de Prueba Incluidos

1. **"Marco odia a César"** - Demostración de contradicción
2. **Teorema del Ancestro** - Demostración de transitividad
3. **Teorema del Abuelo** - Demostración de relaciones familiares

## 📈 Características Técnicas

- **Lenguaje:** Java 11+
- **Paradigma:** Programación orientada a objetos
- **Algoritmos:** Unificación de Robinson, Resolución por refutación
- **Estructura:** Modular y extensible
- **Interfaz:** Consola interactiva
- **Salida:** Archivos de texto con trazado detallado

## 🚀 Cómo Ejecutar

1. **Compilar:**
   ```bash
   javac -d out src/ai/resolution/*.java
   ```

2. **Ejecutar:**
   ```bash
   java -cp out Main
   ```

3. **Seguir el menú interactivo** para probar diferentes funcionalidades.

## 📚 Referencias

- **Algoritmo de Unificación:** Robinson, J.A. (1965)
- **Resolución por Refutación:** Robinson, J.A. (1965)
- **Lógica de Primer Orden:** Russell & Norvig (2020)

---