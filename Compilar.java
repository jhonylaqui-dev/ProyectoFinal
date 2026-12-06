import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.tools.ToolProvider;

/** Compila y empaqueta desde la raíz del proyecto con un JDK 17 o superior. */
public class Compilar {
    public static void main(String[] args) throws IOException {
        var compilador = ToolProvider.getSystemJavaCompiler();
        if (compilador == null) {
            throw new IllegalStateException("Se necesita un JDK 17 o superior para compilar.");
        }
        Path src = Path.of("src", "main", "java");
        if (!Files.isDirectory(src)) {
            throw new IllegalArgumentException("Abre la carpeta que contiene Compilar.java y src.");
        }
        Files.createDirectories(Path.of("target"));
        Path temporal = Files.createTempDirectory(Path.of("target"), "compilacion-");
        try {
            Path clases = Files.createDirectory(temporal.resolve("clases"));
            List<String> opciones = new ArrayList<>(List.of(
                    "--release", "17", "-encoding", "UTF-8", "-d", clases.toString()));
            try (var archivos = Files.walk(src)) {
                archivos.filter(p -> p.toString().endsWith(".java"))
                        .sorted().forEach(p -> opciones.add(p.toString()));
            }
            int estado = compilador.run(null, System.out, System.err, opciones.toArray(String[]::new));
            if (estado != 0) {
                throw new IllegalStateException("Revisa los errores de compilación mostrados.");
            }
            Path jar = temporal.resolve("transformer-ds.jar");
            var empaquetador = java.util.spi.ToolProvider.findFirst("jar").orElseThrow();
            if (empaquetador.run(System.out, System.err, "--create", "--file", jar.toString(),
                    "--main-class", "utp.transformerds.app.Main", "-C", clases.toString(), ".") != 0) {
                throw new IllegalStateException("No se pudo empaquetar el JAR.");
            }
            Files.move(jar, Path.of("transformer-ds.jar"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Listo. Ejecuta: java -jar transformer-ds.jar demo");
        } finally {
            try (var archivos = Files.walk(temporal)) {
                for (Path p : archivos.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(p);
                }
            }
        }
    }
}
