package OCR.photoDetect.controller;

import OCR.photoDetect.service.OcrService;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
//@CrossOrigin(origins = "http://localhost:3000") // Allow frontend
//@RequestMapping("/api/ocr")
public class OcrController {



    @Autowired
    private OcrService parserService;

    @GetMapping(value = "/")
    public String index() {
        return "ocrDetect";
    }



    @PostMapping("/api/ocr/upload")
    @ResponseBody
    public ResponseEntity<Map<String, String>> extractNidInfo(@RequestParam("file") MultipartFile file) {
        try {
            // Save uploaded file temporarily
            File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename());
            file.transferTo(convFile);

            // 🔹 Read and rewrite image as PNG (avoids JFIF APP0 error)
            BufferedImage image = ImageIO.read(convFile);
            File cleanFile = new File(convFile.getParent(), "clean_" + System.currentTimeMillis() + ".png");
            ImageIO.write(image, "png", cleanFile);

            // 🔹 Run OCR on cleaned image
            ITesseract instance = new Tesseract();
            instance.setDatapath("C:/Program Files/Tesseract-OCR/tessdata"); // adjust path
            instance.setLanguage("eng");

            String ocrText = instance.doOCR(cleanFile);

            // 🔹 Parse OCR text
            Map<String, String> result = parserService.parseNidText(ocrText);

            // Add raw text for debugging
            result.put("rawText", ocrText);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
