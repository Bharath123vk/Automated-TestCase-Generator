package com.hybridtestgen;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.IfStmt;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StaticAnalysisServiceTest {

    @Test
    void testJavaParserBranchExtraction() {
        String code = """
            package com.example;
            public class Sample {
                public int calculate(int x) {
                    if (x > 10) {
                        return x * 2;
                    } else if (x == 0) {
                        return 0;
                    }
                    return x;
                }
            }
        """;

        JavaParser parser = new JavaParser();
        ParseResult<CompilationUnit> result = parser.parse(code);
        assertTrue(result.isSuccessful());
        assertTrue(result.getResult().isPresent());

        CompilationUnit cu = result.getResult().get();
        ClassOrInterfaceDeclaration cid = cu.findFirst(ClassOrInterfaceDeclaration.class).orElseThrow();
        assertEquals("Sample", cid.getNameAsString());

        MethodDeclaration md = cid.getMethodsByName("calculate").get(0);
        assertEquals("calculate", md.getNameAsString());

        long ifCount = md.findAll(IfStmt.class).size();
        assertEquals(2, ifCount);
    }
}
