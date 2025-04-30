package druckeryn.maths

import druckeryn.NonLatinSymbols.lambda
import druckeryn.NonLatinSymbols.Lambda

trait UsesTexExpressionsAndPredefinedSymbols:
  extension (s: String)
    def unary_+ = TexAtomExp(s)
    def unary_! = (e: DruckerynMathsExp) => UnaryOperationExp(s, e)

  extension (e: DruckerynMathsExp)
    infix def <(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("<", e, e2)
    infix def lt(e2: DruckerynMathsExp): DruckerynMathsExp = e.<(e2)

    infix def </(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("\\nless", e, e2)
    infix def nlt(e2: DruckerynMathsExp): DruckerynMathsExp = e </ e2

    infix def lte(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("\\leq", e, e2)
    infix def ≤(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
    infix def <=(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
    infix def leq(e2: DruckerynMathsExp): DruckerynMathsExp = e lte e2
    infix def lte2(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("\\leqslant", e, e2)

    infix def nlte(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("\\nleq", e, e2)
    infix def <=/(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
    infix def ≤/(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
    infix def nleq(e2: DruckerynMathsExp): DruckerynMathsExp = e nlte e2
    infix def nleq2(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("\\nleqslant", e, e2)

    infix def >(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp(">", e, e2)
    infix def gt(e2: DruckerynMathsExp): DruckerynMathsExp = e > e2

    infix def >/(e2: DruckerynMathsExp): DruckerynMathsExp =
      BinaryOperationExp("", e, e2)

  // An argument could be made that this method of providing a
  // preset library ties the implementation too closely to TeX
  // In practice, any pattern match for other functionality could
  // easily match on specific variables (e.g. to translate varkappa to kappa)

  val alpha = +"alpha"
  val Alpha = +"Alpha"
  val beta = +"beta"
  val Beta = +"Beta"
  val gamma = +"gamma"
  val Gamma = +"Gamma"
  val delta = +"delta"
  val Delta = +"Delta"
  val epsilon = +"epsilon"
  val Epsilon = +"Epsilon"
  val epsilon2 = +"varepsilon"
  val zeta = +"zeta"
  val Zeta = +"Zeta"
  val eta = +"eta"
  val Eta = +"Eta"
  val theta = +"theta"
  val Theta = +"theta"
  val theta2 = +"vartheta"
  val iota = +"iota"
  val Iota = +"Iota"
  val kappa = +"kappa"
  val Kappa = +"Kappa"
  val kappa2 = +"varkappa"
  val lambda = +"lambda"
  val Lambda = +"Lambda"
  val mu = +"mu"
  val Mu = +"Mu"
  val nu = +"nu"
  val Nu = +"Nu"
  val xi = +"xi"
  val Xi = +"Xi"
  val omicron = +"omicron"
  val Omicron = +"Omicron"
  val pi = +"pi"
  val Pi = +"Pi"
  val pi2 = +"varpi"
  val rho = +"rho"
  val Rho = +"Rho"
  val rho2 = +"varrho"
  val sigma = +"sigma"
  val Sigma = +"Sigma"
  val sigma2 = +"varsigma"
  val tau = +"tau"
  val Tau = +"Tau"
  val upsilon = +"upsilon"
  val Upsilon = +"Upsilon"
  val phi = +"phi"
  val Phi = +"Phi"
  val phi2 = +"phi2"
  val chi = +"chi"
  val Chi = +"Chi"
  val psi = +"psi"
  val Psi = +"Psi"
  val omega = +"omega"
  val Omega = +"Omega"

  val digamma = +"digamma"
  val Digamma = +"Digamma"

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
  val not = !"\\neg"
  val ¬ = not
  val ! = !"!" // I love programming
  val `#` = "\\#"
  val primorial = `#`
