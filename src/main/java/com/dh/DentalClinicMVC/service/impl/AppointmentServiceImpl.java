package com.dh.DentalClinicMVC.service.impl;

import com.dh.DentalClinicMVC.dto.AppointmentDTO;
import com.dh.DentalClinicMVC.entity.Appointment;
import com.dh.DentalClinicMVC.entity.Dentist;
import com.dh.DentalClinicMVC.entity.Patient;
import com.dh.DentalClinicMVC.exception.ResourceNotFoundException;
import com.dh.DentalClinicMVC.repository.IAppointmentRepository;
import com.dh.DentalClinicMVC.service.IAppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceImpl implements IAppointmentService {

    private IAppointmentRepository appointmentRepository;

    @Autowired
    public AppointmentServiceImpl(IAppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }


    @Override
    public AppointmentDTO save(AppointmentDTO appointmentDTO) {
        //mapeamos nuestra entidad como DTO
        Appointment appointmentEntity = new Appointment();
        //me llega el id de paciente y dentista en el DTO,
        // asi puedo indentificarlos e instanciarlos
        Patient patientEntity = new Patient();
        patientEntity.setId(appointmentDTO.getPatient_id());

        Dentist dentistEntity = new Dentist();
        dentistEntity.setId(appointmentDTO.getDentist_id());

        //setear dentista y odontologo
        appointmentEntity.setPatient(patientEntity);
        appointmentEntity.setDentist(dentistEntity);
        //convertir el string de turnodto que es la fecha de local date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = LocalDate.parse(appointmentDTO.getDate(), formatter);

        //setear la fecha

        appointmentEntity.setDate(date);

        //persistir en DB
        appointmentRepository.save(appointmentEntity);

        AppointmentDTO appointmentDTOReturn = new AppointmentDTO();
        appointmentDTOReturn.setId(appointmentEntity.getId());
        appointmentDTOReturn.setDate(appointmentEntity.getDate().toString());
        appointmentDTOReturn.setDentist_id(appointmentEntity.getDentist().getId());
        appointmentDTOReturn.setPatient_id(appointmentEntity.getPatient().getId());

        return appointmentDTOReturn;
    }

    @Override
    public Optional<AppointmentDTO> findById(Long id) throws ResourceNotFoundException{
        Optional<Appointment> appointmentToLook = appointmentRepository.findById(id);
        Optional<AppointmentDTO> DTO = null;

        if(appointmentToLook.isPresent()){
            //recupoeramos la entidad encontrada y la guardamos en la variable
            Appointment appointment = appointmentToLook.get();
            AppointmentDTO appointmentDToReturn = new AppointmentDTO();
            appointmentDToReturn.setId(appointment.getId());
            appointmentDToReturn.setPatient_id(appointment.getPatient().getId());
            appointmentDToReturn.setDentist_id(appointment.getDentist().getId());
            appointmentDToReturn.setDate(appointment.getDate().toString());
            DTO = Optional.of(appointmentDToReturn);


        }else {
            throw new ResourceNotFoundException("No se encontro un turno con id: "+id);
        }


        return DTO;
    }

    @Override
    public AppointmentDTO update(AppointmentDTO appointmentDTO) throws Exception {
        //Chequeo que el turno exista
        if (appointmentRepository.findById(appointmentDTO.getId()).isPresent()){
            Optional<Appointment> appointmentEntity = appointmentRepository.findById(appointmentDTO.getId());

            //instancio un paciente
            Patient patientEntity = new Patient();
            patientEntity.setId(appointmentDTO.getPatient_id());
            //instancio un odontologo
            Dentist dentistEntity = new Dentist();
            dentistEntity.setId(appointmentDTO.getDentist_id());

            //setear dentista y odontologo
            appointmentEntity.get().setPatient(patientEntity);
            appointmentEntity.get().setDentist(dentistEntity);
            //convertir el string de turnodto que es la fecha de local date
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(appointmentDTO.getDate(), formatter);

            //setear la fecha

            appointmentEntity.get().setDate(date);

            //persistir en DB
            appointmentRepository.save(appointmentEntity.get());

            //tengo que devoler el deto actualizado con toda la info

            AppointmentDTO appointmentDTOReturn = new AppointmentDTO();
            appointmentDTOReturn.setId(appointmentEntity.get().getId());
            appointmentDTOReturn.setPatient_id(appointmentEntity.get().getPatient().getId());
            appointmentDTOReturn.setDentist_id(appointmentEntity.get().getDentist().getId());
            appointmentDTOReturn.setDate(appointmentEntity.get().getDate().toString());
            return appointmentDTOReturn;
        }else{
            throw new Exception("No se pudo actualizar el turno");
        }

    }

    @Override
    public Optional<AppointmentDTO> delete(Long id) throws ResourceNotFoundException {
        //vamos a buscar la entidad por id en bd y se guarda en un optional

       Optional<Appointment> appointmentToLookFor = appointmentRepository.findById(id);
       Optional<AppointmentDTO> appointmentDTO;
        if(appointmentToLookFor.isPresent()){

            Appointment appointment = appointmentToLookFor.get();

            //se devuelve un DTO entonces se trabaja sobre ese DTO a
            // devolver para que el frontend lo pueda visualizar
            AppointmentDTO appointmentDTOtoReturn = new AppointmentDTO();
            appointmentDTOtoReturn.setId(appointment.getId());
            appointmentDTOtoReturn.setDentist_id(appointment.getDentist().getId());
            appointmentDTOtoReturn.setPatient_id(appointment.getPatient().getId());
            appointmentDTOtoReturn.setDate(appointment.getDate().toString());

            appointmentDTO = Optional.of(appointmentDTOtoReturn);
            return appointmentDTO;

        }else {
            throw new ResourceNotFoundException("no se encontro el turno con id "+ id);
        }
    }

    @Override
    public List<AppointmentDTO> findAll() {
        //traemos las entidades de la DB y la guardamos en una lista
        //porque son muchas entidades
        List<Appointment> appointments = appointmentRepository.findAll();

        //creamos lista vacia para contener los turnos dto
        List<AppointmentDTO> appointmentDTOS = new ArrayList<>();

        //recorro la lista de turnos y si hay se guardan en la lista dto
        for(Appointment appointment : appointments){
            appointmentDTOS.add(new AppointmentDTO(appointment.getId(),
                    appointment.getPatient().getId(), appointment.getDentist().getId(),
                    appointment.getDate().toString()));
        }

        return appointmentDTOS;
    }
}
