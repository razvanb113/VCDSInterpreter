package vcds;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import vcds.Model.*;

public class TestParser {
    public static void main(String[] args) {
        try {
            File f = new File("log.txt");
            if (!f.exists()) {
                System.out.println("Fisierul log.txt nu exista!");
                return;
            }
            byte[] bytes = Files.readAllBytes(f.toPath());
            String content = LogParser.decodeContent(bytes);
            VcdsLog log = LogParser.parse(content);
            
            System.out.println("==== REZULTAT TEST PARSARE VCDS (UTF-8) ====");
            System.out.println("Versiune VCDS: " + log.vcdsVersion);
            System.out.println("Data log: " + log.dateStr);
            System.out.println("Numar module gasite: " + log.modules.size());
            System.out.println();

            for (VcdsModule m : log.modules) {
                System.out.println("----------------------------------------------");
                System.out.println("MODUL: Adresa " + m.address + " - " + m.name);
                System.out.println("Part Number: " + m.partNumber);
                System.out.println("Hardware: " + m.hw);
                System.out.println("Componenta: " + m.component);
                System.out.println("Codare soft: " + m.coding);
                System.out.println("Numar erori: " + m.faultCodes.size());
                System.out.println("----------------------------------------------");

                for (FaultCode fc : m.faultCodes) {
                    System.out.println(" Cod eroare VAG: " + fc.vagCode);
                    System.out.println(" Cod OBD2: " + fc.obdCode);
                    System.out.println(" Titlu eroare: " + fc.title);
                    System.out.println(" Status eroare: " + fc.status);
                    System.out.println(" Parametri Freeze Frame (Count: " + fc.freezeFrame.size() + "):");
                    for (var entry : fc.freezeFrame.entrySet()) {
                        System.out.println("   * " + entry.getKey() + " = " + entry.getValue());
                    }
                    System.out.println();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
