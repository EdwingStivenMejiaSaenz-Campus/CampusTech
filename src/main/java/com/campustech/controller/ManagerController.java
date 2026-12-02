package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.*;
@Controller @RequestMapping("/gestion")
public class ManagerController extends BaseController {
    @Autowired ResourceRepository resources;
    @Autowired BookingRepository bookings;
    @Autowired LoanRepository loans;
    @Autowired IncidentRepository incidents;
    private boolean canManage(Resource r){
        return current().getRole()==Role.ADMIN || (r.getManager()!=null&&r.getManager().getId().equals(current().getId()));
    }
    @GetMapping("/recursos") String assigned(Model model){
        model.addAttribute("resources",current().getRole()==Role.ADMIN?resources.findAllByOrderByNameAsc():resources.findByManager_IdOrderByNameAsc(current().getId()));
        return page(model,"gestion/manager-resources","Mis recursos asignados");
    }
    @GetMapping("/reservas") String requests(Model model){
        model.addAttribute("bookings",current().getRole()==Role.ADMIN?bookings.findAllByOrderByCreatedAtDesc():bookings.findByResource_Manager_IdOrderByCreatedAtDesc(current().getId()));
        return page(model,"gestion/manager-bookings","Solicitudes por revisar");
    }
    @Transactional
    @PostMapping("/reservas/{id}/aprobar") String approve(@PathVariable Long id,RedirectAttributes flash){
        var found=bookings.findById(id);if(found.isEmpty())return fail(flash,"/gestion/reservas","Reserva no encontrada.");
        Booking b=found.get();
        var locked=resources.findLockedById(b.getResource().getId());if(locked.isEmpty())return fail(flash,"/gestion/reservas","Recurso no encontrado.");
        Resource r=locked.get();
        if(!canManage(r))return fail(flash,"/gestion/reservas","No puedes aprobar solicitudes de otro encargado.");
        if(b.getStatus()!=BookingStatus.PENDIENTE)return fail(flash,"/gestion/reservas","La solicitud ya fue procesada.");
        if(r.getStatus()!=ResourceStatus.DISPONIBLE)return fail(flash,"/gestion/reservas","El recurso está bloqueado.");
        if(!b.getEndAt().isAfter(LocalDateTime.now()))return fail(flash,"/gestion/reservas","La reserva ya venció.");
        if(!bookings.findByResource_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                r.getId(),BookingStatus.APROBADA,b.getEndAt(),b.getStartAt()).isEmpty())
            return fail(flash,"/gestion/reservas","Conflicto: ya existe una reserva aprobada en ese horario.");
        b.setStatus(BookingStatus.APROBADA);b.setDecidedBy(current());b.setDecidedAt(LocalDateTime.now());
        b.setQrToken(UUID.randomUUID().toString());bookings.save(b);
        audit("APROBAR_RESERVA","Reserva",id,"Horario validado, sin superposición");
        return ok(flash,"/gestion/reservas","Reserva aprobada correctamente.");
    }
    @Transactional
    @PostMapping("/reservas/{id}/rechazar") String reject(@PathVariable Long id,RedirectAttributes flash){
        var found=bookings.findById(id);if(found.isEmpty())return fail(flash,"/gestion/reservas","Reserva no encontrada.");
        Booking b=found.get();if(!canManage(b.getResource()))return fail(flash,"/gestion/reservas","Sin autorización.");
        if(b.getStatus()!=BookingStatus.PENDIENTE)return fail(flash,"/gestion/reservas","Solicitud ya procesada.");
        b.setStatus(BookingStatus.RECHAZADA);b.setDecidedBy(current());b.setDecidedAt(LocalDateTime.now());bookings.save(b);
        audit("RECHAZAR_RESERVA","Reserva",id,"Solicitud rechazada");
        return ok(flash,"/gestion/reservas","Solicitud rechazada.");
    }
    @GetMapping("/prestamos") String loanList(Model model){
        model.addAttribute("loans",current().getRole()==Role.ADMIN?loans.findAllByOrderByDeliveredAtDesc():loans.findByBooking_Resource_Manager_IdOrderByDeliveredAtDesc(current().getId()));
        model.addAttribute("approvedBookings",(current().getRole()==Role.ADMIN?bookings.findAllByOrderByCreatedAtDesc():
             bookings.findByResource_Manager_IdOrderByCreatedAtDesc(current().getId())).stream()
             .filter(b->b.getStatus()==BookingStatus.APROBADA && b.getResource().getType()==ResourceType.EQUIPO)
             .filter(b->loans.findByBooking_Id(b.getId()).isEmpty()).toList());
        return page(model,"gestion/manager-loans","Préstamos y devoluciones");
    }
    @Transactional
    @PostMapping("/reservas/{id}/entregar") String deliver(@PathVariable Long id,RedirectAttributes flash){
        var found=bookings.findById(id);if(found.isEmpty())return fail(flash,"/gestion/prestamos","Reserva no encontrada.");
        Booking b=found.get();Resource r=b.getResource();
        var locked=resources.findLockedById(r.getId());if(locked.isEmpty())return fail(flash,"/gestion/prestamos","Recurso no encontrado.");
        r=locked.get();
        if(!canManage(r))return fail(flash,"/gestion/prestamos","No eres el encargado autorizado.");
        if(b.getStatus()!=BookingStatus.APROBADA||r.getType()!=ResourceType.EQUIPO||r.getStatus()!=ResourceStatus.DISPONIBLE)
            return fail(flash,"/gestion/prestamos","Solo se entregan equipos con reserva aprobada y recurso disponible.");
        LocalDateTime now=LocalDateTime.now();
        if(now.isBefore(b.getStartAt())||!now.isBefore(b.getEndAt()))
            return fail(flash,"/gestion/prestamos","La entrega debe ocurrir durante el periodo de la reserva.");
        if(loans.findByBooking_Id(id).isPresent()||!loans.findByBooking_Resource_IdAndStatus(r.getId(),LoanStatus.EN_CURSO).isEmpty())
            return fail(flash,"/gestion/prestamos","El equipo ya tiene un préstamo registrado o en curso.");
        Loan loan=new Loan();loan.setBooking(b);loan.setDeliveredBy(current());loan.setDeliveredAt(now);loans.save(loan);
        audit("ENTREGAR_EQUIPO","Prestamo",loan.getId(),"Entrega a solicitante autenticado en reserva");
        return ok(flash,"/gestion/prestamos","Equipo entregado y préstamo creado.");
    }
    @Transactional
    @PostMapping("/prestamos/{id}/devolver") String returnLoan(@PathVariable Long id,@RequestParam(defaultValue="") String notes,RedirectAttributes flash){
        var found=loans.findById(id);if(found.isEmpty())return fail(flash,"/gestion/prestamos","Préstamo no encontrado.");
        Loan l=found.get();if(!canManage(l.getBooking().getResource()))return fail(flash,"/gestion/prestamos","Sin autorización.");
        if(l.getStatus()!=LoanStatus.EN_CURSO)return fail(flash,"/gestion/prestamos","La devolución ya fue registrada.");
        l.setStatus(LoanStatus.DEVUELTO);l.setReceivedBy(current());l.setReturnedAt(LocalDateTime.now());l.setNotes(notes.trim());loans.save(l);
        audit("DEVOLVER_EQUIPO","Prestamo",id,"Devolución completada");
        return ok(flash,"/gestion/prestamos","Devolución registrada.");
    }
    @PostMapping("/recursos/{id}/estado") String changeStatus(@PathVariable Long id,@RequestParam ResourceStatus status,RedirectAttributes flash){
        var found=resources.findById(id);if(found.isEmpty())return fail(flash,"/gestion/recursos","Recurso no encontrado.");
        Resource r=found.get();if(!canManage(r))return fail(flash,"/gestion/recursos","Sin autorización.");
        if(status==ResourceStatus.INACTIVO && current().getRole()!=Role.ADMIN)
            return fail(flash,"/gestion/recursos","Solo el administrador puede retirar recursos.");
        r.setStatus(status);resources.save(r);audit("CAMBIO_ESTADO_RECURSO","Recurso",id,"Estado: "+status);
        return ok(flash,"/gestion/recursos","Estado del recurso actualizado.");
    }
    @GetMapping("/novedades") String incidentPage(Model model){
        model.addAttribute("resources",current().getRole()==Role.ADMIN?resources.findAllByOrderByNameAsc():resources.findByManager_IdOrderByNameAsc(current().getId()));
        model.addAttribute("incidents",incidents.findAll().stream().filter(i->canManage(i.getResource()))
             .sorted(Comparator.comparing(Incident::getOccurredAt).reversed()).toList());
        return page(model,"gestion/incidents","Novedades e incidentes");
    }
    @PostMapping("/novedades/guardar") String incidentSave(@RequestParam Long resourceId,
          @RequestParam String type,@RequestParam String description,RedirectAttributes flash){
        var found=resources.findById(resourceId);if(found.isEmpty())return fail(flash,"/gestion/novedades","Recurso no encontrado.");
        if(!canManage(found.get()))return fail(flash,"/gestion/novedades","No puedes reportar incidentes de otro encargado.");
        if(description.trim().length()<5)return fail(flash,"/gestion/novedades","Escribe una descripción de la novedad.");
        Incident i=new Incident();i.setResource(found.get());i.setType(type.trim());i.setDescription(description.trim());i.setRegisteredBy(current());
        incidents.save(i);audit("REGISTRAR_NOVEDAD","Novedad",i.getId(),"Novedad sobre recurso "+resourceId);
        return ok(flash,"/gestion/novedades","Novedad registrada.");
    }
    @GetMapping("/qr/{token}") String verify(@PathVariable String token,Model model){
        var found=bookings.findByQrToken(token);
        boolean valid=found.isPresent()&&found.get().getStatus()==BookingStatus.APROBADA&&canManage(found.get().getResource());
        model.addAttribute("qrValid",valid);
        if(valid)model.addAttribute("booking",found.get());
        return page(model,"gestion/qr-verify","Validación de código QR");
    }
}
