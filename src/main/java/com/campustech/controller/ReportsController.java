package com.campustech.controller;
import com.campustech.model.*;
import com.campustech.repository.*;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
@Controller @RequestMapping("/coordinacion")
public class ReportsController extends BaseController {
    @Autowired ResourceRepository resources;
    @Autowired BookingRepository bookings;
    @Autowired LoanRepository loans;
    @GetMapping String home(Model model){
        model.addAttribute("resourceCount",resources.count());
        model.addAttribute("availableCount",resources.findAll().stream().filter(r->r.getStatus()==ResourceStatus.DISPONIBLE).count());
        model.addAttribute("pendingCount",bookings.findAll().stream().filter(b->b.getStatus()==BookingStatus.PENDIENTE).count());
        model.addAttribute("loanCount",loans.findAll().stream().filter(l->l.getStatus()==LoanStatus.EN_CURSO).count());
        model.addAttribute("recentBookings",bookings.findAllByOrderByCreatedAtDesc().stream().limit(12).toList());
        return page(model,"coordinacion/coordination","Indicadores académicos");
    }
    private List<Booking> filtered(LocalDate from,LocalDate to,BookingStatus status){
        return bookings.findAllByOrderByCreatedAtDesc().stream().filter(b->
            (from==null || !b.getStartAt().toLocalDate().isBefore(from)) &&
            (to==null || !b.getStartAt().toLocalDate().isAfter(to)) &&
            (status==null || b.getStatus()==status)).toList();
    }
    @GetMapping("/reportes") String reports(Model model,
         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
         @RequestParam(required=false) BookingStatus status){
        model.addAttribute("bookings",filtered(from,to,status));model.addAttribute("from",from);
        model.addAttribute("to",to);model.addAttribute("selectedStatus",status);
        model.addAttribute("states",BookingStatus.values());
        return page(model,"coordinacion/reports","Informes y exportación");
    }
    @GetMapping("/exportar") void export(HttpServletResponse response,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(required=false) BookingStatus status) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition","attachment; filename=CampusTech_Reporte.xlsx");
        try(Workbook book=new XSSFWorkbook()){
            Sheet sheet=book.createSheet("Reservas");
            Row header=sheet.createRow(0);
            String[] titles={"ID","Recurso","Código","Solicitante","Fecha inicio","Fecha fin","Estado","Motivo"};
            for(int i=0;i<titles.length;i++)header.createCell(i).setCellValue(titles[i]);
            int rowNumber=1;
            for(Booking b:filtered(from,to,status)){
                Row r=sheet.createRow(rowNumber++);
                r.createCell(0).setCellValue(b.getId());r.createCell(1).setCellValue(b.getResource().getName());
                r.createCell(2).setCellValue(b.getResource().getCode());
                r.createCell(3).setCellValue(b.getRequester().getFullName());
                r.createCell(4).setCellValue(b.getStartAt().toString());r.createCell(5).setCellValue(b.getEndAt().toString());
                r.createCell(6).setCellValue(b.getStatus().name());r.createCell(7).setCellValue(b.getMotive());
            }
            for(int i=0;i<titles.length;i++)sheet.setColumnWidth(i,i==7?14000:6500);
            book.write(response.getOutputStream());
        }
    }
    @GetMapping("/auditoria") String audits(Model model){
        model.addAttribute("records",logs.findTop100ByOrderByOccurredAtDesc());return page(model,"auditoria/logs","Registro de actividades");
    }
}
