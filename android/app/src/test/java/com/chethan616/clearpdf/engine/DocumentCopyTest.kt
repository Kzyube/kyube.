package com.chethan616.clearpdf.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class DocumentCopyTest {
    @Test
    fun duplicateKeepsTheExtensionAndOtherDotsInTheName() {
        assertEquals("Term.2 copy.DOCX", DocumentTypes.duplicateName("Term.2.DOCX"))
        assertEquals("Form copy.pdf", DocumentTypes.duplicateName("Form.pdf"))
        assertEquals("Scan copy.pdf", DocumentTypes.duplicateName("Scan"))
    }

    @Test
    fun copiesOfferTheMatchingDocumentTypeToAndroid() {
        val types = mapOf(
            "DOCX" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "ods" to "application/vnd.oasis.opendocument.spreadsheet",
            "pptm" to "application/vnd.ms-powerpoint.presentation.macroEnabled.12",
            "xltx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.template",
            "csv" to "text/csv",
            "pdf" to "application/pdf",
        )
        for ((extension, mime) in types) {
            val name = "Term.2.$extension"
            assertEquals(mime, DocumentTypes.mimeOf(name))
            assertEquals(mime, DocumentTypes.mimeOf(DocumentTypes.duplicateName(name)))
        }
    }
}
