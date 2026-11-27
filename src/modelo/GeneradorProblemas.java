package proyecto_de_algebra.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

/**
 * Genera problemas de Álgebra Básica y Álgebra 2 (Lineal) al azar con
 * soluciones exactas y explicación paso a paso construida dinámicamente.
 */
public class GeneradorProblemas {

    private final Random r;

    public GeneradorProblemas(Random r) {
        this.r = r;
    }

    /** nivel: 0 = fácil, 1 = medio, 2 = difícil (escala la complejidad). */
    public Problema generar(TipoProblema tipo, int nivel, String titulo) {
        switch (tipo) {
            case UN_PASO_SUMA:         return unPasoSuma(titulo, nivel);
            case UN_PASO_MULT:         return unPasoMult(titulo, nivel);
            case DOS_PASOS:            return dosPasos(titulo, nivel);
            case AMBOS_LADOS:          return ambosLados(titulo, nivel);
            case PARENTESIS:           return parentesis(titulo, nivel);
            case EDADES:               return edades(titulo, nivel);
            case SISTEMA:              return sistema(titulo, nivel);
            case DESIGUALDAD:          return desigualdad(titulo, nivel);
            case FRACCIONES:           return fracciones(titulo, nivel);
            case CUADRATICA:           return cuadratica(titulo, nivel);

            // --- Álgebra 2 (Notebook algebra 2) ---
            case VECTORES_R3:          return vectoresR3(titulo, nivel);
            case INDEPENDENCIA_LINEAL: return independenciaLineal(titulo, nivel);
            case DETERMINANTE_3X3:     return determinante3x3(titulo, nivel);
            case GAUSS_3X3:            return gauss3x3(titulo, nivel);
            case FACTORIZACION_LU:     return factorizacionLU(titulo, nivel);
            case CIFRADO_HILL:         return cifradoHill(titulo, nivel);
            case TRANSFORMACION_R2:    return transformacionR2(titulo, nivel);
            case MINIMOS_CUADRADOS:    return minimosCuadrados(titulo, nivel);
            default: throw new IllegalArgumentException("Tipo desconocido: " + tipo);
        }
    }

    // ==================================================================
    // ÁLGEBRA 2 (LINEAL) — CONTROL DE LECTURA 1
    // ==================================================================

    private Problema vectoresR3(String titulo, int nivel) {
        int variante = r.nextInt(3);
        if (variante == 0) {
            // Producto punto en R^3
            int u1 = noCero(-4, 4), u2 = rnd(-4, 4), u3 = noCero(-3, 4);
            int v1 = noCero(-4, 4), v2 = noCero(-3, 4), v3 = rnd(-4, 4);
            int p1 = u1 * v1, p2 = u2 * v2, p3 = u3 * v3;
            int sol = p1 + p2 + p3;

            List<String> pasos = new ArrayList<>();
            pasos.add("Fórmula del producto punto en ℝ³: u · v = u₁v₁ + u₂v₂ + u₃v₃.");
            pasos.add("Multiplicamos componente a componente:");
            pasos.add("→ (" + fmt(u1) + ")(" + fmt(v1) + ") + (" + fmt(u2) + ")(" + fmt(v2)
                    + ") + (" + fmt(u3) + ")(" + fmt(v3) + ")");
            pasos.add("→ " + fmt(p1) + sig(p2) + sig(p3) + " = " + fmt(sol));
            if (sol == 0) {
                pasos.add("Como u · v = 0, los vectores son ortogonales (forman 90°).");
            } else if (sol > 0) {
                pasos.add("Como u · v > 0, el ángulo entre los vectores es agudo (< 90°).");
            } else {
                pasos.add("Como u · v < 0, el ángulo entre los vectores es obtuso (> 90°).");
            }

            int[] tip = {-sol, p1 + p2 - p3, sol + 2, (u1 + v1) + (u2 + v2) + (u3 + v3)};
            return crearNumerico(titulo,
                    "Calcula el producto punto u · v de los siguientes vectores en ℝ³:",
                    "u = " + vec3(u1, u2, u3) + "  ;  v = " + vec3(v1, v2, v3),
                    "u · v = ", "", sol, tip, pasos);

        } else if (variante == 1) {
            // Norma exacta en R^3 usando cuaternas pitagóricas
            int[][] cuaternas = {
                    {1, 2, 2, 3}, {3, 4, 0, 5}, {2, 4, 4, 6},
                    {2, 3, 6, 7}, {1, 4, 8, 9}, {4, 4, 7, 9}
            };
            int[] base = cuaternas[r.nextInt(nivel == 0 ? 4 : cuaternas.length)];
            int[] comp = {base[0], base[1], base[2]};
            for (int i = 2; i > 0; i--) {
                int j = r.nextInt(i + 1);
                int tmp = comp[i]; comp[i] = comp[j]; comp[j] = tmp;
            }
            for (int i = 0; i < 3; i++) {
                if (comp[i] != 0 && r.nextBoolean()) comp[i] = -comp[i];
            }
            int u1 = comp[0], u2 = comp[1], u3 = comp[2];
            int sol = base[3];
            int s1 = u1 * u1, s2 = u2 * u2, s3 = u3 * u3;
            int suma = s1 + s2 + s3;

            List<String> pasos = new ArrayList<>();
            pasos.add("La norma (longitud) de un vector en ℝ³ es ||u|| = √(u₁² + u₂² + u₃²).");
            pasos.add("Recuerda: todo número negativo al cuadrado da positivo.");
            pasos.add("→ ||u|| = √(" + par(u1) + "² + " + par(u2) + "² + " + par(u3) + "²)");
            pasos.add("→ ||u|| = √(" + s1 + " + " + s2 + " + " + s3 + ") = √" + suma);
            pasos.add("→ ||u|| = " + sol);

            int[] tip = {suma, Math.abs(u1) + Math.abs(u2) + Math.abs(u3), sol + 1, Math.max(1, sol - 1)};
            return crearNumerico(titulo,
                    "Calcula la norma (módulo) ||u|| del vector en ℝ³:",
                    "u = " + vec3(u1, u2, u3),
                    "||u|| = ", "", sol, tip, pasos);

        } else {
            // Ángulo exacto entre dos vectores en R^3
            int k = rnd(1, 2);
            int caso = r.nextInt(4);
            int u1, u2, u3, v1, v2, v3;
            String angulo, cosTexto;

            if (caso == 0) {
                u1 = k; u2 = -k; u3 = 0;
                v1 = 0; v2 = k;  v3 = -k;
                angulo = "120°"; cosTexto = "−1/2";
            } else if (caso == 1) {
                u1 = k; u2 = k; u3 = 0;
                v1 = 0; v2 = k; v3 = k;
                angulo = "60°"; cosTexto = "1/2";
            } else if (caso == 2) {
                u1 = k; u2 = -k; u3 = 0;
                v1 = k; v2 = k;  v3 = k;
                angulo = "90°"; cosTexto = "0";
            } else {
                u1 = k; u2 = 0; u3 = 0;
                v1 = k; v2 = k; v3 = 0;
                angulo = "45°"; cosTexto = "1/√2";
            }

            int dot = u1 * v1 + u2 * v2 + u3 * v3;
            int nU2 = u1 * u1 + u2 * u2 + u3 * u3;
            int nV2 = v1 * v1 + v2 * v2 + v3 * v3;

            List<String> pasos = new ArrayList<>();
            pasos.add("Usamos la fórmula del coseno: cos(θ) = (u · v) / (||u|| · ||v||).");
            pasos.add("Producto punto: u · v = " + fmt(dot) + ".");
            pasos.add("Normas: ||u|| = √" + nU2 + "   y   ||v|| = √" + nV2 + ".");
            pasos.add("→ cos(θ) = " + fmt(dot) + " / (√" + nU2 + " · √" + nV2 + ") = " + cosTexto);
            pasos.add("→ θ = arccos(" + cosTexto + ") = " + angulo);

            List<String> falsas = new ArrayList<>();
            for (String op : new String[]{"30°", "45°", "60°", "90°", "120°", "135°"}) {
                if (!op.equals(angulo)) falsas.add(op);
            }
            return crear(titulo,
                    "Halla el ángulo θ formado entre los vectores u y v en ℝ³:",
                    "u = " + vec3(u1, u2, u3) + "  ;  v = " + vec3(v1, v2, v3),
                    angulo, falsas, pasos);
        }
    }

    private Problema independenciaLineal(String titulo, int nivel) {
        // Matriz con columnas v1=(1,a,b), v2=(0,1,c), v3=(p,q,k)
        // det = k - (q*c + p*b - p*a*c) = k - kDep
        int a = noCero(-2, 2);
        int b = noCero(-2, 3);
        int c = noCero(-2, 2);
        int m = noCero(-2, 2);
        int n = noCero(-2, 2);
        int p = m;
        int q = m * a + n;
        int kDep = m * b + n * c;

        if (r.nextBoolean()) {
            // Variante A: Hallar el valor de k para que sean LD (NO formen base)
            List<String> pasos = new ArrayList<>();
            pasos.add("Tres vectores en ℝ³ son linealmente dependientes (no forman base) si el determinante de su matriz es 0.");
            pasos.add("Colocamos los vectores en columnas: A = " + mat3(1, 0, p, a, 1, q, b, c, 0).replace("0]", "k]"));
            pasos.add("Expandimos por cofactores en la fila 1:");
            pasos.add("→ det(A) = 1·(k − (" + fmt(q) + ")(" + fmt(c) + ")) + (" + fmt(p)
                    + ")·((" + fmt(a) + ")(" + fmt(c) + ") − (" + fmt(b) + "))");
            pasos.add("→ det(A) = k" + sig(-kDep));
            pasos.add("Igualamos a 0 para dependencia lineal (solución no trivial en Ax = 0):");
            pasos.add("→ k = " + fmt(kDep));
            pasos.add("Comprobación: con k = " + fmt(kDep) + " se cumple (" + fmt(m) + ")v₁ + ("
                    + fmt(n) + ")v₂ = v₃.");

            int[] tip = {-kDep, kDep + 1, kDep - 1, q * c - p * b};
            return crearNumerico(titulo,
                    "¿Para qué valor de k el conjunto {v₁, v₂, v₃} es linealmente DEPENDIENTE (NO es base de ℝ³)?",
                    "v₁=" + vec3(1, a, b) + ", v₂=" + vec3(0, 1, c) + ", v₃=(" + fmt(p) + ", " + fmt(q) + ", k)",
                    "k = ", "", kDep, tip, pasos);
        } else {
            // Variante B: Determinar si un conjunto dado es LI (base de R^3) o LD
            boolean esLI = r.nextBoolean();
            int delta = esLI ? noCero(-3, 3) : 0;
            int kVal = kDep + delta;

            List<String> pasos = new ArrayList<>();
            pasos.add("Para saber si 3 vectores forman base de ℝ³, verificamos si el sistema homogéneo c₁v₁ + c₂v₂ + c₃v₃ = 0 solo tiene solución trivial (det ≠ 0).");
            pasos.add("Armamos la matriz en columnas: A = " + mat3(1, 0, p, a, 1, q, b, c, kVal));
            pasos.add("Calculamos el determinante por fila 1:");
            pasos.add("→ det(A) = 1·(" + fmt(kVal) + " − " + fmt(q * c) + ") + (" + fmt(p) + ")·("
                    + fmt(a * c) + " − " + fmt(b) + ")");
            pasos.add("→ det(A) = " + fmt(delta));
            if (esLI) {
                pasos.add("Como det(A) ≠ 0, solo existe la solución trivial: son LI y SÍ forman una base de ℝ³.");
            } else {
                pasos.add("Como det(A) = 0, hay soluciones no triviales (" + fmt(m) + "v₁" + sig(n)
                        + "v₂ − v₃ = 0): son LD y NO forman base.");
            }

            String corr = esLI ? "Sí es base (LI, det ≠ 0)" : "No es base (LD, det = 0)";
            List<String> falsas = new ArrayList<>();
            falsas.add(esLI ? "No es base (LD, det = 0)" : "Sí es base (LI, det ≠ 0)");
            falsas.add("Es LI, pero no genera ℝ³");
            falsas.add("Faltan vectores para ℝ³");

            return crear(titulo,
                    "Analiza el conjunto de vectores en ℝ³ mediante el determinante / sistema homogéneo. ¿Forma una base de ℝ³?",
                    "v₁=" + vec3(1, a, b) + ", v₂=" + vec3(0, 1, c) + ", v₃=" + vec3(p, q, kVal),
                    corr, falsas, pasos);
        }
    }

    private Problema determinante3x3(String titulo, int nivel) {
        int lim = nivel == 0 ? 2 : 3;
        int a00 = noCero(-lim, lim), a01 = rnd(-lim, lim), a02 = rnd(-lim, lim);
        int a10 = rnd(-lim, lim),    a11 = noCero(-lim, lim), a12 = rnd(-lim, lim);
        int a20 = rnd(-lim, lim),    a21 = rnd(-lim, lim), a22 = noCero(-lim, lim);

        int p1 = a00 * a11 * a22;
        int p2 = a01 * a12 * a20;
        int p3 = a02 * a10 * a21;
        int sPos = p1 + p2 + p3;

        int n1 = a02 * a11 * a20;
        int n2 = a00 * a12 * a21;
        int n3 = a01 * a10 * a22;
        int sNeg = n1 + n2 + n3;

        int det = sPos - sNeg;

        List<String> pasos = new ArrayList<>();
        pasos.add("Aplicamos la regla de Sarrus: det(A) = (suma diagonales principales) − (suma diagonales secundarias).");
        pasos.add("Diagonales principales (↘):");
        pasos.add("→ " + fmt(p1) + sig(p2) + sig(p3) + " = " + fmt(sPos));
        pasos.add("Diagonales secundarias (↙):");
        pasos.add("→ " + fmt(n1) + sig(n2) + sig(n3) + " = " + fmt(sNeg));
        pasos.add("Restamos ambos totales:");
        pasos.add("→ det(A) = " + fmt(sPos) + " − " + par(sNeg) + " = " + fmt(det));
        pasos.add(det != 0
                ? "Criterio de invertibilidad: como det(A) ≠ 0, la matriz A SÍ es invertible."
                : "Criterio de invertibilidad: como det(A) = 0, la matriz A NO es invertible (es singular).");

        int[] tip = {sPos + sNeg, -det, sNeg - sPos, det + 2, det - 2};
        return crearNumerico(titulo,
                "Calcula el determinante de la matriz 3×3 (las filas están separadas por |):",
                "A = " + mat3(a00, a01, a02, a10, a11, a12, a20, a21, a22),
                "det(A) = ", "", det, tip, pasos);
    }

    private Problema gauss3x3(String titulo, int nivel) {
        // Construimos desde una triangular superior U y multiplicadores enteros para evitar fracciones
        int x = noCero(-3, 3);
        int y = noCero(-3, 3);
        int z = noCero(-3, 3);

        int u11 = 1, u12 = noCero(-2, 2), u13 = noCero(-2, 2);
        int u22 = r.nextBoolean() ? 1 : -1, u23 = noCero(-2, 2);
        int u33 = noCero(-3, 3);

        int d1 = u11 * x + u12 * y + u13 * z;
        int d2 = u22 * y + u23 * z;
        int d3 = u33 * z;

        int m21 = noCero(-2, 2);
        int m31 = noCero(-2, 2);
        int m32 = noCero(-2, 2);

        int f2_1 = m21 * u11, f2_2 = m21 * u12 + u22, f2_3 = m21 * u13 + u23, f2_d = m21 * d1 + d2;
        int f3_1 = m31 * u11, f3_2 = m31 * u12 + m32 * u22, f3_3 = m31 * u13 + m32 * u23 + u33;
        int f3_d = m31 * d1 + m32 * d2 + d3;

        String ec1 = ecuacion3(u11, u12, u13, d1);
        String ec2 = ecuacion3(f2_1, f2_2, f2_3, f2_d);
        String ec3 = ecuacion3(f3_1, f3_2, f3_3, f3_d);

        List<String> pasos = new ArrayList<>();
        pasos.add("Aplicamos eliminación gaussiana sobre la matriz aumentada:");
        pasos.add("Paso 1 (columna 1): F₂ ← F₂" + sig(-m21) + "·F₁  y  F₃ ← F₃" + sig(-m31) + "·F₁.");
        pasos.add("→ F₂' = (0, " + fmt(u22) + ", " + fmt(u23) + " | " + fmt(d2) + ")   ;   F₃' = (0, "
                + fmt(m32 * u22) + ", " + fmt(m32 * u23 + u33) + " | " + fmt(m32 * d2 + d3) + ")");
        pasos.add("Paso 2 (columna 2): F₃ ← F₃'" + sig(-m32) + "·F₂'.");
        pasos.add("→ F₃'' = (0, 0, " + fmt(u33) + " | " + fmt(d3) + ")");
        pasos.add("Sustitución hacia atrás:");
        pasos.add("→ " + fmt(u33) + "z = " + fmt(d3) + "  →  z = " + fmt(z));
        pasos.add("→ " + fmt(u22) + "y" + sig(u23) + "(" + fmt(z) + ") = " + fmt(d2) + "  →  y = " + fmt(y));
        pasos.add("→ x" + sig(u12) + "(" + fmt(y) + ")" + sig(u13) + "(" + fmt(z) + ") = " + fmt(d1)
                + "  →  x = " + fmt(x));

        List<String> falsas = new ArrayList<>();
        falsas.add(vec3(-x, y, z));
        falsas.add(vec3(x, -y, z));
        falsas.add(vec3(x, y, -z));
        falsas.add(vec3(x + 1, y, z));
        falsas.add(vec3(y, x, z));

        return crear(titulo,
                "Resuelve el sistema 3×3 mediante eliminación gaussiana y sustitución hacia atrás. ¿Cuál es (x, y, z)?",
                ec1 + "  |  " + ec2 + "  |  " + ec3,
                vec3(x, y, z), falsas, pasos);
    }

    // ==================================================================
    // ÁLGEBRA 2 (LINEAL) — CONTROL DE LECTURA 2
    // ==================================================================

    private Problema factorizacionLU(String titulo, int nivel) {
        if (nivel <= 1) {
            // Factorización LU 2×2 (Doolittle) y resolución de Ly = b, Ux = y
            int m = noCero(-3, 3);
            int u11 = rnd(1, 3), u12 = noCero(-3, 3), u22 = noCero(-3, 3);
            int a11 = u11, a12 = u12;
            int a21 = m * u11, a22 = m * u12 + u22;

            int x1 = noCero(-4, 4), x2 = noCero(-4, 4);
            int y1 = u11 * x1 + u12 * x2;
            int y2 = u22 * x2;
            int b1 = y1;
            int b2 = m * y1 + y2;

            List<String> pasos = new ArrayList<>();
            pasos.add("Factorizamos A = L·U por Doolittle (L tiene 1s en la diagonal y guarda los multiplicadores).");
            pasos.add("Multiplicador: m₂₁ = " + fmt(a21) + " / " + fmt(a11) + " = " + fmt(m) + ".");
            pasos.add("→ L = " + mat2(1, 0, m, 1) + "   ;   U = " + mat2(u11, u12, 0, u22));
            pasos.add("Paso 1 — Resolvemos L·y = b (sustitución hacia adelante):");
            pasos.add("→ y₁ = " + fmt(b1) + "   ;   (" + fmt(m) + ")(" + fmt(b1) + ") + y₂ = "
                    + fmt(b2) + "  →  y₂ = " + fmt(y2));
            pasos.add("Paso 2 — Resolvemos U·x = y (sustitución hacia atrás):");
            pasos.add("→ " + fmt(u22) + "x₂ = " + fmt(y2) + "  →  x₂ = " + fmt(x2));
            pasos.add("→ " + fmt(u11) + "x₁" + sig(u12) + "(" + fmt(x2) + ") = " + fmt(y1)
                    + "  →  x₁ = " + fmt(x1));

            List<String> falsas = new ArrayList<>();
            falsas.add("x = (" + fmt(y1) + ", " + fmt(y2) + ")");
            falsas.add("x = (" + fmt(x2) + ", " + fmt(x1) + ")");
            falsas.add("x = (" + fmt(-x1) + ", " + fmt(x2) + ")");
            falsas.add("x = (" + fmt(x1 + 1) + ", " + fmt(x2) + ")");
            falsas.add("x = (" + fmt(x1) + ", " + fmt(-x2) + ")");

            return crear(titulo,
                    "Aplica factorización LU (Ly = b y Ux = y) para resolver A·x = b:",
                    "A = " + mat2(a11, a12, a21, a22) + "  ;  b = (" + fmt(b1) + ", " + fmt(b2) + ")",
                    "x = (" + fmt(x1) + ", " + fmt(x2) + ")", falsas, pasos);
        } else {
            // Factorización LU 3×3 (Doolittle)
            int m21 = noCero(-2, 2), m31 = noCero(-2, 2), m32 = noCero(-2, 2);
            int u11 = rnd(1, 2), u12 = noCero(-2, 2), u13 = noCero(-2, 2);
            int u22 = noCero(-2, 2), u23 = noCero(-2, 2), u33 = noCero(-2, 2);

            int[][] L = {{1, 0, 0}, {m21, 1, 0}, {m31, m32, 1}};
            int[][] U = {{u11, u12, u13}, {0, u22, u23}, {0, 0, u33}};
            int[][] A = new int[3][3];
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    for (int k = 0; k < 3; k++) A[i][j] += L[i][k] * U[k][j];
                }
            }

            int x1 = noCero(-2, 3), x2 = noCero(-2, 3), x3 = noCero(-2, 3);
            int y1 = u11 * x1 + u12 * x2 + u13 * x3;
            int y2 = u22 * x2 + u23 * x3;
            int y3 = u33 * x3;

            int b1 = y1;
            int b2 = m21 * y1 + y2;
            int b3 = m31 * y1 + m32 * y2 + y3;

            List<String> pasos = new ArrayList<>();
            pasos.add("Factorizamos A = L·U guardando en L los multiplicadores de Doolittle:");
            pasos.add("→ L = " + mat3(1, 0, 0, m21, 1, 0, m31, m32, 1));
            pasos.add("→ U = " + mat3(u11, u12, u13, 0, u22, u23, 0, 0, u33));
            pasos.add("Resolvemos L·y = b (hacia adelante): y₁=" + fmt(y1) + ", y₂=" + fmt(y2) + ", y₃=" + fmt(y3) + ".");
            pasos.add("Resolvemos U·x = y (hacia atrás):");
            pasos.add("→ " + fmt(u33) + "x₃ = " + fmt(y3) + " → x₃ = " + fmt(x3));
            pasos.add("→ " + fmt(u22) + "x₂" + sig(u23) + "(" + fmt(x3) + ") = " + fmt(y2) + " → x₂ = " + fmt(x2));
            pasos.add("→ " + fmt(u11) + "x₁" + sig(u12) + "(" + fmt(x2) + ")" + sig(u13) + "(" + fmt(x3)
                    + ") = " + fmt(y1) + " → x₁ = " + fmt(x1));

            List<String> falsas = new ArrayList<>();
            falsas.add("x = " + vec3(y1, y2, y3));
            falsas.add("x = " + vec3(-x1, x2, x3));
            falsas.add("x = " + vec3(x1, -x2, x3));
            falsas.add("x = " + vec3(x1, x2, -x3));
            falsas.add("x = " + vec3(x1 + 1, x2, x3));

            return crear(titulo,
                    "Resuelve A·x = b usando factorización LU (Ly = b y luego Ux = y):",
                    "A=" + mat3(A[0][0], A[0][1], A[0][2], A[1][0], A[1][1], A[1][2], A[2][0], A[2][1], A[2][2])
                            + " ; b=" + vec3(b1, b2, b3),
                    "x = " + vec3(x1, x2, x3), falsas, pasos);
        }
    }

    private Problema cifradoHill(String titulo, int nivel) {
        // Elegimos una clave K 2×2 invertible en módulo 26 (mcd(det, 26) = 1)
        int a, b, c, d, detRaw, detMod, detInv;
        do {
            a = rnd(1, 6);
            b = rnd(1, 6);
            c = rnd(1, 6);
            d = rnd(1, 6);
            detRaw = a * d - b * c;
            detMod = mod26(detRaw);
            detInv = inversoMod26(detMod);
        } while (detRaw == 0 || detInv == -1);

        if (r.nextBoolean()) {
            // Variante A: Inversa de matriz 2×2 en módulo 26
            int ia = mod26(detInv * d);
            int ib = mod26(detInv * (-b));
            int ic = mod26(detInv * (-c));
            int id = mod26(detInv * a);

            List<String> pasos = new ArrayList<>();
            pasos.add("1) Calculamos el determinante: det(K) = " + a + "·" + d + " − " + b + "·" + c
                    + " = " + fmt(detRaw) + " ≡ " + detMod + " (mod 26).");
            pasos.add("Como mcd(" + detMod + ", 26) = 1, la matriz sí es invertible en mod 26.");
            pasos.add("2) Buscamos el inverso modular: " + detMod + " · " + detInv + " = "
                    + (detMod * detInv) + " ≡ 1 (mod 26) → det⁻¹ = " + detInv + ".");
            pasos.add("3) Formamos la adjunta: adj(K) = " + mat2(d, -b, -c, a) + ".");
            pasos.add("4) Multiplicamos por " + detInv + " y reducimos cada entrada a [0..25] (sumando 26 a negativos):");
            pasos.add("→ K⁻¹ ≡ " + detInv + " · " + mat2(d, -b, -c, a) + " ≡ " + mat2(ia, ib, ic, id) + " (mod 26)");

            List<String> falsas = new ArrayList<>();
            falsas.add(mat2(ia, mod26(detInv * b), mod26(detInv * c), id));
            falsas.add(mat2(mod26(d), mod26(-b), mod26(-c), mod26(a)));
            falsas.add(mat2(id, ib, ic, ia));
            falsas.add(mat2(mod26(ia + 2), ib, ic, mod26(id + 2)));
            falsas.add(mat2(mod26(detMod * d), mod26(detMod * (-b)), mod26(detMod * (-c)), mod26(detMod * a)));

            return crear(titulo,
                    "Calcula la matriz inversa K⁻¹ en módulo 26 para descifrar un código Hill:",
                    "K = " + mat2(a, b, c, d) + "  (mod 26)",
                    mat2(ia, ib, ic, id), falsas, pasos);
        } else {
            // Variante B: Cifrar un bloque de 2 letras con C = K·P mod 26 (A=0 .. Z=25)
            String[] bloques = {"HO", "LA", "SI", "NO", "OK", "LU", "AL", "SO", "FA", "MA", "GO", "HI"};
            String bloque = bloques[r.nextInt(bloques.length)];
            int p1 = bloque.charAt(0) - 'A';
            int p2 = bloque.charAt(1) - 'A';

            int r1 = a * p1 + b * p2;
            int r2 = c * p1 + d * p2;
            int c1 = mod26(r1);
            int c2 = mod26(r2);
            String cifrado = "" + (char) ('A' + c1) + (char) ('A' + c2);

            List<String> pasos = new ArrayList<>();
            pasos.add("Convertimos letras a números con A=0, B=1, ..., Z=25:");
            pasos.add("→ " + bloque + " = (" + p1 + ", " + p2 + ")");
            pasos.add("Multiplicamos C = K · P:");
            pasos.add("→ c₁ = " + a + "·" + p1 + " + " + b + "·" + p2 + " = " + r1
                    + " ≡ " + c1 + " (mod 26) → " + (char) ('A' + c1));
            pasos.add("→ c₂ = " + c + "·" + p1 + " + " + d + "·" + p2 + " = " + r2
                    + " ≡ " + c2 + " (mod 26) → " + (char) ('A' + c2));
            pasos.add("→ Bloque cifrado: " + cifrado);

            List<String> falsas = new ArrayList<>();
            falsas.add("" + (char) ('A' + c2) + (char) ('A' + c1));
            falsas.add("" + (char) ('A' + mod26(c1 + 1)) + (char) ('A' + mod26(c2 + 1)));
            falsas.add("" + (char) ('A' + mod26(c1 + 2)) + (char) ('A' + c2));
            falsas.add("" + (char) ('A' + c1) + (char) ('A' + mod26(c2 + 2)));
            falsas.add("" + (char) ('A' + mod26(c1 - 1)) + (char) ('A' + mod26(c2 - 1)));

            return crear(titulo,
                    "Cifra el bloque \"" + bloque + "\" usando el Cifrado de Hill (C = K·P mod 26, con A=0..Z=25):",
                    "K = " + mat2(a, b, c, d) + "  ;  P = \"" + bloque + "\"",
                    cifrado, falsas, pasos);
        }
    }

    private Problema transformacionR2(String titulo, int nivel) {
        int variante = r.nextInt(3);

        if (variante == 0) {
            // Matriz estándar A = [T(e1)  T(e2)]
            int a = noCero(-4, 4), b = noCero(-4, 4);
            int c = noCero(-4, 4), d = noCero(-4, 4);
            if (b == c) c = -c; // evita que la transpuesta coincida con la correcta

            List<String> pasos = new ArrayList<>();
            pasos.add("La matriz estándar coloca las imágenes de e₁=(1,0) y e₂=(0,1) como COLUMNAS.");
            pasos.add("Evaluamos en e₁ = (1, 0): T(1, 0) = (" + fmt(a) + ", " + fmt(c) + ")  [columna 1].");
            pasos.add("Evaluamos en e₂ = (0, 1): T(0, 1) = (" + fmt(b) + ", " + fmt(d) + ")  [columna 2].");
            pasos.add("→ A = " + mat2(a, b, c, d));

            List<String> falsas = new ArrayList<>();
            falsas.add(mat2(a, c, b, d));   // error clásico: ponerlas en filas
            falsas.add(mat2(b, a, d, c));
            falsas.add(mat2(a, -b, c, d));
            falsas.add(mat2(d, b, c, a));

            return crear(titulo,
                    "¿Cuál es la matriz estándar A de la transformación lineal T: ℝ² → ℝ²?",
                    "T(x, y) = (" + linXY(a, b) + ",  " + linXY(c, d) + ")",
                    mat2(a, b, c, d), falsas, pasos);

        } else if (variante == 1) {
            // Composición de rotación y reflexión (se multiplica de derecha a izquierda: Segunda · Primera)
            String[] nomRot = {"rotar 90°", "rotar 180°", "rotar 270°"};
            int[][] matRot = {{0, -1, 1, 0}, {-1, 0, 0, -1}, {0, 1, -1, 0}};

            String[] nomRef = {"reflejar en eje x", "reflejar en eje y", "reflejar en y = x"};
            int[][] matRef = {{1, 0, 0, -1}, {-1, 0, 0, 1}, {0, 1, 1, 0}};

            int ir = r.nextInt(3);
            int ifx = r.nextInt(3);
            boolean rotPrimero = r.nextBoolean();

            int[] primera = rotPrimero ? matRot[ir] : matRef[ifx];
            int[] segunda = rotPrimero ? matRef[ifx] : matRot[ir];
            String nPrimera = rotPrimero ? nomRot[ir] : nomRef[ifx];
            String nSegunda = rotPrimero ? nomRef[ifx] : nomRot[ir];

            int[] res = mult2(segunda, primera);
            int[] rev = mult2(primera, segunda);

            List<String> pasos = new ArrayList<>();
            pasos.add("En composición de transformaciones se multiplica de DERECHA a IZQUIERDA: M = (Segunda) · (Primera).");
            pasos.add("Primera (" + nPrimera + "): B = " + mat2(primera[0], primera[1], primera[2], primera[3]));
            pasos.add("Segunda (" + nSegunda + "): A = " + mat2(segunda[0], segunda[1], segunda[2], segunda[3]));
            pasos.add("Multiplicamos M = A · B:");
            pasos.add("→ M = " + mat2(res[0], res[1], res[2], res[3]));

            List<String> falsas = new ArrayList<>();
            falsas.add(mat2(rev[0], rev[1], rev[2], rev[3]));
            falsas.add(mat2(-res[0], -res[1], -res[2], -res[3]));
            falsas.add(mat2(res[0], res[2], res[1], res[3]));
            falsas.add(mat2(0, 1, 1, 0));
            falsas.add(mat2(1, 0, 0, -1));
            falsas.add(mat2(0, -1, -1, 0));

            return crear(titulo,
                    "Halla la matriz compuesta M que aplica primero \"" + nPrimera + "\" y luego \"" + nSegunda + "\":",
                    "Primero: " + nPrimera + "  →  Luego: " + nSegunda,
                    mat2(res[0], res[1], res[2], res[3]), falsas, pasos);

        } else {
            // Núcleo ker(T) en R^2
            if (r.nextBoolean()) {
                // Caso singular (det = 0): núcleo es una recta (dim = 1)
                int k = noCero(-3, 3);
                int m = noCero(-3, 3);
                int a = 1, b = k, c = m, d = m * k;

                List<String> pasos = new ArrayList<>();
                pasos.add("El núcleo ker(T) son todos los vectores (x, y) tales que A · (x, y)ᵀ = (0, 0)ᵀ.");
                pasos.add("Primero verificamos det(A) = (" + a + ")(" + fmt(d) + ") − (" + fmt(b) + ")(" + fmt(c) + ") = 0.");
                pasos.add("Como las filas son proporcionales, basta resolver la primera ecuación:");
                pasos.add("→ x" + sigX(k).replace("x", "y") + " = 0  →  x = " + coef(-k) + "y");
                pasos.add("Tomando y = t como parámetro, el núcleo es una recta de dimensión 1:");
                pasos.add("→ ker(T) = { t(" + fmt(-k) + ", 1) }  (dim = 1)");

                String corr = "{ t(" + fmt(-k) + ", 1) } (dim = 1)";
                List<String> falsas = new ArrayList<>();
                falsas.add("{ t(" + fmt(k) + ", 1) } (dim = 1)");
                falsas.add("{ (0, 0) } (dim = 0)");
                falsas.add("{ t(1, " + fmt(-k) + ") } (dim = 1)");
                falsas.add("Todo ℝ² (dim = 2)");

                return crear(titulo,
                        "Halla el núcleo ker(T) de la transformación lineal con matriz A:",
                        "A = " + mat2(a, b, c, d),
                        corr, falsas, pasos);
            } else {
                // Caso invertible (det ≠ 0): núcleo trivial {(0, 0)}
                int a, b, c, d, det;
                do {
                    a = noCero(-3, 3); b = noCero(-3, 3);
                    c = noCero(-3, 3); d = noCero(-3, 3);
                    det = a * d - b * c;
                } while (det == 0);

                List<String> pasos = new ArrayList<>();
                pasos.add("El núcleo ker(T) son las soluciones del sistema homogéneo A · x = 0.");
                pasos.add("Calculamos el determinante: det(A) = (" + fmt(a) + ")(" + fmt(d)
                        + ") − (" + fmt(b) + ")(" + fmt(c) + ") = " + fmt(det) + ".");
                pasos.add("Como det(A) ≠ 0, la matriz es invertible y nada se aplasta al origen.");
                pasos.add("→ ker(T) = { (0, 0) }  (núcleo trivial, dim = 0)");

                String corr = "{ (0, 0) } (dim = 0)";
                List<String> falsas = new ArrayList<>();
                falsas.add("{ t(" + fmt(-b) + ", " + fmt(a) + ") } (dim = 1)");
                falsas.add("{ t(" + fmt(b) + ", " + fmt(a) + ") } (dim = 1)");
                falsas.add("Todo ℝ² (dim = 2)");

                return crear(titulo,
                        "Halla el núcleo ker(T) de la transformación lineal con matriz A:",
                        "A = " + mat2(a, b, c, d),
                        corr, falsas, pasos);
            }
        }
    }

    private Problema minimosCuadrados(String titulo, int nivel) {
        // Residuo ortogonal a (1,...,1) y a x garantiza c0 y c1 enteros exactos
        boolean cuatroPuntos = (nivel >= 1) && r.nextBoolean();
        int[] xs = cuatroPuntos ? new int[]{1, 2, 3, 4} : new int[]{0, 1, 2};
        int[] resBase = cuatroPuntos ? new int[]{-1, 1, 1, -1} : new int[]{1, -2, 1};

        int c0 = rnd(-2, 4);
        int c1 = noCero(-2, 3);
        int s = noCero(-2, 2);

        int m = xs.length;
        int[] ys = new int[m];
        int sumX = 0, sumY = 0, sumX2 = 0, sumXY = 0, errSq = 0;
        StringBuilder pts = new StringBuilder();
        for (int i = 0; i < m; i++) {
            int ri = s * resBase[i];
            ys[i] = c0 + c1 * xs[i] + ri;
            sumX += xs[i];
            sumY += ys[i];
            sumX2 += xs[i] * xs[i];
            sumXY += xs[i] * ys[i];
            errSq += ri * ri;
            if (i > 0) pts.append(", ");
            pts.append("(").append(xs[i]).append(", ").append(fmt(ys[i])).append(")");
        }

        int det = m * sumX2 - sumX * sumX;
        int numC0 = sumY * sumX2 - sumX * sumXY;
        int numC1 = m * sumXY - sumX * sumY;
        String rectaCorrecta = rectaRegresion(c0, c1);

        List<String> pasos = new ArrayList<>();
        pasos.add("Usamos las ecuaciones normales AᵀA·x̂ = Aᵀb para la recta ŷ = c₀ + c₁x (m = " + m + " puntos).");
        pasos.add("Sumas de la tabla: Σx = " + sumX + ", Σy = " + fmt(sumY)
                + ", Σx² = " + sumX2 + ", Σxy = " + fmt(sumXY) + ".");
        pasos.add("Sistema normal:");
        pasos.add("→ " + m + "c₀ + " + sumX + "c₁ = " + fmt(sumY) + "   ;   "
                + sumX + "c₀ + " + sumX2 + "c₁ = " + fmt(sumXY));
        pasos.add("Resolvemos por Cramer (det = " + m + "·" + sumX2 + " − " + sumX + "² = " + det + "):");
        pasos.add("→ c₀ = " + fmt(numC0) + " / " + det + " = " + fmt(c0)
                + "   ;   c₁ = " + fmt(numC1) + " / " + det + " = " + fmt(c1));
        pasos.add("→ Recta de regresión: " + rectaCorrecta + "  (error cuadrático E = " + errSq + ")");

        List<String> falsas = new ArrayList<>();
        falsas.add(rectaRegresion(c1, c0));
        falsas.add(rectaRegresion(c0, -c1));
        falsas.add(rectaRegresion(-c0, c1));
        falsas.add(rectaRegresion(c0 + 1, c1));
        falsas.add(rectaRegresion(c0, c1 + 1));

        return crear(titulo,
                "Halla la recta de regresión ŷ = c₀ + c₁x por mínimos cuadrados (AᵀA·x̂ = Aᵀb) para los puntos:",
                "Puntos: " + pts.toString(),
                rectaCorrecta, falsas, pasos);
    }

    // ==================================================================
    // ÁLGEBRA BÁSICA (10 TIPOS ORIGINALES)
    // ==================================================================

    private Problema unPasoSuma(String titulo, int nivel) {
        List<String> pasos = new ArrayList<>();
        String ec;
        int sol, b, c;
        int[] tip;

        if (r.nextBoolean()) {
            sol = rnd(3, 12 + 4 * nivel);
            b = rnd(2, 9 + 3 * nivel);
            c = sol + b;
            ec = "x + " + b + " = " + c;
            pasos.add("Queremos dejar la x sola. Ahora mismo le están sumando " + b + ".");
            pasos.add("Hacemos la operación contraria: restamos " + b + " en AMBOS lados.");
            pasos.add("→ x + " + b + " − " + b + " = " + c + " − " + b);
            pasos.add("→ x = " + sol);
            pasos.add("Comprobación: " + sol + " + " + b + " = " + c + ". Se cumple.");
            tip = new int[]{c + b, -sol, c, b};
        } else {
            b = rnd(2, 9 + 3 * nivel);
            c = rnd(2, 12 + 4 * nivel);
            sol = c + b;
            ec = "x − " + b + " = " + c;
            pasos.add("Queremos dejar la x sola. Ahora mismo le están restando " + b + ".");
            pasos.add("Hacemos la operación contraria: sumamos " + b + " en AMBOS lados.");
            pasos.add("→ x − " + b + " + " + b + " = " + c + " + " + b);
            pasos.add("→ x = " + sol);
            pasos.add("Comprobación: " + sol + " − " + b + " = " + c + ". Se cumple.");
            tip = new int[]{c - b, -sol, c, b};
        }
        return crearNumerico(titulo,
                "El panel muestra una ecuación. Introduce el valor de x para avanzar.",
                ec, "x = ", "", sol, tip, pasos);
    }

    private Problema unPasoMult(String titulo, int nivel) {
        List<String> pasos = new ArrayList<>();
        int a = rnd(2, 6 + 2 * nivel);
        String ec;
        int sol, c;
        int[] tip;

        if (r.nextBoolean()) {
            sol = rnd(2, 10 + 2 * nivel);
            c = a * sol;
            ec = a + "x = " + c;
            pasos.add("La x está MULTIPLICADA por " + a + ".");
            pasos.add("Operación contraria: dividimos AMBOS lados entre " + a + ".");
            pasos.add("→ " + a + "x / " + a + " = " + c + " / " + a);
            pasos.add("→ x = " + sol);
            pasos.add("Comprobación: " + a + " · " + sol + " = " + c + ". Se cumple.");
            tip = new int[]{c - a, c * a, a, -sol};
        } else {
            c = rnd(2, 9 + nivel);
            sol = a * c;
            ec = "x / " + a + " = " + c;
            pasos.add("La x está DIVIDIDA entre " + a + ".");
            pasos.add("Operación contraria: multiplicamos AMBOS lados por " + a + ".");
            pasos.add("→ (x / " + a + ") · " + a + " = " + c + " · " + a);
            pasos.add("→ x = " + sol);
            pasos.add("Comprobación: " + sol + " / " + a + " = " + c + ". Se cumple.");
            tip = new int[]{c / a, c + a, -sol, a};
        }
        return crearNumerico(titulo,
                "¿Qué valor de x abre este candado?",
                ec, "x = ", "", sol, tip, pasos);
    }

    private Problema dosPasos(String titulo, int nivel) {
        int a = rnd(2, 5 + 2 * nivel);
        int sol = nivel == 0 ? rnd(1, 10) : noCero(-9, 12);
        int b = nivel == 0 ? rnd(1, 12) : noCero(-12, 12);
        int c = a * sol + b;

        List<String> pasos = new ArrayList<>();
        pasos.add("Primero eliminamos el número suelto (" + fmt(b) + ") para aislar el término con x.");
        pasos.add(b > 0 ? "Restamos " + b + " en ambos lados."
                : "Sumamos " + (-b) + " en ambos lados.");
        pasos.add("Operamos: " + fmt(c) + (b > 0 ? " − " + b : " + " + (-b)) + " = " + fmt(c - b) + ".");
        pasos.add("→ " + coef(a) + "x = " + fmt(c - b));
        pasos.add("Ahora la x está multiplicada por " + a + ". Dividimos ambos lados entre " + a + ".");
        pasos.add("→ x = " + fmt(c - b) + " / " + a + " = " + fmt(sol));
        pasos.add("Comprobación: " + a + " · " + par(sol) + sig(b) + " = " + fmt(c) + ". Se cumple.");

        int[] tip = {c - b, -sol, (c + b) / a, c / a - b};
        return crearNumerico(titulo,
                "Hay una ecuación de dos pasos. Resuélvela para encontrar x.",
                lineal(a, b) + " = " + fmt(c), "x = ", "", sol, tip, pasos);
    }

    private Problema ambosLados(String titulo, int nivel) {
        int d = rnd(1, 4 + nivel);
        int a = d + rnd(1, 4 + nivel);
        int sol = nivel == 0 ? rnd(1, 8) : noCero(-8, 10);
        int b = noCero(-10, 10);
        int e = b + (a - d) * sol;

        List<String> pasos = new ArrayList<>();
        pasos.add("Hay x en los DOS lados. Hay que juntar las x en un lado y los números en el otro.");
        pasosLineales(pasos, a, b, d, e, sol);

        int[] tip = {-sol, (e + b) / (a - d), (e - b) / (a + d), e - b};
        return crearNumerico(titulo,
                "Los dos lados de la ecuación tienen x. ¡Cuidado al pasar términos!",
                lineal(a, b) + " = " + lineal(d, e), "x = ", "", sol, tip, pasos);
    }

    private Problema parentesis(String titulo, int nivel) {
        int d = rnd(1, 3 + nivel);
        int a = d + rnd(1, 3 + nivel);
        int m = noCero(-6, 6);
        int sol = noCero(-8, 10);
        int b = a * m;
        int e = b + (a - d) * sol;

        List<String> pasos = new ArrayList<>();
        pasos.add("Primero quitamos el paréntesis con la propiedad distributiva: multiplicamos "
                + a + " por cada término de dentro.");
        pasos.add(a + " · x = " + a + "x   y   " + a + " · " + par(m) + " = " + fmt(b));
        pasos.add("→ " + lineal(a, b) + " = " + lineal(d, e));
        pasosLineales(pasos, a, b, d, e, sol);

        int[] tip = {-sol, (e - m) / (a - d), (e + b) / (a - d), (e - b) / (a + d)};
        return crearNumerico(titulo,
                "El código está escondido tras un paréntesis. Desármalo para encontrar x.",
                a + "(x" + sig(m) + ") = " + lineal(d, e), "x = ", "", sol, tip, pasos);
    }

    private Problema edades(String titulo, int nivel) {
        int sol = rnd(5, 14 + 3 * nivel);
        int k = rnd(2, 9);
        int n = rnd(2, 8);
        int suma = 2 * sol + k + 2 * n;
        int c0 = k + 2 * n;

        List<String> pasos = new ArrayList<>();
        pasos.add("Llamamos x a la edad actual de Luis. Entonces Ana tiene x + " + k + " años.");
        pasos.add("Dentro de " + n + " años: Luis tendrá x + " + n + " y Ana tendrá x + " + k + " + " + n + ".");
        pasos.add("Planteamos que la suma de las edades vale " + suma + ":");
        pasos.add("→ (x + " + n + ") + (x + " + k + " + " + n + ") = " + suma);
        pasos.add("Juntamos términos: las x suman 2x y los números suman " + c0 + ".");
        pasos.add("→ 2x + " + c0 + " = " + suma);
        pasos.add("Restamos " + c0 + " en ambos lados: → 2x = " + (suma - c0));
        pasos.add("Dividimos entre 2: → x = " + sol);
        pasos.add("Comprobación: Luis tiene " + sol + " y Ana " + (sol + k) + ". Dentro de " + n
                + " años suman " + suma + ".");

        int[] tip = {suma / 2, suma - c0, sol + n, sol + k};
        return crearNumerico(titulo,
                "Ana tiene " + k + " años más que Luis. Dentro de " + n
                        + " años, la suma de sus edades será " + suma
                        + ". ¿Cuántos años tiene Luis ahora? (x = edad actual de Luis.)",
                "(x + " + n + ") + (x + " + k + " + " + n + ") = " + suma,
                "Luis tiene ", " años", sol, tip, pasos);
    }

    private Problema sistema(String titulo, int nivel) {
        int p = nivel >= 2 ? rnd(2, 3) : 1;
        int x = rnd(2, 10);
        int y = rnd(1, 9);
        int s1 = p * x + y;
        int s2 = x - y;

        List<String> pasos = new ArrayList<>();
        pasos.add("Usamos el método de reducción (sumar las dos ecuaciones).");
        pasos.add("Al sumarlas miembro a miembro, +y y −y se cancelan.");
        pasos.add("→ (" + coef(p) + "x + y) + (x − y) = " + s1 + " + " + par(s2));
        pasos.add("→ " + (p + 1) + "x = " + (s1 + s2) + "  →  x = " + x);
        pasos.add("Sustituimos x en la segunda ecuación para hallar y:");
        pasos.add("→ " + x + " − y = " + fmt(s2) + "  →  y = " + y);
        pasos.add("Comprobación: " + p + "·" + x + " + " + y + " = " + s1 + "  y  "
                + x + " − " + y + " = " + fmt(s2) + ".");

        List<String> falsas = new ArrayList<>();
        falsas.add(par2(y, x));
        falsas.add(par2(x + 1, y));
        falsas.add(par2(x, y + 1));
        falsas.add(par2(x - 1, y - 1));
        falsas.add(par2(x + 1, y + 1));

        return crear(titulo,
                "Resuelve el sistema 2×2 para hallar los dos números secretos, x e y.",
                coef(p) + "x + y = " + s1 + "   ;   x − y = " + fmt(s2),
                par2(x, y), falsas, pasos);
    }

    private Problema desigualdad(String titulo, int nivel) {
        String[] ops = {">", "<", "≥", "≤"};
        String op = ops[r.nextInt(4)];
        int a = nivel >= 2 ? (r.nextBoolean() ? 1 : -1) * rnd(2, 7) : rnd(2, 6);
        int sol = noCero(-6, 10);
        int b = noCero(-10, 10);
        int c = a * sol + b;
        String opFinal = a > 0 ? op : invertir(op);

        List<String> pasos = new ArrayList<>();
        pasos.add("Si multiplicamos o dividimos por un número NEGATIVO, el signo de la desigualdad se invierte.");
        pasos.add(b > 0 ? "Primero restamos " + b + " en ambos lados."
                : "Primero sumamos " + (-b) + " en ambos lados.");
        pasos.add("→ " + coef(a) + "x " + op + " " + fmt(c - b));
        if (a > 0) {
            pasos.add("Dividimos entre " + a + " (positivo), así que el signo NO cambia.");
        } else {
            pasos.add("Dividimos entre " + fmt(a) + " (negativo), así que el signo SE INVIERTE: "
                    + op + " pasa a " + opFinal + ".");
        }
        pasos.add("→ x " + opFinal + " " + fmt(sol));

        List<String> falsas = new ArrayList<>();
        falsas.add("x " + invertir(opFinal) + " " + fmt(sol));
        falsas.add("x " + relajar(opFinal) + " " + fmt(sol));
        falsas.add("x " + opFinal + " " + fmt(-sol));

        return crear(titulo,
                "Resuelve la desigualdad para descubrir qué valores de x cumplen la condición.",
                lineal(a, b) + " " + op + " " + fmt(c),
                "x " + opFinal + " " + fmt(sol), falsas, pasos);
    }

    private Problema fracciones(String titulo, int nivel) {
        int[] den = {2, 3, 4, 6};
        int a = den[r.nextInt(den.length)];
        int d;
        do {
            d = den[r.nextInt(den.length)];
        } while (d == a);

        int m = mcm(a, d);
        int sol = m * rnd(1, 4);
        int c = sol / a + sol / d;
        int t = m / a + m / d;

        List<String> pasos = new ArrayList<>();
        pasos.add("Buscamos el mínimo común múltiplo de " + a + " y " + d + ": mcm = " + m + ".");
        pasos.add("Multiplicamos TODA la ecuación por " + m + ".");
        pasos.add("→ " + (m / a) + "x + " + (m / d) + "x = " + (m * c));
        pasos.add("Sumamos los términos con x: → " + t + "x = " + (m * c));
        pasos.add("Dividimos entre " + t + ": → x = " + sol);
        pasos.add("Comprobación: " + sol + "/" + a + " + " + sol + "/" + d + " = " + c + ". Se cumple.");

        int[] tip = {m * c, c * (a + d), c * a, c * d};
        return crearNumerico(titulo,
                "Elimina los denominadores y resuelve la ecuación con fracciones.",
                "x/" + a + " + x/" + d + " = " + c, "x = ", "", sol, tip, pasos);
    }

    private Problema cuadratica(String titulo, int nivel) {
        int r1 = noCero(-7, 7);
        int r2;
        do {
            r2 = noCero(-7, 7);
        } while (r2 == r1);

        int b = -(r1 + r2);
        int c = r1 * r2;
        int p = -r1;
        int q = -r2;

        StringBuilder ec = new StringBuilder("x²");
        if (b != 0) ec.append(sigX(b));
        ec.append(sig(c)).append(" = 0");

        List<String> pasos = new ArrayList<>();
        pasos.add("Intentamos factorizar como (x + p)(x + q) = 0.");
        pasos.add("Buscamos p y q cuyo producto sea " + fmt(c) + " y cuya suma sea " + fmt(b) + ".");
        pasos.add("Son " + fmt(p) + " y " + fmt(q) + ":");
        pasos.add("→ (x" + sig(p) + ")(x" + sig(q) + ") = 0");
        pasos.add("Igualamos cada factor a 0:");
        pasos.add("→ x = " + fmt(r1) + "   o   x = " + fmt(r2));

        List<String> falsas = new ArrayList<>();
        int[][] pares = {
                {-r1, -r2}, {r1, -r2}, {-r1, r2},
                {r1 + 1, r2}, {r1, r2 - 1}, {r1 - 1, r2 + 1}, {r1 + 2, r2}
        };
        for (int[] par : pares) {
            if (par[0] != par[1]) falsas.add(raices(par[0], par[1]));
        }

        return crear(titulo,
                "Halla las DOS soluciones de la ecuación cuadrática.",
                ec.toString(), raices(r1, r2), falsas, pasos);
    }

    // ==================================================================
    // PASOS COMPARTIDOS Y CREACIÓN DE OPCIONES
    // ==================================================================

    private void pasosLineales(List<String> pasos, int a, int b, int d, int e, int sol) {
        int a2 = a - d;
        pasos.add("Juntamos las x a la izquierda: restamos " + coef(d) + "x en ambos lados.");
        pasos.add("→ " + lineal(a2, b) + " = " + fmt(e));
        pasos.add(b > 0 ? "Restamos " + b + " en ambos lados."
                : "Sumamos " + (-b) + " en ambos lados.");
        pasos.add("→ " + coef(a2) + "x = " + fmt(e - b));
        if (a2 != 1) {
            pasos.add("Dividimos ambos lados entre " + a2 + ": → x = " + fmt(sol));
        }
        pasos.add("Comprobación con x = " + fmt(sol) + ": izquierda = " + (a * sol + b)
                + ", derecha = " + (d * sol + e) + ". ¡Coinciden!");
    }

    private Problema crearNumerico(String titulo, String enunciado, String ecuacion,
                                   String prefijo, String sufijo, int sol,
                                   int[] tipicos, List<String> pasos) {
        LinkedHashSet<Integer> falsas = new LinkedHashSet<>();
        for (int v : tipicos) {
            if (v != sol) falsas.add(v);
        }
        int salto = 1;
        while (falsas.size() < 3) {
            int v = sol + (r.nextBoolean() ? salto : -salto);
            if (v != sol) falsas.add(v);
            if (r.nextBoolean()) salto++;
        }
        List<String> textos = new ArrayList<>();
        for (int v : falsas) textos.add(prefijo + fmt(v) + sufijo);
        return crear(titulo, enunciado, ecuacion, prefijo + fmt(sol) + sufijo, textos, pasos);
    }

    private Problema crear(String titulo, String enunciado, String ecuacion,
                           String correcta, List<String> falsas, List<String> pasos) {
        List<String> unicas = new ArrayList<>();
        for (String f : falsas) {
            if (!f.equals(correcta) && !unicas.contains(f)) unicas.add(f);
        }
        Collections.shuffle(unicas, r);
        while (unicas.size() < 3) unicas.add("Ninguna (" + (unicas.size() + 1) + ")");

        String[] op = new String[4];
        op[0] = correcta;
        for (int i = 1; i < 4; i++) op[i] = unicas.get(i - 1);

        Problema p = new Problema(titulo, enunciado, ecuacion, op, 0, pasos.toArray(new String[0]));
        return p.mezclado(r);
    }

    // ==================================================================
    // UTILIDADES DE FORMATO, MATRICES Y ARITMÉTICA MODULAR
    // ==================================================================

    private int rnd(int a, int b) {
        return a + r.nextInt(b - a + 1);
    }

    private int noCero(int a, int b) {
        int v;
        do {
            v = rnd(a, b);
        } while (v == 0);
        return v;
    }

    private int mod26(int v) {
        return ((v % 26) + 26) % 26;
    }

    private int inversoMod26(int d) {
        int dm = mod26(d);
        for (int i = 1; i < 26; i++) {
            if ((dm * i) % 26 == 1) return i;
        }
        return -1;
    }

    private int[] mult2(int[] A, int[] B) {
        return new int[]{
                A[0] * B[0] + A[1] * B[2], A[0] * B[1] + A[1] * B[3],
                A[2] * B[0] + A[3] * B[2], A[2] * B[1] + A[3] * B[3]
        };
    }

    private String fmt(int n) {
        return n < 0 ? "−" + (-n) : String.valueOf(n);
    }

    private String par(int n) {
        return n < 0 ? "(" + fmt(n) + ")" : fmt(n);
    }

    private String sig(int n) {
        return n < 0 ? " − " + (-n) : " + " + n;
    }

    private String coef(int a) {
        if (a == 1) return "";
        if (a == -1) return "−";
        return fmt(a);
    }

    private String sigX(int a) {
        int m = Math.abs(a);
        return (a < 0 ? " − " : " + ") + (m == 1 ? "" : String.valueOf(m)) + "x";
    }

    private String lineal(int a, int b) {
        return coef(a) + "x" + (b == 0 ? "" : sig(b));
    }

    private String linXY(int a, int b) {
        return coef(a) + "x" + (b < 0 ? " − " : " + ") + (Math.abs(b) == 1 ? "" : String.valueOf(Math.abs(b))) + "y";
    }

    private String rectaRegresion(int c0, int c1) {
        String mx = (Math.abs(c1) == 1 ? "" : String.valueOf(Math.abs(c1))) + "x";
        if (c0 == 0) return "ŷ = " + (c1 < 0 ? "−" : "") + mx;
        return "ŷ = " + fmt(c0) + (c1 < 0 ? " − " : " + ") + mx;
    }

    private String ecuacion3(int cx, int cy, int cz, int rhs) {
        StringBuilder sb = new StringBuilder();
        if (cx != 0) sb.append(coef(cx)).append("x");
        if (cy != 0) {
            if (sb.length() == 0) sb.append(coef(cy)).append("y");
            else sb.append(cy < 0 ? "−" : "+").append(Math.abs(cy) == 1 ? "" : String.valueOf(Math.abs(cy))).append("y");
        }
        if (cz != 0) {
            if (sb.length() == 0) sb.append(coef(cz)).append("z");
            else sb.append(cz < 0 ? "−" : "+").append(Math.abs(cz) == 1 ? "" : String.valueOf(Math.abs(cz))).append("z");
        }
        return sb.append("=").append(fmt(rhs)).toString();
    }

    private String vec3(int x, int y, int z) {
        return "(" + fmt(x) + ", " + fmt(y) + ", " + fmt(z) + ")";
    }

    private String mat2(int a, int b, int c, int d) {
        return "[" + fmt(a) + ", " + fmt(b) + " | " + fmt(c) + ", " + fmt(d) + "]";
    }

    private String mat3(int a00, int a01, int a02, int a10, int a11, int a12, int a20, int a21, int a22) {
        return "[" + fmt(a00) + "," + fmt(a01) + "," + fmt(a02)
                + " | " + fmt(a10) + "," + fmt(a11) + "," + fmt(a12)
                + " | " + fmt(a20) + "," + fmt(a21) + "," + fmt(a22) + "]";
    }

    private String par2(int x, int y) {
        return "x = " + fmt(x) + ", y = " + fmt(y);
    }

    private String raices(int a, int b) {
        return "x = " + fmt(Math.min(a, b)) + "  o  x = " + fmt(Math.max(a, b));
    }

    private String invertir(String op) {
        switch (op) {
            case ">": return "<";
            case "<": return ">";
            case "≥": return "≤";
            default:  return "≥";
        }
    }

    private String relajar(String op) {
        switch (op) {
            case ">": return "≥";
            case "≥": return ">";
            case "<": return "≤";
            default:  return "<";
        }
    }

    private int mcm(int a, int b) {
        int x = a, y = b;
        while (y != 0) {
            int t = y;
            y = x % y;
            x = t;
        }
        return a / x * b;
    }
}