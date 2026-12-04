# Práctica APE 10: Análisis y Generación Computacional de Distribuciones de Probabilidad - UNL

## 1. Descripción del Proyecto

Implementación en **Python** para la generación, validación estadística y visualización de nueve distribuciones de probabilidad, correspondiente a la **Guía de Actividades Práctico-Experimentales Nro. 010** de la asignatura de **Simulación** (FEIRNNR — Carrera de Computación, Universidad Nacional de Loja).

- **Propósito:** Generar $N = 10\,000$ muestras aleatorias por distribución, calcular media, varianza y desviación estándar (experimentales y teóricas), evaluar sus errores porcentuales, reportar tasas de aceptación en distribuciones acotadas y representar gráficamente cada comportamiento.
- **Problema Resuelto:** Centraliza bajo una arquitectura **MVC** combinada con los patrones **Factory** y **Strategy** nueve modelos probabilísticos (Uniforme, Beta, Erlang, Triangular, Exponencial, Gamma, Poisson, Johnson SB y Normal), permitiendo intercambiar el método de muestreo (Transformada Inversa o Aceptación-Rechazo) sin modificar las distribuciones ni las vistas.

---

## 2. Tecnologías Utilizadas

- **Python 3.10+** (recomendado Python 3.12)
- **NumPy (`>=1.26.0`):** Generación de números pseudoaleatorios (`default_rng`) y cálculo vectorial.
- **SciPy (`>=1.11.0`):** Evaluación de distribuciones estadísticas (`beta`, `gamma`, `norm`, `johnsonsb`, `triang`) y funciones especiales (`expit`).
- **Matplotlib (`>=3.8.0`):** Construcción de histogramas normalizados, curvas de densidad (PDF), función de masa (PMF) y líneas de media.
- **Pandas (`>=2.1.0`):** Soporte para procesamiento y organización de datos.

---

## 3. Requisitos e Instalación

### Requisitos
- Python 3.10 o superior (`python3 --version`)
- `pip` y módulo `venv`

### Pasos de Instalación

1. Todos los comandos se ejecutan desde la raíz del proyecto (`Ape10`):

```bash
cd Ape10
```

2. Entorno virtual:

```bash
# Crear entorno virtual si no existe (opcional, pero recomendado)
if [ ! -d "venv" ]; then
    python3 -m venv venv
fi

# Activar entorno en Linux / macOS
source venv/bin/activate

# Activar entorno en Windows (PowerShell)
.\venv\Scripts\Activate.ps1
```

3. Instalar dependencias:

```bash
pip install --upgrade pip
pip install -r requirements.txt
```

---

## 4. Configuración

Los parámetros globales y de cada distribución están centralizados en `Model/Escenario/escenario.py` (`n = 10_000`, `seed = 42`). El controlador desplaza la semilla como `seed + idx` en cada iteración para mantener independencia reproducible entre las nueve distribuciones.

| Distribución | Clave en `Escenario` | Parámetros por Defecto | Media Teórica ($\mu$) | Varianza Teórica ($\sigma^2$) |
| :--- | :--- | :--- | :---: | :---: |
| **Uniforme** | `uniforme` | `limite_inferior=0.0`, `limite_superior=10.0` | `5.0000` | `8.3333` |
| **Beta** | `beta` | `alfa=2.0`, `beta=5.0` | `0.2857` | `0.0255` |
| **Erlang** | `erlang` | `k=3`, `lam=0.5` | `6.0000` | `12.0000` |
| **Triangular** | `triangular` | `a=2.0`, `c=5.0`, `b=10.0` | `5.6667` | `2.7222` |
| **Exponencial** | `exponencial` | `lam=0.5` | `2.0000` | `4.0000` |
| **Gamma** | `gamma` | `k=2.5`, `lam=0.5` | `5.0000` | `10.0000` |
| **Poisson** | `poisson` | `lam=4.0` | `4.0000` | `4.0000` |
| **Johnson SB** | `johnson` | `a=0.5`, `b=1.0` | `0.3980` | `0.0406` |
| **Normal** | `normal` | `mu=10.0`, `sigma=1.0` | `10.0000` | `1.0000` |

El resto de valores están por defecto; si se requiere probar otros parámetros o tamaños de muestra, se pueden modificar directamente en `Model/Escenario/escenario.py`.

---

## 5. Uso

Con el entorno virtual activo desde la raíz del proyecto:

```bash
python Main.py
```

Al ejecutarse, el programa:
1. Genera $10\,000$ muestras por cada distribución mediante `TInverseGenerator`.
2. Imprime en consola la tabla comparativa con media, varianza, desviación estándar y errores porcentuales.
3. Calcula e imprime las tasas de aceptación teóricas y experimentales (con propuesta uniforme $U(a, b)$) para las distribuciones acotadas **Triangular**, **Beta** y **Johnson SB**.
4. Abre nueve ventanas gráficas con el histograma normalizado (o empírico en Poisson), la curva teórica (PDF/PMF) y las líneas verticales de media teórica y experimental.

> Para guardar las gráficas en disco en formato `.png`, pasa el argumento `save_dir="graficas"` a `graphics_view.render(outputs, save_dir="graficas")` en `Main.py`.

### Salida en Consola (Semilla = 42, N = 10 000)

```text
=== TABLA COMPARATIVA DE DISTRIBUCIONES ===
+---------------+------------+------------+------------+------------+------------+------------+-----------+-----------+
| Distribución  | Media teo. | Media exp. | Var. teo.  | Var. exp.  | Desv. teo. | Desv. exp. | Err. med. | Err. var. |
+---------------+------------+------------+------------+------------+------------+------------+-----------+-----------+
| Uniforme      |     5.0000 |     4.9712 |     8.3333 |     8.3071 |     2.8868 |     2.8822 |     0.58% |     0.31% |
| Beta          |     0.2857 |     0.2864 |     0.0255 |     0.0258 |     0.1597 |     0.1607 |     0.25% |     1.17% |
| Erlang        |     6.0000 |     5.9917 |    12.0000 |    11.8101 |     3.4641 |     3.4366 |     0.14% |     1.58% |
| Triangular    |     5.6667 |     5.6619 |     2.7222 |     2.7016 |     1.6499 |     1.6436 |     0.08% |     0.76% |
| Exponencial   |     2.0000 |     1.9857 |     4.0000 |     4.0108 |     2.0000 |     2.0027 |     0.72% |     0.27% |
| Gamma         |     5.0000 |     5.0729 |    10.0000 |    10.0818 |     3.1623 |     3.1752 |     1.46% |     0.82% |
| Poisson       |     4.0000 |     4.0239 |     4.0000 |     3.9527 |     2.0000 |     1.9881 |     0.60% |     1.18% |
| Johnson SB    |     0.3980 |     0.3971 |     0.0406 |     0.0405 |     0.2015 |     0.2013 |     0.23% |     0.22% |
| Normal        |    10.0000 |     9.9992 |     1.0000 |     0.9862 |     1.0000 |     0.9931 |     0.01% |     1.38% |
+---------------+------------+------------+------------+------------+------------+------------+-----------+-----------+

=== TASAS DE ACEPTACIÓN ===
Triangular: eficiencia teórica 50.00 % | experimental 49.92 %
Beta: eficiencia teórica 40.69 % | experimental 40.52 %
Johnson SB: eficiencia teórica 55.78 % | experimental 56.02 %
```

---

## 6. Estructura del Proyecto

```text
Ape10/
├── Controller/
│   └── controller.py               # SimulationController y SimulationOutput
├── Factory/
│   └── distribution_factory.py     # Patrón Factory: registro e instanciación de distribuciones
├── Model/
│   ├── distribution.py             # Clase base abstracta Distribution
│   ├── Escenario/
│   │   └── escenario.py            # Dataclass inmutable con N, semilla y parámetros
│   └── Distribuciones/
│       ├── beta.py                 # DistribucionBeta (scipy.stats.beta.ppf/pdf)
│       ├── erlang.py               # ErlangDistribution (suma de k exponenciales)
│       ├── exponencial.py          # ExponentialDistribution (-ln(1-U)/lambda)
│       ├── gamma.py                # GammaDistribution (forma entera o scipy.stats.gamma.ppf)
│       ├── johnson.py              # JohnsonDistribution (Johnson SB + método aceptar-rechazar)
│       ├── normal.py               # NormalDistribution (scipy.stats.norm.ppf)
│       ├── poisson.py              # PoissonDistribution (búsqueda binaria sobre CDF)
│       ├── triangular.py           # TriangularDistribution (inversa por tramos)
│       └── uniforme.py             # DistribucionUniforme (escalado lineal en [a, b])
├── Service/
│   ├── generator_strategy.py       # Interfaz Strategy GeneratorStrategy
│   ├── T_inverse_generator.py      # Estrategia principal por Transformada Inversa
│   ├── acceptance_rejection.py     # Estrategia alternativa por Aceptación-Rechazo
│   └── statistics_service.py       # Cálculo de momentos muestrales, teóricos y errores %
├── Views/
│   ├── console_view.py             # Impresión formateada de la tabla comparativa
│   └── graphics_view.py            # Gráficas con Matplotlib (histograma/PMF, PDF y medias)
├── .gitignore                      # Exclusión de entorno virtual, caché y carpeta graficas/
├── Main.py                         # Punto de entrada y cálculo complementario de tasas de aceptación
├── README.md                       # Documentación del proyecto
└── requirements.txt                # Dependencias del entorno virtual
```

---

## 7. Información Adicional

### Cambio de Estrategia de Generación
Por defecto, `Main.py` utiliza `TInverseGenerator` para las nueve distribuciones y ejecuta adicionalmente `tasas_aceptacion()` para reportar la eficiencia de aceptación-rechazo en Triangular, Beta y Johnson SB. Si se requiere ejecutar todas las distribuciones continuas mediante aceptación-rechazo desde el controlador, se puede inyectar `AcceptanceRejectionGenerator` (`Service/acceptance_rejection.py`) en `SimulationController` (teniendo en cuenta que no aplica a la distribución discreta `Poisson`).

### Datos Académicos y Autores
- **Institución:** Universidad Nacional de Loja (UNL) — FEIRNNR, Carrera de Computación.
- **Asignatura:** Simulación — Ciclo 5, Unidad 2.
- **Docente:** José O. Guamán Q.
- **Integrantes:**
  - Richard Ariel Chamba Santin
  - Emilio Josue Flores Gallardo
  - Fernando Sebastian Patiño Diaz
  - Odalis Camila Rosillo Gaona
  - María del Cisne Valarezo Román
  - Francis Josue Valdiviezo Jimenez