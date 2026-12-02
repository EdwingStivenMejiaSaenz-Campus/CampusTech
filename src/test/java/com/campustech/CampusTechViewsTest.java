package com.campustech;

import com.campustech.repository.ResourceRepository;
import com.campustech.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:campustech_views;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CampusTechViewsTest {
    @Autowired MockMvc mvc;
    @Autowired ResourceRepository resources;
    @Autowired UserAccountRepository users;

    private void page(String url, String template) throws Exception {
        String key = template.substring(template.lastIndexOf('/') + 1);
        mvc.perform(get(url))
            .andExpect(status().isOk())
            .andExpect(view().name(template))
            .andExpect(content().string(containsString("data-view=\"" + key + "\"")))
            .andExpect(content().string(containsString("id=\"sidebar\"")));
    }

    @Test void publicViews() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("landing"));
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
    }

    @Test @WithMockUser(username="estudiante@campustech.test", roles="STUDENT")
    void studentViews() throws Exception {
        long resourceId = resources.findAll().getFirst().getId();
        page("/panel", "panel/dashboard");
        page("/catalogo", "catalogo/catalog");
        page("/catalogo/" + resourceId, "catalogo/resource-detail");
        page("/reservas", "reservas/my-bookings");
        page("/reservas/nueva", "reservas/new-booking");
        page("/denegado", "errores/denied");
    }

    @Test @WithMockUser(username="docente@campustech.test", roles="TEACHER")
    void teacherViews() throws Exception {
        page("/panel", "panel/dashboard");
        page("/reservas", "reservas/my-bookings");
        page("/reservas/nueva", "reservas/new-booking");
    }

    @Test @WithMockUser(username="admin@campustech.test", roles="ADMIN")
    void adminViews() throws Exception {
        page("/panel", "panel/dashboard");
        long userId = users.findAll().getFirst().getId();
        long resourceId = resources.findAll().getFirst().getId();
        page("/admin/usuarios", "admin/users");
        page("/admin/usuarios/nuevo", "admin/user-form");
        page("/admin/usuarios/" + userId + "/editar", "admin/user-form");
        page("/admin/categorias", "admin/categories");
        page("/admin/recursos", "admin/admin-resources");
        page("/admin/recursos/nuevo", "admin/resource-form");
        page("/admin/recursos/" + resourceId + "/editar", "admin/resource-form");
        page("/admin/auditoria", "auditoria/logs");
    }

    @Test @WithMockUser(username="encargado@campustech.test", roles="LAB_MANAGER")
    void managerViews() throws Exception {
        page("/panel", "panel/dashboard");
        page("/gestion/recursos", "gestion/manager-resources");
        page("/gestion/reservas", "gestion/manager-bookings");
        page("/gestion/prestamos", "gestion/manager-loans");
        page("/gestion/novedades", "gestion/incidents");
        page("/gestion/qr/token-inexistente", "gestion/qr-verify");
    }

    @Test @WithMockUser(username="coordinador@campustech.test", roles="COORDINATOR")
    void coordinatorViews() throws Exception {
        page("/panel", "panel/dashboard");
        page("/coordinacion", "coordinacion/coordination");
        page("/coordinacion/reportes", "coordinacion/reports");
        page("/coordinacion/auditoria", "auditoria/logs");
    }
}
