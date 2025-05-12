package druckeryn.documentStructure.BookElements

import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.TableRowStyling
import druckeryn.typesettingConstructs.pageConstants.PageSizes.Points

final case class TableStyling(
    columnWidths: Int => (SizeGetter | ColumnRatio) = (_) => ColumnRatio(1),
    rowStyles: Int => (
        ParagraphStyling => ParagraphStyling,
        TableRowStyling => TableRowStyling
    ) = (_) => (identity, identity)
):
  def getColumnWidthTransformer(
      i: Int,
      numberOfCols: Int,
      pageWidth: Points
  ): Points => Points =
    def toAbs(p: SizeGetter): Float = p match
      case AbsoluteSize(sizeInPoints) => sizeInPoints
      case RatioOfInitialPage(ratio)  => pageWidth * ratio

    columnWidths(i) match
      case w: SizeGetter => (_) => toAbs(w)
      case ColumnRatio(thisRatio) =>
        val (abs, ratios) = Range(0, numberOfCols)
          .map(columnWidths)
          .partitionMap(x =>
            x match
              case x: SizeGetter  => Left(x)
              case ColumnRatio(r) => Right(r)
          )
        val absoluteTotalWidth =
          abs.collect { case x: SizeGetter => toAbs(x) }.sum
        val remaining = pageWidth - absoluteTotalWidth
        (segmentWidth) =>
          (segmentWidth - absoluteTotalWidth) * (thisRatio / ratios.sum)

case class ColumnRatio(r: Float)

def DefaultTableStyling = TableStyling()
