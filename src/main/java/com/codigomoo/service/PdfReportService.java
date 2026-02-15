//package com.codigomoo.service;
//
//import java.io.InputStream;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Service;
//
//import com.codigomoo.model.Activity;
//
//import net.sf.jasperreports.engine.JasperCompileManager;
//import net.sf.jasperreports.engine.JasperExportManager;
//import net.sf.jasperreports.engine.JasperFillManager;
//import net.sf.jasperreports.engine.JasperPrint;
//import net.sf.jasperreports.engine.JasperReport;
//import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
//
//@Service
//public class PdfReportService {
//
//	public byte[] buildPlanPdf(String mesTitulo, List<Activity> activities) {
//	    try {
//	      ClassPathResource jrxml = new ClassPathResource("reports/plan_trabajo.jrxml");
//
//	      try (InputStream in = jrxml.getInputStream()) {
//	        JasperReport report = JasperCompileManager.compileReport(in);
//
//	        Map<String, Object> params = new HashMap<>();
//	        params.put("MES_TITULO", mesTitulo);
//
//	        JRBeanCollectionDataSource ds = new JRBeanCollectionDataSource(activities);
//
//	        JasperPrint print = JasperFillManager.fillReport(report, params, ds);
//
//	        return JasperExportManager.exportReportToPdf(print);
//	      }
//	    } catch (Exception e) {
//	      throw new RuntimeException("Error generating PDF", e);
//	    }
//	  }
//}

package com.codigomoo.service;

import java.io.ByteArrayOutputStream;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine; // Usa spring5 si tu Spring Boot es < 3.0
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.codigomoo.dto.MonthSection;
import com.codigomoo.model.Activity;

@Service
public class PdfReportService {

    private final SpringTemplateEngine templateEngine;

    public PdfReportService(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public byte[] buildPlanPdf(String mesTitulo, List<Activity> activities) {
        // 1. Crear el contexto de Thymeleaf (las variables que usa tu HTML)
        Context context = new Context();
        
        // "nombreMes" coincide con th:text="${nombreMes}" en tu HTML
        context.setVariable("nombreMes", mesTitulo); 
        
        // "actividades" coincide con th:each="item : ${actividades}" en tu HTML
        context.setVariable("actividades", activities);

        // 2. Procesar el HTML: Reemplaza variables por datos reales
        // IMPORTANTE: Asegúrate de que tu archivo se llame 'reporte_conquistadores.html'
        // y esté en src/main/resources/templates/
        String htmlContent = templateEngine.process("reporte_conquistadores", context);

        // 3. Convertir ese HTML (String) a PDF (byte[])
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            
            // Renderizado rápido
            builder.useFastMode(); 
            
            // Le pasamos el HTML procesado
            // El segundo parámetro es la URL base (útil si tuvieras imágenes locales, aquí lo dejamos vacío)
            builder.withHtmlContent(htmlContent, ""); 
            
            builder.toStream(os);
            builder.run();
            
            return os.toByteArray();
        } catch (Exception e) {
            // Manejo básico de errores, podrías loguear el error aquí
            throw new RuntimeException("Error al generar el PDF del plan de trabajo", e);
        }
    }
    
    
    public byte[] buildYearPlanPdf(Integer year, List<Activity> allActivities) {

        // 1) Agrupar por mes (1-12)
        Map<Integer, List<Activity>> byMonth = allActivities.stream()
            .collect(Collectors.groupingBy(Activity::getMonth, TreeMap::new, Collectors.toList()));

        // 2) Armar 12 secciones (aunque no haya actividades)
        Locale esMX = new Locale("es", "MX");
        List<MonthSection> months = IntStream.rangeClosed(1, 12)
            .mapToObj(m -> {
                String titulo = Month.of(m).getDisplayName(TextStyle.FULL, esMX).toUpperCase();//+ " " + year;
                List<Activity> list = byMonth.getOrDefault(m, List.of());
                return new MonthSection(m, titulo, list);
            })
            .toList();

        // 3) Thymeleaf
        Context context = new Context();
        context.setVariable("year", year);
        context.setVariable("months", months);

        String html = templateEngine.process("reporte_conquistadores_anual", context);

        // 4) HTML -> PDF
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, "");
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF anual", e);
        }
    }

}
