package com.oneIed.Controller;

import com.oneIed.Entity.Method;
import com.oneIed.services.JavaMethodCalls;
import com.oneIed.services.JavaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class JavaController {

    @Autowired
    private JavaService javaService;

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file")MultipartFile file) throws IOException {
        String result = javaService.upload(file);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @GetMapping("/run")
    public ResponseEntity<String> runJavacode(@RequestParam("fileAvailable")  boolean fileAvailable , @RequestBody String code)
    {
        String res = "";
        if("".equals(code) && !fileAvailable)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please provide code or uploade file");
        }else if(fileAvailable)
        {
            res  =  javaService.prepareRunJavaCode();
        }else
        {
            res = javaService.runJavaCode(code);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }



    @GetMapping("/test")
    public String testing(){
        return "Working";
    }

}
