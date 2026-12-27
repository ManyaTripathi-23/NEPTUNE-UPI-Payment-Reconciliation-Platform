package com.neptune.backend;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@CrossOrigin // lets the frontend call this from another address
public class ReconcileController {

    public record Result(String utr, BigDecimal bankAmount,
                         BigDecimal merchantAmount, String status) {
    }

    @PostMapping("/reconcile")
    public List<Result> reconcile(@RequestParam("bank") MultipartFile bankFile,
                                  @RequestParam("merchant") MultipartFile merchantFile)
            throws IOException {

        Set<String> duplicates = new LinkedHashSet<>();
        Map<String, BigDecimal> bank = readCsv(bankFile, duplicates);
        Map<String, BigDecimal> merchant = readCsv(merchantFile, duplicates);

        Set<String> allUtrs = new LinkedHashSet<>(bank.keySet());
        allUtrs.addAll(merchant.keySet());

        List<Result> results = new ArrayList<>();
        for (String utr : allUtrs) {
            BigDecimal bankAmount = bank.get(utr);
            BigDecimal merchantAmount = merchant.get(utr);
            String status;

            if (duplicates.contains(utr)) {
                status = "Duplicate UTR";
            } else if (bankAmount == null) {
                status = "Missing in bank";
            } else if (merchantAmount == null) {
                status = "Missing in merchant records";
            } else if (bankAmount.compareTo(merchantAmount) != 0) {
                status = "Amount mismatch";
            } else {
                status = "Matched";
            }
            results.add(new Result(utr, bankAmount, merchantAmount, status));
        }
        return results;
    }

    // CSV format: first line is "utr,amount", then one transaction per line
    private Map<String, BigDecimal> readCsv(MultipartFile file, Set<String> duplicates)
            throws IOException {

        String text = new String(file.getBytes(), StandardCharsets.UTF_8)
                .replace("\uFEFF", ""); // hidden mark added by Excel
        List<String> lines = text.lines().toList();

        if (lines.isEmpty() || !lines.get(0).replace(" ", "").equalsIgnoreCase("utr,amount")) {
            throw badRequest("First line must be: utr,amount");
        }

        Map<String, BigDecimal> data = new LinkedHashMap<>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",");
            if (parts.length != 2) {
                throw badRequest("Invalid row: " + line);
            }
            String utr = parts[0].trim();
            try {
                if (data.put(utr, new BigDecimal(parts[1].trim())) != null) {
                    duplicates.add(utr);
                }
            } catch (NumberFormatException e) {
                throw badRequest("Invalid amount in row: " + line);
            }
        }
        return data;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
