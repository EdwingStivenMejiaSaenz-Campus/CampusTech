package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
@Controller @RequestMapping("/admin")
public class AdminController extends BaseController {
    @Autowired ResourceRepository resources;
    @Autowired CategoryRepository categories;
    @Autowired PasswordEncoder passwordEncoder;
    @GetMapping("/usuarios") String usersPage(Model model){
        model.addAttribute("users",users.findAll());return page(model,"admin/users","Usuarios y permisos");
    }
    @GetMapping("/usuarios/nuevo") String userNew(Model model){
        model.addAttribute("editingUser",new UserAccount());model.addAttribute("roles",Role.values());
        return page(model,"admin/user-form","Nuevo usuario");
    }
    @GetMapping("/usuarios/{id}/editar") String userEdit(@PathVariable Long id,Model model){
        var found=users.findById(id);if(found.isEmpty())return "redirect:/admin/usuarios";
        model.addAttribute("editingUser",found.get());model.addAttribute("roles",Role.values());
        return page(model,"admin/user-form","Editar usuario");
    }
    @PostMapping("/usuarios/guardar") String userSave(@RequestParam(required=false) Long id,
           @RequestParam String fullName,@RequestParam String email,@RequestParam(required=false) String password,
           @RequestParam Role role,RedirectAttributes flash){
        if(fullName.trim().isBlank()||!email.contains("@"))return fail(flash,"/admin/usuarios","Nombre y correo válidos son obligatorios.");
        String normalized=email.trim().toLowerCase(Locale.ROOT);
        if(users.findByEmailIgnoreCase(normalized).filter(u->id==null||!u.getId().equals(id)).isPresent())
            return fail(flash,"/admin/usuarios","Ese correo ya está registrado.");
        UserAccount u=id==null?new UserAccount():users.findById(id).orElse(null);
        if(u==null)return fail(flash,"/admin/usuarios","Usuario no encontrado.");
        if(id==null&&(password==null||password.length()<8))return fail(flash,"/admin/usuarios","La contraseña inicial debe tener al menos 8 caracteres.");
        u.setFullName(fullName.trim());u.setEmail(normalized);u.setRole(role);
        if(password!=null&&!password.isBlank()){
            if(password.length()<8)return fail(flash,"/admin/usuarios","La contraseña debe tener al menos 8 caracteres.");
            u.setPasswordHash(passwordEncoder.encode(password));
        }
        users.save(u);audit(id==null?"CREAR_USUARIO":"EDITAR_USUARIO","Usuario",u.getId(),"Cuenta institucional actualizada");
        return ok(flash,"/admin/usuarios","Usuario guardado correctamente.");
    }
    @PostMapping("/usuarios/{id}/estado") String toggleUser(@PathVariable Long id,RedirectAttributes flash){
        var found=users.findById(id);if(found.isEmpty())return fail(flash,"/admin/usuarios","Usuario no encontrado.");
        UserAccount u=found.get();if(u.getId().equals(current().getId()))return fail(flash,"/admin/usuarios","No puedes desactivar tu propia cuenta.");
        u.setActive(!u.isActive());users.save(u);audit("CAMBIAR_ESTADO","Usuario",id,"Estado activo: "+u.isActive());
        return ok(flash,"/admin/usuarios","Estado actualizado.");
    }
    @GetMapping("/categorias") String catList(Model model){
        model.addAttribute("categories",categories.findAllByOrderByNameAsc());
        return page(model,"admin/categories","Categorías");
    }
    @PostMapping("/categorias/guardar") String catSave(@RequestParam(required=false) Long id,
            @RequestParam String name,@RequestParam(defaultValue="") String description,RedirectAttributes flash){
        if(name.trim().isBlank())return fail(flash,"/admin/categorias","Ingresa el nombre de la categoría.");
        if(categories.findByNameIgnoreCase(name.trim()).filter(c->id==null||!c.getId().equals(id)).isPresent())
            return fail(flash,"/admin/categorias","Esa categoría ya existe.");
        Category c=id==null?new Category():categories.findById(id).orElse(null);
        if(c==null)return fail(flash,"/admin/categorias","Categoría no encontrada.");
        c.setName(name.trim());c.setDescription(description.trim());categories.save(c);
        audit("GUARDAR_CATEGORIA","Categoria",c.getId(),"Catálogo actualizado");
        return ok(flash,"/admin/categorias","Categoría guardada.");
    }
    @GetMapping("/recursos") String resourceList(Model model){
        model.addAttribute("resources",resources.findAllByOrderByNameAsc());return page(model,"admin/admin-resources","Administrar recursos");
    }
    @GetMapping("/recursos/nuevo") String resourceNew(Model model){
        model.addAttribute("editingResource",new Resource());resourceFormOptions(model);
        return page(model,"admin/resource-form","Nuevo recurso");
    }
    @GetMapping("/recursos/{id}/editar") String resourceEdit(@PathVariable Long id,Model model){
        var found=resources.findById(id);if(found.isEmpty())return "redirect:/admin/recursos";
        model.addAttribute("editingResource",found.get());resourceFormOptions(model);
        return page(model,"admin/resource-form","Editar recurso");
    }
    private void resourceFormOptions(Model model){
        model.addAttribute("categories",categories.findAllByOrderByNameAsc());
        model.addAttribute("managers",users.findByRoleAndActiveTrueOrderByFullNameAsc(Role.LAB_MANAGER));
        model.addAttribute("types",ResourceType.values());model.addAttribute("statuses",ResourceStatus.values());
    }
    @PostMapping("/recursos/guardar") String resourceSave(@RequestParam(required=false) Long id,
            @RequestParam String code,@RequestParam String name,@RequestParam(defaultValue="") String description,
            @RequestParam ResourceType type,@RequestParam ResourceStatus status,
            @RequestParam(defaultValue="") String location,@RequestParam Long categoryId,
            @RequestParam(required=false) Long managerId,RedirectAttributes flash){
        if(code.isBlank()||name.isBlank())return fail(flash,"/admin/recursos","Código y nombre obligatorios.");
        if(resources.findByCodeIgnoreCase(code.trim()).filter(r->id==null||!r.getId().equals(id)).isPresent())
            return fail(flash,"/admin/recursos","Ya existe un recurso con ese código.");
        var category=categories.findById(categoryId);if(category.isEmpty())return fail(flash,"/admin/recursos","Categoría inválida.");
        UserAccount manager=managerId==null?null:users.findById(managerId).orElse(null);
        if(manager!=null&&(manager.getRole()!=Role.LAB_MANAGER||!manager.isActive()))
            return fail(flash,"/admin/recursos","Encargado no válido.");
        Resource r=id==null?new Resource():resources.findById(id).orElse(null);
        if(r==null)return fail(flash,"/admin/recursos","Recurso no encontrado.");
        r.setCode(code.trim().toUpperCase(Locale.ROOT));r.setName(name.trim());r.setDescription(description.trim());
        r.setType(type);r.setStatus(status);r.setLocation(location.trim());r.setCategory(category.get());r.setManager(manager);
        resources.save(r);audit(id==null?"CREAR_RECURSO":"EDITAR_RECURSO","Recurso",r.getId(),"Datos de catálogo actualizados");
        return ok(flash,"/admin/recursos","Recurso guardado correctamente.");
    }
    @PostMapping("/recursos/{id}/retirar") String resourceRetire(@PathVariable Long id,RedirectAttributes flash){
        var found=resources.findById(id);if(found.isEmpty())return fail(flash,"/admin/recursos","Recurso no encontrado.");
        found.get().setStatus(ResourceStatus.INACTIVO);resources.save(found.get());
        audit("RETIRAR_RECURSO","Recurso",id,"Recurso inactivo; historial preservado");
        return ok(flash,"/admin/recursos","Recurso retirado del catálogo público.");
    }
    @GetMapping("/auditoria") String logList(Model model){
        model.addAttribute("records",logs.findTop100ByOrderByOccurredAtDesc());return page(model,"auditoria/logs","Registro de actividades");
    }
}
