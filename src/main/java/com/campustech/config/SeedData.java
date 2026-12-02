package com.campustech.config;

import com.campustech.model.UserAccount;
import com.campustech.model.Role;
import com.campustech.model.Category;
import com.campustech.model.Resource;
import com.campustech.model.ResourceType;
import com.campustech.model.ResourceStatus;
import com.campustech.model.Booking;
import com.campustech.model.BookingStatus;

import com.campustech.repository.UserAccountRepository;
import com.campustech.repository.CategoryRepository;
import com.campustech.repository.ResourceRepository;
import com.campustech.repository.BookingRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
public class SeedData {

    @Bean
    public CommandLineRunner initializeCampusTech(
            UserAccountRepository users,
            CategoryRepository categories,
            ResourceRepository resources,
            BookingRepository bookings,
            PasswordEncoder encoder,
            PlatformTransactionManager transactionManager) {

        return args -> {

            TransactionTemplate transaction =
                    new TransactionTemplate(transactionManager);

            transaction.executeWithoutResult(status -> {

                // Evitar duplicar los datos existentes.
                if (users.count() != 0) {
                    return;
                }

                LocalDateTime now = LocalDateTime.now()
                        .withSecond(0)
                        .withNano(0);

                // ========================================
                // USUARIOS
                // ========================================

                user(
                        users, encoder,
                        "Administración CampusTech",
                        "admin@campustech.test",
                        Role.ADMIN
                );

                UserAccount student = user(
                        users, encoder,
                        "Daniela Torres (demo)",
                        "estudiante@campustech.test",
                        Role.STUDENT
                );

                UserAccount teacher = user(
                        users, encoder,
                        "Julián Rivera (demo)",
                        "docente@campustech.test",
                        Role.TEACHER
                );

                UserAccount manager = user(
                        users, encoder,
                        "Laura Mejía (demo)",
                        "encargado@campustech.test",
                        Role.LAB_MANAGER
                );

                user(
                        users, encoder,
                        "Camila Díaz (demo)",
                        "coordinador@campustech.test",
                        Role.COORDINATOR
                );

                // ========================================
                // CATEGORÍAS
                // ========================================

                Category labs = category(
                        categories,
                        "Laboratorios",
                        "Espacios de experimentación y práctica"
                );

                Category rooms = category(
                        categories,
                        "Aulas y salas",
                        "Salones de apoyo académico"
                );

                Category computers = category(
                        categories,
                        "Computadores",
                        "Equipos informáticos para préstamo"
                );

                Category audiovisual = category(
                        categories,
                        "Audiovisuales",
                        "Proyectores y equipos multimedia"
                );

                // ========================================
                // RECURSOS
                // ========================================

                Resource labA = resource(
                        resources,
                        "ESP-101",
                        "Laboratorio de software",
                        "Laboratorio con computadores para prácticas de programación.",
                        ResourceType.ESPACIO,
                        "Bloque B - Piso 2",
                        labs,
                        manager
                );

                Resource labB = resource(
                        resources,
                        "ESP-102",
                        "Laboratorio de redes",
                        "Prácticas de conectividad y arquitectura de redes.",
                        ResourceType.ESPACIO,
                        "Bloque C - Piso 1",
                        labs,
                        manager
                );

                resource(
                        resources,
                        "ESP-103",
                        "Sala de reuniones",
                        "Espacio de trabajo colaborativo.",
                        ResourceType.ESPACIO,
                        "Bloque A - Piso 3",
                        rooms,
                        manager
                );

                Resource pc = resource(
                        resources,
                        "EQ-201",
                        "Portátil Lenovo ThinkPad",
                        "Equipo de apoyo para proyectos académicos.",
                        ResourceType.EQUIPO,
                        "Bodega TIC - Estante 1",
                        computers,
                        manager
                );

                resource(
                        resources,
                        "EQ-202",
                        "Portátil Dell Latitude",
                        "Equipo portátil para clases y talleres.",
                        ResourceType.EQUIPO,
                        "Bodega TIC - Estante 1",
                        computers,
                        manager
                );

                resource(
                        resources,
                        "EQ-301",
                        "Proyector Epson",
                        "Proyector portátil para presentaciones.",
                        ResourceType.EQUIPO,
                        "Bodega audiovisual",
                        audiovisual,
                        manager
                );

                resource(
                        resources,
                        "EQ-303",
                        "Cámara web Logitech",
                        "Cámara para clases virtuales.",
                        ResourceType.EQUIPO,
                        "Bodega audiovisual",
                        audiovisual,
                        manager
                );

                // ========================================
                // RESERVA APROBADA
                // ========================================

                Booking approved = new Booking();

                approved.setRequester(teacher);
                approved.setResource(pc);
                approved.setCreatedAt(now.minusHours(3));
                approved.setStartAt(now.minusHours(1));
                approved.setEndAt(now.plusHours(3));
                approved.setMotive(
                        "Clase de prototipado (datos de demostración)"
                );
                approved.setStatus(BookingStatus.APROBADA);
                approved.setDecidedBy(manager);
                approved.setDecidedAt(now.minusHours(2));
                approved.setQrToken(UUID.randomUUID().toString());

                bookings.save(approved);

                // ========================================
                // PRIMERA RESERVA PENDIENTE
                // ========================================

                Booking pending = new Booking();

                pending.setRequester(student);
                pending.setResource(labA);
                pending.setCreatedAt(now);

                pending.setStartAt(
                        now.plusDays(1)
                                .withHour(9)
                                .withMinute(0)
                );

                pending.setEndAt(
                        now.plusDays(1)
                                .withHour(11)
                                .withMinute(0)
                );

                pending.setMotive(
                        "Trabajo en equipo de programación (demo)"
                );

                pending.setStatus(BookingStatus.PENDIENTE);

                bookings.save(pending);

                // ========================================
                // SEGUNDA RESERVA PENDIENTE
                // ========================================

                Booking another = new Booking();

                another.setRequester(student);
                another.setResource(labB);
                another.setCreatedAt(now);

                another.setStartAt(
                        now.plusDays(2)
                                .withHour(14)
                                .withMinute(0)
                );

                another.setEndAt(
                        now.plusDays(2)
                                .withHour(16)
                                .withMinute(0)
                );

                another.setMotive(
                        "Práctica de redes (demo)"
                );

                another.setStatus(BookingStatus.PENDIENTE);

                bookings.save(another);

                System.out.println(
                        "CampusTech: datos de demostración cargados correctamente."
                );
            });
        };
    }

    // ========================================
    // CREAR USUARIOS
    // ========================================

    private UserAccount user(
            UserAccountRepository repo,
            PasswordEncoder encoder,
            String name,
            String email,
            Role role) {

        return repo.findByEmailIgnoreCase(email)
                .orElseGet(() -> {

                    UserAccount u = new UserAccount();

                    u.setFullName(name);
                    u.setEmail(email);
                    u.setRole(role);
                    u.setActive(true);
                    u.setCreatedAt(LocalDateTime.now());

                    u.setPasswordHash(
                            encoder.encode("Campus123*")
                    );

                    return repo.save(u);
                });
    }

    // ========================================
    // CREAR CATEGORÍAS
    // ========================================

    private Category category(
            CategoryRepository repo,
            String name,
            String description) {

        return repo.findByNameIgnoreCase(name)
                .orElseGet(() -> {

                    Category c = new Category();

                    c.setName(name);
                    c.setDescription(description);

                    return repo.save(c);
                });
    }

    // ========================================
    // CREAR RECURSOS
    // ========================================

    private Resource resource(
            ResourceRepository repo,
            String code,
            String name,
            String description,
            ResourceType type,
            String location,
            Category cat,
            UserAccount owner) {

        return repo.findByCodeIgnoreCase(code)
                .orElseGet(() -> {

                    Resource r = new Resource();

                    r.setCode(code);
                    r.setName(name);
                    r.setDescription(description);
                    r.setType(type);
                    r.setStatus(ResourceStatus.DISPONIBLE);
                    r.setLocation(location);
                    r.setCategory(cat);
                    r.setManager(owner);

                    return repo.save(r);
                });
    }
}