package druckeryn

import druckeryn.SemanticChannels.Paragraphed
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfWriter
import java.io.FileOutputStream
import com.lowagie.text.pdf.PdfName
import com.lowagie.text.pdf.PdfString
import com.lowagie.text.Paragraph
import com.lowagie.text.pdf.BaseFont
import com.lowagie.text.Font
import com.lowagie.text.pdf.LayoutProcessor

object PdfCompiler {
  def paragraphedToA4Pdf(document: Paragraphed) =
    val outputDoc = Document()
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream("TEST_NAME.pdf"))
    outputDoc.open()

    LayoutProcessor.enableKernLiga()

    instance
      .getInfo()
      .put(PdfName.CREATOR, PdfString(Document.getVersion()))

    val typeface = BaseFont.createFont(
      "C:\\Users\\fiddy\\AppData\\Local\\Microsoft\\Windows\\Fonts\\EBGaramond-Regular.ttf",
      BaseFont.IDENTITY_H,
      BaseFont.EMBEDDED
    )

    val font = Font(typeface, 12);

    val paragraphs = document.getSourceContentSegments
    paragraphs.foreach { p =>
      val paragraph = p.flatMap(_.toString).mkString
      outputDoc.add(Paragraph(paragraph, font))
    }

    outputDoc.close()
}
