package cl.duoc.estim.service;
//Servicios (CatalogoService, DoomService): Tienen la lógica de negocio pesada (armar la lista de juegos, extraer DOSBox y lanzar el .exe).
import cl.duoc.estim.model.Juego;
import java.util.List;

public class CatalogoService {

    // Servicio encargado de gestionar y proveer el listado principal de videojuegos del catalogo
    public List<Juego> obtenerCatalogo() {
        return List.of(
                new Juego(
                        "DOOM (1993)",
                        "Shooter / Clásico",
                        0,
                        "El clásico de id Software que definió los FPS. ¡Haz clic en 'Jugar DOOM ahora!' para jugarlo directamente aquí!",
                        "doom.png",
                        "doom.mp4",
                        true
                ),
                new Juego(
                        "Cyberpunk 2077",
                        "RPG / Mundo Abierto",
                        29990,
                        "Explora Night City, una megalópolis obsesionada con el poder, el glamour y las modificaciones corporales.",
                        "cyberpunk.png",
                        "cyberpunk.mp4",
                        false
                ),
                new Juego(
                        "Hollow Knight",
                        "Metroidvania / Indie",
                        7500,
                        "Forja tu propio camino en Hallownest, un vasto reino en ruinas de insectos y héroes.",
                        "hollow.png",
                        "hollow.mp4",
                        false
                ),
                new Juego(
                        "Red Dead Redemption 2",
                        "Acción / Aventura",
                        39990,
                        "La historia de Arthur Morgan y la banda de Van der Linde huyendo por el corazón de América en 1899.",
                        "rdr2.png",
                        "rdr2.mp4",
                        false
                )

        );

    }
}