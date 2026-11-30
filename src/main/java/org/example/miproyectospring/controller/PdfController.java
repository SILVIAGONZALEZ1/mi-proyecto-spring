package org.example.miproyectospring.controller;

import org.example.miproyectospring.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    @PostMapping("/unir")
    public ResponseEntity<byte[]> unir(@RequestParam("archivos") List<MultipartFile> archivos) {
        try {
            byte[] pdfResultado = pdfService.unirPdfs(archivos);
            return construirRespuestaPdf(pdfResultado, "unido.pdf");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/jpg-a-pdf")
    public ResponseEntity<byte[]> jpgAPdf(@RequestParam("archivos") List<MultipartFile> imagenes) {
        try {
            byte[] pdfResultado = pdfService.imagenesAPdf(imagenes);
            return construirRespuestaPdf(pdfResultado, "imagenes.pdf");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/dividir")
    public ResponseEntity<byte[]> dividir(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam("pagina") int pagina) {
        try {
            byte[] pdfResultado = pdfService.extraerPagina(archivo, pagina);
            return construirRespuestaPdf(pdfResultado, "pagina_" + pagina + ".pdf");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    private ResponseEntity<byte[]> construirRespuestaPdf(byte[] contenido, String nombreArchivo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }
}

