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
import com.lowagie.text.Element.ALIGN_JUSTIFIED
import com.lowagie.text.PageSize
import com.lowagie.text.pdf.HyphenationAuto
import com.lowagie.text.pdf.hyphenation.Hyphenator
import com.lowagie.text.Chunk

object PdfCompiler {
  def paragraphedToA4Pdf(document: Paragraphed) =
    val outputDoc = Document()
    outputDoc.setPageSize(PageSize.A5)
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream("TEST_NAME.pdf"))
    outputDoc.open()

    Hyphenator.setHyphenDir("hyphendir")
    LayoutProcessor.enableKernLiga()
    val auto = new HyphenationAuto("en", "GB", 3, 3);

    instance
      .getInfo()
      .put(PdfName.CREATOR, PdfString(Document.getVersion()))

    val typeface = BaseFont.createFont(
      "C:\\Users\\fiddy\\AppData\\Local\\Microsoft\\Windows\\Fonts\\EBGaramond-Regular.ttf",
      BaseFont.IDENTITY_H,
      BaseFont.EMBEDDED
    )

    val font = Font(typeface, 11);

    val paragraphs = document.getSourceContentSegments
    paragraphs.foreach { p =>
      val paragraphText = p.flatMap(_.toString).mkString
      val chunk = Chunk()
      val paragraph = Paragraph()
      paragraph.setAlignment(ALIGN_JUSTIFIED)
      chunk.setHyphenation(auto)
      chunk.setFont(font)
      chunk.append(paragraphText)
      paragraph.add(chunk)
      outputDoc.add(paragraph)
    }

    outputDoc.close()
}
