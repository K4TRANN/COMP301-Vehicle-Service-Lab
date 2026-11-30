package edu.yeditepe.comp301.vehicle.dto;

public record AvailabilityResponse(Long partId,int requestedQuantity,int availableQuantity,boolean available) {
}
