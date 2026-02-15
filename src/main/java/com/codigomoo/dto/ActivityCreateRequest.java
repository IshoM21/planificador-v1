package com.codigomoo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActivityCreateRequest(
	    @NotNull Integer year,
	    @NotNull @Min(1) @Max(12) Integer month,

	    LocalDate fechaInicio,
	    LocalDate fechaFin,

	    @Size(max = 20) String dia,
	    @Size(max = 120) String actividad,
	    @Size(max = 120) String responsable,

	    String desarrollo,

	    @Size(max = 120) String lugar,

	    BigDecimal costo,

	    @NotNull Integer orderIndex
	) {}