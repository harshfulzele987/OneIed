package com.oneIed.services;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.oneIed.Entity.Method;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.sql.Array;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JavaMethodCalls {

    private List<Method> methods = new ArrayList<>();
    private Map<String, Integer> methodNameToId = new HashMap<>();
    private Map<String, MethodDeclaration> methodNameToDeclaration = new HashMap<>();

    public String uplodeFiles(MultipartFile file) {
        try {
            Path mainJavaPath = Paths.get("methodCallFiles");

            if (!Files.exists(mainJavaPath)) {
                Files.createDirectories(mainJavaPath);
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return "Invalid file name";
            }
            if (file.isEmpty()) {
                return "Uploaded file is empty";
            }

            Path destination = mainJavaPath.resolve(originalFilename);
            try (InputStream in = file.getInputStream();
                 OutputStream out = Files.newOutputStream(destination, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            return "File uploading error occurred: " + e.getMessage();
        }
        return "File uploaded successfully";
    }

    //get List of file inside provided directory path only java files.
    public static List<File> getJavaFilesFromDirectory(String dirPath) {
        File dir = new File(dirPath);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".java"));
        return files != null ? Arrays.asList(files) : Collections.emptyList();
    }

    // Parse the available files in methodCallFiles
    public void parseFile(){
        List<File> files = getJavaFilesFromDirectory("C:\\Users\\harsh_fulzele\\Documents\\Study Plan\\springprojects\\oneIed\\oneIed\\methodCallFiles");
        JavaParser parser = new JavaParser();
        int idCounter = 1;

        for(File file : files)
        {
            try (FileInputStream fis = new FileInputStream(file))
            {
                CompilationUnit cu = parser.parse(fis).getResult().orElseThrow(() -> new RuntimeException("Parse error"));

                for (MethodDeclaration md : cu.findAll(MethodDeclaration.class))
                {
                    String signature = md.getNameAsString() + md.getParameters();
                    String key = getMethodKey(md);
                    if (!methodNameToId.containsKey(key))
                    {
                        methodNameToId.put(key, idCounter);
                        methodNameToDeclaration.put(md.getNameAsString(), md);

                        Method info = new Method();
                        info.setId(idCounter);
                        info.setMethodSigniture(signature);
                        info.setConnectionList(new ArrayList<>());
                        methods.add(info);

                        idCounter++;
                    }
                }
            } catch (FileNotFoundException e)
            {
                throw new RuntimeException(e);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }

        }
    }

    //Provide MethodCall Hierarchy
    public void generateMethodCalls()
    {
        for (Method info : methods)
        {
            String[] methodSig = info.getMethodSigniture().split("\\[");
            MethodDeclaration md = methodNameToDeclaration.get(methodSig[0]);
            Set<Integer> calledMethodIds = new HashSet<>();
            md.accept(new VoidVisitorAdapter<Void>() {
                @Override
                public void visit(MethodCallExpr mce, Void arg)
                {
                    String calledName = mce.getNameAsString();
                    int argCount = mce.getArguments().size();
                    // Find method with matching name and argument count
                    for (String key : methodNameToId.keySet()) {
                        if (key.startsWith(calledName + "(") && key.split(",").length - 1 == argCount) {
                            calledMethodIds.add(methodNameToId.get(key));
                        }
                    }
                    super.visit(mce, arg);
                }
            }, null);
            info.setConnectionList(calledMethodIds.stream().toList());
        }
    }

    public String getMethodKey(MethodDeclaration md)
    {
        StringBuilder sb = new StringBuilder(md.getNameAsString());
        sb.append("(");
        for (Parameter p : md.getParameters()) {
            sb.append(p.getType().asString()).append(",");
        }
        sb.append(")");
        return sb.toString();
    }
    public List<Method> finalResult()
    {
        parseFile();
        generateMethodCalls();
        return  methods;
    }
}
