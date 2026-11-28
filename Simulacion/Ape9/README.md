# Práctica 09 - Generación de Variables Aleatorias mediante Aceptación-Rechazo de Von Neumann

## 1. Descripción del proyecto

Implementación y análisis del método de **Aceptación-Rechazo de Von Neumann** en **Python** y **Java** bajo una arquitectura **MVC + patrón Strategy**, correspondiente a la Guía de Actividades Práctico-Experimentales Nro. 009 de la asignatura de **Simulación** (UNL - FEIRNNR, Carrera de Computación).

A partir de un Generador Congruencial Lineal (LCG) y una distribución propuesta uniforme $g(x) = 1$ en $[0, 1]$, el proyecto evalúa el rendimiento del algoritmo para dos distribuciones objetivo y distintos tamaños de muestra ($N \in \{1\,000, 5\,000, 10\,000\}$):
- **Actividad Estándar:** $f(x) = 2x$ en $[0, 1]$, constante $M = 2$, criterio $U \le X$, eficiencia teórica $E_T = 50.00\%$.
- **Actividad Complementaria:** $f(x) = 3x^2$ en $[0, 1]$, constante $M = 3$, criterio $U \le X^2$, eficiencia teórica $E_T = 33.33\%$.

---

## 2. Tecnologías utilizadas

### Versión Python
- **Python 3.10+**
- **NumPy**: manejo de arreglos numéricos para muestras aceptadas y rechazadas.
- **Matplotlib**: gráficas de dispersión (aceptados vs. rechazados), histogramas y curvas teóricas.

### Versión Java
- **JDK 17+** (uso de `record`, interfaces y API estándar).
- **Java Swing / Java2D (`javax.swing`, `java.awt`)**: visualización gráfica en pestañas sin librerías externas.

---

## 3. Instalación

### Requisitos previos
- Python 3.10 o superior con `pip`.
- JDK 17 o superior (`javac` y `java` disponibles en el `PATH`).

### Preparación para Python

1. Ubicarse en la carpeta de la implementación en Python:

```bash
cd python
```

2. Crear y activar un entorno virtual:

```bash
python -m venv .venv

# En Windows (PowerShell)
.venv\Scripts\Activate.ps1

# En Linux / macOS
source .venv/bin/activate
```

3. Instalar dependencias:

```bash
pip install --upgrade pip
pip install numpy matplotlib
```

### Preparación para Java

1. Ubicarse en la carpeta de la implementación en Java y verificar la instalación del JDK:

```bash
cd java
java -version
javac -version
```

No requiere dependencias externas.

---

## 4. Configuración

Los parámetros de simulación se configuran en `model/scenario.py` (Python) y `src/model/Scenario.java` (Java). Todos tienen valores por defecto y pueden ajustarse antes de ejecutar:

| Parámetro | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| **Candidatos (`candidate_counts` / `candidateCounts`)** | Tamaños muestrales $N$ a simular por distribución | `[1000, 5000, 10000]` |
| **Semilla (`seed`)** | Estado inicial $X_0$ del generador LCG (se reinicia en cada corrida) | `12345` |
| **Multiplicador (`lcg_a` / `lcgA`)** | Constante $a$ de $X_{n+1} = (aX_n + c) \bmod m$ | `1664525` |
| **Incremento (`lcg_c` / `lcgC`)** | Constante $c$ del generador LCG | `1013904223` |
| **Módulo (`lcg_m` / `lcgM`)** | Constante $m$ del generador LCG | $2^{32}$ (`4294967296`) |

Las distribuciones objetivo se definen mediante el patrón **Strategy** en `model/distributions.py` (Python) y `src/model/TargetDistribution.java` (Java), lo que permite incorporar nuevas funciones $f(x)$ sin modificar el servicio de aceptación-rechazo.

---

## 5. Uso

### Ejecutar versión Python

1. Desde la carpeta `python/` con el entorno virtual activo:

```bash
python main.py
```

### Compilar y ejecutar versión Java

1. Desde la carpeta `java/`, compilar todos los paquetes hacia `out/`:

```bash
javac -d out src/model/*.java src/service/*.java src/view/*.java src/controller/*.java src/Main.java
```

2. Ejecutar la aplicación:

```bash
java -cp out Main
```

Ambas versiones imprimen en consola las tablas comparativas para la actividad estándar y la complementaria, y abren las gráficas correspondientes a $N = 10\,000$.

---

## 6. Estructura del proyecto

```text
ape09-aceptacion-rechazo/
├── python/
│   ├── main.py                         # Punto de entrada e inyección de dependencias
│   ├── model/
│   │   ├── scenario.py                 # Tamaños muestrales N y parámetros del LCG
│   │   ├── distributions.py            # Strategy: LinearDistribution y QuadraticDistribution
│   │   └── simulation_result.py        # Dataclasses RunResult y ExperimentReport
│   ├── service/
│   │   ├── lcg_generator.py            # Generador Congruencial Lineal con reset()
│   │   └── rejection_service.py        # Algoritmo único de Von Neumann
│   ├── controller/
│   │   └── simulation_controller.py    # Ejecución de experimentos estándar y complementario
│   └── view/
│       ├── console_view.py             # Tablas de candidatos, aceptados, rechazados y eficiencia
│       └── plot_view.py                # Dispersión (aceptados/rechazados) + histograma y f(x)
└── java/
    └── src/
        ├── Main.java                   # Punto de entrada e inyección de dependencias
        ├── model/
        │   ├── Scenario.java           # Configuración de N y del LCG
        │   ├── TargetDistribution.java # Interfaz Strategy para distribuciones objetivo
        │   ├── LinearDistribution.java # f(x) = 2x, M = 2
        │   ├── QuadraticDistribution.java # f(x) = 3x^2, M = 3
        │   ├── RunResult.java          # Resultados y muestras de una simulación
        │   └── ExperimentReport.java   # Agrupación de corridas por distribución
        ├── service/
        │   ├── LCGGenerator.java       # Generador Congruencial Lineal en 64 bits
        │   └── RejectionSamplingService.java
        ├── controller/
        │   └── SimulationController.java
        └── view/
            ├── ConsoleView.java        # Tablas formateadas en consola
            └── PlotView.java           # Ventana con pestañas en Swing / Java2D
```

---

## 7. Información adicional

### Resultados y entregables generados
1. Tablas comparativas de **Candidatos ($N$)**, **Aceptados**, **Rechazados**, **Eficiencia experimental** ($E = \frac{N_A}{N_G} \times 100$) y diferencia frente a la eficiencia teórica ($E_T = \frac{1}{M} \times 100$) para $N = 1\,000$, $5\,000$ y $10\,000$.
2. Gráfica de dispersión de puntos aceptados y rechazados respecto a $f(x)$ y la cota superior $M \cdot g(x)$.
3. Histograma empírico de las muestras aceptadas superpuesto con la curva teórica $f(x) = 2x$ (estándar) y $f(x) = 3x^2$ (complementaria).

### Datos académicos
- **Institución:** Universidad Nacional de Loja (UNL) - FEIRNNR, Carrera de Computación.
- **Asignatura:** Simulación - Ciclo 5, Unidad 2.
- **Práctica:** APE Nro. 009 - Generación de variables aleatorias mediante el método de aceptación-rechazo de Von Neumann.
- **Docente:** José O. Guamán Q.