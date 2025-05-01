package druckeryn.maths

import druckeryn.NonLatinSymbols.lambda
import druckeryn.NonLatinSymbols.Lambda

trait UsesTexExpressionsAndPredefinedSymbols:
  extension (s: String)
    def unary_+ = SymbolExpression(s)
    def unary_! = [E: RegnellExp] => (e: E) => UnaryOpExpression(s, e)

  // extension (e: DruckerynMathsExp)
  //   infix def <(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("<", e, e2)
  //   infix def lt(e2: DruckerynMathsExp): DruckerynMathsExp = e.<(e2)

  //   infix def </(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("\\nless", e, e2)
  //   infix def nlt(e2: DruckerynMathsExp): DruckerynMathsExp = e </ e2

  //   infix def lte(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("\\leq", e, e2)
  //   infix def ≤(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
  //   infix def <=(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
  //   infix def leq(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
  //   infix def lte2(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("\\leqslant", e, e2)

  //   infix def nlte(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("\\nleq", e, e2)
  //   infix def <=/(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
  //   infix def ≤/(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
  //   infix def nleq(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
  //   infix def nleq2(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("\\nleqslant", e, e2)

  //   infix def >(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp(">", e, e2)
  //   infix def gt(e2: DruckerynMathsExp): DruckerynMathsExp = e > e2

  //   infix def >/(e2: DruckerynMathsExp): DruckerynMathsExp =
  //     BinaryOperationExp("", e, e2)

  // An argument could be made that this method of providing a
  // preset library ties the implementation too closely to TeX
  // In practice, any pattern match for other functionality could
  // easily match on specific variables (e.g. to translate varkappa to kappa)

  val alpha = +"α"
  val Alpha = +"Α"
  val beta = +"β"
  val Beta = +"Β"
  val gamma = +"γ"
  val Gamma = +"Γ"
  val delta = +"δ"
  val Delta = +"Δ"
  val epsilon = +"ε"
  val Epsilon = +"Ε"
  val epsilon2 = +"ϵ"
  val zeta = +"ζ"
  val Zeta = +"Ζ"
  val eta = +"η"
  val Eta = +"Η"
  val theta = +"θ"
  val Theta = +"Θ"
  val theta2 = +"ϑ"
  val iota = +"ι"
  val Iota = +"Ι"
  val kappa = +"κ"
  val Kappa = +"Κ"
  val kappa2 = +"ϰ"
  val lambda = +"λ"
  val Lambda = +"Λ"
  val mu = +"μ"
  val Mu = +"Μ"
  val nu = +"ν"
  val Nu = +"Ν"
  val xi = +"ξ"
  val Xi = +"Ξ"
  val omicron = +"ο"
  val Omicron = +"Ο"
  val pi = +"π"
  val Pi = +"Π"
  val pi2 = +"ϖ"
  val rho = +"ρ"
  val Rho = +"Ρ"
  val rho2 = +"ϱ"
  val sigma = +"σ"
  val Sigma = +"Σ"
  val sigma2 = +"ς"
  val tau = +"τ"
  val Tau = +"Τ"
  val upsilon = +"υ"
  val Upsilon = +"Υ"
  val phi = +"ϕ"
  val Phi = +"Φ"
  val phi2 = +"φ"
  val chi = +"χ"
  val Chi = +"Χ"
  val psi = +"ψ"
  val Psi = +"Ψ"
  val omega = +"ω"
  val Omega = +"Ω"

  val digamma = +"ϝ"
  val Digamma = +"Ϝ"

  val α = alpha
  val Α = Alpha
  val β = beta
  val Β = beta
  val γ = gamma
  val Γ = Gamma
  val δ = delta
  val Δ = delta
  val ε = epsilon
  val ϵ = epsilon2
  val Ε = Epsilon
  val ζ = zeta
  val Ζ = Zeta
  val η = eta
  val Η = Eta
  val θ = theta
  val Θ = Theta
  val ϑ = theta2
  val ι = iota
  val Ι = Iota
  val κ = kappa
  val Κ = Kappa
  val ϰ = kappa2
  val λ = lambda
  val Λ = Lambda
  val μ = mu
  val Μ = Mu
  val ν = nu
  val Ν = Nu
  val ξ = xi
  val Ξ = Xi
  val ο = omicron
  val Ο = Omicron
  val π = pi
  val Π = Pi
  val ϖ = pi2
  val ρ = rho
  val Ρ = Rho
  val ϱ = rho2
  val σ = sigma
  val Σ = Sigma
  val ς = sigma2
  val τ = tau
  val Τ = Tau
  val υ = upsilon
  val Υ = Upsilon
  val ϕ = phi
  val Φ = Phi
  val φ = phi2
  val χ = chi
  val Χ = Chi
  val ψ = psi
  val Ψ = Psi
  val ω = omega
  val Ω = Omega

  val + = !"+"
  val - = !"-"
  val not = !"¬"
  val ¬ = not
  val ! = !"!" // I love programming
  val `#` = "#"
  val primorial = `#`
