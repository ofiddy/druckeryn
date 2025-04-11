package druckeryn

import com.lowagie.text.Chunk
import com.lowagie.text.Document
import com.lowagie.text.Element.ALIGN_JUSTIFIED
import com.lowagie.text.Font
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.BaseFont
import com.lowagie.text.pdf.HyphenationAuto
import com.lowagie.text.pdf.LayoutProcessor
import com.lowagie.text.pdf.PdfName
import com.lowagie.text.pdf.PdfString
import com.lowagie.text.pdf.PdfWriter
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.totalShrink
import druckeryn.BoxAndGlue.totalStretch
import druckeryn.SemanticChannels.Paginated
import druckeryn.SemanticChannels.Paragraphed
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face

import java.awt.font.FontRenderContext
import java.io.FileOutputStream
import druckeryn.RichText.FormattedString

object PdfCompiler:
  def paragraphedToPdf(pagesize: Rectangle)(
      document: Paragraphed[?]
  ) =
    val outputDoc = Document()
    outputDoc.setPageSize(pagesize)
    outputDoc.setMargins(72, 72, 72, 72)
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream("TEST_NAME.pdf"))
    outputDoc.open()

    Hyphenator.setHyphenDir("hyphendir")
    LayoutProcessor.enableKernLiga()
    val auto = new HyphenationAuto("en", "GB", 3, 3);

    instance
      .getInfo()
      .put(PdfName.CREATOR, PdfString(Document.getVersion()))

    val typeface = eb_garamond_regular_face.getBaseTypeface

    val font = Font(typeface, 11)

    val paragraphs = document.getSourceContentSegments
    paragraphs.foreach { p =>
      val paragraphText = p.toString()
      val chunk = Chunk()
      val paragraph = Paragraph()
      paragraph.setAlignment(ALIGN_JUSTIFIED)
      chunk.setHyphenation(auto)
      chunk.setFont(font)
      chunk.append(paragraphText)
      chunk.setCharacterSpacing(0)
      paragraph.add(chunk)
      outputDoc.add(paragraph)
    }

    outputDoc.close()

  def paginatedToPdf[A](document: Paginated[A]) =
    val outputDoc = Document()
    LayoutProcessor.enableKernLiga()
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream("TEST_NAME.pdf"))
    outputDoc.open()
    val cb = instance.getDirectContent()

    document.getPages.foreach(p =>
      val (pageWidth, pageHeight) = p.sizeInPoints
      outputDoc.setPageSize(new Rectangle(pageWidth, pageHeight))
      outputDoc.newPage()
      cb.beginText()
      p.getOrderedAndPositionedContent.foreach(l =>
        val projectedWidth = l.contents.width
        val contentWidth = l.contents.flattenedContents
          .map(hbe =>
            hbe match
              case PrimitiveHBox(_, _, _, FormattedString(s, t)) =>
                LayoutProcessor.loadFont(
                  t.font.face.getBaseTypeface,
                  t.font.face.filepath
                )
                LayoutProcessor
                  .computeGlyphVector(
                    t.font.face.getBaseTypeface,
                    t.font.pointSize,
                    s
                  )
                  .getVisualBounds()
                  .getWidth()
                  .toFloat
              case Glue(i, _, _)                 => i.toFloat
              case PrimitiveHBox(_, width, _, _) => width
              case _                             => 0f
          )
          .sum()

        val spaceDiff = l.intendedWidth - projectedWidth
        val lineStretch = totalStretch(l.contents.contents)
        val lineShrink = totalShrink(l.contents.contents)
        val (x, y) = l.pos
        cb.setTextMatrix(x, pageHeight - y)
        l.contents.flattenedContents.foreach(_ match

          case PrimitiveHBox(height, width, depth, contents: FormattedString) =>
            val typeface = contents.formatting.font.face.getBaseTypeface
            LayoutProcessor.loadFont(
              typeface,
              contents.formatting.font.face.filepath
            )
            cb.setFontAndSize(typeface, contents.formatting.font.pointSize)
            cb.setColorFill(contents.formatting.font.colour)
            val x = cb.getXTLM()
            val y = cb.getYTLM()

            val xOffset = contents.formatting.xPointOffset
            val yOffset = contents.formatting.yPointOffset
            cb.setTextMatrix(x + xOffset, y - yOffset)
            cb.showText(contents.text)
            cb.setTextMatrix(x + width + contents.formatting.kerning, y)

          case Glue(ideal, shrink, stretch) =>
            val x = cb.getXTLM()
            val y = cb.getYTLM()
            val glueDiff =
              if spaceDiff < 0 then shrink * (spaceDiff / lineShrink)
              else stretch * (spaceDiff / lineStretch)
            cb.setTextMatrix(x + ideal + glueDiff, y)

          case _ =>
        )
        val x2 = cb.getXTLM()
      )
      cb.endText()
    )

    outputDoc.close()
