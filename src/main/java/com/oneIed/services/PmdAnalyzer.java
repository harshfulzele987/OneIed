package com.oneIed.services;

import com.oneIed.Entity.Issue;
import com.oneIed.Entity.Severity;
import com.oneIed.Entity.Violation;
import net.sourceforge.pmd.*;
import net.sourceforge.pmd.Report;
import net.sourceforge.pmd.RuleSetLoader;
import net.sourceforge.pmd.lang.LanguageRegistry;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

@Service
public class PmdAnalyzer {

    /**
     * Analyze the code and provide static code analysis
     * @param javaFile
     * @return
     * @throws Exception
     */
    public Violation analyzeFile(File javaFile) throws Exception {
        List<Issue> violations = new ArrayList<>();
        Violation customViolation = new Violation();
        PMDConfiguration config = new PMDConfiguration();
        config.setDefaultLanguageVersion(LanguageRegistry.findLanguageByTerseName("java").getDefaultVersion());
        config.setInputPaths(javaFile.getAbsolutePath());

        RuleSetLoader ruleSetLoader = RuleSetLoader.fromPmdConfig(config);
        RuleSets ruleSets = new RuleSets(
                ruleSetLoader.loadFromResource("rulesets/java/quickstart.xml")
        );

        Report report = new Report();
        RuleContext context = new RuleContext();
        context.setReport(report);
        context.setSourceCodeFilename(javaFile.getName());

        try (Reader reader = new InputStreamReader(new FileInputStream(javaFile), "UTF-8"))
        {
            SourceCodeProcessor processor = new SourceCodeProcessor(config);
            processor.processSourceCode(reader, ruleSets, context);
        }
        for (RuleViolation violation : report) {

            Issue issue = new Issue();
            issue.setMessage(violation.getDescription());
            issue.setTools("Pmd");
            issue.setSeverity(Severity.INFO);
            issue.setLineNumer(violation.getBeginLine());
            violations.add(issue);
        }
        customViolation.setFileName(javaFile.getName());
        customViolation.setIssueList(violations);

        return customViolation;
    }


}
