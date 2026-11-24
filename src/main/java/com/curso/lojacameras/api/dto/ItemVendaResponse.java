package com.curso.lojacameras.api.dto;

import java.math.BigDecimal;

public record ItemVendaResponse(Long id, Long cameraId, String cameraDescricao,
                                BigDecimal quantidade, BigDecimal valorUnitario,
                                BigDecimal subtotal) { }
