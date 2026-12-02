package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
public abstract class BaseController {
    @Autowired protected UserAccountRepository users;
    @Autowired protected ActivityLogRepository logs;
    protected UserAccount current() {
        String email=SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByEmailIgnoreCase(email).orElseThrow();
    }
    protected void audit(String action,String type,Long id,String details){
        ActivityLog log=new ActivityLog();log.setActor(current());log.setAction(action);
        log.setEntityType(type);log.setEntityId(id);log.setDetails(details);
        logs.save(log);
    }
    protected String ok(RedirectAttributes flash,String url,String msg){flash.addFlashAttribute("success",msg);return "redirect:"+url;}
    protected String fail(RedirectAttributes flash,String url,String msg){flash.addFlashAttribute("error",msg);return "redirect:"+url;}
    /** Devuelve la plantilla Thymeleaf especifica de la ruta MVC. */
    protected String page(Model model, String view, String title) {
        // La clave corta solo se usa para destacar el enlace activo del menu.
        model.addAttribute("page", view.substring(view.lastIndexOf('/') + 1));
        model.addAttribute("title", title);
        return view;
    }
}
