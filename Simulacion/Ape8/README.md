# Práctica 08 - Generación de Variables Aleatorias mediante Transformada Inversa

## 1. Descripción del proyecto

Implementación del método de la **Transformada Inversa** ($X = F^{-1}(U)$) en **Python** y **Java** bajo una arquitectura MVC + capa de servicios, correspondiente a la Guía de Actividades Práctico-Experimentales Nro. 008 de la asignatura de **Simulación** (UNL - FEIRNNR, Carrera de Computación).

El proyecto resuelve la generación y validación estadística de variables aleatorias a partir de un Generador Congruencial Lineal (LCG):
- Generación de $N = 10\,000$ variables uniformes continuas $U(0, 1)$.
- Transformación a distribución exponencial mediante $X = -\ln(1 - U) / \lambda$.
- Comparación numérica y gráfica entre distribuciones empíricas y teóricas ($f(x) = \lambda e^{-\lambda x}$) para $\lambda \in \{0.5, 1.0, 2.0\}$.

---

## 2. Tecnologías utilizadas

### Versión Python
- **Python 3.10+**
- **NumPy**: cálculo vectorial y métricas estadísticas.
- **Matplotlib**: generación de histogramas y curvas de densidad teórica.

### Versión Java
- **JDK 17+** (uso de `record` y API estándar).
- **Java Swing / Java2D (`javax.swing`, `java.awt`)**: visualización gráfica sin dependencias externas.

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

1. Ubicarse en la carpeta de la implementación en Java y verificar el JDK:

```bash
cd java
java -version
javac -version
```

No se requieren librerías externas.

---

## 4. Configuración

Los parámetros de simulación se encuentran centralizados en `model/scenario.py` (Python) y `src/model/Scenario.java` (Java). Todos tienen valores por defecto y pueden modificarse manualmente antes de ejecutar:

| Parámetro | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| **N (`n`)** | Cantidad de muestras aleatorias a generar | `10000` |
| **Lambda base (`base_lambda` / `baseLambda`)** | Tasa principal para el análisis detallado y primeros 10 valores | `0.5` |
| **Tasas (`lambdas`)** | Conjunto de valores de $\lambda$ para el experimento comparativo | `[0.5, 1.0, 2.0]` |
| **Semilla (`seed`)** | Estado inicial $X_0$ del generador LCG | `12345` |
| **Multiplicador (`lcg_a` / `lcgA`)** | Constante $a$ de $X_{n+1} = (aX_n + c) \bmod m$ | `1664525` |
| **Incremento (`lcg_c` / `lcgC`)** | Constante $c$ del generador LCG | `1013904223` |
| **Módulo (`lcg_m` / `lcgM`)** | Constante $m$ del generador LCG | $2^{32}$ (`4294967296`) |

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

2. Ejecutar la clase principal:

```bash
java -cp out Main
```

Ambas versiones imprimen los resultados estadísticos y la tabla comparativa en consola, y abren las ventanas con las gráficas correspondientes.

---

## 6. Estructura del proyecto

```text
ape08-transformada-inversa/
├── python/
│   ├── main.py                         # Punto de entrada e inyección de dependencias
│   ├── model/
│   │   ├── scenario.py                 # Parámetros de entrada y del LCG
│   │   └── simulation_result.py        # Dataclasses de resultados (U, X y reporte)
│   ├── service/
│   │   ├── generator_service.py        # Generador Congruencial Lineal U(0, 1)
│   │   ├── inverse_transform.py        # Transformada inversa exponencial
│   │   └── statistics_service.py       # Media, varianza muestral, error % y PDF
│   ├── controller/
│   │   └── simulation_controller.py    # Orquestación de servicios y vistas
│   └── view/
│       ├── console_view.py             # Reporte y tabla comparativa en consola
│       └── plot_view.py                # Histogramas y curvas teóricas en Matplotlib
└── java/
    └── src/
        ├── Main.java                   # Punto de entrada e inyección de dependencias
        ├── model/
        │   ├── Scenario.java           # Configuración de la simulación
        │   ├── UniformResult.java      # Resultados de la muestra U(0, 1)
        │   ├── ExponentialResult.java  # Resultados y errores por cada lambda
        │   └── SimulationReport.java   # Contenedor global de resultados
        ├── service/
        │   ├── LCGGenerator.java       # Generador Congruencial Lineal en 64 bits
        │   ├── InverseTransformService.java
        │   └── StatisticsService.java
        ├── controller/
        │   └── SimulationController.java
        └── view/
            ├── ConsoleView.java        # Tabla formateada en consola
            └── PlotView.java           # Pestañas gráficas en Swing / Java2D
```

---

## 7. Información adicional

### Resultados y entregables generados
1. Estadísticas de la muestra uniforme $U(0, 1)$ frente a $\mu = 0.5$ y $\sigma^2 = 1/12$, junto con su histograma y recta teórica $f(u) = 1$.
2. Primeros 10 valores y conteo total de $X \sim \text{Exp}(\lambda = 0.5)$.
3. Histograma empírico superpuesto con la curva teórica $f(x) = \lambda e^{-\lambda x}$.
4. Tabla comparativa con media teórica ($1/\lambda$), varianza teórica ($1/\lambda^2$), valores experimentales y errores porcentuales para $\lambda \in \{0.5, 1.0, 2.0\}$.
5. Gráfica comparativa del efecto de variar $\lambda$ sobre la concentración de la densidad.

### Datos académicos
- **Institución:** Universidad Nacional de Loja (UNL) - FEIRNNR, Carrera de Computación.
- **Asignatura:** Simulación - Ciclo 5, Unidad 2.
- **Práctica:** APE Nro. 008 - Generación de variables aleatorias mediante el método de Transformada Inversa.
- **Docente:** José O. Guamán Q.