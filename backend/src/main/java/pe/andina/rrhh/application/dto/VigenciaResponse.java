package pe.andina.rrhh.application.dto;

import java.time.LocalDate;

public record VigenciaResponse(Integer idVigencia, String clave, String valor, LocalDate vigenteDesde, String descripcion) {}
