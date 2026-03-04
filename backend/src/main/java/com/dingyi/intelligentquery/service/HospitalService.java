package com.dingyi.intelligentquery.service;

import com.dingyi.intelligentquery.entity.*;
import com.dingyi.intelligentquery.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class HospitalService {
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final SurgeryRepository surgeryRepository;
    private final AppointmentRepository appointmentRepository;
    private final AuditLogRepository auditLogRepository;

    public HospitalService(DepartmentRepository departmentRepository, DoctorRepository doctorRepository,
                           PatientRepository patientRepository, SurgeryRepository surgeryRepository,
                           AppointmentRepository appointmentRepository, AuditLogRepository auditLogRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.surgeryRepository = surgeryRepository;
        this.appointmentRepository = appointmentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    // Department CRUD
    public List<Department> getAllDepartments() { return departmentRepository.findAll(); }
    public Department saveDepartment(Department dept) { return departmentRepository.save(dept); }
    public void deleteDepartment(Integer id) { departmentRepository.deleteById(id); }

    // Doctor CRUD
    public List<Doctor> getAllDoctors() { return doctorRepository.findAll(); }
    public List<Doctor> getDoctorsByDept(Integer deptId) { return doctorRepository.findByDepartmentId(deptId); }
    public Doctor saveDoctor(Doctor doctor) { return doctorRepository.save(doctor); }
    public void deleteDoctor(Integer id) { doctorRepository.deleteById(id); }

    // Patient CRUD
    public List<Patient> getAllPatients() { return patientRepository.findAll(); }
    public List<Patient> searchPatients(String keyword) { 
        return patientRepository.findByNameContainingOrIdCardContaining(keyword, keyword); 
    }
    public Patient savePatient(Patient patient) { return patientRepository.save(patient); }
    public void deletePatient(Integer id) { patientRepository.deleteById(id); }

    // Surgery CRUD
    public List<Surgery> getAllSurgeries() { return surgeryRepository.findAll(); }
    public Surgery saveSurgery(Surgery surgery) { return surgeryRepository.save(surgery); }
    public void deleteSurgery(Integer id) { surgeryRepository.deleteById(id); }

    // Appointment CRUD
    public List<Appointment> getAllAppointments() { return appointmentRepository.findAll(); }
    public Appointment saveAppointment(Appointment appointment) { return appointmentRepository.save(appointment); }
    public void deleteAppointment(Integer id) { appointmentRepository.deleteById(id); }

    public List<AuditLog> getAllAuditLogs() { return auditLogRepository.findAll(); }

    // Audit Logging
    @Transactional
    public void logOperation(String username, String operation, String module, String content, String ip) {
        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setOperation(operation);
        log.setModule(module);
        log.setContent(content);
        log.setIpAddress(ip);
        auditLogRepository.save(log);
    }
}
