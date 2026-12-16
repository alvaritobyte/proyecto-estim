package cl.duoc.estim.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

 // Servicio encargado de preparar los recursos y lanzar el ejecutable de DOOM mediante DOSBox
public class DoomService {
    //Define archivo
    private static final List<String> ARCHIVOS_DOSBOX = List.of(
            "DOSBox.exe", //ejecutable
            "SDL.dll",    //libreria
            "SDL_net.dll", //libreria
            "DOOM.EXE",   // juego
            "DOOM1.WAD"   // juego
    );
    //Lanza todo de un hilo paralelo al grafico javafx para que la tienda no se congele
    //mientras se copian archivos o se espera el arranque
    //Verificación previa: Comprueba que los ejecutables y el mapa (DOOM1.WAD) realmente estén
    // empaquetados dentro del proyecto antes de intentar extraerlos.
    public void abrirDoom() {
        new Thread(() -> {
            try {
                if (getClass().getResource("/cl/duoc/estim/doom/DOSBox.exe") == null ||
                        getClass().getResource("/cl/duoc/estim/doom/DOOM.EXE") == null ||
                        getClass().getResource("/cl/duoc/estim/doom/DOOM1.WAD") == null) {
                    mostrarError("Faltan DOSBox.exe, DOOM.EXE o DOOM1.WAD en resources/cl/duoc/estim/doom/");
                    return;
                }
                // Como Windows no puede ejecutar un .exe directamente desde el interior de un archivo .jar comprimido,
                // este bloque crea la carpeta oculta .estim_dosbox_doom en el directorio del usuario (C:\Users\<TuUsuario>\.estim_dosbox_doom).
                //Copia los 5 archivos solo si aún no existen o si pesan 0 bytes, evitando reescribirlos innecesariamente cada vez que juegas.
                Path gameDir = Paths.get(System.getProperty("user.home"), ".estim_dosbox_doom");
                Files.createDirectories(gameDir);

                for (String archivo : ARCHIVOS_DOSBOX) {
                    try (InputStream is = getClass().getResourceAsStream("/cl/duoc/estim/doom/" + archivo)) {
                        if (is != null) {
                            Path destino = gameDir.resolve(archivo);
                            if (!Files.exists(destino) || Files.size(destino) == 0) {
                                Files.copy(is, destino, StandardCopyOption.REPLACE_EXISTING);
                            }
                        }
                    }
                }

                // Genera configuración de pantalla grande y escalado nítido
                Path configFile = gameDir.resolve("dosbox.conf");
                String configContenido = """
                        [sdl]
                        fullscreen=false
                        windowresolution=1280x800
                        output=opengl
                        autolock=true

                        [render]
                        aspect=true
                        scaler=normal3x

                        [cpu]
                        cycles=max
                        """;
                Files.writeString(configFile, configContenido, StandardCharsets.UTF_8);
                //Ejecuta DOSBox.exe pasándole la configuración generada, ocultando la ventana negra de consola (-noconsole) y automatizando los comandos de MS-DOS para montar la carpeta (mount c .), entrar a C:, arrancar DOOM.EXE y cerrar DOSBox automáticamente cuando salgas del juego (exit).
                ProcessBuilder pb = new ProcessBuilder(
                        gameDir.resolve("DOSBox.exe").toString(),
                        "-conf", configFile.toString(),
                        "-noconsole",
                        "-c", "mount c .",
                        "-c", "c:",
                        "-c", "DOOM.EXE",
                        "-c", "exit"
                );
                pb.directory(gameDir.toFile());
                pb.redirectErrorStream(true);

                Process proceso = pb.start();
                //proceso.waitFor(2, TimeUnit.SECONDS): Espera 2 segundos tras lanzar el emulador. Si DOSBox se cierra antes de ese tiempo (por un bloqueo o archivo corrupto), captura el mensaje de error de consola (getInputStream()) y llama a mostrarError(...).
                boolean terminoRapido = proceso.waitFor(2, TimeUnit.SECONDS);
                if (terminoRapido) {
                    String salida = new String(proceso.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    int codigo = proceso.exitValue();
                    mostrarError("DOSBox se cerró inmediatamente (código " + codigo + ").\n\n" + salida);
                }

            } catch (Exception e) {
                e.printStackTrace();
                mostrarError(e.toString());
            }
        }, "hilo-doom").start();
    }
    //Platform.runLater(...): Como los errores se detectan dentro del hilo secundario (hilo-doom), este método devuelve la ejecución al hilo principal de JavaFX para mostrar de forma segura una ventana emergente (Alert) con un cuadro de texto (TextArea) detallando qué falló.
    private void mostrarError(String mensaje) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error al ejecutar DOOM");
            alert.setHeaderText("Detalle del diagnóstico:");
            TextArea area = new TextArea(mensaje);
            area.setEditable(false);
            area.setWrapText(true);
            alert.getDialogPane().setContent(area);
            alert.showAndWait();
        });
    }
}