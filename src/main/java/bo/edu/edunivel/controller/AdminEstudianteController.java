
package bo.edu.edunivel.controller;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bo.edu.edunivel.model.Estudiante;
import bo.edu.edunivel.model.IntentoExamen;
import bo.edu.edunivel.model.Rol;
import bo.edu.edunivel.model.Usuario;
import bo.edu.edunivel.repository.IntentoExamenRepository;
import bo.edu.edunivel.repository.UsuarioRepository;
import bo.edu.edunivel.service.AdminEstudianteService;
import bo.edu.edunivel.service.CalificacionExamenService;

@Controller
@RequestMapping("/admin/estudiantes")
public class AdminEstudianteController {

    private final UsuarioRepository usuarioRepository;
    private final IntentoExamenRepository intentoRepository;
    private final AdminEstudianteService estudianteService;
    private final CalificacionExamenService calificacionService;

    public AdminEstudianteController(
            UsuarioRepository usuarioRepository,
            IntentoExamenRepository intentoRepository,
            AdminEstudianteService estudianteService,
            CalificacionExamenService calificacionService) {

        this.usuarioRepository = usuarioRepository;
        this.intentoRepository = intentoRepository;
        this.estudianteService = estudianteService;
        this.calificacionService = calificacionService;
    }

    @GetMapping
    public String listarEstudiantes(
            @RequestParam(required = false) String buscar,
            Model model) {

        List<Usuario> estudiantes;

        if (buscar != null && !buscar.trim().isEmpty()) {
            estudiantes = usuarioRepository
                    .buscarEstudiantesPorUsuarioOCodigo(
                            Rol.ESTUDIANTE,
                            buscar.trim()
                    );
        } else {
            estudiantes = usuarioRepository
                    .findByRolOrderByIdDesc(Rol.ESTUDIANTE);
        }

        model.addAttribute("estudiantes", estudiantes);
        model.addAttribute("buscar", buscar);

        model.addAttribute(
                "totalEstudiantes",
                usuarioRepository.countByRol(Rol.ESTUDIANTE)
        );

        model.addAttribute(
                "estudiantesActivos",
                usuarioRepository.countByRolAndActivoTrue(Rol.ESTUDIANTE)
        );

        model.addAttribute(
                "estudiantesInactivos",
                usuarioRepository.countByRolAndActivoFalse(Rol.ESTUDIANTE)
        );

        return "admin/estudiantes";
    }

    // FICHA ACADÉMICA E HISTORIAL DEL ESTUDIANTE.
    @GetMapping("/{usuarioId}")
    public String verFichaEstudiante(
            @PathVariable Long usuarioId,
            Model model,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioRepository
                .findWithEstudianteById(usuarioId)
                .orElse(null);

        if (usuario == null
                || usuario.getRol() != Rol.ESTUDIANTE
                || usuario.getEstudiante() == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se encontró el estudiante solicitado."
            );

            return "redirect:/admin/estudiantes";
        }

        Estudiante estudiante = usuario.getEstudiante();

        List<IntentoExamen> historial =
                intentoRepository.buscarHistorialPorEstudiante(estudiante);

        Map<Long, BigDecimal> porcentajes = new LinkedHashMap<>();

        BigDecimal suma = BigDecimal.ZERO;
        long resultadosCalificados = 0;
        long finalizados = 0;
        long enCurso = 0;
        long pendientes = 0;

        for (IntentoExamen intento : historial) {

            if ("EN_CURSO".equals(intento.getEstado())) {
                enCurso++;
                continue;
            }

            if ("FINALIZADO".equals(intento.getEstado())) {
                finalizados++;

                if (intento.isPendienteRevision()
                        || intento.getPuntajeObtenido() == null) {
                    pendientes++;
                    continue;
                }

                BigDecimal porcentaje =
                        calificacionService.calcularPorcentaje(intento);

                porcentajes.put(intento.getId(), porcentaje);
                suma = suma.add(porcentaje);
                resultadosCalificados++;
            }
        }

        BigDecimal promedio = BigDecimal.ZERO;

        if (resultadosCalificados > 0) {
            promedio = suma.divide(
                    BigDecimal.valueOf(resultadosCalificados),
                    2,
                    java.math.RoundingMode.HALF_UP
            );
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("historial", historial);
        model.addAttribute("porcentajes", porcentajes);
        model.addAttribute("promedioGeneral", promedio);
        model.addAttribute("totalIntentos", historial.size());
        model.addAttribute("finalizados", finalizados);
        model.addAttribute("enCurso", enCurso);
        model.addAttribute("pendientes", pendientes);

        return "admin/ficha-estudiante";
    }

    @PostMapping("/estado")
    public String cambiarEstado(
            @RequestParam Long usuarioId,
            @RequestParam boolean activo,
            RedirectAttributes redirectAttributes) {

        try {
            estudianteService.cambiarEstado(usuarioId, activo);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    activo
                            ? "Cuenta del estudiante activada correctamente."
                            : "Cuenta del estudiante desactivada correctamente."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/estudiantes";
    }
}
