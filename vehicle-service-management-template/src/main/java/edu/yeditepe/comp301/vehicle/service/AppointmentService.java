package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AvailabilityResponse;
import edu.yeditepe.comp301.vehicle.dto.PartResponse;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.*;
import java.util.*;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }// TODO: create/retrieve appointment, validate customer/vehicle ownership, check every part remotely, calculate server-side totals and persist only if all stock checks pass. public List<ServiceAppointment> byCustomer(Long id){return appointments.findByCustomerIdJpql(id);} public List<ServiceAppointment> byVehicle(Long id){return appointments.findByVehicleOrdered(id);} public BigDecimal totalForCustomer(Long id){return appointments.totalByCustomer(id);}

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest request) {
        Customer customer = customers.findById(request.customerId()).orElseThrow(() -> new IllegalArgumentException("No customer"));
        Vehicle vehicle = vehicles.findById(request.vehicleId()).orElseThrow(() -> new IllegalArgumentException("No No vehicle"));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Vehicle does not belong to the specified customer");
        }

        ServiceAppointment appointment = new ServiceAppointment(
                request.appointmentDate(),
                "SCHEDULED",
                customer,
                vehicle
        );


        BigDecimal total = BigDecimal.ZERO;

        for (var itemReq : request.items()) {
            if (itemReq.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be positive");
            }

            PartResponse part = inventory.getPart(itemReq.partId());

            AvailabilityResponse availability = inventory.getAvailability(itemReq.partId(), itemReq.quantity());
            if (availability == null || !availability.available()) {
                throw new IllegalArgumentException("Requested quantity unavailable for part: " + itemReq.partId());
            }

            BigDecimal subtotal = part.unitPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(subtotal);

            AppointmentItem item = new AppointmentItem(
                    itemReq.description(),
                    itemReq.partId(),
                    itemReq.quantity(),
                    part.unitPrice()
            );

            appointment.addItem(item);
        }

        appointment.setEstimatedTotal(total);

        return appointments.save(appointment);

    }

    public ServiceAppointment getAppointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new IllegalStateException("Appointment not found: " + id));
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        if (!customers.existsById(id)) {
            throw new IllegalStateException("Customer not found: " + id);
        }
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        if (!vehicles.existsById(id)) {
            throw new IllegalStateException("Vehicle not found: " + id);
        }
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        if (!customers.existsById(id)) {
            throw new IllegalStateException("Customer not found: " + id);
        }
        return appointments.totalByCustomer(id);
    }
}