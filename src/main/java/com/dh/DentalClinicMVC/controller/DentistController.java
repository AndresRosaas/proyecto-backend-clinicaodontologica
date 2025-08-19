package com.dh.DentalClinicMVC.controller;

import com.dh.DentalClinicMVC.entity.Dentist;
import com.dh.DentalClinicMVC.exception.ResourceNotFoundException;
import com.dh.DentalClinicMVC.service.IDentistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/odontologos")
public class DentistController {
    private IDentistService identistServiceImpl;

    @Autowired
    public DentistController(IDentistService identistServiceImpl) {
        this.identistServiceImpl = identistServiceImpl;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dentist> findById(@PathVariable Long id) {
        Optional<Dentist> dentist = identistServiceImpl.findById(id);

        if(dentist.isPresent()) {
            return ResponseEntity.ok(dentist.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    //vamos a guardar un nuevo odontólogo en la BD
    @PostMapping
    public ResponseEntity<Dentist> save(@RequestBody Dentist dentist) {
        return ResponseEntity.ok(identistServiceImpl.save(dentist));
    }

    //vamos a actualizar los datos de un odontologo
    @PutMapping
    public ResponseEntity<String> update(@RequestBody Dentist dentist)  {
        ResponseEntity<String> response;
        Optional<Dentist> dentistToLookFor = identistServiceImpl.findById(dentist.getId());

        if (dentistToLookFor.isPresent()) {
            identistServiceImpl.update(dentist);
            response = ResponseEntity.ok("Se actualizó el odontólogo con nombre: " + dentist.getName());

        } else {
            response = ResponseEntity.ok().body("No se puede eliminar un odontólogo que no existe en la base de datos");
        }
        return response;
    }

    //vamos a borrar un odontólogo
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) throws ResourceNotFoundException {
        identistServiceImpl.delete(id);
        return ResponseEntity.ok("Se elimino el odontologo con id: "+id);
    }


    //vamos a listar todos los odontólogos
    @GetMapping
    public ResponseEntity<List<Dentist>> findAll() {
        return ResponseEntity.ok(identistServiceImpl.findAll());
    }

    @GetMapping("/registration/{registration}")
    public ResponseEntity<Dentist> findByRegistration (@PathVariable Integer registration) throws Exception {
        Optional<Dentist> dentist = identistServiceImpl.findByRegistration(registration);
        if(dentist.isPresent()){
            return ResponseEntity.ok(dentist.get());
        }else {
            throw new Exception("no se encontro la matricula "+registration);
        }
    }


}

