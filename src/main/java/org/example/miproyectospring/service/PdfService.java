package org.example.miproyectospring.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class PdfService {

    // 1. Unir múltiples archivos PDF en uno solo
    public byte[] unirPdfs(List<MultipartFile> archivos) throws IOException {
        PDFMergerUtility merger = new PDFMergerUtility();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        merger.setDestinationStream(salida);

        for (MultipartFile archivo : archivos) {
            // PDFBox 3.x usa RandomAccessReadBuffer para leer flujos en memoria
            merger.addSource(new RandomAccessReadBuffer(archivo.getInputStream()));
        }

        merger.mergeDocuments(null);
        return salida.toByteArray();
    }

    // 2. Convertir una o varias imágenes (JPG/PNG) a un único PDF
    public byte[] imagenesAPdf(List<MultipartFile> imagenes) throws IOException {
        try (PDDocument documento = new PDDocument();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            for (MultipartFile imgFile : imagenes) {
                PDImageXObject imagen = PDImageXObject.createFromByteArray(
                        documento, imgFile.getBytes(), imgFile.getOriginalFilename());

                // Crear una página A4
                PDPage pagina = new PDPage(PDRectangle.A4);
                documento.addPage(pagina);

                // Calcular escala para que la imagen entre en la hoja A4 sin deformarse
                float anchoPagina = pagina.getMediaBox().getWidth() - 40; // márgenes de 20
                float altoPagina = pagina.getMediaBox().getHeight() - 40;
                float escala = Math.min(anchoPagina / imagen.getWidth(), altoPagina / imagen.getHeight());

                float anchoFinal = imagen.getWidth() * escala;
                float altoFinal = imagen.getHeight() * escala;
                float x = (pagina.getMediaBox().getWidth() - anchoFinal) / 2;
                float y = (pagina.getMediaBox().getHeight() - altoFinal) / 2;

                try (PDPageContentStream contenido = new PDPageContentStream(documento, pagina)) {
                    contenido.drawImage(imagen, x, y, anchoFinal, altoFinal);
                }
            }

            documento.save(salida);
            return salida.toByteArray();
        }
    }

    // 3. Extraer una página específica de un PDF (Dividir)
    public byte[] extraerPagina(MultipartFile archivo, int numeroPagina) throws IOException {
        try (PDDocument docOriginal = Loader.loadPDF(archivo.getBytes());
             PDDocument docNuevo = new PDDocument();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            // Validar que la página exista (el usuario ingresa desde 1, Java cuenta desde 0)
            int indice = numeroPagina - 1;
            if (indice < 0 || indice >= docOriginal.getNumberOfPages()) {
                throw new IllegalArgumentException("Número de página fuera de rango.");
            }

            docNuevo.addPage(docOriginal.getPage(indice));
            docNuevo.save(salida);
            return salida.toByteArray();
        }
    }
}
