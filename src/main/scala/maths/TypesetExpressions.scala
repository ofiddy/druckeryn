// package druckeryn.maths

// trait DruckerynMathsExp

// trait CanBeAtom:
//   def superscript: Option[DruckerynMathsExp]
//   def subscript: Option[DruckerynMathsExp]

// case class ManualExpression(
//     s: String,
//     superscript: Option[DruckerynMathsExp] = None,
//     subscript: Option[DruckerynMathsExp] = None
// ) extends DruckerynMathsExp
//     with CanBeAtom

// case class NumberExp(
//     n: Number,
//     superscript: Option[DruckerynMathsExp] = None,
//     subscript: Option[DruckerynMathsExp] = None
// ) extends DruckerynMathsExp
//     with CanBeAtom

// case class TexAtomExp(
//     s: String,
//     superscript: Option[DruckerynMathsExp] = None,
//     subscript: Option[DruckerynMathsExp] = None
// ) extends DruckerynMathsExp
//     with CanBeAtom

// case class UnaryOperationExp(
//     opString: String,
//     exp: DruckerynMathsExp
// ) extends DruckerynMathsExp

// case class BinaryOperationExp(
//     opString: String,
//     lExp: DruckerynMathsExp,
//     rExp: DruckerynMathsExp
// ) extends DruckerynMathsExp
