package com.oneIed.Controller;

import com.oneIed.Entity.Method;
import com.oneIed.services.JavaMethodCalls;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/hierarchy")
public class JavaMethodCallController {

    @Autowired
    private JavaMethodCalls javaMethodCalls;

    @PostMapping("/upload")
    public ResponseEntity<String> uplodeHierarchyFiles(@RequestParam("file") MultipartFile file)
    {
        String result =  javaMethodCalls.uplodeFiles(file);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @GetMapping("/getMethod")
    public ResponseEntity<List<Method>> getMethodCalls()
    {
        List<Method> result =  javaMethodCalls.finalResult();
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }
}
