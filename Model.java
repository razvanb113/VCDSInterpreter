package vcds;

import java.util.*;

public class Model {
    
    public static class VcdsLog {
        public String rawText = "";
        public String headerInfo = "";
        public String vcdsVersion = "";
        public String dateStr = "";
        public List<VcdsModule> modules = new ArrayList<>();
    }

    public static class VcdsModule {
        public String address = "";
        public String name = "";
        public String partNumber = "";
        public String hw = "";
        public String component = "";
        public String coding = "";
        public String shop = "";
        public String asam = "";
        public String rod = "";
        public String vcid = "";
        public List<FaultCode> faultCodes = new ArrayList<>();
        public String rawText = "";
        
        @Override
        public String toString() {
            String countStr = faultCodes.size() == 1 ? "1 eroare" : faultCodes.size() + " erori";
            if (faultCodes.isEmpty()) countStr = "fără erori";
            return "Adresa " + address + ": " + name + " (" + countStr + ")";
        }
    }

    public static class FaultCode {
        public String vagCode = "";
        public String obdCode = "";
        public String title = "";
        public String description = "";
        public String status = "";
        public Map<String, String> freezeFrame = new LinkedHashMap<>();
        public String rawText = "";
        
        @Override
        public String toString() {
            String codeStr = (obdCode != null && !obdCode.isEmpty()) ? obdCode : vagCode;
            if (codeStr == null || codeStr.isEmpty()) {
                codeStr = "Eroare";
            }
            return codeStr + " - " + title;
        }
    }
}
