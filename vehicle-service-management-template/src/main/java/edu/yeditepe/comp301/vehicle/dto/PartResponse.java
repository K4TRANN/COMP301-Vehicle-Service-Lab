package edu.yeditepe.comp301.vehicle.dto;

import java.math.BigDecimal;

public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity){}
