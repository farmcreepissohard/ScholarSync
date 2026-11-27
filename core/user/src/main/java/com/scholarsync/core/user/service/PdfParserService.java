package com.scholarsync.core.user.service;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import com.scholarsync.core.user.dto.server.ExtractedProfile;

@Service
public class PdfParserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+|www\\.\\S+");

    private static final Pattern GPA_PATTERN = Pattern.compile("(?i)\\bgpa\\b[^0-9]{0,15}(\\d{1,2}(?:\\.\\d{1,2})?)");
    private static final Pattern IELTS_PATTERN = Pattern.compile("(?i)\\bielts\\b[^0-9]{0,15}([0-9](?:\\.[05])?)");

    private static final Pattern DOCTOR_PATTERN = Pattern.compile("(?i)\\b(ph\\.?d|doctorate|doctoral)\\b");
    private static final Pattern MASTER_PATTERN = Pattern.compile("(?i)\\b(master|m\\.?sc|m\\.?s\\.?|mba)\\b");
    private static final Pattern BACHELOR_PATTERN = Pattern
            .compile("(?i)\\b(bachelor|b\\.?sc|b\\.?s\\.?|b\\.?eng|undergraduate|university)\\b");

    private static final Pattern VIETNAM_PATTERN = Pattern
            .compile("(?i)(\\bviet\\s*nam\\b|\\bvietnamese\\b|\\bho chi minh\\b|\\bhanoi\\b|\\+84)");

    public ExtractedProfile parse(byte[] pdfBytes) {
        String rawText = extractRawText(pdfBytes);
        return parseText(rawText);
    }

    public ExtractedProfile parseText(String rawText) {
        if (rawText == null) {
            throw new IllegalArgumentException("PDF File without raw values");
        }

        String nationality = VIETNAM_PATTERN.matcher(rawText).find() ? "Vietnam" : null;

        String cleanText = rawText.replace("\u0000", "");
        cleanText = EMAIL_PATTERN.matcher(cleanText).replaceAll(" ");
        cleanText = URL_PATTERN.matcher(cleanText).replaceAll(" ");
        cleanText = cleanText.replaceAll("\\s+", " ").trim();

        if (cleanText.isBlank()) {
            throw new IllegalArgumentException("Can not read from PDF");
        }

        String currentDegree = detectCurrentDegree(cleanText);
        List<String> targetRanks = inferTargetRanks(currentDegree);
        Double gpa = extractBoundedNumber(GPA_PATTERN, cleanText, 10.0);
        Double ielts = extractBoundedNumber(IELTS_PATTERN, cleanText, 9.0);

        return new ExtractedProfile(
                currentDegree,
                targetRanks,
                nationality,
                gpa,
                ielts,
                cleanText);
    }

    private String extractRawText(byte[] pdfBytes) {
        try (PDDocument doc = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(doc);
        } catch (InvalidPasswordException e) {
            throw new IllegalArgumentException("PDF file is locking with password.", e);
        } catch (IOException e) {
            throw new IllegalArgumentException("PDF file has error or invalid format.", e);
        }
    }

    private String detectCurrentDegree(String text) {
        if (DOCTOR_PATTERN.matcher(text).find())
            return "DOCTOR";
        if (MASTER_PATTERN.matcher(text).find())
            return "MASTER";
        if (BACHELOR_PATTERN.matcher(text).find())
            return "BACHELOR";
        return null;
    }

    private List<String> inferTargetRanks(String currentDegree) {
        if (currentDegree == null)
            return List.of("BACHELOR", "MASTER");
        return switch (currentDegree) {
            case "HIGH_SCHOOL" -> List.of("BACHELOR");
            case "BACHELOR" -> List.of("MASTER");
            case "MASTER" -> List.of("DOCTOR");
            case "DOCTOR" -> List.of("DOCTOR", "NON_DEGREE");
            default -> List.of("BACHELOR", "MASTER");
        };
    }

    private Double extractBoundedNumber(Pattern pattern, String text, double maxValid) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                double val = Double.parseDouble(matcher.group(1));
                if (val > 0 && val <= maxValid) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
