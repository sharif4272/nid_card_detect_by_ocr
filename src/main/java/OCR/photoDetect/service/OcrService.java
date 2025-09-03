package OCR.photoDetect.service;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OcrService {

    public Map<String, String> parseNidText(String ocrText) {
        Map<String, String> data = new HashMap<>();

        // Name
        Pattern namePattern = Pattern.compile("Name[: ]+([A-Z ]+)");
        Matcher nameMatcher = namePattern.matcher(ocrText);
        if (nameMatcher.find()) {
            data.put("name", nameMatcher.group(1).trim());
        }

        // Father
        Pattern fatherPattern = Pattern.compile("Father[: ]+([A-Z ]+)");
        Matcher fatherMatcher = fatherPattern.matcher(ocrText);
        if (fatherMatcher.find()) {
            data.put("fatherName", fatherMatcher.group(1).trim());
        }

        // Mother
        Pattern motherPattern = Pattern.compile("Mother[: ]+([A-Z ]+)");
        Matcher motherMatcher = motherPattern.matcher(ocrText);
        if (motherMatcher.find()) {
            data.put("motherName", motherMatcher.group(1).trim());
        }

        // DOB
        Pattern dobPattern = Pattern.compile("Date of Birth[: ]+(\\d{2} \\w{3} \\d{4})");
        Matcher dobMatcher = dobPattern.matcher(ocrText);
        if (dobMatcher.find()) {
            data.put("dob", dobMatcher.group(1).trim());
        }

        // NID
        Pattern nidPattern = Pattern.compile("NID No[: ]+([0-9 ]+)");
        Matcher nidMatcher = nidPattern.matcher(ocrText);
        if (nidMatcher.find()) {
            data.put("nidNumber", nidMatcher.group(1).replace(" ", "").trim());
        }

        return data;
    }
}
