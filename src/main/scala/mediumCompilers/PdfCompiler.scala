package druckeryn.mediumCompilers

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
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.totalShrink
import druckeryn.typesettingConstructs.BoxAndGlue.totalStretch
import druckeryn.typesettingConstructs.SemanticChannels.Paginated
import druckeryn.typesettingConstructs.SemanticChannels.Paragraphed
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.documentStructure.BookElements.Image

import java.awt.font.FontRenderContext
import java.io.FileOutputStream
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.util.SmallCaps.toSmallCaps
import com.github.weisj.jsvg.SVGDocument
import com.github.weisj.jsvg.view.ViewBox
import com.lowagie.text.pdf.PdfContentByte
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import java.awt.geom.AffineTransform
import druckeryn.documentStructure.BookElements.SvgImage
import druckeryn.util.MathUtilities.rotateAboutPoint
import java.awt.Shape
import druckeryn.typesettingConstructs.Codex.GraphicsFunc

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

  case class SupplementalSettingParameters(
      cb: PdfContentByte,
      outputDoc: Document,
      lineSpaceDiff: Float,
      underlining: Boolean
  )

  type SupplementalSettingFunc[A] = PartialFunction[
    HBoxElem[A],
    (SupplementalSettingParameters => Unit)
  ]

  def paginatedToPdf[A <: AnyRef](
      document: Paginated[A],
      filepath: String,
      supplementalFunc: SupplementalSettingFunc[A | GraphicsFunc] =
        PartialFunction.empty
  ) =
    val outputDoc = Document()
    if !LayoutProcessor.isEnabled then LayoutProcessor.enableKernLiga()
    val instance =
      PdfWriter.getInstance(outputDoc, FileOutputStream(filepath))
    outputDoc.open()
    val cb = instance.getDirectContent()
    val cbu = instance.getDirectContentUnder()

    var underlining = false

    document.getPages.foreach(p =>
      val (pageWidth, pageHeight) = p.sizeInPoints
      outputDoc.setPageSize(new Rectangle(pageWidth, pageHeight))
      outputDoc.newPage()
      cb.beginText()
      val styledContent = p.getStyledContent(document.getPages)
      styledContent
        .foreach(l =>
          val projectedWidth = l.contents.width

          val spaceDiff = l.intendedWidth - projectedWidth
          val lineStretch = totalStretch(l.contents.contents)
          val lineShrink = totalShrink(l.contents.contents)
          val (x, y) = l.pos

          val clockwiseRotationInRadians =
            l.nonTextStyling.map(_.clockwiseRotationInRadians).getOrElse(0f)

          val cos = Math.cos(clockwiseRotationInRadians).toFloat
          val sin = Math.sin(clockwiseRotationInRadians).toFloat

          cb.setTextMatrix(cos, -sin, sin, cos, x, pageHeight - y)
          cbu.setTextMatrix(cos, -sin, sin, cos, x, pageHeight - y)

          // if l.nonTextStyling.isDefined then
          //   // Coloured background
          //   l.nonTextStyling.get.bgColour match
          //     case Some(colour, (n, e, s, w)) =>
          //       val height = l.contents.height
          //       val sizedTransform = new AffineTransform()
          //       val font = l.nonTextStyling.get.formatting.font
          //       sizedTransform.setToScale(font.pointSize, font.pointSize)
          //       val descenderHeight =
          //         l.nonTextStyling.get.formatting.font.getAwtFont
          //           .getLineMetrics(
          //             "q",
          //             new FontRenderContext(sizedTransform, true, true)
          //           )
          //           .getDescent() * font.pointSize

          //       val nextElemStretcher = 0
          //       // styledContent.dropWhile(_ ne l).drop(1).headOption match
          //       //   case Some(l)
          //       //       if l.pos._2 > y && l.nonTextStyling.isDefined && l.nonTextStyling.get.bgColour == Some(
          //       //         colour,
          //       //         (n, e, s, w)
          //       //       ) =>
          //       //     l.pos._2 - y
          //       //   case _ => 0
          //       val xOffset = -e
          //       val yOffset = -s - descenderHeight
          //       val rectBlX = x + cos * xOffset + sin * yOffset
          //       val rectBlY =
          //         pageHeight - y + (-sin) * xOffset + cos * yOffset
          //       val rectHorizontalVector = rotateAboutPoint(
          //         (0, 0),
          //         (
          //           l.intendedWidth + e + w,
          //           0
          //         ),
          //         -clockwiseRotationInRadians
          //       )
          //       val rectVerticalVector = rotateAboutPoint(
          //         (0, 0),
          //         (
          //           0,
          //           height + s + n
          //         ),
          //         -clockwiseRotationInRadians
          //       )

          //       val bl = (rectBlX, rectBlY)
          //       val tl =
          //         (bl._1 + rectVerticalVector._1, bl._2 + rectVerticalVector._2)
          //       val tr = (
          //         tl._1 + rectHorizontalVector._1,
          //         tl._2 + rectHorizontalVector._2
          //       )
          //       val br =
          //         (
          //           bl._1 + rectHorizontalVector._1,
          //           bl._2 + rectHorizontalVector._2
          //         )
          //       cbu.moveTo(tl._1, tl._2)
          //       cbu.lineTo(tr._1, tr._2)
          //       cbu.lineTo(br._1, br._2)
          //       cbu.lineTo(bl._1, bl._2)
          //       cbu.closePath()

          //       cbu.setColorFill(colour)
          //       cbu.fill()
          //     case None =>

          l.contents.flattenedContents.foreach(c =>
            c match
              case PrimitiveHBox(
                    height,
                    width,
                    depth,
                    contents: FormattedString
                  ) =>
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
                // val (xOffset, yOffset) = rotateAboutPoint(
                //   (0, 0),
                //   (linearXOffset, linearYOffset),
                //   clockwiseRotationInRadians
                // )
                // cb.setTextMatrix(x + xOffset, y - yOffset)
                cb.moveText(xOffset, -yOffset)

                val text =
                  if contents.formatting.smallCaps then
                    toSmallCaps(contents.text)
                  else contents.text

                cb.showText(text)

                // Add underline
                underlining = contents.formatting.underlined
                if underlining then
                  cb.moveTo(x, y - 0.5f)
                  cb.setLineWidth(0.4f)
                  cb.lineTo(x + width, y - 0.5f)
                  cb.stroke()
                cb.moveText(+width, 0)

                cb.moveText(-xOffset, yOffset)

              case Glue(ideal, shrink, stretch) =>
                val x = cb.getXTLM()
                val y = cb.getYTLM()
                val glueDiff =
                  if spaceDiff < 0 then shrink * (spaceDiff / lineShrink)
                  else stretch * (spaceDiff / lineStretch)
                if underlining then
                  cb.moveTo(x, y - 0.5f)
                  cb.setLineWidth(0.4f)
                  cb.lineTo(x + ideal + glueDiff, y - 0.5f)
                  cb.stroke()
                cb.moveText(ideal + glueDiff, 0)

              case PrimitiveHBox(
                    height,
                    width,
                    depth,
                    Image(src: com.lowagie.text.Image, caption, bg)
                  ) =>
                val x = cb.getXTLM()
                val y = cb.getYTLM()
                src.setAbsolutePosition(x, y)
                src.scaleAbsolute(width, height)
                if bg then cbu.addImage(src) else cb.addImage(src)
                cb.moveText(width, 0)

              case PrimitiveHBox(
                    height,
                    width,
                    depth,
                    Image(src: SvgImage, caption, bg)
                  ) =>
                val x = cb.getXTLM()
                val y = cb.getYTLM()
                val tp =
                  if bg then cbu.createTemplate(width, height)
                  else cb.createTemplate(width, height)
                val g2d = tp.createGraphics(width, height)
                src.doc.render(
                  null,
                  g2d,
                  ViewBox(0, 0, width, height)
                ) // , ViewBox(0, 0, x + width, y + height))
                g2d.dispose()
                if bg then cbu.addTemplate(tp, x, y)
                else cb.addTemplate(tp, x, y)

              case PrimitiveHBox(
                    height,
                    width,
                    depth,
                    contents: GraphicsFunc
                  ) =>
                val x = cbu.getXTLM()
                val y = cbu.getYTLM()
                val tp = cbu.createTemplate(pageWidth, pageHeight)
                val g2d = tp.createGraphics(pageWidth, pageHeight)
                // g2d.rotate(clockwiseRotationInRadians, x, y + height)
                contents.f(g2d)
                g2d.dispose()
                cbu.addTemplate(tp, 0, 0)

              case a if supplementalFunc.isDefinedAt(a) =>
                supplementalFunc(a)(
                  SupplementalSettingParameters(
                    cb,
                    outputDoc,
                    spaceDiff,
                    underlining
                  )
                )

              case a =>
          )
          val x2 = cb.getXTLM()
        )
      cb.endText()
    )

    outputDoc.close()
