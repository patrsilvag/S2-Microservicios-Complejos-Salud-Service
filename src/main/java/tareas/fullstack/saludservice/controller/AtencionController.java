package tareas.fullstack.saludservice.controller;

import tareas.fullstack.saludservice.model.Atencion;
import tareas.fullstack.saludservice.service.AtencionService;
import tareas.fullstack.saludservice.dto.AtencionDTO;
import tareas.fullstack.saludservice.dto.request.AtencionCreateUpdate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
// import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/atenciones")
public class AtencionController {
  private final AtencionService service;

  public AtencionController(AtencionService service) {
    this.service = service;
  }

  private AtencionDTO toDTO(Atencion a) {
    var p = a.getPaciente();
    var m = a.getMedico();
    return new AtencionDTO(a.getId(), p != null ? p.getId() : null,
        p != null ? p.getNombre() : null, m != null ? m.getId() : null,
        m != null ? m.getNombre() : null, a.getFechaHora(), a.getMotivo(), a.getIndicaciones());
  }

  @GetMapping
  public List<AtencionDTO> listar() {
    return service.listar().stream().map(this::toDTO).collect(Collectors.toList());
  }

  // Método GET removido por política: public ResponseEntity<?> byId(@PathVariable Long id) {

  // Método GET removido por política: public List<AtencionDTO> porPaciente(@PathVariable Long
  // pacienteId) {

  // Método GET removido por política: public List<AtencionDTO> porMedico(@PathVariable Long
  // medicoId) {

  // Método GET removido por política: public List<AtencionDTO> porRango(@RequestParam("from")
  // String from,

  // Crear con body DTO que incluye pacienteId y medicoId
  @PostMapping
  public ResponseEntity<?> crear(@Valid @RequestBody AtencionCreateUpdate req) {
    Atencion a = new Atencion();
    a.setFechaHora(req.getFechaHora());
    a.setMotivo(req.getMotivo());
    a.setIndicaciones(req.getIndicaciones());

    return service.crear(req.getPacienteId(), req.getMedicoId(), a)
        .<ResponseEntity<?>>map(creado -> ResponseEntity
            .created(URI.create("/api/atenciones/" + creado.getId())).body(toDTO(creado)))
        .orElseGet(
            () -> ResponseEntity.badRequest().body(Map.of("error", "Paciente o Médico no existe")));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> actualizar(@PathVariable Long id,
      @Valid @RequestBody AtencionCreateUpdate req) {
    Atencion datos = new Atencion();
    datos.setFechaHora(req.getFechaHora());
    datos.setMotivo(req.getMotivo());
    datos.setIndicaciones(req.getIndicaciones());
    // Nota: para cambiar paciente/medico usar un endpoint específico o permitir set desde service
    return service.actualizar(id, datos).<ResponseEntity<?>>map(a -> ResponseEntity.ok(toDTO(a)))
        .orElseGet(
            () -> ResponseEntity.status(404).body(Map.of("error", "Atención no encontrada")));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminar(@PathVariable Long id) {
    return service.eliminar(id).<ResponseEntity<?>>map(a -> ResponseEntity.ok(toDTO(a))) // 200 +
                                                                                         // JSON del
                                                                                         // eliminado
        .orElseGet(
            () -> ResponseEntity.status(404).body(Map.of("error", "Atención no encontrada")));
  }

}
