package codefive.pdf.controller;

import codefive.pdf.dto.LetterRequest;
import codefive.pdf.service.LetterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LetterController {

    private final LetterService letterService;

    // Inyección vía constructor
    public LetterController(LetterService letterService) {
        this.letterService = letterService;
    }

    @PostMapping("/letter")
    public ResponseEntity<Map<String, String>> generateLetter(@RequestBody LetterRequest request) {
        try {
            String rutaArchivo = letterService.generateLetter(request);
            Map<String, String> response = new HashMap<>();
            response.put("rutaArchivo", rutaArchivo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}