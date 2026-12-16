package cl.duoc.estim.controller;

import cl.duoc.estim.model.Juego;
import cl.duoc.estim.repository.ConexionDB;
import cl.duoc.estim.repository.JuegoRepository;
import cl.duoc.estim.service.CatalogoService;
import cl.duoc.estim.service.DoomService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class TiendaController {

    @FXML private TextField txtBuscar;
    @FXML private ListView<Juego> listaJuegos;
    @FXML private Label lblTituloJuego;
    @FXML private Label lblGenero;
    @FXML private Label lblDescripcion;
    @FXML private Label lblPrecio;
    @FXML private Label lblSinVideo;
    @FXML private Label lblNombreUsuario;
    @FXML private Label lblEstado;
    @FXML private Label lblNivel;
    @FXML private Label lblJuegosRegistrados;
    @FXML private Label lblAmigosConectados;

    @FXML private MediaView mediaVideo;
    @FXML private ImageView imgPortada;
    @FXML private ImageView imgProfile;
    @FXML private ImageView imgIconoJuegos;
    @FXML private ImageView imgIconoAmigos;

    @FXML private Button btnComprar;
    @FXML private Button btnJugarDoom;
    @FXML private Button btnPlayPause;
    @FXML private Button btnMute;
    @FXML private Button btnReembolso;
    @FXML private Button btnSubirImagen;
    @FXML private Button btnEditarNombre;

    @FXML private TableView<Juego> tablaBiblioteca;
    @FXML private TableColumn<Juego, String> colTitulo;
    @FXML private TableColumn<Juego, String> colGenero;
    @FXML private TableColumn<Juego, String> colPrecio;
    @FXML private TableColumn<Juego, String> colFecha;

    private final CatalogoService catalogoService = new CatalogoService();
    private final JuegoRepository juegoRepository = new JuegoRepository();
    private final DoomService doomService = new DoomService();

    private ObservableList<Juego> catalogoObservable;
    private ObservableList<Juego> bibliotecaObservable;
    private MediaPlayer mediaPlayerActual;

    @FXML
    public void initialize() {
        // 1. Inicializa SQLite
        ConexionDB.inicializarTabla();

        // 2. Carga las imágenes y datos del Perfil de Usuario de forma segura
        cargarImagenSegura(imgProfile, "/cl/duoc/estim/img/steam_pfp.png");
        cargarImagenSegura(imgIconoJuegos, "/cl/duoc/estim/img/mando_steam.png");
        cargarImagenSegura(imgIconoAmigos, "/cl/duoc/estim/img/amigos_steam.png");

        String[] perfilGuardado = ConexionDB.cargarPerfil();
        if (perfilGuardado != null) {
            if (perfilGuardado[0] != null && !perfilGuardado[0].isBlank()) {
                lblNombreUsuario.setText(perfilGuardado[0]);
            }
            if (perfilGuardado[1] != null && !perfilGuardado[1].isBlank()) {
                File archivoFoto = new File(perfilGuardado[1]);
                if (archivoFoto.exists()) {
                    imgProfile.setImage(new Image(archivoFoto.toURI().toString()));
                }
            }
        }

        // 3. Carga catálogo y filtro del buscador
        catalogoObservable = FXCollections.observableArrayList(catalogoService.obtenerCatalogo());
        FilteredList<Juego> listaFiltrada = new FilteredList<>(catalogoObservable, j -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> {
            String filtro = (nuevoTexto == null) ? "" : nuevoTexto.toLowerCase().trim();
            listaFiltrada.setPredicate(juego ->
                    filtro.isEmpty() ||
                            juego.getTitulo().toLowerCase().contains(filtro) ||
                            juego.getGenero().toLowerCase().contains(filtro)
            );
        });

        listaJuegos.setItems(listaFiltrada);

        // 4. Listener al seleccionar un juego de la lista
        listaJuegos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                mostrarDetalleJuego(seleccionado);
            }
        });

        // 5. Configura columnas de la Tabla Biblioteca
        colTitulo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitulo()));
        colGenero.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGenero()));
        colPrecio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrecioFormateado()));
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFechaCompra()));

        bibliotecaObservable = FXCollections.observableArrayList();
        tablaBiblioteca.setItems(bibliotecaObservable);
        refrescarBiblioteca();

        // Selecciona el primer juego (DOOM) por defecto
        if (!catalogoObservable.isEmpty()) {
            listaJuegos.getSelectionModel().selectFirst();
        }
    }

    private void cargarImagenSegura(ImageView destino, String ruta) {
        if (destino == null) return;
        URL url = getClass().getResource(ruta);
        if (url != null) {
            destino.setImage(new Image(url.toExternalForm()));
        }
    }

    private void mostrarDetalleJuego(Juego juego) {
        lblTituloJuego.setText(juego.getTitulo());
        lblGenero.setText(juego.getGenero());
        lblDescripcion.setText(juego.getDescripcion());
        lblPrecio.setText(juego.getPrecioFormateado());

        // Cargar Portada de forma segura
        URL imgUrl = getClass().getResource("/cl/duoc/estim/img/" + juego.getArchivoImagen());
        if (imgUrl != null) {
            imgPortada.setImage(new Image(imgUrl.toExternalForm()));
        } else {
            imgPortada.setImage(null);
        }

        // Detener video anterior antes de cargar el nuevo
        detenerVideoActual();

        try (InputStream videoStream = getClass().getResourceAsStream("/cl/duoc/estim/video/" + juego.getArchivoVideo())) {
            if (videoStream != null) {
                lblSinVideo.setVisible(false);

                Path tempDir = Paths.get(System.getProperty("user.home"), ".estim_data", "videos");
                Files.createDirectories(tempDir);
                Path videoTemp = tempDir.resolve(juego.getArchivoVideo());

                if (!Files.exists(videoTemp) || Files.size(videoTemp) == 0) {
                    Files.copy(videoStream, videoTemp, StandardCopyOption.REPLACE_EXISTING);
                }

                Media media = new Media(videoTemp.toUri().toString());
                mediaPlayerActual = new MediaPlayer(media);
                mediaPlayerActual.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayerActual.setAutoPlay(true);
                mediaVideo.setMediaPlayer(mediaPlayerActual);
            } else {
                lblSinVideo.setText("Tráiler no disponible (" + juego.getArchivoVideo() + ")");
                lblSinVideo.setVisible(true);
            }
        } catch (Exception e) {
            lblSinVideo.setText("Error al cargar tráiler: " + e.getMessage());
            lblSinVideo.setVisible(true);
        }

        // Actualiza el botón según si ya está en SQLite o no
        actualizarEstadoBotonCompra(juego);
    }

    private void actualizarEstadoBotonCompra(Juego juego) {
        if (juego == null) return;

        boolean yaLoTiene = bibliotecaObservable.stream()
                .anyMatch(j -> j.getTitulo().equalsIgnoreCase(juego.getTitulo()));

        if (yaLoTiene) {
            btnComprar.setText("✔ Ya está en tu Biblioteca");
            btnComprar.setDisable(true);
            btnComprar.setStyle("-fx-background-color: #2a475e; -fx-text-fill: #8f98a0; -fx-font-weight: bold; -fx-padding: 10 20; -fx-opacity: 1.0;");
        } else {
            btnComprar.setText("Agregar a Biblioteca");
            btnComprar.setDisable(false);
            btnComprar.setStyle("-fx-background-color: #75b022; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-cursor: hand;");
        }
    }

    private boolean tieneDoomEnBiblioteca() {
        return bibliotecaObservable.stream()
                .anyMatch(j -> j.getTitulo() != null && j.getTitulo().toLowerCase().contains("doom"));
    }

    private void actualizarEstadoBotonDoom() {
        if (btnJugarDoom == null) return;

        if (tieneDoomEnBiblioteca()) {
            btnJugarDoom.setDisable(false);
            btnJugarDoom.setText("🔥 JUGAR DOOM AHORA!");
            btnJugarDoom.setStyle("-fx-background-color: #a4d007; -fx-text-fill: #171a21; -fx-font-weight: bold; -fx-padding: 8 16; -fx-cursor: hand;");
        } else {
            btnJugarDoom.setDisable(true);
            btnJugarDoom.setText("🔒 Agrega DOOM a tu Biblioteca");
            btnJugarDoom.setStyle("-fx-background-color: #2a475e; -fx-text-fill: #8f98a0; -fx-font-weight: bold; -fx-padding: 8 16; -fx-opacity: 0.85;");
        }
    }

    private void detenerVideoActual() {
        if (mediaPlayerActual != null) {
            mediaPlayerActual.stop();
            mediaPlayerActual.dispose();
            mediaPlayerActual = null;
            mediaVideo.setMediaPlayer(null);
        }
    }

    @FXML
    private void onComprarClick() {
        Juego seleccionado = listaJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        boolean guardado = juegoRepository.guardarEnBiblioteca(seleccionado);
        if (guardado) {
            refrescarBiblioteca();
            actualizarEstadoBotonCompra(seleccionado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Compra exitosa",
                    "¡" + seleccionado.getTitulo() + " se agregó a tu Biblioteca!");
        } else {
            actualizarEstadoBotonCompra(seleccionado);
            mostrarAlerta(Alert.AlertType.WARNING, "Ya en tu biblioteca",
                    "Ya tienes " + seleccionado.getTitulo() + " en tu Biblioteca.");
        }
    }

    @FXML
    private void onReembolsarJuego() {
        Juego seleccionado = tablaBiblioteca.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un juego",
                    "Haz clic sobre un juego comprado previamente para reembolsar.");
            return;
        }
        juegoRepository.eliminarDeBiblioteca(seleccionado);
        refrescarBiblioteca();
        actualizarEstadoBotonCompra(listaJuegos.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onJugarDoomClick() {
        if (!tieneDoomEnBiblioteca()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Juego no disponible",
                    "Debes tener DOOM (1993) en tu Biblioteca para poder jugarlo.");
            actualizarEstadoBotonDoom();
            return;
        }

        if (mediaPlayerActual != null) {
            mediaPlayerActual.pause();
        }
        doomService.abrirDoom();
    }

    @FXML
    private void onPlayPauseVideo() {
        if (mediaPlayerActual == null) return;
        if (mediaPlayerActual.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayerActual.pause();
        } else {
            mediaPlayerActual.play();
        }
    }

    @FXML
    private void onMuteVideo() {
        if (mediaPlayerActual != null) {
            mediaPlayerActual.setMute(!mediaPlayerActual.isMute());
        }
    }

    private void refrescarBiblioteca() {
        bibliotecaObservable.setAll(juegoRepository.listarBiblioteca());
        actualizarEstadoBotonDoom();
        if (lblJuegosRegistrados != null) {
            lblJuegosRegistrados.setText("Juegos Registrados: " + bibliotecaObservable.size());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void subirFotoDePerfil() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar foto de perfil");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Imágenes",
                        "*.png", "*.jpg", "*.jpeg"
                )
        );

        File selectedFile = fileChooser.showOpenDialog(
                btnSubirImagen.getScene().getWindow()
        );

        if (selectedFile != null) {
            try {
                Path carpetaDatos = Paths.get(System.getProperty("user.home"), ".estim_data");
                Files.createDirectories(carpetaDatos);
                Path destinoFoto = carpetaDatos.resolve("avatar_usuario_" + selectedFile.getName());
                Files.copy(selectedFile.toPath(), destinoFoto, StandardCopyOption.REPLACE_EXISTING);

                imgProfile.setImage(new Image(destinoFoto.toUri().toString()));
                ConexionDB.guardarPerfil(lblNombreUsuario.getText(), destinoFoto.toAbsolutePath().toString());
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar foto", e.getMessage());
            }
        }
    }

    @FXML
    private void onEditarNombreClick() {
        TextInputDialog dialog = new TextInputDialog(lblNombreUsuario.getText());
        dialog.setTitle("Editar Nombre de Usuario");
        dialog.setHeaderText("Personaliza tu perfil en Estim");
        dialog.setContentText("Nuevo nombre:");

        dialog.showAndWait().ifPresent(nuevoNombre -> {
            String limpio = nuevoNombre.trim();
            if (!limpio.isEmpty()) {
                lblNombreUsuario.setText(limpio);
                ConexionDB.guardarPerfil(limpio, null);
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Nombre inválido",
                        "El nombre de usuario no puede estar vacío.");
            }
        });
    }
}