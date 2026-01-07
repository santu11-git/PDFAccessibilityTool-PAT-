import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureTreeRoot;

/**
 * ✅ Document Navigation & Lists Updated Validator (Acrobat Aligned)
 * -----------------------------------------------------------------
 * Covers:
 *  - Bookmarks (Document-level)
 *  - Lists (L, LI, Lbl, LBody)
 *
 * ✔ Standalone runnable
 * ✔ Consolidated-report compatible
 * ✔ Document-level only
 *
 * Author : Santu Banerjee
 * Version: 1.0
 */
public class DocumentNavigationAndListsUpdatedValidator {

    /**
     * Entry point for consolidated report execution
     */
    public static List<ValidationResultModel> validate(String filePath) {

        List<ValidationResultModel> results = new ArrayList<>();
        File file = new File(filePath);

        System.out.println("====================================================");
        System.out.println("🔍 Document Navigation & Lists Validation");
        System.out.println("====================================================");

        if (!file.exists()) {
            results.add(new ValidationResultModel(
                    0,
                    "DocumentNavigationAndListsUpdatedValidator",
                    "File Check",
                    "Fail",
                    "PDF file not found."
            ));
            return results;
        }

        try (PDDocument document = PDDocument.load(file)) {

            /* -------------------------------------------------
             * 1️⃣ BOOKMARKS (Document)
             * ------------------------------------------------- */
            PDDocumentOutline outline =
                    document.getDocumentCatalog().getDocumentOutline();

            boolean hasBookmarks =
                    outline != null && hasOutlineItems(outline.getFirstChild());

            if (hasBookmarks) {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Bookmarks",
                        "Pass",
                        "Document contains bookmarks (outline items)."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Bookmarks",
                        "Fail",
                        "No bookmarks found in the document."
                ));
            }

            /* -------------------------------------------------
             * Structure Tree Check (Required for Lists)
             * ------------------------------------------------- */
            PDStructureTreeRoot root =
                    document.getDocumentCatalog().getStructureTreeRoot();

            if (root == null) {

                // Lists depend on structure tags
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "List Items",
                        "Fail",
                        "Document is not tagged. No list structure present."
                ));

                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Lbl and LBody",
                        "Fail",
                        "Document is not tagged. List labels and bodies missing."
                ));

                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Appropriate Nesting",
                        "Fail",
                        "Document is not tagged. List nesting cannot be determined."
                ));

                return results;
            }

            /* -------------------------------------------------
             * Extract structure elements
             * ------------------------------------------------- */
            List<PDStructureElement> elements = new ArrayList<>();
            extractStructureElements(root, elements);

            boolean hasList = false;
            boolean hasListItem = false;
            boolean hasLbl = false;
            boolean hasLBody = false;
            boolean orphanListItemFound = false;

            for (PDStructureElement el : elements) {

                String type = el.getStructureType();

                if ("L".equalsIgnoreCase(type)) {
                    hasList = true;
                }

                if ("LI".equalsIgnoreCase(type)) {
                    hasListItem = true;

                    // Check parent is L
                    PDStructureElement parent =
                            el.getParent() instanceof PDStructureElement
                                    ? (PDStructureElement) el.getParent()
                                    : null;

                    if (parent == null || !"L".equalsIgnoreCase(parent.getStructureType())) {
                        orphanListItemFound = true;
                    }
                }

                if ("Lbl".equalsIgnoreCase(type)) {
                    hasLbl = true;
                }

                if ("LBody".equalsIgnoreCase(type)) {
                    hasLBody = true;
                }
            }

            /* -------------------------------------------------
             * 2️⃣ LIST ITEMS
             * ------------------------------------------------- */
            if (hasList && hasListItem) {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "List Items",
                        "Pass",
                        "List (<L>) and list items (<LI>) are present."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "List Items",
                        "Fail",
                        "List (<L>) or list items (<LI>) are missing."
                ));
            }

            /* -------------------------------------------------
             * 3️⃣ Lbl and LBody
             * ------------------------------------------------- */
            if (hasLbl && hasLBody) {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Lbl and LBody",
                        "Pass",
                        "List labels (<Lbl>) and bodies (<LBody>) are present."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Lbl and LBody",
                        "Fail",
                        "List labels (<Lbl>) or bodies (<LBody>) are missing."
                ));
            }

            /* -------------------------------------------------
             * 4️⃣ Appropriate Nesting
             * ------------------------------------------------- */
            if (!orphanListItemFound) {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Appropriate Nesting",
                        "Pass",
                        "All list items (<LI>) are correctly nested under lists (<L>)."
                ));
            } else {
                results.add(new ValidationResultModel(
                        0,
                        "DocumentNavigationAndListsUpdatedValidator",
                        "Appropriate Nesting",
                        "Fail",
                        "One or more list items (<LI>) are not nested under a list (<L>)."
                ));
            }

        } catch (IOException e) {

            results.add(new ValidationResultModel(
                    0,
                    "DocumentNavigationAndListsUpdatedValidator",
                    "Exception",
                    "Fail",
                    e.getMessage()
            ));

            System.err.println("❌ Error processing PDF: " + e.getMessage());
        }

        return results;
    }

    /* -------------------------------------------------
     * Helper: Extract structure elements
     * ------------------------------------------------- */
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

    /* -------------------------------------------------
     * Helper: Check bookmark outline items
     * ------------------------------------------------- */
    private static boolean hasOutlineItems(PDOutlineItem item) {

        while (item != null) {
            return true;
        }
        return false;
    }

    /* -------------------------------------------------
     * Standalone execution support
     * ------------------------------------------------- */
    public static void main(String[] args) {

        String pdfPath;

        if (args.length > 0) {
            pdfPath = args[0];
        } else {
            pdfPath = "src/main/resources/ACK203266690310825.pdf";
        }

        List<ValidationResultModel> results = validate(pdfPath);

        System.out.println("\n📊 VALIDATION RESULTS:");
        for (ValidationResultModel r : results) {
            System.out.println(r);
        }

        System.out.println("\n✅ Total checks executed: " + results.size());
    }
}
