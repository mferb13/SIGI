
    package com.intek.sigi.controllers.alertas;

    import com.intek.sigi.entities.Alerta;
    import com.intek.sigi.services.alertas.AlertaService;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/api/alertas")
    public class AlertaController {

        private final AlertaService service;

        public AlertaController(AlertaService service) {
            this.service = service;
        }

        @GetMapping("/pendientes")
        public List<Alerta> listarPendientes() {
            return service.listarPendientes();
        }

        @GetMapping("/caso/{idCaso}")
        public List<Alerta> listarPorCaso(@PathVariable Long idCaso) {
            return service.listarPorCaso(idCaso);
        }

        @PostMapping("/generar/{idCaso}")
        public Alerta generar(
                @PathVariable Long idCaso,
                @RequestParam String tipo,
                @RequestParam Integer prioridad) {
            return service.generar(idCaso, tipo, prioridad);
        }

        @PostMapping("/generar-vencimientos")
        public String generarVencimientos() {
            service.generarAlertasVencimiento();
            return "Proceso de alertas de vencimiento ejecutado";
        }

        @PutMapping("/{idAlerta}/atender")
        public Alerta atender(@PathVariable Long idAlerta) {
            return service.atender(idAlerta);
        }
    }
