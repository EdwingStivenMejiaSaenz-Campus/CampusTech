package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.util.*;
@Controller
public class CatalogController extends BaseController {
    @Autowired ResourceRepository resources;
    @Autowired CategoryRepository categories;
    @Autowired BookingRepository bookings;
    @GetMapping("/catalogo") String list(Model model,@RequestParam(defaultValue="") String q,@RequestParam(required=false) Long categoryId){
        String needle=q.trim().toLowerCase(Locale.ROOT);
        List<Resource> selection=resources.findAllByOrderByNameAsc().stream().filter(r ->
          (needle.isBlank() || r.getName().toLowerCase(Locale.ROOT).contains(needle) || r.getCode().toLowerCase(Locale.ROOT).contains(needle))
          && (categoryId==null || r.getCategory().getId().equals(categoryId))
          && r.getStatus()!=ResourceStatus.INACTIVO).toList();
        model.addAttribute("resources",selection);model.addAttribute("categories",categories.findAllByOrderByNameAsc());
        model.addAttribute("q",q);model.addAttribute("selectedCategory",categoryId);
        return page(model,"catalogo/catalog","Catálogo de recursos");
    }
    @GetMapping("/catalogo/{id}") String detail(Model model,@PathVariable Long id,
          @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
          @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime end){
        var found=resources.findById(id);if(found.isEmpty())return "redirect:/catalogo";
        Resource resource=found.get();model.addAttribute("resource",resource);
        if(start!=null&&end!=null){
            boolean free=resource.getStatus()==ResourceStatus.DISPONIBLE && start.isAfter(LocalDateTime.now()) && end.isAfter(start)
                && bookings.findByResource_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(id,BookingStatus.APROBADA,end,start).isEmpty();
            model.addAttribute("availability",free?"Disponible para el horario indicado":"No disponible para ese horario");
            model.addAttribute("free",free);
        }
        return page(model,"catalogo/resource-detail","Detalle del recurso");
    }
}
