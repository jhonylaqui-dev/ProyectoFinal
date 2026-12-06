package utp.transformerds.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import utp.transformerds.ai.Ajuste;
import utp.transformerds.ai.Evaluacion;
import utp.transformerds.ai.Preentrenamiento;
import utp.transformerds.ai.VerificarMotor;
import utp.transformerds.alumno.Alumno;
import utp.transformerds.data.Massive;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Referencia;
import utp.transformerds.ds.Solicitud;

public final class Main {
    private static final String DATOS = "data/massive-es";
    private static final String BASE = "modelo/base.tds";
    private static final String SALIDA = "resultados";
    private static final String MODELO = "resultados/modelo.tds";
    private static final int EPOCAS = 14;

    private Main() {}

    public static void main(String[] args) {
        try {
            ejecutar(args.length == 0 ? new String[]{"menu", "--ds", "alumno"} : args);
        } catch (IOException | IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void ejecutar(String[] args) throws IOException {
        switch (args[0]) {
            case "demo" -> demo(new Opciones(args, "ds", "salida", "epocas"));
            case "entrenar" -> entrenar(new Opciones(args, "datos", "base", "salida", "epocas",
                    "lote", "tasa", "semilla", "modo", "ds"));
            case "evaluar" -> evaluar(new Opciones(args, "modelo", "datos", "salida", "ds"));
            case "predecir" -> {
                var o = new Opciones(args, "modelo", "texto");
                var modelo = Ajuste.cargar(o.ruta("modelo", MODELO));
                ServicioInferencia.mostrar(ServicioInferencia.predecir(modelo, new Solicitud(1, o.requerida("texto"))));
            }
            case "menu" -> {
                var o = new Opciones(args, "modelo", "ds");
                menu(new ServicioInferencia(Ajuste.cargar(o.ruta("modelo", MODELO)), o.estructuras()));
            }
            case "consola" -> {
                var o = new Opciones(args, "modelo", "ds");
                consola(new ServicioInferencia(Ajuste.cargar(o.ruta("modelo", MODELO)), o.estructuras()));
            }
            case "preparar-massive" -> {
                var o = new Opciones(args, "origen", "datos");
                Massive.preparar(Path.of(o.requerida("origen")), o.ruta("datos", "resultados/massive-es"));
            }
            case "preentrenar" -> {
                var o = new Opciones(args, "corpus", "base", "epocas", "semilla");
                int epocas = o.entero("epocas", 8);
                if (epocas < 1 || epocas > 100) {
                    throw new IllegalArgumentException("El preentrenamiento admite 1–100 épocas.");
                }
                Preentrenamiento.ejecutar(o.ruta("corpus", DATOS + "/pretrain.txt"),
                        o.ruta("base", "resultados/base.tds"), epocas, o.largo("semilla", 2026));
            }
            case "verificar" -> {
                var o = new Opciones(args, "solo");
                if (!VerificarEstructuras.ejecutar(o.valor("solo", "todas"))) {
                    System.exit(2);
                }
            }
            case "verificar-motor" -> {
                new Opciones(args);
                VerificarMotor.ejecutar();
            }
            case "ayuda", "--help", "-h" -> {
                new Opciones(args);
                ayuda();
            }
            default -> throw new IllegalArgumentException("Comando desconocido. Ejecuta: java -jar transformer-ds.jar ayuda");
        }
    }

    private static void entrenar(Opciones o) throws IOException {
        Estructuras ds = o.estructuras();
        boolean multi = switch (o.valor("modo", "simple")) {
            case "simple" -> false;
            case "multi" -> true;
            default -> throw new IllegalArgumentException("--modo admite simple o multi.");
        };
        var config = new Ajuste.Config(o.entero("epocas", EPOCAS), o.entero("lote", 16),
                o.decimal("tasa", 0.0015), o.largo("semilla", 42), multi);
        Ajuste.entrenar(o.ruta("base", BASE), o.ruta("datos", DATOS), o.ruta("salida", SALIDA), config, ds);
    }

    private static void evaluar(Opciones o) throws IOException {
        Evaluacion.ejecutar(Ajuste.cargar(o.ruta("modelo", MODELO)), o.ruta("datos", DATOS),
                o.ruta("salida", SALIDA), o.estructuras());
    }

    private static void demo(Opciones o) throws IOException {
        Estructuras ds = o.estructuras();
        if (ds instanceof Alumno && !VerificarEstructuras.ejecutar("todas")) {
            throw new IllegalStateException("Completa las estructuras que fallaron y vuelve a compilar.");
        }
        Path datos = Path.of(DATOS);
        Path salida = o.ruta("salida", SALIDA);
        var config = new Ajuste.Config(o.entero("epocas", EPOCAS), 16, 0.0015, 42, false);
        Ajuste.entrenar(Path.of(BASE), datos, salida, config, ds);
        var modelo = Ajuste.cargar(salida.resolve("modelo.tds"));
        Evaluacion.ejecutar(modelo, datos, salida, ds);
        var servicio = new ServicioInferencia(modelo, ds);
        servicio.encolar("pon una alarma para mañana a las siete");
        servicio.encolar("qué temperatura hará mañana en madrid");
        servicio.encolar("pon una canción de mi lista de música");
        System.out.println("\nCola antes de procesar | " + servicio.estado());
        for (int i = 0; i < 3; i++) {
            ServicioInferencia.mostrar(servicio.procesar());
        }
        System.out.println("\nÚltimo resultado en la pila");
        ServicioInferencia.mostrar(servicio.ultimo());
        System.out.println("\nBúsqueda del ID 2 por ABB y AVL");
        ServicioInferencia.mostrar(servicio.buscar(2));
        System.out.println("Eliminación del ID 2 en ambos índices: " + servicio.eliminar(2));
        System.out.println("Estado final | " + servicio.estado());
    }

    private static void menu(ServicioInferencia servicio) throws IOException {
        var lector = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (;;) {
            System.out.println("""

                    ===== TRANSFORMERDS - ASISTENTE DE SOLICITUDES =====
                    1. Agregar solicitud
                    2. Procesar siguiente solicitud
                    3. Buscar resultado por ID
                    4. Mostrar
                    5. Eliminar resultado por ID
                    6. Salir""");
            System.out.print("Opción: ");
            System.out.flush();
            String opcion = lector.readLine();
            if (opcion == null) {
                return;
            }
            try {
                switch (opcion.strip()) {
                    case "1" -> {
                        System.out.print("Escribe la solicitud: ");
                        System.out.flush();
                        String texto = lector.readLine();
                        System.out.println("Encolado #" + servicio.encolar(texto == null ? "" : texto));
                    }
                    case "2" -> {
                        var resultado = servicio.procesar();
                        System.out.println(resultado == null ? "No hay solicitudes pendientes." : "Procesado:");
                        if (resultado != null) {
                            ServicioInferencia.mostrar(resultado);
                        }
                    }
                    case "3" -> {
                        System.out.print("ID: ");
                        System.out.flush();
                        ServicioInferencia.mostrar(servicio.buscar(Long.parseLong(lector.readLine().strip())));
                    }
                    case "4" -> {
                        System.out.println("Estado: " + servicio.estado());
                        var frente = servicio.frente();
                        System.out.println("Siguiente en la cola: "
                                + (frente == null ? "(vacía)" : "#" + frente.id() + " " + frente.texto()));
                        System.out.println("Último procesado:");
                        ServicioInferencia.mostrar(servicio.ultimo());
                        System.out.println("Todos los resultados por ID:");
                        var todos = servicio.enOrden();
                        if (todos.length == 0) {
                            System.out.println("  (ninguno)");
                        }
                        for (var resultado : todos) {
                            ServicioInferencia.mostrar(resultado);
                        }
                    }
                    case "5" -> {
                        System.out.print("ID: ");
                        System.out.flush();
                        System.out.println(servicio.eliminar(Long.parseLong(lector.readLine().strip()))
                                ? "Eliminado de ambos índices." : "ID ausente.");
                    }
                    case "6" -> {
                        System.out.println("Hasta pronto.");
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException | NullPointerException e) {
                System.out.println("Entrada inválida.");
            }
        }
    }

    private static void consola(ServicioInferencia servicio) throws IOException {
        var lector = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.println("Consola de inferencia. Escribe ayuda para ver los comandos.");
        for (;;) {
            System.out.print("> ");
            System.out.flush();
            String linea = lector.readLine();
            if (linea == null) {
                return;
            }
            String[] partes = linea.strip().split("\\s+", 2);
            String valor = partes.length == 2 ? partes[1] : "";
            try {
                switch (partes[0]) {
                    case "agregar" -> System.out.println("Encolado #" + servicio.encolar(valor));
                    case "procesar" -> ServicioInferencia.mostrar(servicio.procesar());
                    case "frente" -> {
                        var solicitud = servicio.frente();
                        System.out.println(solicitud == null ? "Cola vacía."
                                : "#" + solicitud.id() + " " + solicitud.texto());
                    }
                    case "ultimo" -> ServicioInferencia.mostrar(servicio.ultimo());
                    case "desapilar" -> ServicioInferencia.mostrar(servicio.desapilar());
                    case "buscar" -> ServicioInferencia.mostrar(servicio.buscar(Long.parseLong(valor)));
                    case "eliminar" -> System.out.println(servicio.eliminar(Long.parseLong(valor))
                            ? "Eliminado de ambos índices." : "ID ausente.");
                    case "orden" -> {
                        for (var resultado : servicio.enOrden()) {
                            ServicioInferencia.mostrar(resultado);
                        }
                    }
                    case "estado" -> System.out.println(servicio.estado());
                    case "salir" -> { return; }
                    case "ayuda" -> System.out.println(
                            "agregar TEXTO | frente | procesar | ultimo | desapilar | buscar ID | eliminar ID | orden | estado | salir");
                    case "" -> { }
                    default -> System.out.println("Comando desconocido. Escribe ayuda.");
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Entrada inválida: " + e.getMessage());
            }
        }
    }

    private static void ayuda() {
        System.out.println("""
                TransformerDS | UTP | Java
                Uso: java -jar transformer-ds.jar COMANDO [--opcion valor]

                demo [--ds referencia|alumno] [--epocas 14] [--salida resultados]
                entrenar [--datos data/massive-es] [--base modelo/base.tds] [--salida resultados]
                         [--epocas 14] [--lote 16] [--tasa 0.0015] [--semilla 42]
                         [--modo simple|multi] [--ds referencia|alumno]
                evaluar [--modelo resultados/modelo.tds] [--datos data/massive-es]
                        [--salida resultados] [--ds referencia|alumno]
                predecir --texto "pon una alarma" [--modelo resultados/modelo.tds]
                menu [--modelo resultados/modelo.tds] [--ds referencia|alumno]
                consola [--modelo resultados/modelo.tds] [--ds referencia|alumno]
                verificar [--solo repo|cola|pila|abb|avl|arreglo|matriz]
                verificar-motor
                preparar-massive --origen es-ES.jsonl [--datos resultados/massive-es]
                preentrenar [--corpus data/massive-es/pretrain.txt] [--base resultados/base.tds]
                             [--epocas 8] [--semilla 2026]
                """);
    }

    private static final class Opciones {
        private final Map<String, String> valores = new HashMap<>();

        Opciones(String[] args, String... permitidas) {
            Set<String> permitidasSet = Set.of(permitidas);
            for (int i = 1; i < args.length; i += 2) {
                String bandera = args[i];
                if (!bandera.startsWith("--") || !permitidasSet.contains(bandera.substring(2))) {
                    throw new IllegalArgumentException("Opción desconocida para " + args[0] + ": " + bandera);
                }
                if (i + 1 == args.length || args[i + 1].startsWith("--")) {
                    throw new IllegalArgumentException("Falta valor para " + bandera);
                }
                if (valores.putIfAbsent(bandera.substring(2), args[i + 1]) != null) {
                    throw new IllegalArgumentException("Opción repetida: " + bandera);
                }
            }
        }

        String valor(String nombre, String defecto) { return valores.getOrDefault(nombre, defecto); }

        String requerida(String nombre) {
            String dato = valores.get(nombre);
            if (dato == null || dato.isBlank()) {
                throw new IllegalArgumentException("Falta --" + nombre);
            }
            return dato;
        }

        Path ruta(String nombre, String defecto) { return Path.of(valor(nombre, defecto)); }
        int entero(String nombre, int defecto) { return Integer.parseInt(valor(nombre, Integer.toString(defecto))); }
        long largo(String nombre, long defecto) { return Long.parseLong(valor(nombre, Long.toString(defecto))); }
        double decimal(String nombre, double defecto) { return Double.parseDouble(valor(nombre, Double.toString(defecto))); }

        Estructuras estructuras() {
            return switch (valor("ds", "referencia")) {
                case "referencia" -> {
                    System.out.println("Estructuras: referencia de Java (demo).");
                    yield new Referencia();
                }
                case "alumno" -> {
                    System.out.println("Estructuras: implementaciones del equipo.");
                    yield new Alumno();
                }
                default -> throw new IllegalArgumentException("--ds admite referencia o alumno.");
            };
        }
    }
}
