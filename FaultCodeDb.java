package vcds;

import java.util.*;

public class FaultCodeDb {

    public static class FaultInfo {
        public String code;
        public String title;
        public String explanation;
        public List<String> symptoms = new ArrayList<>();
        public List<String> causes = new ArrayList<>();
        public List<String> solutions = new ArrayList<>();

        public FaultInfo(String code, String title, String explanation) {
            this.code = code;
            this.title = title;
            this.explanation = explanation;
        }

        public FaultInfo addSymptom(String symptom) {
            this.symptoms.add(symptom);
            return this;
        }

        public FaultInfo addCause(String cause) {
            this.causes.add(cause);
            return this;
        }

        public FaultInfo addSolution(String solution) {
            this.solutions.add(solution);
            return this;
        }
    }

    private static final Map<String, FaultInfo> db = new HashMap<>();
    private static final Map<String, String> vagToObd = new HashMap<>();

    static {
        // Map common VAG-specific codes to standard OBD-II equivalents
        vagToObd.put("7859", "P2015");
        vagToObd.put("16785", "P0401");
        vagToObd.put("16787", "P0403");
        vagToObd.put("16683", "P0299");
        vagToObd.put("16618", "P0234");
        vagToObd.put("16485", "P0101");
        vagToObd.put("16486", "P0102");
        vagToObd.put("16684", "P0300");
        vagToObd.put("16685", "P0301");
        vagToObd.put("16686", "P0302");
        vagToObd.put("16687", "P0303");
        vagToObd.put("16688", "P0304");
        vagToObd.put("18885", "P2463");
        vagToObd.put("18434", "P2002");
        vagToObd.put("16804", "P0420");
        vagToObd.put("18995", "P2563");
        vagToObd.put("00224", "P0087");
        vagToObd.put("18010", "P1602");

        // ---------------- P2015 (7859) ----------------
        db.put("P2015", new FaultInfo("P2015", "Senzor poziție clapetă galerie admisie - Semnal neplauzibil",
            "Senzorul de poziție al clapetei din galeria de admisie raportează o valoare în afara limitelor admise. Cel mai frecvent, opritorul mecanic din plastic al clapetei se uzează, permițând motorului de acționare (V157) să se rotească prea mult.")
            .addSymptom("Martor Check Engine (MIL) aprins în bord.")
            .addSymptom("Pierdere ușoară a puterii motorului la turații mici.")
            .addSymptom("Blocarea regenerării automate a filtrului de particule (DPF), ceea ce poate duce secundar la înfundarea DPF.")
            .addCause("Uzura limitatorului mecanic din plastic al clapetei de admisie.")
            .addCause("Depuneri masive de calamină pe clapetele din galerie, blocându-le fizic.")
            .addCause("Defecțiune a senzorului de poziție sau a motorului de acționare V157.")
            .addSolution("Instalarea unui limitator de aluminiu (kit de reparație P2015 dedicat). Acesta restabilește limita mecanică de rotație a motorașului. Este o soluție simplă și permanentă ce evită înlocuirea galeriei întregi.")
            .addSolution("Demontarea galeriei de admisie și curățarea mecanică/chimică a depunerilor de calamină.")
            .addSolution("Înlocuirea motorașului de acționare V157 dacă circuitul electronic intern este ars.")
            .addSolution("Înlocuirea completă a galeriei dacă clapetele au un joc mecanic extrem în ax."));

        // ---------------- P0401 (16785) ----------------
        db.put("P0401", new FaultInfo("P0401", "Debit insuficient detectat la sistemul EGR",
            "Sistemul de recirculare a gazelor (EGR) nu reintroduce suficiente gaze în admisie. ECU determină acest lucru măsurând debitul de aer curat prin MAF; acesta ar trebui să scadă când supapa EGR se deschide. Dacă nu scade suficient, debitul EGR este prea mic.")
            .addSymptom("Martor Check Engine aprins fix.")
            .addSymptom("Creșterea consumului de carburant.")
            .addSymptom("Răspuns lent la accelerare la turații mici.")
            .addCause("Supapa EGR este blocată pe poziția închis sau înfundată parțial cu calamină.")
            .addCause("Țevile metalice de legătură ale EGR sunt colmatate cu funingine întărită.")
            .addCause("Pierderi de vacuum (pentru EGR pneumatic) sau defecțiune a electrovalvei N18.")
            .addSolution("Demontarea și curățarea mecanică și chimică a supapei EGR și a conductelor aferente.")
            .addSolution("Verificarea instalației de vacuum a EGR-ului.")
            .addSolution("Înlocuirea supapei EGR dacă angrenajul interior sau motorul electric sunt deteriorate.")
            .addSolution("Verificarea citirilor senzorului MAF (debitmetru) pentru a exclude valori false."));

        // ---------------- P0403 (16787) ----------------
        db.put("P0403", new FaultInfo("P0403", "Defecțiune circuit de comandă supapă EGR (N18)",
            "Eroare de natură electrică la supapa EGR. ECU detectează o rezistență anormală, scurtcircuit sau circuit deschis la bobina sau motorașul EGR.")
            .addSymptom("Martorul bujii incandescente (spirala) clipește în mers.")
            .addSymptom("Motorul intră în mod de avarie (Limp Mode) cu limitare de putere.")
            .addSymptom("Martor Check Engine aprins.")
            .addCause("Cablaj electric deteriorat (fire roase/întrerupte) în zona motorului lângă EGR.")
            .addCause("Contacte oxidate sau pini slăbiți în mufa supapei EGR.")
            .addCause("Partea electrică internă (bobina sau actuatorul) a supapei EGR este defectă.")
            .addSolution("Inspectarea detaliată a firelor ce duc la mufa EGR (problema comună de frecare a cablajului).")
            .addSolution("Curățarea contactelor mufei cu spray de contacte dedicate.")
            .addSolution("Înlocuirea supapei EGR cu una nouă (la majoritatea mașinilor din grupul VAG necesită demontarea punții/filtrului de particule pentru acces)."));

        // ---------------- P0299 (16683) ----------------
        db.put("P0299", new FaultInfo("P0299", "Presiune de supraalimentare turbină - Sub limită (Underboost)",
            "Presiunea furnizată de turbină este mai mică decât cea cerută de calculatorul motorului. Motorul simte lipsă de aer și limitează puterea.")
            .addSymptom("Pierdere bruscă de putere (Limp Mode) la turații mari sau la urcarea pantelor.")
            .addSymptom("Martorul spirala bujii clipește intermitent.")
            .addSymptom("Zgomot de fâsâit (suflat) pronunțat la accelerare.")
            .addCause("Furtun de intercooler spart, colier slăbit sau intercooler fisurat (pierderi de aer).")
            .addCause("Tija geometriei variabile a turbinei este gripată din cauza calaminei.")
            .addCause("Capsula vacuumatică (actuatorul turbo) pierde presiune / este spartă.")
            .addCause("Electrovalva N75 (control vacuum turbo) este defectă sau are furtunuri sparte.")
            .addSolution("Efectuarea unui test de etanșeitate (fum sau presiune) pe traseul de aer de după turbină.")
            .addSolution("Verificarea mișcării tijei geometriei variabile (trebuie să alunece ușor pe o cursă completă).")
            .addSolution("Testarea capsulei de vacuum cu o pompă manuală de vid.")
            .addSolution("Înlocuirea electrovalvei N75.")
            .addSolution("Recondiționarea turbinei dacă geometria variabilă este uzată grav."));

        // ---------------- P0234 (16618) ----------------
        db.put("P0234", new FaultInfo("P0234", "Presiune de supraalimentare turbină - Limită depășită (Overboost)",
            "Turbina generează mai multă presiune decât cea maximă cerută de ECU. ECU introduce motorul în mod de siguranță pentru a preveni distrugerea mecanică.")
            .addSymptom("Mașina intră în Limp Mode brusc în accelerare puternică.")
            .addSymptom("Martor bujii clipind.")
            .addCause("Geometria variabilă a turbinei este blocată pe poziția de presiune maximă din cauza calaminei.")
            .addCause("Electrovalva N75 este blocată pe poziția de vacuum maxim.")
            .addCause("Furtunuri de vacuum conectate greșit sau blocate spre actuatorul turbo.")
            .addCause("Senzorul MAP (presiune admisie) indică eronat (este murdar sau defect).")
            .addSolution("Efectuarea unui log în mers cu VAG-COM (grupul 011) pentru a vedea presiunea specificată vs. realizată.")
            .addSolution("Curățarea sau recondiționarea geometriei variabile a turbinei.")
            .addSolution("Înlocuirea electrovalvei N75.")
            .addSolution("Curățarea senzorului MAP cu spray de frâne sau înlocuirea lui."));

        // ---------------- P0101 (16485) ----------------
        db.put("P0101", new FaultInfo("P0101", "Debitmetru de aer (MAF) - Semnal neplauzibil",
            "Cantitatea de aer măsurată de debitmetru diferă prea mult de valoarea calculată teoretic de ECU bazat pe turație și presiunea de admisie.")
            .addSymptom("Martor motor aprins permanent.")
            .addSymptom("Fum negru consistent la evacuare la accelerare.")
            .addSymptom("Ezitări în funcționare și putere redusă.")
            .addCause("Debitmetrul (MAF) este murdar sau deteriorat electric.")
            .addCause("Aer fals tras în motor prin fisuri ale tubulaturii dintre MAF și turbină.")
            .addCause("Filtru de aer extrem de murdar.")
            .addCause("Valva EGR blocată pe deschis permanent.")
            .addSolution("Curățarea senzorului MAF cu un spray special, fără atingerea directă a elementului intern.")
            .addSolution("Verificarea cu atenție a tubulaturii de admisie aer pentru fisuri.")
            .addSolution("Înlocuirea filtrului de aer.")
            .addSolution("Înlocuirea senzorului MAF cu unul nou original dacă valorile măsurate pe grupul 003/010 sunt greșite."));

        // ---------------- P0300 (16684) ----------------
        db.put("P0300", new FaultInfo("P0300", "Rateuri de combustie detectate pe cilindri multipli",
            "Calculatorul de motor detectează că procesul de ardere nu s-a produs corect pe diverși cilindri, dar nu este limitat la unul singur.")
            .addSymptom("Tremurat puternic la ralanti, mers sacadat.")
            .addSymptom("Martorul Check Engine clipește în bord.")
            .addSymptom("Lipsă de putere semnificativă.")
            .addCause("Bujii uzate excesiv sau bobine de inducție defecte (motoare benzină).")
            .addCause("Presiune scăzută de combustibil (pompă sau filtru de combustibil înfundat).")
            .addCause("Injectoare înfundate sau defecte electric.")
            .addCause("Compresie scăzută în cilindri.")
            .addSolution("Înlocuirea setului complet de bujii.")
            .addSolution("Verificarea bobinelor de inducție și înlocuirea celei defecte.")
            .addSolution("Verificarea presiunii de benzină/motorină din rampă.")
            .addSolution("Efectuarea unui test de compresie pe toți cilindrii."));

        db.put("P0301", new FaultInfo("P0301", "Rateu combustie detectat pe Cilindrul 1", "Arderea nu se produce corect pe cilindrul 1. Consultați P0300 pentru detalii.")
            .addSymptom("Motor tremură, merge în 3 cilindri.")
            .addCause("Bujie sau bobină defectă pe cilindrul 1.")
            .addCause("Cablaj injector sau injector defect pe cilindrul 1.")
            .addSolution("Inversați bobina de inducție 1 cu bobina 2 pentru a verifica dacă eroarea se mută pe P0302.")
            .addSolution("La motoarele TDI PD, strângeți pinii cablajului injectorului 1 de sub capacul chiulasei."));

        db.put("P0302", new FaultInfo("P0302", "Rateu combustie detectat pe Cilindrul 2", "Arderea nu se produce corect pe cilindrul 2. Consultați P0300 pentru detalii.")
            .addSymptom("Motor tremură, merge în 3 cilindri.")
            .addCause("Bujie sau bobină defectă pe cilindrul 2.")
            .addCause("Cablaj injector sau injector defect pe cilindrul 2.")
            .addSolution("Inversați bobina de inducție 2 cu altă bobină.")
            .addSolution("La motoarele TDI PD, strângeți pinii cablajului injectorului 2 din chiulasă."));

        db.put("P0303", new FaultInfo("P0303", "Rateu combustie detectat pe Cilindrul 3", "Arderea nu se produce corect pe cilindrul 3. Consultați P0300 pentru detalii.")
            .addSymptom("Motor tremură, merge în 3 cilindri.")
            .addCause("Bujie sau bobină defectă pe cilindrul 3.")
            .addCause("Cablaj injector sau injector defect pe cilindrul 3.")
            .addSolution("Inversați bobina de inducție 3 cu altă bobină.")
            .addSolution("La motoarele TDI PD, strângeți pinii cablajului injectorului 3 din chiulasă."));

        db.put("P0304", new FaultInfo("P0304", "Rateu combustie detectat pe Cilindrul 4", "Arderea nu se produce corect pe cilindrul 4. Consultați P0300 pentru detalii.")
            .addSymptom("Motor tremură, merge în 3 cilindri.")
            .addCause("Bujie sau bobină defectă pe cilindrul 4.")
            .addCause("Cablaj injector sau injector defect pe cilindrul 4.")
            .addSolution("Inversați bobina de inducție 4 cu altă bobină.")
            .addSolution("La motoarele TDI PD, strângeți pinii cablajului injectorului 4 din chiulasă."));

        // ---------------- P2463 (18885) ----------------
        db.put("P2463", new FaultInfo("P2463", "Filtru particule (DPF) - Acumulare excesivă de funingine",
            "Cantitatea de funingine acumulată în filtrul DPF depășește limita de siguranță admisă pentru regenerări automate. ECU blochează procesul normal.")
            .addSymptom("Martor DPF aprins pe galben.")
            .addSymptom("Martorul bujii clipește, iar mașina este în permanent Limp Mode.")
            .addCause("Mers frecvent în oraș pe distanțe scurte fără încălzirea motorului.")
            .addCause("Senzorul de presiune diferențială DPF (G450) defect.")
            .addCause("Alte defecțiuni nerezolvate la motor (bujii arse, EGR defect) care blochează regenerarea automată.")
            .addSolution("Rezolvați întâi TOATE celelalte erori de pe motor (EGR, clapete, bujii).")
            .addSolution("Verificarea senzorului G450 și a conductelor sale flexibile.")
            .addSolution("Efectuarea unei proceduri de regenerare forțată (la ralanti sau în mers) folosind VCDS cu codul de acces 27971.")
            .addSolution("Curățarea profesională a filtrului DPF la un service specializat sau înlocuirea sa."));

        // ---------------- P2002 (18434) ----------------
        db.put("P2002", new FaultInfo("P2002", "Eficiență filtru particule (DPF) sub pragul limită",
            "ECU detectează o cădere de presiune prea mică pe DPF, indicând faptul că filtrul este deteriorat fizic, topit, fisurat sau a fost golit din carcasă.")
            .addSymptom("Fum negru la eșapament la accelerare.")
            .addSymptom("Miros înțepător de motorină arsă din evacuare.")
            .addSymptom("Martor Check Engine aprins.")
            .addCause("Senzorul de presiune diferențială (G450) defect sau necalibrat.")
            .addCause("Filtrul DPF spart sau topit în interior.")
            .addCause("Filtrul DPF a fost anulat fizic (eliminat) fără software adaptat.")
            .addSolution("Verificarea funcționării și înlocuirea senzorului G450.")
            .addSolution("Inspectarea evacuării (țeava trebuie să fie curată, argintie/gri, nu neagră de funingine).")
            .addSolution("Înlocuirea filtrului DPF cu unul nou original sau aftermarket de calitate."));

        // ---------------- P2563 (18995) ----------------
        db.put("P2563", new FaultInfo("P2563", "Senzor poziție actuator turbo (G581) - Semnal neplauzibil",
            "Senzorul de feedback poziție aflat pe actuatorul de vacuum al turbinei indică o poziție ce nu corespunde cu comanda dată de electrovalvă.")
            .addSymptom("Pierdere de putere sub 2000 rpm, ezitări.")
            .addSymptom("Martor bujii (spirala) clipind în mers.")
            .addCause("Pierderi de vacuum în furtunurile de control al turbinei.")
            .addCause("Senzorul G581 (din capătul capsulei de vacuum) defect din cauza coroziunii/apei.")
            .addCause("Geometria variabilă a turbinei este parțial blocată.")
            .addSolution("Verificarea traseului de vacuum cu o pompă manuală.")
            .addSolution("Înlocuirea capsulei vacuumatice a turbinei (actuatorului cu senzor) și calibrarea tijei din VCDS.")
            .addSolution("Curățarea sau înlocuirea geometriei variabile a turbinei."));

        // ---------------- P0087 (00224) ----------------
        db.put("P0087", new FaultInfo("P0087", "Presiune prea mică în rampa comună de combustibil (Fuel Rail Pressure)",
            "Presiunea în rampa comună de injecție a scăzut sub valoarea minimă cerută. ECU taie injecția pentru siguranță.")
            .addSymptom("Motorul se oprește instantaneu în mers, în special în sarcină mare.")
            .addSymptom("Pornire foarte lungă sau motorul refuză să mai pornească.")
            .addSymptom("Martor bujii clipind.")
            .addCause("Filtru de motorină colmatat sau neschimbat la timp.")
            .addCause("Regulatorul de presiune de pe pompă sau cel de pe rampă defect.")
            .addCause("Pompa de înaltă presiune (uzură mecanică severă ce generează șpan de aluminiu, de ex. pompele Bosch CP4).")
            .addCause("Injectoare cu pierderi mari pe returul de motorină.")
            .addSolution("Demontați regulatorul de pe pompa de înaltă presiune și verificați-l de prezența șpanului metalic. Dacă există șpan, trebuie schimbat tot sistemul de alimentare (rezervor spălat, pompă nouă, injectoare noi/recondiționate)!")
            .addSolution("Înlocuirea filtrului de combustibil.")
            .addSolution("Măsurarea returului injectoarelor în eprubete.")
            .addSolution("Verificarea senzorului de presiune de pe rampă."));

        // ---------------- P1602 (18010) ----------------
        db.put("P1602", new FaultInfo("P1602", "Alimentare terminal 30 - Tensiune prea mică",
            "Tensiunea electrică directă de la baterie (Terminal 30) a scăzut sub pragul minim. Acest cod se stochează aproape întotdeauna când bateria este deconectată sau descărcată complet.")
            .addSymptom("Niciun simptom direct în mers.")
            .addSymptom("Erori stocate pe multiple module legate de tensiune scăzută.")
            .addCause("Bateria mașinii a fost deconectată în timpul lucrărilor de service.")
            .addCause("Baterie descărcată sau defectă (tensiune mică la pornire).")
            .addCause("Contacte imperfecte sau borne oxidate la baterie.")
            .addSolution("Ștergeți codul de eroare; dacă nu reapare, a fost doar rezultatul deconectării bateriei.")
            .addSolution("Verificarea stării de încărcare și a sănătății bateriei (test de descărcare).")
            .addSolution("Curățarea și strângerea bornelor bateriei.")
            .addSolution("Verificarea alternatorului (tensiunea de încărcare trebuie să fie între 13.8V și 14.4V)."));
    }

    public static FaultInfo getAdvice(String code, String description) {
        if (code != null) {
            code = code.trim().toUpperCase();
            if (db.containsKey(code)) {
                return db.get(code);
            }
            if (vagToObd.containsKey(code)) {
                String obd = vagToObd.get(code);
                if (db.containsKey(obd)) {
                    FaultInfo mappedInfo = db.get(obd);
                    FaultInfo cloned = new FaultInfo(code + " (" + obd + ")", mappedInfo.title, mappedInfo.explanation);
                    cloned.symptoms = mappedInfo.symptoms;
                    cloned.causes = mappedInfo.causes;
                    cloned.solutions = mappedInfo.solutions;
                    return cloned;
                }
            }
        }
        return generateGenericAdvice(code, description);
    }

    private static FaultInfo generateGenericAdvice(String code, String description) {
        String cleanCode = code != null ? code.trim() : "Cod Necunoscut";
        String cleanDesc = description != null ? LogParser.cleanText(description).toLowerCase() : "";

        FaultInfo info = new FaultInfo(cleanCode, "Cod nestocat în baza locală directă",
            "Acest cod specific nu este înregistrat în mod explicit în baza locală, dar am analizat termenii din descriere pentru a-ți oferi diagnoza și soluțiile posibile.");

        boolean matched = false;

        if (cleanDesc.contains("clapet") || cleanDesc.contains("galerie") || cleanDesc.contains("intake") || cleanDesc.contains("runner") || cleanDesc.contains("v157") || cleanDesc.contains("flap")) {
            info.title = "Defect clapetă galerie admisie / Control aer";
            info.explanation = "Eroarea se referă la sistemul de clapete din galeria de admisie (folosite pentru modificarea fluxului de aer în funcție de turație). Uzura mecanică sau murdăria sunt cauzele principale.";
            info.addSymptom("Martor motor aprins.")
                .addSymptom("Dificultăți de pornire sau mers neregulat la ralanti.")
                .addCause("Uzura limitatorului mecanic din plastic al motorașului de acționare.")
                .addCause("Galerie colmatată cu reziduuri de funingine și ulei.")
                .addSolution("Verificați mișcarea fizică a clapetelor demontând furtunul de admisie.")
                .addSolution("Instalați un kit limitator de aluminiu (pentru erorile de tip P2015).")
                .addSolution("Curățați galeria de admisie și clapeta de accelerație.");
            matched = true;
        }

        if (cleanDesc.contains("egr") || cleanDesc.contains("recirculare") || cleanDesc.contains("exh") || cleanDesc.contains("n18")) {
            info.title = "Defect EGR (Recirculare gaze eșapament)";
            info.explanation = "Eroarea semnalează o funcționare defectuoasă a supapei EGR. Gazele de eșapament nu sunt recirculate corect, afectând emisiile și comportamentul mașinii.";
            info.addSymptom("Martor motor aprins sau spirala clipind.")
                .addSymptom("Pierdere de putere (Limp Mode).")
                .addSymptom("Consum crescut sau trepidații.")
                .addCause("Supapa EGR blocată cu calamină pe închis/deschis.")
                .addCause("Defecțiune electrică în servomotorul EGR (N18).")
                .addCause("Scurgere de vacuum pe furtunul de acționare pneumatică.")
                .addSolution("Demontarea și curățarea riguroasă a supapei EGR.")
                .addSolution("Verificarea conexiunilor și a firelor din mufa electrică.")
                .addSolution("Înlocuirea EGR dacă partea electronică sau angrenajul mecanic interior este rupt.");
            matched = true;
        }

        if (cleanDesc.contains("presiune") || cleanDesc.contains("turbo") || cleanDesc.contains("boost") || cleanDesc.contains("supraalimentare") || cleanDesc.contains("underboost") || cleanDesc.contains("overboost") || cleanDesc.contains("n75")) {
            info.title = "Defect presiune aer (Supraalimentare / Turbină)";
            info.explanation = "S-a detectat o nepotrivire între presiunea indicată de senzorul MAP și presiunea comandată de calculator. Aceasta este o problemă comună la sistemele turbo diesel.";
            info.addSymptom("Mașina intră în modul de avarie (Limp Mode) la accelerare.")
                .addSymptom("Spirala bujii clipește.")
                .addCause("Traseul de presiune fisurat (furtun intercooler crăpat).")
                .addCause("Tija geometriei variabile a turbinei gripate de depuneri.")
                .addCause("Capsula vacuumatică a turbinei spartă.")
                .addCause("Electrovalva N75 defectă.")
                .addSolution("Verificați vizual și auditiv dacă scapă aer pe sub capotă la accelerare (furtunuri sparte).")
                .addSolution("Verificați mișcarea liberă a tijei geometriei turbinei.")
                .addSolution("Inspectați rețeaua de vacuum a motorului.");
            matched = true;
        }

        if (cleanDesc.contains("debitmetru") || cleanDesc.contains("maf") || cleanDesc.contains("air flow") || cleanDesc.contains("aer")) {
            if (!matched) {
                info.title = "Defect Debitmetru de aer (Senzor MAF)";
                info.explanation = "Senzorul care măsoară volumul de aer tras de motor trimite valori necorespunzătoare, afectând amestecul de combustibil.";
                info.addSymptom("Martor motor aprins.")
                    .addSymptom("Fum negru în accelerări, consum crescut.")
                    .addCause("Debitmetru murdar sau element intern uzat electric.")
                    .addCause("Furtun de aer crăpat după debitmetru (aer fals).")
                    .addSolution("Curățați senzorul MAF cu un spray dedicat fin.")
                    .addSolution("Verificați etanșeitatea tubulaturii dintre debitmetru și turbină.")
                    .addSolution("Înlocuiți filtrul de aer dacă este îmbâcsit.");
                matched = true;
            }
        }

        if (cleanDesc.contains("misfire") || cleanDesc.contains("rateu") || cleanDesc.contains("combustie") || cleanDesc.contains("cilindr")) {
            info.title = "Rateu combustie detectat";
            info.explanation = "Calculatorul a detectat lipsa de aprindere sau o combustie incompletă pe unul sau mai mulți cilindri.";
            info.addSymptom("Motorul tremură puternic, sună atipic și are putere foarte redusă.")
                .addSymptom("Martorul Check Engine clipește rapid.")
                .addCause("Bujii foarte uzate sau bobine de inducție arse (benzină).")
                .addCause("Cablaj injector slăbit (pini destânși la motoare TDI PD).")
                .addCause("Injector defect sau compresie scăzută.")
                .addSolution("Schimbați bujiile și schimbați poziția bobinelor între cilindri pentru diagnostic.")
                .addSolution("La motoarele TDI PD, verificați strângerea pinilor din mufa injectorului sub capacul de culbutori.")
                .addSolution("Măsurați compresia motorului.");
            matched = true;
        }

        if (cleanDesc.contains("dpf") || cleanDesc.contains("particul") || cleanDesc.contains("soot") || cleanDesc.contains("g450")) {
            info.title = "Defect sistem Filtru de Particule (DPF)";
            info.explanation = "Există o problemă la filtrul DPF, legată de acumularea de funingine, senzorul de presiune diferențială (G450) sau regenerări eșuate.";
            info.addSymptom("Martorul DPF aprins pe bord.")
                .addSymptom("Spirala clipind, motor în modul de urgență.")
                .addCause("Utilizare preponderent în oraș pe distanțe foarte scurte.")
                .addCause("Senzorul G450 defect sau furtunurile sale topite.")
                .addCause("Bujii incandescente arse sau alte defecțiuni care împiedică regenerarea automată.")
                .addSolution("Rezolvați toate erorile active pe motor (de ex: bujiile incandescente sunt obligatorii pentru regenerare).")
                .addSolution("Verificați starea senzorului G450 din spatele motorului.")
                .addSolution("Efectuați un drum lung de autostradă în treapta 4, la 2200-2500 rpm timp de 20-30 minute pentru regenerare.");
            matched = true;
        }

        if (!matched) {
            info.title = "Eroare detectată: " + cleanCode;
            info.explanation = "Codul de eroare '" + cleanCode + "' nu are o diagnoză predefinită în baza locală de date. Vă rugăm să folosiți butoanele de căutare online de mai jos pentru detalii complete pe Ross-Tech Wiki sau Google.";
        }

        return info;
    }
}
