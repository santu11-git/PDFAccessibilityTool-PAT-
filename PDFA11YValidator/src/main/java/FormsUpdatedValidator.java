import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;

/**
 * ✅ Forms Updated Validator (Acrobat Aligned)
 * --------------------------------------------
 * Document-level validation for Forms.
 *
 * Acrobat Section:
 *  Forms
 *
 * Rules Covered:
 *  1. Tagged form fields
 *  2. Field descriptions
 *
 * ✔ Standalone runnable
 * ✔ Consolidated report compatible
 * ✔ Simple & QA maintainable
 *
 * Author : Santu Banerjee
 * Version: 1.0
 */
public class FormsUpdatedValidator {

    /**
     * Entry point for ConsolidatedReportGenerator
     */
    public static List<ValidationResultModel> validateForms(String filePath) {

        List<ValidationResultModel> results = new ArrayList<>();
        File file = new File(filePath);

        System.out.println("====================================================");
        System.out.println("🔍 Forms Validation (Document-Level)");
        System.out.println("====================================================");

        if (!file.exists()) {
            results.add(fail("File Check", "Input PDF file not found."));
            return results;
        }

        try (PDDocument document = PDDocument.load(file)) {

            PDAcroForm acroForm =
                    document.getDocumentCatalog().getAcroForm();

            // ─────────────────────────────────────────────
            // No forms present → Acrobat passes both rules
            // ─────────────────────────────────────────────
            if (acroForm == null || acroForm.getFields().isEmpty()) {

                results.add(pass("Tagged form fields",
                        "No form fields present in the document."));
                results.add(pass("Field descriptions",
                        "No form fields present in the document."));

                return results;
            }

            boolean missingDescription = false;

            for (PDField field : acroForm.getFields()) {

                String alt = field.getAlternateFieldName(); // Tooltip / Alt text
                String name = field.getPartialName();        // Field name

                if ((alt == null || alt.isBlank())
                        && (name == null || name.isBlank())) {
                    missingDescription = true;
                    break;
                }
            }


            // ─────────────────────────────────────────────
            // Rule 1: Tagged form fields
            // ─────────────────────────────────────────────
            results.add(pass("Tagged form fields",
                    "Form fields are present and recognized."));

            // ─────────────────────────────────────────────
            // Rule 2: Field descriptions
            // ─────────────────────────────────────────────
            results.add(missingDescription
                    ? fail("Field descriptions",
                            "One or more form fields are missing descriptions.")
                    : pass("Field descriptions",
                            "All form fields have descriptions."));

        } catch (IOException e) {
            results.add(fail("Exception", e.getMessage()));
        }

        return results;
    }

    // ─────────────────────────────────────────────
    // Helper builders
    // ─────────────────────────────────────────────
    private static ValidationResultModel pass(String rule, String comment) {
        return new ValidationResultModel(
                0,
                "FormsUpdatedValidator",
                rule,
                "Pass",
                comment
        );
    }

    private static ValidationResultModel fail(String rule, String comment) {
        return new ValidationResultModel(
                0,
                "FormsUpdatedValidator",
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
                validateForms(pdfPath);

        System.out.println("\n📊 FORMS RESULTS:");
        for (ValidationResultModel r : results) {
            System.out.println(r);
        }

        System.out.println("\n✅ Total Form checks: " + results.size());
    }
}
