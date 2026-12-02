package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
@Controller @RequestMapping("/reservas")
public class BookingController extends BaseController {
    @Autowired BookingRepository bookings;
    @Autowired ResourceRepository resources;
    @Autowired LoanRepository loans;
    @GetMapping String mine(Model model){
        model.addAttribute("bookings",bookings.findByRequester_IdOrderByCreatedAtDesc(current().getId()));
        return page(model,"reservas/my-bookings","Mis reservas");
    }
    @GetMapping("/nueva") String newBooking(Model model,@RequestParam(required=false) Long recursoId){
        model.addAttribute("resources",resources.findAllByOrderByNameAsc().stream()
            .filter(r->r.getStatus()==ResourceStatus.DISPONIBLE).toList());
        model.addAttribute("selectedResource",recursoId);
        return page(model,"reservas/new-booking","Nueva reserva");
    }
    @PostMapping("/crear") String create(@RequestParam Long resourceId,
          @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime startAt,
          @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime endAt,
          @RequestParam String motive,RedirectAttributes flash){
        var found=resources.findById(resourceId);
        if(found.isEmpty()||found.get().getStatus()!=ResourceStatus.DISPONIBLE)
            return fail(flash,"/reservas/nueva","Recurso no disponible.");
        if(startAt==null||endAt==null||!startAt.isAfter(LocalDateTime.now())||!endAt.isAfter(startAt))
            return fail(flash,"/reservas/nueva","Selecciona una fecha futura y un periodo válido.");
        if(motive.trim().length()<5)return fail(flash,"/reservas/nueva","Describe el motivo de la reserva.");
        Booking b=new Booking();b.setResource(found.get());b.setRequester(current());b.setStartAt(startAt);
        b.setEndAt(endAt);b.setMotive(motive.trim());bookings.save(b);
        audit("SOLICITAR_RESERVA","Reserva",b.getId(),"Solicitud pendiente de aprobación");
        return ok(flash,"/reservas","Solicitud registrada. El encargado revisará la reserva.");
    }
    @PostMapping("/{id}/cancelar") String cancel(@PathVariable Long id,RedirectAttributes flash){
        var found=bookings.findById(id);if(found.isEmpty())return fail(flash,"/reservas","Reserva inexistente.");
        Booking b=found.get();
        if(!b.getRequester().getId().equals(current().getId()))return fail(flash,"/reservas","Esa reserva no te pertenece.");
        if(b.getStatus()==BookingStatus.CANCELADA||b.getStatus()==BookingStatus.RECHAZADA||
                !b.getStartAt().isAfter(LocalDateTime.now())||loans.findByBooking_Id(id).isPresent())
            return fail(flash,"/reservas","Esta reserva ya no admite cancelación.");
        b.setStatus(BookingStatus.CANCELADA);b.setQrToken(null);bookings.save(b);
        audit("CANCELAR_RESERVA","Reserva",id,"Cancelada por el solicitante");
        return ok(flash,"/reservas","Reserva cancelada.");
    }
    @GetMapping(value="/{id}/qr.png",produces=MediaType.IMAGE_PNG_VALUE)
    @ResponseBody ResponseEntity<byte[]> qr(@PathVariable Long id,HttpServletRequest request) throws Exception {
        var found=bookings.findById(id);if(found.isEmpty())return ResponseEntity.notFound().build();
        Booking b=found.get();
        if(!b.getRequester().getId().equals(current().getId())||
                b.getStatus()!=BookingStatus.APROBADA||b.getQrToken()==null)
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        String link=request.getRequestURL().toString().replaceFirst("/reservas/"+id+"/qr.png$","/gestion/qr/"+b.getQrToken());
        BitMatrix bits=new MultiFormatWriter().encode(link,BarcodeFormat.QR_CODE,260,260);
        ByteArrayOutputStream output=new ByteArrayOutputStream();MatrixToImageWriter.writeToStream(bits,"PNG",output);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).cacheControl(CacheControl.noStore()).body(output.toByteArray());
    }
}
