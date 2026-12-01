
package com.intek.sigi.controllers.rechazos;

import com.intek.sigi.entities.Rechazo;
import com.intek.sigi.services.rechazos.RechazoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rechazos")
public class RechazoController {

    private final RechazoService service;

    public RechazoController(RechazoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Rechazo registrar(@RequestBody Rechazo rechazo) {
        return service.registrar(rechazo);
    }

    @GetMapping
    public List<Rechazo> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Rechazo buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public Rechazo actualizar(
            @PathVariable Long id,
            @RequestBody Rechazo rechazo) {
        return service.actualizar(id, rechazo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
