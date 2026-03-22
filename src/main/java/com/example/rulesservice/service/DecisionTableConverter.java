package com.example.rulesservice.service;

import com.example.rulesservice.exception.RuleCompilationException;
import lombok.extern.slf4j.Slf4j;
import org.drools.decisiontable.InputType;
import org.drools.decisiontable.SpreadsheetCompiler;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;

@Service
@Slf4j
public class DecisionTableConverter {

    /**
     * Converts Base64-encoded decision table bytes to DRL.
     * Detects CSV vs Excel based on the stored originalFileName.
     */
    public String convertToDrl(String base64Content, String originalFileName) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64Content);
            return convertBytesToDrl(bytes, originalFileName);
        } catch (IllegalArgumentException e) {
            throw new RuleCompilationException("Invalid Base64 content for decision table", e);
        }
    }

    /** Backwards-compatible overload — assumes XLS when filename unknown. */
    public String convertToDrl(String base64Content) {
        return convertToDrl(base64Content, null);
    }

    /**
     * Converts raw decision table bytes to DRL.
     * Uses InputType.CSV for .csv files; InputType.XLS for everything else.
     */
    public String convertBytesToDrl(byte[] bytes, String fileName) {
        InputType inputType = isCsv(fileName) ? InputType.CSV : InputType.XLS;
        try (InputStream is = new ByteArrayInputStream(bytes)) {
            SpreadsheetCompiler compiler = new SpreadsheetCompiler();
            String drl = compiler.compile(is, inputType);
            log.debug("Converted {} decision table to DRL ({} chars)", inputType, drl.length());
            return drl;
        } catch (Exception e) {
            throw new RuleCompilationException(
                    "Failed to convert decision table to DRL: " + e.getMessage(), e);
        }
    }

    /** Backwards-compatible overload — assumes XLS when filename unknown. */
    public String convertBytesToDrl(byte[] bytes) {
        return convertBytesToDrl(bytes, null);
    }

    /**
     * Encodes raw bytes to Base64 string for storage.
     */
    public String encodeToBase64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private boolean isCsv(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".csv");
    }
}
