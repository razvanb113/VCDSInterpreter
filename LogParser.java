package vcds;

import java.util.*;
import java.util.regex.*;
import java.nio.charset.StandardCharsets;
import vcds.Model.*;

public class LogParser {

    /**
     * Replaces corrupted Windows-1250 characters with proper Romanian diacritics
     * so that the text is presented beautifully.
     */
    public static String cleanText(String text) {
        if (text == null) return "";
        return text.replace("ã", "ă")
                   .replace("Ã", "Ă")
                   .replace("º", "ș")
                   .replace("ª", "Ș")
                   .replace("þ", "ț")
                   .replace("Þ", "Ț")
                   .replace("î", "î")
                   .replace("â", "â")
                   .replace("Â", "â")
                   .replace("Î", "Î");
    }

    /**
     * Detects if a byte array is valid UTF-8.
     */
    public static boolean isUtf8(byte[] bytes) {
        int i = 0;
        while (i < bytes.length) {
            int b = bytes[i] & 0xFF;
            if (b <= 0x7F) {
                i++;
            } else if ((b & 0xE0) == 0xC0) {
                if (i + 1 >= bytes.length) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                i += 2;
            } else if ((b & 0xF0) == 0xE0) {
                if (i + 2 >= bytes.length) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                if ((bytes[i + 2] & 0xC0) != 0x80) return false;
                i += 3;
            } else if ((b & 0xF8) == 0xF0) {
                if (i + 3 >= bytes.length) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                if ((bytes[i + 2] & 0xC0) != 0x80) return false;
                if ((bytes[i + 3] & 0xC0) != 0x80) return false;
                i += 4;
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * Decodes content byte array correctly by auto-detecting UTF-8 or falling back
     * to Windows-1250 (the VCDS default encoding in Romanian).
     */
    public static String decodeContent(byte[] bytes) {
        if (isUtf8(bytes)) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try {
            return new String(bytes, java.nio.charset.Charset.forName("windows-1250"));
        } catch (Exception e) {
            return new String(bytes, StandardCharsets.ISO_8859_1);
        }
    }

    public static VcdsLog parse(String rawContent) {
        VcdsLog log = new VcdsLog();
        log.rawText = rawContent;
        
        String[] lines = rawContent.split("\\r?\\n");
        if (lines.length == 0) return log;

        // Parse VCDS header details from the first few lines
        StringBuilder headerBuilder = new StringBuilder();
        for (int i = 0; i < Math.min(10, lines.length); i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            
            // Check for version
            if (line.toLowerCase().contains("versiune vcds:") || line.toLowerCase().contains("vcds version:")) {
                log.vcdsVersion = cleanText(line);
            }
            // Check for date/time (usually first line with commas or date pattern)
            if (i == 0 && (line.contains(",") || line.contains(":") || line.contains("Vineri") || line.contains("Luni") || line.contains("Marti") || line.contains("Miercuri") || line.contains("Joi") || line.contains("Sambata") || line.contains("Duminica"))) {
                log.dateStr = cleanText(line);
            }
            
            // If it's not a module address, append it to header info
            if (!line.startsWith("Adresa") && !line.startsWith("Address")) {
                if (headerBuilder.length() > 0) headerBuilder.append("\n");
                headerBuilder.append(cleanText(lines[i]));
            }
        }
        log.headerInfo = headerBuilder.toString();

        VcdsModule currentModule = null;
        FaultCode currentFault = null;
        boolean inFreezeFrame = false;

        // Pattern for fault code start, e.g., "7859 - Senzor pozitie clapeta..."
        // Matches digits (VAG code) or OBD code (P2015), followed by dash and description
        Pattern faultStartPattern = Pattern.compile("^\\s*([0-9a-zA-Z]{4,6})\\s*-\\s*(.+)$");

        for (String line : lines) {
            String cleanedLine = cleanText(line);
            String trimmedLine = cleanedLine.trim();

            if (trimmedLine.isEmpty()) {
                continue;
            }

            // Check if this line starts a new module
            // e.g. "Adresa 01: Motor       Etichete: ROJ\03L-906-019-CAG.clb"
            if (trimmedLine.contains("Adresa ") && trimmedLine.contains(":")) {
                currentModule = new VcdsModule();
                currentModule.rawText = line;
                log.modules.add(currentModule);
                currentFault = null;
                inFreezeFrame = false;

                // Extract module address and name
                Pattern p = Pattern.compile("Adresa\\s+(\\w+):\\s*([^\\t\\s]+(?:\\s+[^\\t\\s]+)*)");
                Matcher m = p.matcher(trimmedLine);
                if (m.find()) {
                    currentModule.address = m.group(1);
                    currentModule.name = m.group(2);
                } else {
                    currentModule.name = trimmedLine;
                }
                continue;
            }

            // If we are processing lines within a module
            if (currentModule != null) {
                currentModule.rawText += "\n" + line;

                // Parse module technical parameters
                if (trimmedLine.contains("Număr piesă modul comandă:") || trimmedLine.contains("Numãr piesã modul comandã:") || trimmedLine.contains("Part Number:")) {
                    currentModule.partNumber = extractValue(trimmedLine, new String[]{"Număr piesă modul comandă:", "Numãr piesã modul comandã:", "Part Number:"});
                    if (trimmedLine.contains("HW:")) {
                        int hwIdx = trimmedLine.indexOf("HW:");
                        currentModule.hw = trimmedLine.substring(hwIdx + 3).trim();
                        int partNumHwIdx = currentModule.partNumber.indexOf("HW:");
                        if (partNumHwIdx != -1) {
                            currentModule.partNumber = currentModule.partNumber.substring(0, partNumHwIdx).trim();
                        }
                    }
                    continue;
                }
                if (trimmedLine.contains("Component și/sau versiune:") || trimmedLine.contains("Componentă și/sau versiune:") || trimmedLine.contains("Component ºi/sau versiune:") || trimmedLine.contains("Component:")) {
                    currentModule.component = extractValue(trimmedLine, new String[]{"Component și/sau versiune:", "Componentă și/sau versiune:", "Component ºi/sau versiune:", "Component:"});
                    continue;
                }
                if (trimmedLine.contains("Codare soft:") || trimmedLine.contains("Coding:")) {
                    currentModule.coding = extractValue(trimmedLine, new String[]{"Codare soft:", "Coding:"});
                    continue;
                }
                if (trimmedLine.contains("Număr atelier:") || trimmedLine.contains("Numãr atelier:") || trimmedLine.contains("Shop #:")) {
                    currentModule.shop = extractValue(trimmedLine, new String[]{"Număr atelier:", "Numãr atelier:", "Shop #:"});
                    continue;
                }
                if (trimmedLine.contains("Pachet ASAM:") || trimmedLine.contains("ASAM Dataset:")) {
                    currentModule.asam = extractValue(trimmedLine, new String[]{"Pachet ASAM:", "ASAM Dataset:"});
                    continue;
                }
                if (trimmedLine.startsWith("ROD:")) {
                    currentModule.rod = extractValue(trimmedLine, new String[]{"ROD:"});
                    continue;
                }
                if (trimmedLine.startsWith("VCID:")) {
                    currentModule.vcid = extractValue(trimmedLine, new String[]{"VCID:"});
                    continue;
                }

                // Check for fault code start line
                Matcher faultStartMatcher = faultStartPattern.matcher(trimmedLine);
                if (faultStartMatcher.find()) {
                    currentFault = new FaultCode();
                    currentFault.vagCode = faultStartMatcher.group(1);
                    currentFault.title = faultStartMatcher.group(2).trim();
                    currentFault.rawText = line;
                    currentModule.faultCodes.add(currentFault);
                    inFreezeFrame = false;
                    continue;
                }

                // Process lines belonging to the current active fault code
                if (currentFault != null) {
                    currentFault.rawText += "\n" + line;

                    // 1. Check for standard OBD code (e.g. P2015) in this line
                    String obdCode = extractObdCode(trimmedLine);
                    if (obdCode != null && currentFault.obdCode.isEmpty()) {
                        currentFault.obdCode = obdCode;
                        // The rest of the line is the description
                        int dashIdx = trimmedLine.indexOf("-");
                        if (dashIdx != -1) {
                            currentFault.description = trimmedLine.substring(dashIdx + 1).trim();
                        } else {
                            currentFault.description = trimmedLine;
                        }
                        continue;
                    }

                    // 2. Check for MIL / Status info (e.g. MIL aprins - Confirmat)
                    if ((trimmedLine.contains("Confirmat") || trimmedLine.contains("MIL") || trimmedLine.contains("stocat") || trimmedLine.contains("intermitent") || trimmedLine.contains("permanent") || trimmedLine.contains("Pending")) 
                            && currentFault.status.isEmpty() && !trimmedLine.contains("împrejurări") && !trimmedLine.contains("Freeze")) {
                        currentFault.status = trimmedLine;
                        continue;
                    }

                    // 3. Check for freeze frame start
                    if (trimmedLine.contains("împrejurări cod:") || trimmedLine.contains("împrejurãri cod:") || trimmedLine.contains("Freeze Frame:") || trimmedLine.contains("Fault Status:")) {
                        inFreezeFrame = true;
                        continue;
                    }

                    // 4. If inside freeze frame, read key-value metrics
                    if (inFreezeFrame) {
                        if (trimmedLine.contains(":")) {
                            int colonIdx = trimmedLine.indexOf(":");
                            String key = trimmedLine.substring(0, colonIdx).trim();
                            String val = trimmedLine.substring(colonIdx + 1).trim();
                            currentFault.freezeFrame.put(key, val);
                        } else if (trimmedLine.startsWith("Gata de funcție") || trimmedLine.startsWith("Gata de funcþie") || trimmedLine.startsWith("Readiness")) {
                            // Hit the end of this fault code section
                            inFreezeFrame = false;
                        }
                    }
                }
            }
        }

        return log;
    }

    private static String extractValue(String line, String[] keys) {
        for (String key : keys) {
            if (line.contains(key)) {
                int idx = line.indexOf(key);
                return line.substring(idx + key.length()).trim();
            }
        }
        return line;
    }

    private static String extractObdCode(String line) {
        // Matches codes like P2015, U0100, C0021, B1234
        Pattern pattern = Pattern.compile("\\b([PUCB]\\d{4,5})\\b");
        Matcher matcher = pattern.matcher(line);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
