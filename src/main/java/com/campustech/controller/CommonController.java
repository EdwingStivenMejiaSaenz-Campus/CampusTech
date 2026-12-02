package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@Controller
public class CommonController extends BaseController {
    @Autowired private ResourceRepository resources;
    @Autowired private BookingRepository bookings;
    @Autowired private LoanRepository loans;
    @GetMapping("/") String landing(){return "landing";}
    @GetMapping("/login") String login(){return "login";}
    @GetMapping("/denegado") String denied(Model model){return page(model,"errores/denied","Acceso restringido");}
    @GetMapping("/panel") String dashboard(Model model){
        UserAccount user=current();
        model.addAttribute("resourceCount",resources.count());
        model.addAttribute("availableCount",resources.findAll().stream().filter(r->r.getStatus()==ResourceStatus.DISPONIBLE).count());
        model.addAttribute("pendingCount",bookings.findAll().stream().filter(b->b.getStatus()==BookingStatus.PENDIENTE).count());
        model.addAttribute("loanCount",loans.findAll().stream().filter(l->l.getStatus()==LoanStatus.EN_CURSO).count());
        model.addAttribute("recentResources",resources.findAllByOrderByNameAsc().stream().limit(5).toList());
        if(user.getRole()==Role.STUDENT || user.getRole()==Role.TEACHER)
            model.addAttribute("recentBookings",bookings.findByRequester_IdOrderByCreatedAtDesc(user.getId()).stream().limit(5).toList());
        else if(user.getRole()==Role.LAB_MANAGER)
            model.addAttribute("recentBookings",bookings.findByResource_Manager_IdOrderByCreatedAtDesc(user.getId()).stream().limit(5).toList());
        else model.addAttribute("recentBookings",bookings.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        return page(model,"panel/dashboard","Panel de control");
    }
}
