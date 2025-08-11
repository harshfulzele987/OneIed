package com.oneIed.Controller;

import com.oneIed.Entity.Violation;
import com.oneIed.services.PmdAnalyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/pmd")
public class PmdController {

    @Autowired
    private PmdAnalyzer pmdAnalyzer;

    @PostMapping("/getReport")
    public ResponseEntity<Violation> getReport(@RequestParam("file")MultipartFile file){
        File tempFile = null;
        try {
            tempFile = File.createTempFile("upload-", ".java");
            file.transferTo(tempFile);
            Violation result = pmdAnalyzer.analyzeFile(tempFile);

            tempFile.delete();
            return ResponseEntity.status(HttpStatus.OK).body(result);

        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
