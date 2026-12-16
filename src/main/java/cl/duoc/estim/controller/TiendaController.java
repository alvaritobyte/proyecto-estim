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
import java.net.URL;

public class TiendaController {
    /**
     * Controlador principal de la vista de tienda y biblioteca en JavaFX.
     * Gestione la interaccion de la interfaz FXML
     */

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
    @FXML private Button btnEliminarBiblioteca;
    @FXML private Button btnReembolso;
    @FXML private Button btnSubirImagen;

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

        // 2. Carga las imágenes del Perfil de Usuario de forma segura
        cargarImagenSegura(imgProfile, "/cl/duoc/estim/img/steam_pfp.png");
        cargarImagenSegura(imgIconoJuegos, "/cl/duoc/estim/img/mando_steam.png");
        cargarImagenSegura(imgIconoAmigos, "/cl/duoc/estim/img/amigos_steam.png");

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

        URL videoUrl = getClass().getResource("/cl/duoc/estim/video/" + juego.getArchivoVideo());
        if (videoUrl != null) {
            lblSinVideo.setVisible(false);
            Media media = new Media(videoUrl.toExternalForm());
            mediaPlayerActual = new MediaPlayer(media);
            mediaPlayerActual.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayerActual.setAutoPlay(true);
            mediaVideo.setMediaPlayer(mediaPlayerActual);
        } else {
            lblSinVideo.setText("Tráiler no disponible (" + juego.getArchivoVideo() + ")");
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
    private void onEliminarDeBiblioteca() {
        Juego seleccionado = tablaBiblioteca.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un juego",
                    "Haz clic sobre un juego de tu biblioteca para quitarlo.");
            return;
        }
        juegoRepository.eliminarDeBiblioteca(seleccionado.getTitulo());
        refrescarBiblioteca();
        actualizarEstadoBotonCompra(listaJuegos.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onReembolsarJuego() {
        Juego seleccionado = tablaBiblioteca.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un juego",
                    "Haz clic sobre un juego comprado previamente para reembolsar.");
            return;
        }
        juegoRepository.eliminarDeBiblioteca(seleccionado.getTitulo());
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
            Image image = new Image(selectedFile.toURI().toString());
            imgProfile.setImage(image);
        }
    }
}