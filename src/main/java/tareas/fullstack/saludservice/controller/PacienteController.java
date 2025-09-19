package tareas.fullstack.saludservice.controller;

import tareas.fullstack.saludservice.model.Paciente;
import tareas.fullstack.saludservice.service.PacienteService;
import tareas.fullstack.saludservice.dto.PacienteDTO;
import tareas.fullstack.saludservice.dto.request.PacienteCreateUpdate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {
  private final PacienteService service;

  public PacienteController(PacienteService service) {
    this.service = service;
  }

  private PacienteDTO toDTO(Paciente p) {
    return new PacienteDTO(p.getId(), p.getNombre(), p.getEmail(), p.getEdad());
  }

  // LIST
  @GetMapping
  public List<PacienteDTO> listar() {
    return service.listar().stream().map(this::toDTO).collect(Collectors.toList());
  }


  @PostMapping
  public ResponseEntity<?> crear(@Valid @RequestBody PacienteCreateUpdate req) {
    Paciente p = new Paciente(null, req.getNombre(), req.getEmail(), req.getEdad());
    Paciente creado = service.crear(p);
    return ResponseEntity.created(URI.create("/api/pacientes/" + creado.getId()))
        .body(toDTO(creado));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> actualizar(@PathVariable Long id,
      @Valid @RequestBody PacienteCreateUpdate req) {
    Paciente datos = new Paciente(null, req.getNombre(), req.getEmail(), req.getEdad());
    return service.actualizar(id, datos).<ResponseEntity<?>>map(p -> ResponseEntity.ok(toDTO(p)))
        .orElseGet(
            () -> ResponseEntity.status(404).body(Map.of("error", "Paciente no encontrado")));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminar(@PathVariable Long id) {
    return service.eliminar(id).<ResponseEntity<?>>map(p -> ResponseEntity.ok(toDTO(p))) // 200 +
                                                                                         // JSON del
                                                                                         // eliminado
        .orElseGet(
            () -> ResponseEntity.status(404).body(Map.of("error", "Paciente no encontrado")));
  }

}
