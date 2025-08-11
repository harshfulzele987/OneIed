package com.oneIed.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//TODO : if Someone trying to shut down machine or try access security information
//         restrict it. Scan the file and identify such code.
//            Even if code take more than 5 sec don't run it.

//TODO: I want someting like if pass file run it .
// if pass code itslef run it.
// option like upload / write code.


@Service
public class JavaService {

    // TODO: Adding logging line redundant make something glocal logging.
    private static final Logger logger = LoggerFactory.getLogger(JavaService.class);

    String[] forbiddenPatterns = {
            "Runtime.getRuntime()", "System.exit", "ProcessBuilder", "java.io.File", "java.nio.file", "Files.delete",
            "shutdown", "halt", "exec", "getenv", "setSecurityManager"
    };

    public String upload(MultipartFile file) {
        logger.info("file" + file);
        try {
            Path mainJavaPath = Paths.get("userCode/Main.java");
            Files.createDirectories(mainJavaPath.getParent());

            // Overwrite Main.java with the uploaded file's content
            Files.write(mainJavaPath, file.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            return "file uploading error occured";
        }
        return "file Uploaded successfully";
    }

    public String prepareRunJavaCode() {
        String code = "";
        String result = "";
        boolean validCode = true;

        code = getLocalFile();
        for (String st : forbiddenPatterns) {
            if (code.contains(st)) {
                validCode = false;
            }
        }
        if (validCode) {
            result = runJavaCode(code);
        }

        return result;
    }

    public String runJavaCode(String code) {
        String className = getClassName(code);
        String fileName = className + ".java";
        String output = "";
        String errors = "";
        try {
            Path baseDir = Paths.get("javacode", "file");
            Files.createDirectories(baseDir);

            //Create the Java file under javacode/file/
            Path javaFile = baseDir.resolve(fileName);
            Files.write(javaFile, code.getBytes(StandardCharsets.UTF_8));

            logger.info("actual file -->" + fileName);

            //Compile
            ProcessBuilder compile = new ProcessBuilder("javac", fileName);
            compile.directory(baseDir.toFile());
            Process compileProcess = compile.start();
            boolean compileFinished = compileProcess.waitFor(5, TimeUnit.SECONDS);
            if (!compileFinished) {
                compileProcess.destroyForcibly();
                return "Compilation timed out.";
            }
            String compileErrors = new String(compileProcess.getErrorStream().readAllBytes());
            if (!compileErrors.isEmpty()) {
                return "Compilation Error:\n" + compileErrors;
            }

            // Run
            ProcessBuilder run = new ProcessBuilder("java", fileName);
            run.directory(baseDir.toFile());
            Process runProcess = run.start();
            boolean runFinished = runProcess.waitFor(5, TimeUnit.SECONDS);
            if (!runFinished) {
                runProcess.destroyForcibly();
                return "Execution timed out (over 5 seconds).";
            }
            output = new String(runProcess.getInputStream().readAllBytes());
            errors = new String(runProcess.getErrorStream().readAllBytes());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }


        return output + (errors.isEmpty() ? "" : "\nRuntime Error:\n" + errors);
    }

    private String getClassName(String code) {
        Pattern pattern = Pattern.compile("public\\s+class\\s+(\\w+)");
        Matcher matcher = pattern.matcher(code);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("No public class found in code.");
    }

    public String getLocalFile() {
        String code = null;
        try {
            Path path = Paths.get("UserCode", "Main.java");
            code = Files.readString(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return code;
    }
}
