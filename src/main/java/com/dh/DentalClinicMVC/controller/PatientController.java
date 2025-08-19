package com.dh.DentalClinicMVC.controller;

import com.dh.DentalClinicMVC.entity.Patient;
import com.dh.DentalClinicMVC.exception.ResourceNotFoundException;
import com.dh.DentalClinicMVC.service.IPatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pacientes")
public class PatientController {
    private IPatientService patientService;

    @Autowired
    public PatientController(IPatientService patientService) {
        this.patientService = patientService;
    }

    //endpoint para agregar un paciente con metodo post
    @PostMapping
    public Patient save(@RequestBody Patient patient){
        return patientService.save(patient);

    }


    //endpoint para modificar paciente con put
    @PutMapping
    public void update(@RequestBody Patient patient){
        patientService.update(patient);
    }

    @GetMapping
    public List<Patient> findAll(){
        return patientService.findAll();
    }

    @DeleteMapping
    public ResponseEntity<String> delete(@PathVariable Long id) throws ResourceNotFoundException{
        patientService.delete(id);
        return ResponseEntity.ok("Se elimino el paciente con id: "+id);
    }

}
