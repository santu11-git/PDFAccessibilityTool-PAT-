import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureTreeRoot;

/**
 * ✅ Heading Structure Updated Validator (Acrobat Aligned)
 * -------------------------------------------------------
 * Document-level heading validation only.
 *
 * Acrobat rules covered:
 *  1. Headings → Appropriate Tagging
 *  2. Headings → Paragraph Tagging
 *
 * ✔ Standalone runnable
 * ✔ Consolidated-report compatible
 * ✔ No heuristics / no page-wise output
 *
 * Author : Santu Banerjee
 * Version: 1.1
 */
public class HeadingStructureUpdatedValidator {

    /**
     * Entry point used by ConsolidatedReportGenerator
     */
    public static List<ValidationResultModel> validateHeadingStructure(String filePath) {

        List<ValidationResultModel> results = new ArrayList<>();
        File file = new File(filePath);

        System.out.println("====================================================");
        System.out.println("🔍 Heading Structure Updated Validation (Document-Level)");
        System.out.println("====================================================");

        if (!file.exists()) {
            results.add(new ValidationResultModel(
                    0,
                    "HeadingStructureUpdatedValidator",
                    "File Check",
                    "Fail",
                    "Input PDF file not found."
            ));
            return results;
        }

        try (PDDocument document = PDDocument.load(file)) {

            PDStructureTreeRoot structureTree =
                    document.getDocumentCatalog().getStructureTreeRoot();

            // ─────────────────────────────────────────────
            // CASE 1: PDF is completely untagged
            // ─────────────────────────────────────────────
            if (structureTree == null) {

                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Appropriate Tagging",
                        "Fail",
                        "Document is not tagged. No structure tree present."
                ));

                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Paragraph Tagging",
                        "Fail",
                        "Document is not tagged. Paragraph (<P>) tags missing."
                ));

                return results;
            }

            // ─────────────────────────────────────────────
            // Extract structure elements
            // ─────────────────────────────────────────────
            List<PDStructureElement> elements = new ArrayList<>();
            extractStructureElements(structureTree, elements);

            boolean hasHeadings = elements.stream()
                    .anyMatch(el ->
                            el.getStructureType() != null &&
                            el.getStructureType().matches("H[1-6]"));

            boolean hasParagraphs = elements.stream()
                    .anyMatch(el ->
                            "P".equalsIgnoreCase(el.getStructureType()));

            // ─────────────────────────────────────────────
            // RULE 1: Appropriate Tagging (Acrobat equivalent)
            // ─────────────────────────────────────────────
            if (hasHeadings) {
                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Appropriate Tagging",
                        "Pass",
                        "Semantic heading tags (H1–H6) detected."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Appropriate Tagging",
                        "Fail",
                        "No semantic heading tags (H1–H6) found."
                ));
            }

            // ─────────────────────────────────────────────
            // RULE 2: Paragraph Tagging
            // ─────────────────────────────────────────────
            if (hasParagraphs) {
                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Paragraph Tagging",
                        "Pass",
                        "Paragraph (<P>) tags are present."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "HeadingStructureUpdatedValidator",
                        "Paragraph Tagging",
                        "Fail",
                        "Paragraph (<P>) tags are missing."
                ));
            }

        } catch (IOException e) {

            results.add(new ValidationResultModel(
                    0,
                    "HeadingStructureUpdatedValidator",
                    "Exception",
                    "Fail",
                    e.getMessage()
            ));

            System.err.println("❌ Error processing PDF: " + e.getMessage());
        }

        return results;
    }

    /**
     * Recursively extracts all structure elements from the PDF
     */
    private static void extractStructureElements(
            Object node,
            List<PDStructureElement> elements) {

        if (node instanceof PDStructureTreeRoot) {

            Object kids = ((PDStructureTreeRoot) node).getK();

            if (kids instanceof COSArray) {
                for (COSBase base : (COSArray) kids) {
                    if (base instanceof COSDictionary) {
                        extractStructureElements(
                                new PDStructureElement((COSDictionary) base),
                                elements
                        );
                    }
                }
            } else if (kids instanceof COSDictionary) {
                extractStructureElements(
                        new PDStructureElement((COSDictionary) kids),
                        elements
                );
            }

        } else if (node instanceof PDStructureElement) {

            PDStructureElement element = (PDStructureElement) node;
            elements.add(element);

            Object kids = element.getKids();

            if (kids instanceof List<?>) {
                for (Object child : (List<?>) kids) {
                    extractStructureElements(child, elements);
                }
            } else if (kids instanceof COSArray) {
                for (COSBase base : (COSArray) kids) {
                    if (base instanceof COSDictionary) {
                        extractStructureElements(
                                new PDStructureElement((COSDictionary) base),
                                elements
                        );
                    }
                }
            }
        }
    }

    /**
     * Standalone execution support (Eclipse / CLI)
     */
    public static void main(String[] args) {

        String pdfPath;

        if (args.length > 0) {
            pdfPath = args[0];
        } else {
            // Default local path
            pdfPath = "src/main/resources/ACK203266690310825.pdf";
        }

        List<ValidationResultModel> results =
                validateHeadingStructure(pdfPath);

        System.out.println("\n📊 VALIDATION RESULTS:");
        for (ValidationResultModel r : results) {
            System.out.println(r);
        }

        System.out.println("\n✅ Total checks executed: " + results.size());
    }
}
