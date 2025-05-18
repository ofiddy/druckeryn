package druckeryn.documentStructure.BookElements

import druckeryn.documentStructure.BookElements.Image
import com.github.weisj.jsvg.parser.SVGLoader
import java.io.File
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import com.github.weisj.jsvg.parser.LoaderContext
import java.io.FileReader
import java.nio.CharBuffer
import java.nio.file.Files

object SvgImageHelpers:
  def ImageFromSVG[A](filepath: String): Image[A] =
    val loader = SVGLoader()
    val svgDoc = loader.load(File(filepath).toURI().toURL())
    val str = Files.readString(File(filepath).toPath())
    Image[A](SvgImage(str, svgDoc), Nil)

  def ImageFromSVGString[A](str: String): Image[A] =
    val loader = SVGLoader()
    val stream = new ByteArrayInputStream(
      str.getBytes(StandardCharsets.UTF_8)
    );
    val svgDoc = loader.load(stream, null, LoaderContext.createDefault())
    Image[A](SvgImage(str, svgDoc), Nil)
