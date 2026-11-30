package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.math.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;

    } // TODO: POST /appointments and GET /appointments/{id}. @GetMapping("/customers/{id}/appointments") public List<ServiceAppointment> customer(@PathVariable Long id){return s.byCustomer(id);} @GetMapping("/vehicles/{id}/appointments") public List<ServiceAppointment> vehicle(@PathVariable Long id){return s.byVehicle(id);} @GetMapping("/customers/{id}/appointments/total") public BigDecimal total(@PathVariable Long id){return s.totalForCustomer(id);}

    @PostMapping("/appointments")
    public ResponseEntity<ServiceAppointment> createAppointment(@RequestBody AppointmentRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(s.createAppointment(request));
    }

    @GetMapping("/appointments/{id}")
    public ResponseEntity<ServiceAppointment> getAppointment(@PathVariable("id") Long id) {
        return ResponseEntity.ok(s.getAppointment(id));
    }

    @GetMapping("/customers/{id}/appointments")
    public ResponseEntity<List<ServiceAppointment>> listCustomerAppointments(@PathVariable("id") Long id) {
        return ResponseEntity.ok(s.byCustomer(id));
    }

    @GetMapping("/vehicles/{id}/appointments")
    public ResponseEntity<List<ServiceAppointment>> listVehicleAppointments(@PathVariable("id") Long id) {
        return ResponseEntity.ok(s.byVehicle(id));
    }

    @GetMapping("/customers/{id}/appointments/total")
    public ResponseEntity<BigDecimal> getCustomerAppointmentsTotal(@PathVariable("id") Long id) {
        return ResponseEntity.ok(s.totalForCustomer(id));
    }
 }