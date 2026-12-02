package com.campustech;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:campustech_smoke;DB_CLOSE_DELAY=-1") @AutoConfigureMockMvc
class CampusTechSmokeTest {
    @Autowired MockMvc mvc;
    @Test void landingPublica() throws Exception {mvc.perform(get("/")).andExpect(status().isOk());}
    @Test void accesoAnonimoRedirige() throws Exception {mvc.perform(get("/admin/usuarios")).andExpect(status().is3xxRedirection());}
    @Test @WithMockUser(username="estudiante@campustech.test",roles="STUDENT")
    void estudianteNoAdministraUsuarios() throws Exception {mvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());}
    @Test @WithMockUser(username="estudiante@campustech.test",roles="STUDENT")
    void estudiantePuedeConsultarCatalogo() throws Exception {mvc.perform(get("/catalogo")).andExpect(status().isOk());}
    @Test @WithMockUser(username="admin@campustech.test",roles="ADMIN")
    void administradorAccedeUsuarios() throws Exception {mvc.perform(get("/admin/usuarios")).andExpect(status().isOk());}
}
