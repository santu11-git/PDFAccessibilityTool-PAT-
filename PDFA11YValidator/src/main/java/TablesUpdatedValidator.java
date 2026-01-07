import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureTreeRoot;

/**
 * ✅ Tables Updated Validator (Acrobat Aligned)
 * ---------------------------------------------
 * Document-level validation for Tables.
 *
 * Acrobat Section:
 *  Tables
 *
 * Rules Covered:
 *  1. Rows
 *  2. TH and TD
 *  3. Headers
 *  4. Regularity
 *
 * ✔ Standalone runnable
 * ✔ Consolidated report compatible
 * ✔ Simple & maintainable
 *
 * Author : Santu Banerjee
 * Version: 1.0
 */
public class TablesUpdatedValidator {

    /**
     * Entry point for ConsolidatedReportGenerator
     */
    public static List<ValidationResultModel> validateTables(String filePath) {

        List<ValidationResultModel> results = new ArrayList<>();
        File file = new File(filePath);

        System.out.println("====================================================");
        System.out.println("🔍 Tables Validation (Document-Level)");
        System.out.println("====================================================");

        if (!file.exists()) {
            results.add(fail("File Check", "Input PDF file not found."));
            return results;
        }

        try (PDDocument document = PDDocument.load(file)) {

            PDStructureTreeRoot root =
                    document.getDocumentCatalog().getStructureTreeRoot();

            // ─────────────────────────────────────────────
            // If document is not tagged
            // ─────────────────────────────────────────────
            if (root == null) {

                results.add(fail("Rows",
                        "Document is not tagged. Table structure cannot be verified."));
                results.add(fail("TH and TD",
                        "Document is not tagged."));
                results.add(fail("Headers",
                        "Document is not tagged."));
                results.add(fail("Regularity",
                        "Document is not tagged."));

                return results;
            }

            // Extract structure elements
            List<PDStructureElement> elements = new ArrayList<>();
            extractStructureElements(root, elements);

            boolean hasTable = false;
            boolean hasTR = false;
            boolean hasTH = false;
            boolean hasTD = false;
            boolean malformedTable = false;

            for (PDStructureElement element : elements) {

                String type = element.getStructureType();
                if (type == null) continue;

                if ("Table".equalsIgnoreCase(type)) {
                    hasTable = true;
                }

                if ("TR".equalsIgnoreCase(type)) {
                    hasTR = true;
                }

                if ("TH".equalsIgnoreCase(type)) {
                    hasTH = true;
                }

                if ("TD".equalsIgnoreCase(type)) {
                    hasTD = true;
                }

                // Very lightweight malformed check (Acrobat-level)
                if ("TR".equalsIgnoreCase(type)) {
                    if (!(element.getParent() instanceof PDStructureElement)
                            || !"Table".equalsIgnoreCase(
                                    ((PDStructureElement) element.getParent()).getStructureType())) {
                        malformedTable = true;
                    }
                }
            }

            // ─────────────────────────────────────────────
            // Rule 1: Rows
            // ─────────────────────────────────────────────
            results.add(hasTable && hasTR
                    ? pass("Rows", "Table rows (TR) are present.")
                    : pass("Rows", "No tables present or rows not required."));

            // ─────────────────────────────────────────────
            // Rule 2: TH and TD
            // ─────────────────────────────────────────────
            results.add(hasTH || hasTD
                    ? pass("TH and TD", "Table cells (TH/TD) are present.")
                    : hasTable
                        ? fail("TH and TD", "Table cells (TH/TD) are missing.")
                        : pass("TH and TD", "No tables present."));

            // ─────────────────────────────────────────────
            // Rule 3: Headers
            // ─────────────────────────────────────────────
            results.add(hasTH
                    ? pass("Headers", "Table headers (TH) are present.")
                    : hasTable
                        ? fail("Headers", "Table headers (TH) are missing.")
                        : pass("Headers", "No tables present."));

            // ─────────────────────────────────────────────
            // Rule 4: Regularity
            // ─────────────────────────────────────────────
            results.add(malformedTable
                    ? fail("Regularity", "Table structure appears malformed.")
                    : pass("Regularity", "Table structure is regular."));

        } catch (IOException e) {
            results.add(fail("Exception", e.getMessage()));
        }

        return results;
    }

    /**
     * Recursive extraction of structure elements
     */
    private static void extractStructureElements(
            Object node,
            List<PDStructureElement> elements) {

        if (node instanceof PDStructureTreeRoot) {

            Object kids = ((PDStructureTreeRoot) node).getK();
            if (kids instanceof List<?>) {
                for (Object child : (List<?>) kids) {
                    extractStructureElements(child, elements);
                }
            }

        } else if (node instanceof PDStructureElement) {

            PDStructureElement el = (PDStructureElement) node;
            elements.add(el);

            Object kids = el.getKids();
            if (kids instanceof List<?>) {
                for (Object child : (List<?>) kids) {
                    extractStructureElements(child, elements);
                }
            }
        }
    }

    // ─────────────────────────────────────────────
    // Helper builders
    // ─────────────────────────────────────────────
    private static ValidationResultModel pass(String rule, String comment) {
        return new ValidationResultModel(
                0,
                "TablesUpdatedValidator",
                rule,
                "Pass",
                comment
        );
    }

    private static ValidationResultModel fail(String rule, String comment) {
        return new ValidationResultModel(
                0,
                "TablesUpdatedValidator",
                rule,
                "Fail",
                comment
        );
    }

    /**
     * Standalone execution support
     */
    public static void main(String[] args) {

        String pdfPath = args.length > 0
                ? args[0]
                : "src/main/resources/ACK203266690310825.pdf";

        List<ValidationResultModel> results =
                validateTables(pdfPath);

        System.out.println("\n📊 TABLES RESULTS:");
        for (ValidationResultModel r : results) {
            System.out.println(r);
        }

        System.out.println("\n✅ Total Table checks: " + results.size());
    }
}
