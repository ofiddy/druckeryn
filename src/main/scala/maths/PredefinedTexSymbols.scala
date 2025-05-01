package druckeryn.maths

import druckeryn.NonLatinSymbols.lambda
import druckeryn.NonLatinSymbols.Lambda

object TexPredefinedExpressionsAndSymbols:
  extension (s: String)
    def unary_+ = SymbolExpression(s)
    def unary_! = [E: RegnellExp] => (e: E) => UnaryOpExpression(s, e)

    
  extension [E: RegnellExp](e: E)
    infix def <[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("<", e, e2)
    infix def lt[E2: RegnellExp](e2: E2) = e.<(e2)

    infix def </[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("</", e, e2)
    infix def nlt[E2: RegnellExp](e2: E2) = e </ e2

    infix def lte[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("<=", e, e2)
    infix def ≤[E2: RegnellExp](e2: E2) = e lte e2
    infix def <=[E2: RegnellExp](e2: E2) = e lte e2
    infix def leq[E2: RegnellExp](e2: E2) = e lte e2
    infix def lte2[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("\\<", e, e2)

    infix def nlte[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("<=/", e, e2)
    infix def <=/[E2: RegnellExp](e2: E2) = e nlte e2
    infix def ≤/[E2: RegnellExp](e2: E2) = e nlte e2
    infix def nleq[E2: RegnellExp](e2: E2) = e nlte e2
    infix def nlte2[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2]("\\<=/", e, e2)

    infix def >[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2](">", e, e2)
    infix def gt[E2: RegnellExp](e2: E2) = e > e2

    infix def >/[E2: RegnellExp](e2: E2) =
      BinaryOpExpression[E, E2](">/", e, e2)
    infix def ngt[E2: RegnellExp](e2: E2) = e >/ e2

    infix def gte[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2](">=", e, e2)
    infix def >=[E2: RegnellExp](e2: E2) = e gte e2
    infix def ≥[E2: RegnellExp](e2: E2) = e gte e2
    infix def geq[E2: RegnellExp](e2: E2) = e gte e2
    infix def gte2[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("/>", e, e2)

    infix def ngte[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2](">=/", e, e2)
    infix def >=/[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ≥/[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ngeq[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ngte2[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("\\>=/", e, e2)

    infix def precedes[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("≺", e, e2)
    infix def ≺[E2: RegnellExp](e2: E2) = e precedes e2
    infix def succeeds[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("≻", e, e2)
    infix def ≻[E2: RegnellExp](e2: E2) = e succeeds e2
    infix def notPrecedes[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("⊀", e, e2)
    infix def ⊀[E2: RegnellExp](e2: E2) = e notPrecedes e2
    infix def notSucceeds[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("⊁", e, e2)
    infix def ⊁[E2: RegnellExp](e2: E2) = e notPrecedes e2
    infix def precedesEq [E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("≼", e, e2)
    infix def ≼[E2: RegnellExp](e2: E2) = e precedesEq e2
    infix def succeedsEq[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("≽", e, e2)
    infix def ≽[E2: RegnellExp](e2: E2) = e succeedsEq e2
    infix def notPrecedesEq[E2: RegnellExp](e2: E2) = BinaryOpExpression[E, E2]("⋠", e, e2)
    infix def ⋠[E2: RegnellExp](e2: E2) = e notPrecedesEq e2
    infix def notSucceedsEq[E2: RegnellExp](e2: E2) = BinaryOpExpression("⋡", e, e2)
    infix def ⋡[E2: RegnellExp](e2: E2) = e notSucceedsEq e2

    infix def lessLessThan[E2: RegnellExp](e2: E2) = BinaryOpExpression("≪", e, e2)
    infix def <<[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def ≪[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def ltLt[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def muchLessThan[E2: RegnellExp](e2: E2) = e << e2
    infix def lessLessLessThan[E2: RegnellExp](e2: E2) = BinaryOpExpression("⋘", e, e2)
    infix def <<<[E2: RegnellExp](e2: E2) = e lessLessLessThan e2
    infix def ⋘[E2: RegnellExp](e2: E2) = e <<< e2
    infix def ltLtLt[E2: RegnellExp](e2: E2) = e <<< e2
    infix def extremelyLessThan[E2: RegnellExp](e2: E2) = e <<< e2

    infix def greaterGreaterThan[E2: RegnellExp](e2: E2) = BinaryOpExpression("≫", e, e2)
    infix def >>[E2: RegnellExp](e2: E2) = e greaterGreaterThan e2
    infix def ≫[E2: RegnellExp](e2: E2) = e greaterGreaterThan e2
    infix def gtGt[E2: RegnellExp](e2: E2) = e >> e2
    infix def muchGreaterThan[E2: RegnellExp](e2: E2) = e >> e2
    infix def greaterGreaterGreaterThan[E2: RegnellExp](e2: E2) = BinaryOpExpression("⋙", e, e2)
    infix def >>>[E2: RegnellExp](e2: E2) = e greaterGreaterGreaterThan e2
    infix def ⋙[E2: RegnellExp](e2: E2) = e >>> e2
    infix def gtGtGT[E2: RegnellExp](e2: E2) = e >>> e2
    infix def extremelyGreaterThan[E2: RegnellExp](e2: E2) = e >>> e2

    infix def properSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊂", e, e2)
    infix def ⊂[E2: RegnellExp](e2: E2) = e properSubset e2
    infix def notProperSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊄", e, e2)
    infix def ⊄[E2: RegnellExp](e2: E2) = e notProperSubset e2
    infix def subset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊆", e, e2)
    infix def ⊆[E2: RegnellExp](e2: E2) = e subset e2
    infix def notSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊈", e, e2)
    infix def ⊈[E2: RegnellExp](e2: E2) = e notSubset e2

    infix def properSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊃", e, e2)
    infix def ⊃[E2: RegnellExp](e2: E2) = e properSuperset e2
    infix def notProperSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊅", e, e2)
    infix def ⊅[E2: RegnellExp](e2: E2) = e notProperSuperset e2
    infix def superset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊇", e, e2)
    infix def ⊇[E2: RegnellExp](e2: E2) = e superset e2
    infix def notSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊉", e, e2)
    infix def ⊉[E2: RegnellExp](e2: E2) = e notSuperset e2

    infix def squareSub[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊏", e, e2)
    infix def ⊏[E2: RegnellExp](e2: E2) = e squareSub e2
    infix def squareSubEq[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊑", e, e2)
    infix def ⊑[E2: RegnellExp](e2: E2) = e squareSubEq e2
    infix def squareSuper[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊐", e, e2)
    infix def ⊐[E2: RegnellExp](e2: E2) = e squareSuper e2
    infix def squareSuperEq[E2: RegnellExp](e2: E2) = BinaryOpExpression("⊒", e, e2)
    infix def ⊒[E2: RegnellExp](e2: E2) = e squareSuperEq e2

    infix def eq[E2: RegnellExp](e2: E2) = BinaryOpExpression("=", e, e2)
    infix def :=:[E2: RegnellExp](e2: E2) = e eq e2

    infix def eqDot[E2: RegnellExp](e2: E2) = BinaryOpExpression("≐", e, e2)
    infix def ≐[E2: RegnellExp](e2: E2) = e eqDot e2
    infix def equivalent[E2: RegnellExp](e2: E2) = BinaryOpExpression("≡", e, e2)
    infix def ≡[E2: RegnellExp](e2: E2) = e equivalent e2
    infix def approximately[E2: RegnellExp](e2: E2) = BinaryOpExpression("≈", e, e2)
    infix def ≈[E2: RegnellExp](e2: E2) = e approximately e2
    infix def congruent[E2: RegnellExp](e2: E2) = BinaryOpExpression("≅", e, e2)
    infix def eqTilde[E2: RegnellExp](e2: E2) = e congruent e2
    infix def ≅[E2: RegnellExp](e2: E2) = e congruent e2
    infix def similarEq[E2: RegnellExp](e2: E2) = BinaryOpExpression("≃", e, e2)
    infix def ≃[E2: RegnellExp](e2: E2) = e similarEq e2
    infix def similar[E2: RegnellExp](e2: E2) = BinaryOpExpression("~", e, e2)
    infix def ~[E2: RegnellExp](e2: E2) = e similar e2
    infix def proportional[E2: RegnellExp](e2: E2) = BinaryOpExpression("∝", e, e2)
    infix def ∝[E2: RegnellExp](e2: E2) = e proportional e2
    infix def notEq[E2: RegnellExp](e2: E2) = BinaryOpExpression("≠", e, e2)
    infix def =![E2: RegnellExp](e2: E2) = e notEq e2
    infix def ≠[E2: RegnellExp](e2: E2) = e notEq e2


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
