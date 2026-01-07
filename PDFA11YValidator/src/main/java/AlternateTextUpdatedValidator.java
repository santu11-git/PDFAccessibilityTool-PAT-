import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureTreeRoot;

/**
 * ✅ Alternate Text Updated Validator (Acrobat Aligned)
 * ----------------------------------------------------
 * Document-level validation of Alternate Text rules.
 *
 * Acrobat Section:
 *  Alternate Text
 *
 * Rules Covered:
 *  1. Figures alternate text
 *  2. Nested alternate text
 *  3. Associated with content
 *  4. Other elements alternate text
 *
 * ✔ Standalone runnable
 * ✔ Consolidated report compatible
 * ✔ Document-level (page = 0)
 *
 * Author : Santu Banerjee
 * Version: 1.0
 */
public class AlternateTextUpdatedValidator {

    /**
     * Entry point for ConsolidatedReportGenerator
     */
    public static List<ValidationResultModel> validateAlternateText(String filePath) {

        List<ValidationResultModel> results = new ArrayList<>();
        File file = new File(filePath);

        System.out.println("====================================================");
        System.out.println("🔍 Alternate Text Validation (Document-Level)");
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

                results.add(fail("Figures alternate text",
                        "Document is not tagged. Alternate text cannot be verified."));
                results.add(fail("Nested alternate text",
                        "Document is not tagged."));
                results.add(fail("Associated with content",
                        "Document is not tagged."));
                results.add(fail("Other elements alternate text",
                        "Document is not tagged."));

                return results;
            }

            // Extract structure elements
            List<PDStructureElement> elements = new ArrayList<>();
            extractStructureElements(root, elements);

            boolean missingFigureAlt = false;
            boolean nestedAltDetected = false;
            boolean unassociatedAlt = false;
            boolean otherAltMissing = false;

            for (PDStructureElement element : elements) {

                String type = element.getStructureType();
                COSDictionary dict = element.getCOSObject();
                boolean hasAlt = dict.containsKey(COSName.ALT);

                // ─────────────────────────────────────────
                // Rule 1: Figures alternate text
                // ─────────────────────────────────────────
                if ("Figure".equalsIgnoreCase(type)) {
                    if (!hasAlt) {
                        missingFigureAlt = true;
                    }
                }

                // ─────────────────────────────────────────
                // Rule 2: Nested alternate text
                // ─────────────────────────────────────────
                if (hasAlt && element.getParent() instanceof PDStructureElement) {
                    PDStructureElement parent = (PDStructureElement) element.getParent();
                    if (parent.getCOSObject().containsKey(COSName.ALT)) {
                        nestedAltDetected = true;
                    }
                }

                // ─────────────────────────────────────────
                // Rule 3: Associated with content
                // ─────────────────────────────────────────
                if (hasAlt) {
                    Object kids = element.getKids();
                    if (kids == null) {
                        unassociatedAlt = true;
                    }
                }

                // ─────────────────────────────────────────
                // Rule 4: Other elements alternate text
                // ─────────────────────────────────────────
                if (!"Figure".equalsIgnoreCase(type)
                        && ("Formula".equalsIgnoreCase(type)
                        || "Artifact".equalsIgnoreCase(type))) {

                    if (!hasAlt) {
                        otherAltMissing = true;
                    }
                }
            }

            // ─────────────────────────────────────────────
            // Result Mapping (Acrobat-style)
            // ─────────────────────────────────────────────

            results.add(missingFigureAlt
                    ? fail("Figures alternate text",
                            "One or more figures are missing alternate text.")
                    : pass("Figures alternate text",
                            "All figures have alternate text or no figures present."));

            results.add(nestedAltDetected
                    ? fail("Nested alternate text",
                            "Nested alternate text detected.")
                    : pass("Nested alternate text",
                            "No nested alternate text detected."));

            results.add(unassociatedAlt
                    ? fail("Associated with content",
                            "Alternate text is not associated with content.")
                    : pass("Associated with content",
                            "Alternate text is properly associated with content."));

            results.add(otherAltMissing
                    ? fail("Other elements alternate text",
                            "Other elements that require alternate text are missing it.")
                    : pass("Other elements alternate text",
                            "Other elements alternate text is valid."));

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
                "AlternateTextUpdatedValidator",
                rule,
                "Pass",
                comment
        );
    }

    private static ValidationResultModel fail(String rule, String comment) {
        return new ValidationResultModel(
                0,
                "AlternateTextUpdatedValidator",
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
                validateAlternateText(pdfPath);

        System.out.println("\n📊 ALTERNATE TEXT RESULTS:");
        for (ValidationResultModel r : results) {
            System.out.println(r);
        }

        System.out.println("\n✅ Total Alternate Text checks: " + results.size());
    }
}
