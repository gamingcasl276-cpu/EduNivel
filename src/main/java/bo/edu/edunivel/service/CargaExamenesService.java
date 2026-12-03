
package bo.edu.edunivel.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bo.edu.edunivel.model.Examen;
import bo.edu.edunivel.model.OpcionPregunta;
import bo.edu.edunivel.model.Pregunta;
import bo.edu.edunivel.repository.ExamenRepository;
import bo.edu.edunivel.repository.OpcionPreguntaRepository;
import bo.edu.edunivel.repository.PreguntaRepository;
import bo.edu.edunivel.repository.RespuestaExamenRepository;

@Service
public class CargaExamenesService {

    private final ExamenRepository examenRepository;
    private final PreguntaRepository preguntaRepository;
    private final OpcionPreguntaRepository opcionRepository;
    private final RespuestaExamenRepository respuestaRepository;

    public CargaExamenesService(
            ExamenRepository examenRepository,
            PreguntaRepository preguntaRepository,
            OpcionPreguntaRepository opcionRepository,
            RespuestaExamenRepository respuestaRepository) {

        this.examenRepository = examenRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRepository = opcionRepository;
        this.respuestaRepository = respuestaRepository;
    }

    @Transactional
    public void cargarExamenes() {

        String curso = "6to de secundaria";
        String gestion = "2026";

        Examen matematicas = buscarExamen(
                "Matemáticas", curso, gestion);

        Examen comprension = buscarExamen(
                "Comprensión lectora", curso, gestion);

        Examen logica = buscarExamen(
                "Razonamiento lógico", curso, gestion);

        Examen lenguaje = buscarExamen(
                "Lenguaje", curso, gestion);

        configurarExamen(
                matematicas,
                "Examen diagnóstico de Matemática",
                60);

        configurarExamen(
                comprension,
                "Examen de Comprensión lectora",
                45);

        configurarExamen(
                logica,
                "Examen de Lógica y razonamiento",
                45);

        configurarExamen(
                lenguaje,
                "Examen diagnóstico de Lenguaje",
                45);

        cargarMatematicas(matematicas);
        cargarComprension(comprension);
        cargarLogica(logica);
        cargarLenguaje(lenguaje);

        System.out.println("----------------------------------------");
        System.out.println("EDUNIVEL - CARGA DE EXAMENES");
        System.out.println("Curso: " + curso);
        System.out.println("Gestion: " + gestion);
        System.out.println("Matematicas: "
                + preguntaRepository.countByExamen(matematicas));
        System.out.println("Comprension lectora: "
                + preguntaRepository.countByExamen(comprension));
        System.out.println("Razonamiento logico: "
                + preguntaRepository.countByExamen(logica));
        System.out.println("Lenguaje: "
                + preguntaRepository.countByExamen(lenguaje));
        System.out.println("----------------------------------------");
    }

    private Examen buscarExamen(
            String area,
            String curso,
            String gestion) {

        return examenRepository
                .findByAreaIgnoreCaseAndCursoIgnoreCaseAndGestion(
                        area, curso, gestion)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el examen de " + area));
    }

    private void configurarExamen(
            Examen examen,
            String titulo,
            int duracion) {

        examen.setTitulo(titulo);
        examen.setDuracionMinutos(duracion);
        examen.setPuntajeTotal(new BigDecimal("100"));

        examenRepository.save(examen);
    }

    private boolean existeOrden(
            Examen examen,
            int orden) {

        return preguntaRepository
                .findByExamenOrderByOrdenAsc(examen)
                .stream()
                .anyMatch(p -> p.getOrden() != null
                        && p.getOrden() == orden);
    }

    // =====================================================
    // MATEMATICAS
    // 1 pregunta historica de 5 puntos.
    // 11 preguntas nuevas: 95 puntos.
    // TOTAL: 100 puntos.
    // =====================================================

    private void cargarMatematicas(Examen examen) {

        List<Pregunta> actuales =
                preguntaRepository.findByExamenOrderByOrdenAsc(examen);

        if (actuales.size() >= 12) {
            System.out.println("Matematicas: banco ya completo.");
            return;
        }

        if (actuales.isEmpty()) {
            System.out.println(
                    "Matematicas: no se encontro la pregunta historica. "
                    + "Se cancela la carga por seguridad.");
            throw new IllegalStateException(
                    "Falta la pregunta historica de Matematicas.");
        }

        // Se conserva la pregunta historica de 5 puntos.
        String[] ejercicios = {

            "Resuelve la ecuacion: "
            + "5x - 3(2x - 4) = 2(x + 1) - 7.",

            "Simplifica la expresion algebraica: "
            + "x/(x^2 + 5x + 6) + 15/(x^2 + 9x + 14) "
            + "- 12/(x^2 + 10x + 21). "
            + "Indica las restricciones del dominio.",

            "Resuelve la ecuacion logaritmica: "
            + "ln(6) - ln(5 - x) = ln(x + 2). "
            + "Comprueba las restricciones del dominio.",

            "Racionaliza y simplifica: "
            + "5 / (raiz(x^2 + 7) + raiz(x^2 + 2)).",

            "Resuelve la ecuacion radical: "
            + "raiz(2x + 9) = x + 3. "
            + "Comprueba las soluciones obtenidas.",

            "Resuelve la ecuacion cuadratica: "
            + "2x^2 - 7x - 15 = 0. "
            + "Utiliza factorizacion o formula general.",

            "Resuelve el sistema de ecuaciones: "
            + "2x + 3y = 17; 3x - 2y = 6. "
            + "Muestra el procedimiento.",

            "Resuelve la ecuacion: "
            + "log base 2 de (x - 1) "
            + "+ log base 2 de (x + 1) = 3. "
            + "Determina el dominio y verifica el resultado.",

            "Una funcion esta definida por "
            + "f(x) = 2x^2 - 8x + 5. "
            + "Determina el vertice, el eje de simetria "
            + "y el valor minimo de la funcion.",

            "En una urna hay 5 bolas rojas, 4 azules "
            + "y 3 verdes. Se extraen dos bolas sin reemplazo. "
            + "Calcula la probabilidad de obtener dos bolas "
            + "del mismo color y expresa el resultado como fraccion.",

            "Una empresa produce articulos cuyo costo "
            + "esta dado por C(x) = 2x^2 - 40x + 500. "
            + "Determina la cantidad de articulos que minimiza "
            + "el costo y calcula dicho costo minimo."
        };

        BigDecimal[] puntajes = {
            new BigDecimal("8"),
            new BigDecimal("8"),
            new BigDecimal("8"),
            new BigDecimal("8"),
            new BigDecimal("8"),
            new BigDecimal("9"),
            new BigDecimal("9"),
            new BigDecimal("9"),
            new BigDecimal("9"),
            new BigDecimal("9"),
            new BigDecimal("10")
        };

        for (int i = 0; i < ejercicios.length; i++) {

            int orden = i + 2;

            if (existeOrden(examen, orden)) {
                continue;
            }

            guardarDesarrollo(
                    examen,
                    ejercicios[i],
                    puntajes[i],
                    orden);
        }

        System.out.println("Matematicas: preguntas faltantes agregadas.");
    }

    // =====================================================
    // COMPRENSION LECTORA
    // Se conservan las cuatro preguntas existentes.
    // =====================================================

    private void cargarComprension(Examen examen) {

        if (preguntaRepository.countByExamen(examen) > 0) {
            System.out.println(
                    "Comprension lectora: preguntas existentes conservadas.");
            return;
        }

        guardarOpcionMultiple(
            examen,
            "Lee el texto sobre los espacios verdes urbanos. "
            + "¿Cuál es la idea principal del texto?",
            List.of(
                "Los edificios abandonados deberían convertirse en parques.",
                "Los espacios verdes urbanos tienen beneficios, "
                + "pero requieren mantenimiento y acceso equitativo.",
                "Las ciudades deberían eliminar todos sus estacionamientos.",
                "La biodiversidad solo puede existir en grandes parques."
            ),
            1, 25, 1
        );

        guardarOpcionMultiple(
            examen,
            "Según el texto, ¿cuál de estos NO es mencionado "
            + "como beneficio de los espacios verdes?",
            List.of(
                "Reducir la temperatura.",
                "Favorecer la biodiversidad.",
                "Ofrecer lugares de descanso.",
                "Aumentar el valor de todas las viviendas "
                + "de la ciudad por igual."
            ),
            3, 25, 2
        );

        guardarOpcionMultiple(
            examen,
            "¿Qué problema adicional señalan algunos especialistas "
            + "además del mantenimiento y el acceso?",
            List.of(
                "Que los parques ocupan demasiado espacio.",
                "Que las ciudades tienen demasiada biodiversidad.",
                "Que una mala planificación puede provocar "
                + "gentrificación verde y desplazar a familias "
                + "de menores recursos.",
                "Que los habitantes prefieren los estacionamientos."
            ),
            2, 25, 3
        );

        guardarOpcionMultiple(
            examen,
            "Si una ciudad construyera muchos parques solo en los "
            + "barrios más ricos, sin mantenerlos y sin considerar "
            + "el impacto en los precios de las viviendas, "
            + "¿qué conclusión sería más coherente con el texto?",
            List.of(
                "La ciudad habría solucionado completamente el problema.",
                "Los parques serían beneficiosos aunque nadie pudiera utilizarlos.",
                "La medida cumpliría parcialmente los beneficios, "
                + "pero fallaría en equidad, sostenibilidad y "
                + "podría generar desplazamiento de población.",
                "Los parques aumentarían automáticamente "
                + "la biodiversidad en toda la ciudad."
            ),
            2, 25, 4
        );

        System.out.println("Comprension lectora: 4 preguntas cargadas.");
    }

    // =====================================================
    // RAZONAMIENTO LOGICO
    // Conserva todas las preguntas con respuestas.
    // Elimina unicamente preguntas sin respuestas.
    // Pregunta historica conocida: 20 puntos.
    // 14 nuevas preguntas: 80 puntos.
    // TOTAL: 100 puntos.
    // =====================================================

    private void cargarLogica(Examen examen) {

        List<Pregunta> actuales =
                preguntaRepository.findByExamenOrderByOrdenAsc(examen);
                    // Si el banco ya tiene sus 15 preguntas,
    // no modificar ni eliminar registros históricos.
    if (actuales.size() >= 15) {
        System.out.println(
                "Logica: banco completo. "
                + "Se conservan todas las preguntas e historiales.");
        return;
    }

        // Primero se eliminan unicamente preguntas sin historial.
        for (Pregunta pregunta : actuales) {

            long respuestas =
             respuestaRepository.countByPreguntaId(pregunta.getId());

            if (respuestas == 0) {

                List<OpcionPregunta> opciones =
                 opcionRepository.findByPreguntaOrderByOrdenAsc(
                    pregunta);

                    if (!opciones.isEmpty()) {
                        opcionRepository.deleteAll(opciones);
                          opcionRepository.flush();
                        }

                       preguntaRepository.delete(pregunta);
                        preguntaRepository.flush();
                }
        }

        List<Pregunta> conservadas =
                preguntaRepository.findByExamenOrderByOrdenAsc(examen);

        if (conservadas.size() >= 15) {
            System.out.println("Logica: banco ya completo.");
            return;
        }

        // Comprobacion de la pregunta historica.
        if (conservadas.size() != 1
                || conservadas.get(0).getPuntaje()
                .compareTo(new BigDecimal("20")) != 0) {

            throw new IllegalStateException(
                    "El banco de Logica tiene un historial diferente "
                    + "al esperado. Se cancela la carga para proteger "
                    + "las calificaciones.");
        }

        guardarOpcionMultiple(
            examen,
            "Una sucesion comienza asi: 3, 8, 18, 38, 78. "
            + "¿Cual es el siguiente termino?",
            List.of("118", "148", "158", "168"),
            2, 6, 2
        );

        guardarOpcionMultiple(
            examen,
            "Dos numeros reales tienen suma 12 y producto 27. "
            + "¿Cuanto vale la suma de sus cuadrados?",
            List.of("72", "81", "90", "108"),
            2, 6, 3
        );

        guardarOpcionMultiple(
            examen,
            "Algunos estudiantes son investigadores. "
            + "Todos los investigadores son analiticos. "
            + "¿Que conclusion se deduce necesariamente?",
            List.of(
                "Todos los estudiantes son analiticos.",
                "Algunos estudiantes son analiticos.",
                "Ningun estudiante es analitico.",
                "Todos los analiticos son investigadores."
            ),
            1, 6, 4
        );

        guardarOpcionMultiple(
            examen,
            "Una madre tiene el triple de la edad de su hija. "
            + "Dentro de 12 años tendra exactamente el doble. "
            + "¿Que edad tiene actualmente la hija?",
            List.of("8 años", "12 años", "14 años", "18 años"),
            1, 6, 5
        );

        guardarOpcionMultiple(
            examen,
            "¿Cuantos ordenamientos diferentes pueden formarse "
            + "con las cinco letras distintas de la palabra NIVEL?",
            List.of("25", "60", "100", "120"),
            3, 6, 6
        );

        guardarOpcionMultiple(
            examen,
            "Una bolsa contiene 5 bolas rojas, 4 azules y 3 verdes. "
            + "Se extraen dos bolas sin reemplazo. "
            + "¿Cual es la probabilidad de que ambas sean azules?",
            List.of("1/6", "1/11", "2/11", "1/3"),
            1, 6, 7
        );

        guardarOpcionMultiple(
            examen,
            "Se sabe que P es mayor que Q, Q es mayor que R "
            + "y R es mayor que S. ¿Cual afirmacion es necesariamente cierta?",
            List.of(
                "P es mayor que S.",
                "S es mayor que P.",
                "Q es menor que S.",
                "R es mayor que P."
            ),
            0, 6, 8
        );

        guardarOpcionMultiple(
            examen,
            "Una proposicion condicional 'Si P, entonces Q' "
            + "es falsa unicamente cuando:",
            List.of(
                "P es falsa y Q es verdadera.",
                "P y Q son falsas.",
                "P es verdadera y Q es falsa.",
                "P y Q son verdaderas."
            ),
            2, 6, 9
        );

        guardarOpcionMultiple(
            examen,
            "Un cubo grande se divide en 27 cubitos iguales "
            + "y se pintan todas sus caras exteriores. "
            + "¿Cuantos cubitos tienen exactamente dos caras pintadas?",
            List.of("8", "12", "16", "20"),
            1, 6, 10
        );

        guardarOpcionMultiple(
            examen,
            "Seis maquinas producen 600 piezas en 5 horas, "
            + "trabajando al mismo ritmo. "
            + "¿Cuantas piezas producen cuatro maquinas en 8 horas?",
            List.of("480", "600", "640", "720"),
            2, 6, 11
        );

        guardarOpcionMultiple(
            examen,
            "Ningun mamifero es de sangre fria. "
            + "Algunos animales acuaticos son mamiferos. "
            + "¿Que conclusion se deduce?",
            List.of(
                "Todos los animales acuaticos son mamiferos.",
                "Algunos animales acuaticos no son de sangre fria.",
                "Todos los animales de sangre fria son acuaticos.",
                "Ningun animal acuatico es mamifero."
            ),
            1, 6, 12
        );

        guardarOpcionMultiple(
            examen,
            "Un numero de dos cifras tiene digitos cuya suma es 11. "
            + "Al invertir sus cifras, el numero disminuye en 27. "
            + "¿Cual es el numero original?",
            List.of("65", "74", "83", "92"),
            1, 5, 13
        );

        guardarOpcionMultiple(
            examen,
            "Se lanzan dos dados equilibrados. "
            + "Sabiendo que la suma obtenida es mayor que 8, "
            + "¿cual es la probabilidad de que ambos resultados sean impares?",
            List.of("1/5", "1/8", "1/9", "1/10"),
            3, 5, 14
        );

        guardarOpcionMultiple(
            examen,
            "Cinco personas D, E, A, B y C deben formar una fila. "
            + "Se sabe que D esta delante de E, E delante de A, "
            + "A delante de B y B delante de C. "
            + "¿Quien ocupa necesariamente el tercer lugar?",
            List.of("D", "E", "A", "B"),
            2, 5, 15
        );

        System.out.println("Logica: banco de preguntas completado.");
    }

    // =====================================================
    // LENGUAJE
    // 15 preguntas originales.
    // Primeras 10: 6 puntos.
    // Ultimas 5: 8 puntos.
    // TOTAL: 100 puntos.
    // =====================================================

    private void cargarLenguaje(Examen examen) {

        if (preguntaRepository.countByExamen(examen) >= 15) {
            System.out.println("Lenguaje: banco ya completo.");
            return;
        }

        guardarOpcionMultiple(
            examen,
            "En el contexto de un ensayo, la palabra "
            + "'contundente' se aproxima mas al significado de:",
            List.of("Confuso", "Convincente", "Debil", "Ambiguo"),
            1, 6, 1
        );

        guardarOpcionMultiple(
            examen,
            "Completa correctamente: "
            + "'El proyecto era viable; ______, no se ejecuto "
            + "debido a la falta de presupuesto.'",
            List.of("Por consiguiente", "Sin embargo", "Asimismo", "Es decir"),
            1, 6, 2
        );

        guardarOpcionMultiple(
            examen,
            "Identifica el sujeto de la oracion: "
            + "'A los investigadores les preocupaban "
            + "los resultados del estudio.'",
            List.of(
                "A los investigadores",
                "Les preocupaban",
                "Los resultados del estudio",
                "El estudio"
            ),
            2, 6, 3
        );

        guardarOpcionMultiple(
            examen,
            "¿Cual de las siguientes oraciones presenta "
            + "un uso correcto del verbo haber?",
            List.of(
                "Hubieron muchas dificultades.",
                "Habian muchas personas en el aula.",
                "Hubo muchas dificultades para completar el trabajo.",
                "Habrán muchas estudiante en el curso."
            ),
            2, 6, 4
        );

        guardarOpcionMultiple(
            examen,
            "En la expresion 'No olvides entregar el informe mañana', "
            + "predomina la funcion del lenguaje:",
            List.of(
                "Referencial",
                "Poetica",
                "Apelativa",
                "Metalinguistica"
            ),
            2, 6, 5
        );

        guardarOpcionMultiple(
            examen,
            "¿En cual oracion se utilizan correctamente "
            + "las tildes diacriticas?",
            List.of(
                "Tu sabes que el vendra.",
                "Tú sabes que él vendrá.",
                "Tú sabes que el vendrá.",
                "Tu sabes que él vendra."
            ),
            1, 6, 6
        );

        guardarOpcionMultiple(
            examen,
            "Un texto presenta una tesis, desarrolla razones "
            + "para defenderla y termina con una conclusion. "
            + "¿Que tipo de texto predomina?",
            List.of(
                "Narrativo",
                "Descriptivo",
                "Argumentativo",
                "Instructivo"
            ),
            2, 6, 7
        );

        guardarOpcionMultiple(
            examen,
            "En la expresion 'Tus ojos son dos luceros', "
            + "se emplea principalmente la figura literaria:",
            List.of(
                "Hipérbole",
                "Metafora",
                "Personificacion",
                "Onomatopeya"
            ),
            1, 6, 8
        );

        guardarOpcionMultiple(
            examen,
            "En la oracion 'El estudiante resolvio rapidamente "
            + "el problema', la palabra 'rapidamente' es:",
            List.of(
                "Adjetivo",
                "Sustantivo",
                "Adverbio",
                "Pronombre"
            ),
            2, 6, 9
        );

        guardarOpcionMultiple(
            examen,
            "Lee las siguientes ideas: "
            + "1. La lectura fortalece el pensamiento critico. "
            + "2. Permite comparar diferentes perspectivas. "
            + "3. Los volcanes submarinos pueden alcanzar "
            + "grandes profundidades. "
            + "¿Cual oracion rompe la unidad tematica?",
            List.of(
                "La primera.",
                "La segunda.",
                "La primera y la segunda.",
                "La tercera."
            ),
            3, 6, 10
        );

        guardarOpcionMultiple(
            examen,
            "En la oracion 'Aunque estaba agotado, termino el trabajo "
            + "porque debia entregarlo', los conectores expresan:",
            List.of(
                "Condicion y consecuencia.",
                "Concesion y causa.",
                "Finalidad y oposicion.",
                "Comparacion y explicacion."
            ),
            1, 8, 11
        );

        guardarOpcionMultiple(
            examen,
            "¿Cual de las siguientes oraciones esta en voz pasiva?",
            List.of(
                "El comite evaluo las propuestas.",
                "Las propuestas fueron evaluadas por el comite.",
                "El comite evaluara las propuestas.",
                "Las propuestas evaluaron al comite."
            ),
            1, 8, 12
        );

        guardarOpcionMultiple(
            examen,
            "Un autor presenta estadisticas sin indicar su fuente "
            + "ni el procedimiento utilizado para obtenerlas. "
            + "¿Que aspecto de su argumentacion resulta mas comprometido?",
            List.of(
                "La extension del texto.",
                "La credibilidad y verificabilidad de la evidencia.",
                "La cantidad de conectores.",
                "La variedad de figuras literarias."
            ),
            1, 8, 13
        );

        guardarOpcionMultiple(
            examen,
            "En un informe de investigacion, el verbo 'corroboro' "
            + "puede sustituirse, sin cambiar sustancialmente "
            + "el sentido, por:",
            List.of(
                "Refuto",
                "Confirmo",
                "Ignoro",
                "Distorsiono"
            ),
            1, 8, 14
        );

        guardarOpcionMultiple(
            examen,
            "En un debate, una persona evita responder los argumentos "
            + "de su oponente y, en cambio, ataca su apariencia "
            + "y su vida personal. ¿Que falacia comete?",
            List.of(
                "Falsa causa",
                "Generalizacion apresurada",
                "Ad hominem",
                "Falso dilema"
            ),
            2, 8, 15
        );

        System.out.println("Lenguaje: banco de preguntas cargado.");
    }

    // =====================================================
    // METODOS GENERALES PARA GUARDAR PREGUNTAS
    // =====================================================

    private void guardarDesarrollo(
            Examen examen,
            String enunciado,
            BigDecimal puntaje,
            int orden) {

        Pregunta pregunta = new Pregunta();

        pregunta.setExamen(examen);
        pregunta.setArea(examen.getArea());
        pregunta.setTipo("DESARROLLO");
        pregunta.setEnunciado(enunciado);
        pregunta.setPuntaje(puntaje);
        pregunta.setOrden(orden);
        pregunta.setRespuestaCorrecta(null);

        preguntaRepository.save(pregunta);
    }

    private void guardarOpcionMultiple(
            Examen examen,
            String enunciado,
            List<String> alternativas,
            int indiceCorrecto,
            int puntaje,
            int orden) {

        if (existeOrden(examen, orden)) {
            return;
        }

        Pregunta pregunta = new Pregunta();

        pregunta.setExamen(examen);
        pregunta.setArea(examen.getArea());
        pregunta.setTipo("OPCION_MULTIPLE");
        pregunta.setEnunciado(enunciado);
        pregunta.setPuntaje(BigDecimal.valueOf(puntaje));
        pregunta.setOrden(orden);
        pregunta.setRespuestaCorrecta(
                alternativas.get(indiceCorrecto));

        pregunta = preguntaRepository.save(pregunta);

        for (int i = 0; i < alternativas.size(); i++) {

            OpcionPregunta opcion = new OpcionPregunta();

            opcion.setPregunta(pregunta);
            opcion.setTextoOpcion(alternativas.get(i));
            opcion.setOrden(i + 1);
            opcion.setEsCorrecta(i == indiceCorrecto);

            opcionRepository.save(opcion);
        }
    }
}
