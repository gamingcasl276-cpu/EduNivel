
package bo.edu.edunivel.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bo.edu.edunivel.model.Estudiante;
import bo.edu.edunivel.model.OrientacionVocacional;
import bo.edu.edunivel.repository.OrientacionVocacionalRepository;

@Service
public class OrientacionVocacionalService {

    private final OrientacionVocacionalRepository repository;

    public OrientacionVocacionalService(
            OrientacionVocacionalRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> obtenerPreguntas() {

        List<Map<String, Object>> preguntas = new ArrayList<>();

        agregar(preguntas, "p1",
                "¿Qué actividad te llama más la atención?",
                "Crear aplicaciones o resolver problemas tecnológicos",
                "Ayudar a personas y cuidar su bienestar",
                "Investigar fenómenos naturales y científicos",
                "Diseñar edificios, espacios o productos",
                "Dirigir negocios y organizar proyectos",
                "Defender derechos o comunicar ideas");

        agregar(preguntas, "p2",
                "¿En qué área consideras que tienes mayor habilidad?",
                "Matemáticas y lógica",
                "Biología y ciencias naturales",
                "Comunicación y escritura",
                "Creatividad y diseño",
                "Organización y liderazgo",
                "Comprensión de las personas");

        agregar(preguntas, "p3",
                "¿Qué problema te gustaría resolver?",
                "Crear soluciones tecnológicas",
                "Mejorar la salud de las personas",
                "Proteger el medio ambiente",
                "Construir espacios funcionales",
                "Mejorar empresas y organizaciones",
                "Resolver conflictos sociales y legales");

        agregar(preguntas, "p4",
                "¿Qué actividad disfrutarías realizar diariamente?",
                "Programar, analizar datos o trabajar con tecnología",
                "Atender y orientar a pacientes",
                "Realizar experimentos e investigaciones",
                "Diseñar y crear proyectos visuales",
                "Administrar recursos y equipos",
                "Investigar, argumentar o comunicar");

        agregar(preguntas, "p5",
                "¿Qué asignatura disfrutas más?",
                "Matemáticas e informática",
                "Biología y química",
                "Física y ciencias",
                "Artes y dibujo",
                "Economía y administración",
                "Lenguaje y ciencias sociales");

        agregar(preguntas, "p6",
                "¿Cómo prefieres trabajar?",
                "Con computadoras y sistemas",
                "En contacto directo con personas",
                "En laboratorios o investigación",
                "Creando diseños y proyectos",
                "Coordinando equipos y decisiones",
                "Debatiendo, investigando o asesorando");

        agregar(preguntas, "p7",
                "¿Qué característica te representa mejor?",
                "Analítico y lógico",
                "Empático y paciente",
                "Curioso e investigador",
                "Creativo e imaginativo",
                "Responsable y organizado",
                "Comunicativo y persuasivo");

        agregar(preguntas, "p8",
                "¿Qué tipo de logro te haría sentir orgulloso?",
                "Desarrollar una tecnología útil",
                "Mejorar la vida de alguien",
                "Descubrir o explicar algo nuevo",
                "Crear una obra o espacio innovador",
                "Liderar una organización exitosa",
                "Defender una causa o informar a la sociedad");

        agregar(preguntas, "p9",
                "¿Qué entorno laboral prefieres?",
                "Empresas tecnológicas y digitales",
                "Hospitales y centros de atención",
                "Centros de investigación",
                "Estudios de diseño y construcción",
                "Empresas e instituciones",
                "Instituciones jurídicas y medios de comunicación");

        agregar(preguntas, "p10",
                "¿Qué te gustaría aprender a profundidad?",
                "Inteligencia artificial y programación",
                "Medicina y funcionamiento del cuerpo humano",
                "Ciencia, naturaleza y experimentación",
                "Arquitectura, diseño y creatividad",
                "Finanzas, empresas y emprendimiento",
                "Derecho, sociedad y comunicación");

        agregar(preguntas, "p11",
                "Cuando enfrentas un problema, normalmente...",
                "Busco una solución lógica y técnica",
                "Pienso en cómo afecta a otras personas",
                "Investigo las causas y evidencias",
                "Imagino distintas formas de resolverlo",
                "Organizo los pasos para solucionarlo",
                "Analizo argumentos y busco acuerdos");

        agregar(preguntas, "p12",
                "¿Qué proyecto elegirías para tu futuro?",
                "Crear una aplicación o empresa tecnológica",
                "Trabajar en salud y bienestar",
                "Investigar y descubrir nuevos conocimientos",
                "Diseñar edificios, productos o espacios",
                "Crear y dirigir una empresa",
                "Trabajar por la justicia o la comunicación");

        return preguntas;
    }

    private void agregar(
            List<Map<String, Object>> lista,
            String id,
            String titulo,
            String... opciones) {

        Map<String, Object> pregunta = new LinkedHashMap<>();
        pregunta.put("id", id);
        pregunta.put("titulo", titulo);
        pregunta.put("opciones", List.of(opciones));

        lista.add(pregunta);
    }

    @Transactional
    public OrientacionVocacional generarYGuardar(
            Estudiante estudiante,
            Map<String, String> respuestas) {

        List<Map<String, Object>> preguntas = obtenerPreguntas();

        Map<Integer, Integer> puntajes = new LinkedHashMap<>();

        for (int i = 1; i <= 6; i++) {
            puntajes.put(i, 0);
        }

        for (Map<String, Object> pregunta : preguntas) {

            String id = (String) pregunta.get("id");
            String respuesta = respuestas.get(id);

            if (respuesta == null
                    || !respuesta.matches("[1-6]")) {
                throw new IllegalArgumentException(
                        "Debes responder todas las preguntas del cuestionario."
                );
            }

            int opcion = Integer.parseInt(respuesta);
            puntajes.put(opcion, puntajes.get(opcion) + 1);
        }

        List<Map.Entry<Integer, Integer>> ranking =
                new ArrayList<>(puntajes.entrySet());

        ranking.sort(
                Comparator.<Map.Entry<Integer, Integer>>
                        comparingInt(Map.Entry::getValue)
                        .reversed()
        );

        Map<Integer, String> carreras = new LinkedHashMap<>();
        Map<Integer, String> perfiles = new LinkedHashMap<>();

        carreras.put(1, "Ingeniería de Sistemas o Informática");
        carreras.put(2, "Medicina, Enfermería o Psicología");
        carreras.put(3, "Biología, Bioquímica o Ingeniería Ambiental");
        carreras.put(4, "Arquitectura o Diseño Gráfico");
        carreras.put(5, "Administración de Empresas o Ingeniería Comercial");
        carreras.put(6, "Derecho, Comunicación Social o Ciencias Políticas");

        perfiles.put(1, "Tecnológico y analítico");
        perfiles.put(2, "Salud y orientación humana");
        perfiles.put(3, "Científico e investigador");
        perfiles.put(4, "Creativo y de diseño");
        perfiles.put(5, "Empresarial y organizativo");
        perfiles.put(6, "Social, jurídico y comunicativo");

        int principal = ranking.get(0).getKey();

        StringBuilder alternativas = new StringBuilder();

        for (int i = 1; i < ranking.size(); i++) {

            int categoria = ranking.get(i).getKey();

            if (i > 1) {
                alternativas.append("\n");
            }

            alternativas.append("• ")
                    .append(carreras.get(categoria))
                    .append(" (")
                    .append(ranking.get(i).getValue())
                    .append("/12)");
        }

        OrientacionVocacional resultado =
                new OrientacionVocacional();

        resultado.setEstudiante(estudiante);
        resultado.setCarreraPrincipal(carreras.get(principal));
        resultado.setAlternativas(alternativas.toString());

        resultado.setPerfil(
                perfiles.get(principal)
                        + " — "
                        + ranking.get(0).getValue()
                        + " de 12 respuestas."
        );

        return repository.save(resultado);
    }
}
