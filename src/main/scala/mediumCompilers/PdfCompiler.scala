package druckeryn

import druckeryn.SemanticChannels.Paragraphed
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfWriter
import java.io.FileOutputStream
import com.lowagie.text.pdf.PdfName
import com.lowagie.text.pdf.PdfString
import com.lowagie.text.Paragraph

object PdfCompiler {
  def paragraphedToA4Pdf(document: Paragraphed) =
    val outputDoc = Document()
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream("TEST_NAME.pdf"))
    outputDoc.open()

    instance
      .getInfo()
      .put(PdfName.CREATOR, PdfString(Document.getVersion()))

    outputDoc.add(Paragraph("Hello World"))

    // val paragraphs = document.getSourceContentSegments

    outputDoc.close()
}
