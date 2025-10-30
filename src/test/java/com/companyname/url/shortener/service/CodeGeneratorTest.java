package com.companyname.url.shortener.service;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CodeGeneratorTest {
    
    private final CodeGenerator codeGenerator = new CodeGenerator();
    
    @Test
    void shouldGenerateCodeWithCorrectLength() {
        String code = codeGenerator.generateCode();
        assertEquals(6, code.length());
    }
    
    @Test
    void shouldGenerateCodeWithValidCharacters() {
        String code = codeGenerator.generateCode();
        assertTrue(code.matches("[0-9A-Za-z]+"));
    }
    
    @Test
    void shouldGenerateUniqueCodesInMostCases() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            codes.add(codeGenerator.generateCode());
        }
        // Should generate mostly unique codes (allowing for some collisions)
        assertTrue(codes.size() > 990);
    }
}