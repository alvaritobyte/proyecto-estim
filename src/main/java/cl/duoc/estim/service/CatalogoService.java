package cl.duoc.estim.service;

import cl.duoc.estim.model.Juego;
import cl.duoc.estim.model.JuegoEdicionEspecial;
import cl.duoc.estim.model.JuegoEstandar;
import java.util.List;

public class CatalogoService {

    public List<Juego> obtenerCatalogo() {
        return List.of(
                new JuegoEstandar(
                        "EST-001",
                        "DOOM (1993)",
                        "Shooter / Clásico",
                        0,
                        "El clásico de id Software que definió los FPS. ¡Haz clic en 'Jugar DOOM ahora!' para jugarlo directamente aquí!",
                        "doom.png",
                        "doom.mp4",
                        true
                ),
                new JuegoEdicionEspecial(
                        "EST-002",
                        "Cyberpunk 2077",
                        "RPG / Mundo Abierto",
                        29990,
                        "Explora Night City, una megalópolis obsesionada con el poder, el glamour y las modificaciones corporales.",
                        "cyberpunk.png",
                        "cyberpunk.mp4",
                        false,
                        "Phantom Liberty DLC"
                ),
                new JuegoEstandar(
                        "EST-003",
                        "Hollow Knight",
                        "Metroidvania / Indie",
                        7500,
                        "Forja tu propio camino en Hallownest, un vasto reino en ruinas de insectos y héroes.",
                        "hollow.png",
                        "Hollow.mp4",
                        false
                ),
                new JuegoEdicionEspecial(
                        "EST-004",
                        "Dragon Ball FightersZ",
                        "Videojuego de pelea / Accion",
                        49990,
                        "Dragon Ball FighterZ es un videojuego de lucha 2.5D por equipos 3 contra 3 desarrollado por Arc System Works y publicado por Bandai Namco, lanzado originalmente en enero de 2018.",
                        "dbzf.png",
                        "dbzf.mp4",
                        false,
                        "FighterZ Pass + Soundtrack"
                ),
                new JuegoEdicionEspecial(
                        "EST-005",
                        "Persona 3 Reload",
                        "Videojuego de rol, estrategia, Videojuego de aventura",
                        59990,
                        "Persona 3 Reload es un videojuego de rol japonés (JRPG) y simulación social desarrollado por Atlus y P-Studio, y publicado por Sega.",
                        "p3r.png",
                        "p3r.mp4",
                        false,
                        "Digital Premium Artbook & OST"
                ),
                new JuegoEstandar(
                        "EST-006",
                        "Dead Space",
                        "survival horror y third-person shooter",
                        39990,
                        "Dead Space es un videojuego de survival horror y disparos en tercera persona de ciencia ficción, protagonizado por el ingeniero Isaac Clarke a bordo de la nave extractora USG Ishimura, donde enfrenta a criaturas mutantes llamadas necromorfos mientras busca a su pareja, Nicole.",
                        "dead.png",
                        "dead.mp4",
                        false
                ),
                new JuegoEstandar(
                        "EST-007",
                        "Mortal Kombat X",
                        "acción y artes marciales, Videojuego de Peleas",
                        29990,
                        "Mortal Kombat X es un videojuego de lucha en 2.5D lanzado en 2015, reconocido por su combate rápido, su alto nivel de violencia gráfica (con los clásicos Fatalities) y un sistema en el que cada personaje posee tres variaciones de pelea distintas.",
                        "mkx.png",
                        "mkx.mp4",
                        false
                ),
                new JuegoEdicionEspecial(
                        "EST-008",
                        "Resident Evil Requiem",
                        "survival horror, acción y aventura",
                        59990,
                        "Regresa a Raccoon City alternando entre el survival horror pausado de Grace Ashcroft y la acción directa de Leon S. Kennedy, con la posibilidad de cambiar libremente entre primera y tercera persona.",
                        "reR.png",
                        "reR.mp4",
                        false,
                        "Deluxe Survival Pack"
                ),
                new JuegoEstandar(
                        "EST-009",
                        "Assasins Creed Unity",
                        "Videojuego de sigilo, Videojuego de acción y aventura",
                        19990,
                        "Assassin's Creed Unity es un videojuego de acción, aventura y sigilo en mundo abierto desarrollado por Ubisoft Montreal y lanzado en noviembre de 2014.",
                        "Assasins.png",
                        "Assasins.mp4",
                        false
                ),
                new JuegoEstandar(
                        "EST-010",
                        "Red Dead Redemption 2",
                        "Acción / Aventura",
                        39990,
                        "La historia de Arthur Morgan y la banda de Van der Linde huyendo por el corazón de América en 1899.",
                        "rdr2.png",
                        "rdr2.mp4",
                        false
                ),
                new JuegoEstandar(
                        "EST-011",
                        "Devil May Cry 5",
                        "Acción / Aventura,Hack and slash",
                        29990,
                        "La historia sigue a los cazademonios Nero y Dante, quienes son contratados por un misterioso hombre llamado V para detener al rey demonio Urizen y al árbol demoníaco Qliphoth en Red Grave City",
                        "dmc5.png",
                        "dmc5.mp4",
                        false
                )
        );
    }
}