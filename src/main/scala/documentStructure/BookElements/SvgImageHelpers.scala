package documentStructure.BookElements

import druckeryn.BookElements.Image
import com.github.weisj.jsvg.parser.SVGLoader
import java.io.File

// Using V-F's methods proposed in https://github.com/LibrePDF/OpenPDF/issues/82#issuecomment-532169350
// object SvgImageHelpers:
//   def ImageFromSVG[A](filepath: String): Image[A] =
//     val factory = new org.apache.batik.anim.dom.SAXSVGDocumentFactory(
//       XMLResourceDescriptor.getXMLParserClassName()
//     )
//     val svgDocument = factory.createSVGDocument("", FileInputStream(filepath))
//     val userAgent = new org.apache.batik.bridge.UserAgentAdapter()
//     val loader = new org.apache.batik.bridge.DocumentLoader(userAgent)
//     val context = new org.apache.batik.bridge.BridgeContext(userAgent, loader)
//     context.setDynamicState(org.apache.batik.bridge.BridgeContext.DYNAMIC)
//     val builder = new org.apache.batik.bridge.GVTBuilder()
//     val rootGraphicsNode = builder.build(context, svgDocument)

//     val svgImageWidthInPx =
//       rootGraphicsNode.getPrimitiveBounds().getWidth().toFloat
//     val svgImageHeightInPx =
//       rootGraphicsNode.getPrimitiveBounds().getHeight().toFloat

//     val img = BufferedImage(svgImageWidthInPx, svgImageHeightInPx, )

//     val g2d = new SVGGraphics2D(svgDocument)
//     Image(g2d, Nil)
object SvgImageHelpers:
  def ImageFromSVG[A](filepath: String): Image[A] =
    val loader = SVGLoader()
    val svgDoc = loader.load(File(filepath).toURI().toURL())
    Image[A](svgDoc, Nil)
