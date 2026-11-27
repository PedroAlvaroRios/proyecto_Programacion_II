package proyecto_de_algebra.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;


public class GeneradorProblemas {

    private final Random r;

    public GeneradorProblemas(Random r) {
        this.r = r;
    }

    /** nivel: 0 = fácil, 1 = medio, 2 = difícil (escala el tamaño de los números). */
    public Problema generar(TipoProblema tipo, int nivel, String titulo) {
        switch (tipo) {
            case UN_PASO_SUMA: return unPasoSuma(titulo, nivel);
            case UN_PASO_MULT: return unPasoMult(titulo, nivel);
            case DOS_PASOS:    return dosPasos(titulo, nivel);
            case AMBOS_LADOS:  return ambosLados(titulo, nivel);
            case PARENTESIS:   return parentesis(titulo, nivel);
            case EDADES:       return edades(titulo, nivel);
            case SISTEMA:      return sistema(titulo, nivel);
            case DESIGUALDAD:  return desigualdad(titulo, nivel);
            case FRACCIONES:   return fracciones(titulo, nivel);
            case CUADRATICA:   return cuadratica(titulo, nivel);
            default: throw new IllegalArgumentException("Tipo desconocido: " + tipo);
        }
    }

    // ------------------------------------------------------------------
    // Tipos de problema
    // ------------------------------------------------------------------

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
                "El panel de la puerta muestra una ecuación. Introduce el valor de x para abrirla.",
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
                "Otra puerta, otra ecuación. ¿Qué valor de x abre la cerradura?",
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
                "La caja fuerte tiene una ecuación de dos pasos. Resuélvela para abrirla.",
                lineal(a, b) + " = " + fmt(c), "x = ", "", sol, tip, pasos);
    }

    private Problema ambosLados(String titulo, int nivel) {
        int d = rnd(1, 4 + nivel);
        int a = d + rnd(1, 4 + nivel);          // a > d siempre
        int sol = nivel == 0 ? rnd(1, 8) : noCero(-8, 10);
        int b = noCero(-10, 10);
        int e = b + (a - d) * sol;

        List<String> pasos = new ArrayList<>();
        pasos.add("Hay x en los DOS lados. Hay que juntar las x en un lado y los números en el otro.");
        pasosLineales(pasos, a, b, d, e, sol);

        int[] tip = {-sol, (e + b) / (a - d), (e - b) / (a + d), e - b};
        return crearNumerico(titulo,
                "Los dos lados del panel tienen x. ¡Cuidado al pasar términos de un lado a otro!",
                lineal(a, b) + " = " + lineal(d, e), "x = ", "", sol, tip, pasos);
    }

    private Problema parentesis(String titulo, int nivel) {
        int d = rnd(1, 3 + nivel);
        int a = d + rnd(1, 3 + nivel);          // a >= 2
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
        pasos.add("Juntamos los términos: las x suman 2x y los números suman " + k + " + " + n + " + " + n + " = " + c0 + ".");
        pasos.add("→ 2x + " + c0 + " = " + suma);
        pasos.add("Restamos " + c0 + " en ambos lados.");
        pasos.add("→ 2x = " + (suma - c0));
        pasos.add("Dividimos entre 2.");
        pasos.add("→ x = " + sol);
        pasos.add("Comprobación: Luis tiene " + sol + " y Ana " + (sol + k) + ". Dentro de " + n
                + " años tendrán " + (sol + n) + " y " + (sol + k + n) + ", que suman " + suma + ".");

        int[] tip = {suma / 2, suma - c0, sol + n, sol + k};
        return crearNumerico(titulo,
                "Ana tiene " + k + " años más que su hermano Luis. Dentro de " + n
                        + " años, la suma de las edades de ambos será " + suma
                        + ". ¿Cuántos años tiene Luis ahora? (En la ecuación, x = edad actual de Luis.)",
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
        pasos.add("Tenemos dos ecuaciones con dos incógnitas. Usamos el método de reducción (sumar las ecuaciones).");
        pasos.add("Al sumarlas miembro a miembro, la y desaparece porque +y y −y se cancelan.");
        pasos.add("→ (" + coef(p) + "x + y) + (x − y) = " + s1 + " + " + par(s2));
        pasos.add("→ " + (p + 1) + "x = " + (s1 + s2));
        pasos.add("Dividimos entre " + (p + 1) + ".");
        pasos.add("→ x = " + (s1 + s2) + " / " + (p + 1) + " = " + x);
        pasos.add("Sustituimos x en la segunda ecuación para hallar y:");
        pasos.add("→ " + x + " − y = " + fmt(s2) + "   →   y = " + x + " − " + par(s2) + " = " + y);
        pasos.add("Comprobación: " + p + " · " + x + " + " + y + " = " + s1 + "   y   "
                + x + " − " + y + " = " + fmt(s2) + ". Ambas se cumplen.");

        List<String> falsas = new ArrayList<>();
        falsas.add(par2(y, x));
        falsas.add(par2(x + 1, y));
        falsas.add(par2(x, y + 1));
        falsas.add(par2(x - 1, y - 1));
        falsas.add(par2(x + 1, y + 1));

        return crear(titulo,
                "Dos cerraduras dependen de dos números secretos, x e y. Resuelve el sistema para hallar ambos.",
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
        pasos.add("Se resuelve como una ecuación, con una regla extra: si multiplicamos o dividimos "
                + "por un número NEGATIVO, el signo de la desigualdad se invierte.");
        pasos.add(b > 0 ? "Primero restamos " + b + " en ambos lados."
                : "Primero sumamos " + (-b) + " en ambos lados.");
        pasos.add("Operamos: " + fmt(c) + (b > 0 ? " − " + b : " + " + (-b)) + " = " + fmt(c - b) + ".");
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
                "Para abrir el candado hay que resolver la desigualdad. La respuesta indica qué valores de x sirven.",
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
        pasos.add("Para quitar los denominadores buscamos el mínimo común múltiplo de " + a + " y " + d + ": es " + m + ".");
        pasos.add("Multiplicamos TODA la ecuación por " + m + ".");
        pasos.add("→ " + m + "·x/" + a + " + " + m + "·x/" + d + " = " + m + "·" + c);
        pasos.add("Simplificamos cada fracción (" + m + "/" + a + " = " + (m / a) + " y " + m + "/" + d + " = " + (m / d) + "):");
        pasos.add("→ " + (m / a) + "x + " + (m / d) + "x = " + (m * c));
        pasos.add("Sumamos los términos con x:");
        pasos.add("→ " + t + "x = " + (m * c));
        pasos.add("Dividimos entre " + t + ".");
        pasos.add("→ x = " + (m * c) + " / " + t + " = " + sol);
        pasos.add("Comprobación: " + sol + "/" + a + " + " + sol + "/" + d + " = "
                + (sol / a) + " + " + (sol / d) + " = " + c + ". Se cumple.");

        int[] tip = {m * c, c * (a + d), c * a, c * d};
        return crearNumerico(titulo,
                "La cámara tiene una ecuación con fracciones. Elimina los denominadores y resuelve.",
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
        pasos.add("Es una ecuación de segundo grado. Intentamos factorizarla como (x + p)(x + q) = 0.");
        pasos.add("Buscamos dos números p y q cuyo producto sea " + fmt(c) + " y cuya suma sea " + fmt(b) + ".");
        pasos.add("Esos números son " + fmt(p) + " y " + fmt(q) + ": " + par(p) + " · " + par(q) + " = " + fmt(c)
                + "   y   " + fmt(p) + " + " + par(q) + " = " + fmt(b) + ".");
        pasos.add("Factorizamos:");
        pasos.add("→ (x" + sig(p) + ")(x" + sig(q) + ") = 0");
        pasos.add("Un producto vale 0 solo si uno de sus factores vale 0, así que hay DOS soluciones:");
        pasos.add("→ x" + sig(p) + " = 0   →   x = " + fmt(r1));
        pasos.add("→ x" + sig(q) + " = 0   →   x = " + fmt(r2));

        List<String> falsas = new ArrayList<>();
        falsas.add(raices(-r1, -r2));
        falsas.add(raices(r1, -r2));
        falsas.add(raices(-r1, r2));
        falsas.add(raices(r1 + 1, r2));
        falsas.add(raices(r1, r2 - 1));

        return crear(titulo,
                "Para abrir la última cámara debes hallar las DOS soluciones de la ecuación.",
                ec.toString(), raices(r1, r2), falsas, pasos);
    }

    // ------------------------------------------------------------------
    // Pasos compartidos para  ax + b = dx + e  (con a > d)
    // ------------------------------------------------------------------

    private void pasosLineales(List<String> pasos, int a, int b, int d, int e, int sol) {
        int a2 = a - d;
        pasos.add("Juntamos las x en el lado izquierdo: restamos " + coef(d) + "x en ambos lados.");
        pasos.add("→ " + lineal(a2, b) + " = " + fmt(e));
        pasos.add(b > 0 ? "Ahora pasamos el número suelto: restamos " + b + " en ambos lados."
                : "Ahora pasamos el número suelto: sumamos " + (-b) + " en ambos lados.");
        pasos.add("→ " + coef(a2) + "x = " + fmt(e) + (b > 0 ? " − " + b : " + " + (-b)) + " = " + fmt(e - b));
        if (a2 != 1) {
            pasos.add("Dividimos ambos lados entre " + a2 + ".");
            pasos.add("→ x = " + fmt(e - b) + " / " + a2 + " = " + fmt(sol));
        }
        pasos.add("Comprobación con x = " + fmt(sol) + ": izquierda = " + (a * sol + b)
                + ", derecha = " + (d * sol + e) + ". ¡Coinciden!");
    }

    // ------------------------------------------------------------------
    // Creación de opciones
    // ------------------------------------------------------------------

    /** Opciones numéricas: la correcta + 3 falsas (errores típicos y números cercanos). */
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

    /** Correcta + 3 falsas distintas (se eligen al azar entre las candidatas), mezcladas. */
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

    // ------------------------------------------------------------------
    // Utilidades de formato y azar
    // ------------------------------------------------------------------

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