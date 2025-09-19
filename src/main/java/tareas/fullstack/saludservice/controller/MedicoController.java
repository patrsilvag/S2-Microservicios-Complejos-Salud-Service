package tareas.fullstack.saludservice.controller;

import tareas.fullstack.saludservice.model.Medico;
import tareas.fullstack.saludservice.service.MedicoService;
import tareas.fullstack.saludservice.dto.MedicoDTO;
import tareas.fullstack.saludservice.dto.request.MedicoCreateUpdate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {
  private final MedicoService service;

  public MedicoController(MedicoService service) {
    this.service = service;
  }

  private MedicoDTO toDTO(Medico m) {
    return new MedicoDTO(m.getId(), m.getNombre(), m.getEspecialidad(), m.getEmail());
  }

  @GetMapping
  public List<MedicoDTO> listar() {
    return service.listar().stream().map(this::toDTO).collect(Collectors.toList());
  }

  // Método GET removido por política: public ResponseEntity<?> byId(@PathVariable Long id) {

  // Método GET removido por política: public List<MedicoDTO> search(@RequestParam("q") String q) {

  @PostMapping
  public ResponseEntity<?> crear(@Valid @RequestBody MedicoCreateUpdate req) {
    Medico m = new Medico(null, req.getNombre(), req.getEspecialidad(), req.getEmail());
    Medico creado = service.crear(m);
    return ResponseEntity.created(URI.create("/api/medicos/" + creado.getId())).body(toDTO(creado));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> actualizar(@PathVariable Long id,
      @Valid @RequestBody MedicoCreateUpdate req) {
    Medico datos = new Medico(null, req.getNombre(), req.getEspecialidad(), req.getEmail());
    return service.actualizar(id, datos).<ResponseEntity<?>>map(m -> ResponseEntity.ok(toDTO(m)))
        .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Médico no encontrado")));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminar(@PathVariable Long id) {
    return service.eliminar(id).<ResponseEntity<?>>map(m -> ResponseEntity.ok(toDTO(m))) // 200 +
                                                                                         // JSON del
                                                                                         // eliminado
        .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Médico no encontrado")));
  }

}
