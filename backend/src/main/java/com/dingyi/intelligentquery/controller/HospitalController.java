package com.dingyi.intelligentquery.controller;

import com.dingyi.intelligentquery.entity.*;
import com.dingyi.intelligentquery.service.HospitalService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/hospital")
@CrossOrigin(origins = "*")
public class HospitalController {
    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    // Departments
    @GetMapping("/departments")
    public List<Department> getDepartments() { return hospitalService.getAllDepartments(); }
    
    @PostMapping("/departments")
    public Department saveDept(@RequestBody Department dept) { return hospitalService.saveDepartment(dept); }
    
    @DeleteMapping("/departments/{id}")
    public void deleteDept(@PathVariable Integer id) { hospitalService.deleteDepartment(id); }

    // Doctors
    @GetMapping("/doctors")
    public List<Doctor> getDoctors(@RequestParam(required = false) Integer deptId) {
        if (deptId != null) return hospitalService.getDoctorsByDept(deptId);
        return hospitalService.getAllDoctors();
    }
    
    @PostMapping("/doctors")
    public Doctor saveDoctor(@RequestBody Doctor doctor) { return hospitalService.saveDoctor(doctor); }
    
    @DeleteMapping("/doctors/{id}")
    public void deleteDoctor(@PathVariable Integer id) { hospitalService.deleteDoctor(id); }

    // Patients
    @GetMapping("/patients")
    public List<Patient> getPatients(@RequestParam(required = false) String keyword) {
        if (keyword != null) return hospitalService.searchPatients(keyword);
        return hospitalService.getAllPatients();
    }
    
    @PostMapping("/patients")
    public Patient savePatient(@RequestBody Patient patient) { return hospitalService.savePatient(patient); }
    
    @DeleteMapping("/patients/{id}")
    public void deletePatient(@PathVariable Integer id) { hospitalService.deletePatient(id); }

    // Surgeries
    @GetMapping("/surgeries")
    public List<Surgery> getSurgeries() { return hospitalService.getAllSurgeries(); }
    
    @PostMapping("/surgeries")
    public Surgery saveSurgery(@RequestBody Surgery surgery) { return hospitalService.saveSurgery(surgery); }
    
    @DeleteMapping("/surgeries/{id}")
    public void deleteSurgery(@PathVariable Integer id) { hospitalService.deleteSurgery(id); }

    // Appointments
    @GetMapping("/appointments")
    public List<Appointment> getAppointments() { return hospitalService.getAllAppointments(); }
    
    @PostMapping("/appointments")
    public Appointment saveAppointment(@RequestBody Appointment appointment) { return hospitalService.saveAppointment(appointment); }
    
    @DeleteMapping("/appointments/{id}")
    public void deleteAppointment(@PathVariable Integer id) { hospitalService.deleteAppointment(id); }

    // Audit Logs
    @GetMapping("/audit-logs")
    public List<AuditLog> getAuditLogs() { return hospitalService.getAllAuditLogs(); }
}
