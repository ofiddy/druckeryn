package druckeryn.maths

object TexPredefinedExpressions:
  import druckeryn.maths.TexPredefinedSymbols.*

  extension [E: RegnellExp](e: E)
    def !() = UnaryOpExpression(e, `(!)`)
    def `#`() = UnaryOpExpression(e, primorial)

    infix def <[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(<)`, e, e2)
    infix def lt[E2: RegnellExp](e2: E2) = e.<(e2)

    infix def </[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(</)`, e, e2)
    infix def nlt[E2: RegnellExp](e2: E2) = e </ e2

    infix def lte[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(<=)`, e, e2)
    infix def ≤[E2: RegnellExp](e2: E2) = e lte e2
    infix def <=[E2: RegnellExp](e2: E2) = e lte e2
    infix def leq[E2: RegnellExp](e2: E2) = e lte e2
    infix def lte2[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(lte2)`, e, e2)

    infix def nlte[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(</)`, e, e2)
    infix def <=/[E2: RegnellExp](e2: E2) = e nlte e2
    infix def ≤/[E2: RegnellExp](e2: E2) = e nlte e2
    infix def nleq[E2: RegnellExp](e2: E2) = e nlte e2
    infix def nlte2[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(nlte2)`, e, e2)

    infix def >[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(>)`, e, e2)
    infix def gt[E2: RegnellExp](e2: E2) = e > e2

    infix def >/[E2: RegnellExp](e2: E2) =
      BinaryOpExpression(`(>/)`, e, e2)
    infix def ngt[E2: RegnellExp](e2: E2) = e >/ e2

    infix def gte[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(>=)`, e, e2)
    infix def >=[E2: RegnellExp](e2: E2) = e gte e2
    infix def ≥[E2: RegnellExp](e2: E2) = e gte e2
    infix def geq[E2: RegnellExp](e2: E2) = e gte e2
    infix def gte2[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(gte2)`, e, e2)

    infix def ngte[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(>=/)`, e, e2)
    infix def >=/[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ≥/[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ngeq[E2: RegnellExp](e2: E2) = e ngte e2
    infix def ngte2[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(ngte2)`, e, e2)

    infix def precedes[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(precedes)`, e, e2)
    infix def ≺[E2: RegnellExp](e2: E2) = e precedes e2
    infix def succeeds[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(succeeds)`, e, e2)
    infix def ≻[E2: RegnellExp](e2: E2) = e succeeds e2
    infix def notPrecedes[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notPrecedes)`, e, e2)
    infix def ⊀[E2: RegnellExp](e2: E2) = e notPrecedes e2
    infix def notSucceeds[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notSucceeds)`, e, e2)
    infix def ⊁[E2: RegnellExp](e2: E2) = e notPrecedes e2
    infix def precedesEq [E2: RegnellExp](e2: E2) = BinaryOpExpression(`(precedesEq)`, e, e2)
    infix def ≼[E2: RegnellExp](e2: E2) = e precedesEq e2
    infix def succeedsEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(succeedsEq)`, e, e2)
    infix def ≽[E2: RegnellExp](e2: E2) = e succeedsEq e2
    infix def notPrecedesEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notPrecedesEq)`, e, e2)
    infix def ⋠[E2: RegnellExp](e2: E2) = e notPrecedesEq e2
    infix def notSucceedsEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notSucceedsEq)`, e, e2)
    infix def ⋡[E2: RegnellExp](e2: E2) = e notSucceedsEq e2

    infix def lessLessThan[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(<<)`, e, e2)
    infix def <<[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def ≪[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def ltLt[E2: RegnellExp](e2: E2) = e lessLessThan e2
    infix def muchLessThan[E2: RegnellExp](e2: E2) = e << e2
    infix def lessLessLessThan[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(<<<)`, e, e2)
    infix def <<<[E2: RegnellExp](e2: E2) = e lessLessLessThan e2
    infix def ⋘[E2: RegnellExp](e2: E2) = e <<< e2
    infix def ltLtLt[E2: RegnellExp](e2: E2) = e <<< e2
    infix def extremelyLessThan[E2: RegnellExp](e2: E2) = e <<< e2

    infix def greaterGreaterThan[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(>>)`, e, e2)
    infix def >>[E2: RegnellExp](e2: E2) = e greaterGreaterThan e2
    infix def ≫[E2: RegnellExp](e2: E2) = e greaterGreaterThan e2
    infix def gtGt[E2: RegnellExp](e2: E2) = e >> e2
    infix def muchGreaterThan[E2: RegnellExp](e2: E2) = e >> e2
    infix def greaterGreaterGreaterThan[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(>>>)`, e, e2)
    infix def >>>[E2: RegnellExp](e2: E2) = e greaterGreaterGreaterThan e2
    infix def ⋙[E2: RegnellExp](e2: E2) = e >>> e2
    infix def gtGtGT[E2: RegnellExp](e2: E2) = e >>> e2
    infix def extremelyGreaterThan[E2: RegnellExp](e2: E2) = e >>> e2

    infix def properSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(properSubset)`, e, e2)
    infix def ⊂[E2: RegnellExp](e2: E2) = e properSubset e2
    infix def notProperSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notProperSubset)`, e, e2)
    infix def ⊄[E2: RegnellExp](e2: E2) = e notProperSubset e2
    infix def subset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(subset)`, e, e2)
    infix def ⊆[E2: RegnellExp](e2: E2) = e subset e2
    infix def notSubset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notSubset)`, e, e2)
    infix def ⊈[E2: RegnellExp](e2: E2) = e notSubset e2

    infix def properSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(properSuperset)`, e, e2)
    infix def ⊃[E2: RegnellExp](e2: E2) = e properSuperset e2
    infix def notProperSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notProperSuperset)`, e, e2)
    infix def ⊅[E2: RegnellExp](e2: E2) = e notProperSuperset e2
    infix def superset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(superset)`, e, e2)
    infix def ⊇[E2: RegnellExp](e2: E2) = e superset e2
    infix def notSuperset[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(notSuperset)`, e, e2)
    infix def ⊉[E2: RegnellExp](e2: E2) = e notSuperset e2

    infix def squareSub[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareSub)`, e, e2)
    infix def ⊏[E2: RegnellExp](e2: E2) = e squareSub e2
    infix def squareSubEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareSubEq)`, e, e2)
    infix def ⊑[E2: RegnellExp](e2: E2) = e squareSubEq e2
    infix def squareSuper[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareSuper)`, e, e2)
    infix def ⊐[E2: RegnellExp](e2: E2) = e squareSuper e2
    infix def squareSuperEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareSuperEq)`, e, e2)
    infix def ⊒[E2: RegnellExp](e2: E2) = e squareSuperEq e2

    infix def eq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(=)`, e, e2)
    infix def :=:[E2: RegnellExp](e2: E2) = e eq e2

    infix def eqDot[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(=dot)`, e, e2)
    infix def ≐[E2: RegnellExp](e2: E2) = e eqDot e2
    infix def equivalent[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(===)`, e, e2)
    infix def ≡[E2: RegnellExp](e2: E2) = e equivalent e2
    infix def approximately[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(approximately)`, e, e2)
    infix def ≈[E2: RegnellExp](e2: E2) = e approximately e2
    infix def congruent[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(congruent)`, e, e2)
    infix def eqTilde[E2: RegnellExp](e2: E2) = e congruent e2
    infix def ≅[E2: RegnellExp](e2: E2) = e congruent e2
    infix def similarEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(similarEq)`, e, e2)
    infix def ≃[E2: RegnellExp](e2: E2) = e similarEq e2
    infix def similar[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(similar)`, e, e2)
    infix def ~[E2: RegnellExp](e2: E2) = e similar e2
    infix def proportional[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(α=)`, e, e2)
    infix def ∝[E2: RegnellExp](e2: E2) = e proportional e2
    infix def notEq[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(!=)`, e, e2)
    infix def =![E2: RegnellExp](e2: E2) = e notEq e2
    infix def ≠[E2: RegnellExp](e2: E2) = e notEq e2

    infix def parallel[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(||)`, e, e2)
    infix def ∥[E2: RegnellExp](e2: E2) = e parallel e2
    infix def ||[E2: RegnellExp](e2: E2) = e parallel e2
    infix def asymp[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(asymp)`, e, e2)
    infix def ≍[E2: RegnellExp](e2: E2) = e asymp e2
    infix def |-[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|-)`, e, e2)
    infix def ⊢[E2: RegnellExp](e2: E2) = e |- e2
    infix def in[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(in)`, e, e2)
    infix def ∈[E2: RegnellExp](e2: E2) = e in e2
    infix def elemOf[E2: RegnellExp](e2: E2) = e in e2
    infix def smile[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(smile)`, e, e2)
    infix def ⌣[E2: RegnellExp](e2: E2) = e smile e2
    infix def |=[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|=)`, e, e2)
    infix def models[E2: RegnellExp](e2: E2) = e |= e2
    infix def ⊨[E2: RegnellExp](e2: E2) = e |= e2
    infix def perp[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(_|_)`, e, e2)
    infix def ⊥[E2: RegnellExp](e2: E2) = e perp e2

    infix def notParallel[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(||/)`, e, e2)
    infix def ||/[E2: RegnellExp](e2: E2) = e notParallel e2
    infix def ∦[E2: RegnellExp](e2: E2) = e ||/ e2
    infix def bowtie[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|><|)`, e, e2)
    infix def |><|[E2: RegnellExp](e2: E2) = e bowtie e2
    infix def ⋈[E2: RegnellExp](e2: E2) = e |><| e2
    infix def -|[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(-|)`, e, e2)
    infix def ⊣[E2: RegnellExp](e2: E2) = e -| e2
    infix def owns[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(owns)`, e, e2)
    infix def ni[E2: RegnellExp](e2: E2) = e owns e2
    infix def ∋[E2: RegnellExp](e2: E2) = e owns e2
    infix def frown[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(frown)`, e, e2)
    infix def ⌢[E2: RegnellExp](e2: E2) = e frown e2
    infix def notIn[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(!in)`, e, e2)
    infix def ∉[E2: RegnellExp](e2: E2) = e notIn e2
    infix def |[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|)`, e, e2)
    infix def mid[E2: RegnellExp](e2: E2) = e | e2
    infix def divides[E2: RegnellExp](e2: E2) = e | e2

    infix def +[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(+)`, e, e2)
    infix def plus[E2: RegnellExp](e2: E2) = e + e2
    infix def -[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(-)`, e, e2)
    infix def minus[E2: RegnellExp](e2: E2) = e - e2
    infix def *[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(x)`, e, e2)
    infix def times[E2: RegnellExp](e2: E2) = e * e2
    infix def asterisk[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(*)`, e, e2)
    infix def /[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(/)`, e, e2)
    
    infix def +-[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(+-)`, e, e2)
    infix def plusMinus[E2: RegnellExp](e2: E2) = e +- e2
    infix def ±[E2: RegnellExp](e2: E2) = e +- e2
    infix def -+[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(-+)`, e, e2)
    infix def minusPlus[E2: RegnellExp](e2: E2) = e -+ e2
    infix def ∓[E2: RegnellExp](e2: E2) = e -+ e2
    
    infix def star[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(star)`, e, e2)
    infix def ★[E2: RegnellExp](e2: E2) = e star e2
    infix def dagger[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(dagger)`, e, e2)
    infix def doubleDagger[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(doubleDagger)`, e, e2)
    infix def dDagger[E2: RegnellExp](e2: E2) = e doubleDagger e2

    infix def intersection[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(intersection)`, e, e2)
    infix def cap[E2: RegnellExp](e2: E2) = e intersection e2
    infix def ∩[E2: RegnellExp](e2: E2) = e cap e2
    infix def union[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(union)`, e, e2)
    infix def cup[E2: RegnellExp](e2: E2) = e union e2
    infix def ∪[E2: RegnellExp](e2: E2) = e union e2
    infix def unionPlus[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(unionPlus)`, e, e2)
    infix def ⊎[E2: RegnellExp](e2: E2) = e unionPlus e2
    infix def multisetAddition[E2: RegnellExp](e2: E2) = e unionPlus e2

    infix def squareCap[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareCap)`, e, e2)
    infix def ⊓[E2: RegnellExp](e2: E2) = e squareCap e2
    infix def squareCup[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(squareCup)`, e, e2)
    infix def ⊔[E2: RegnellExp](e2: E2) = e squareCup e2

    infix def \/[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(\\/)`, e, e2)
    infix def ∨[E2: RegnellExp](e2: E2) = e \/ e2
    infix def logicOr[E2: RegnellExp](e2: E2) = e \/ e2
    infix def vee[E2: RegnellExp](e2: E2) = e \/ e2
    infix def /\[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(/\\)`, e, e2)
    infix def ∧[E2: RegnellExp](e2: E2) = e /\ e2
    infix def logicAnd[E2: RegnellExp](e2: E2) = e /\ e2
    infix def wedge[E2: RegnellExp](e2: E2) = e /\ e2

    infix def dot[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(dot)`, e, e2)

    infix def diamond[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(diamond)`, e, e2)
    infix def ♢[E2: RegnellExp](e2: E2) = e diamond e2
    infix def lozenge[E2: RegnellExp](e2: E2) = e ♢ e2
    
    infix def triangleUp[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(bigTriangleUp)`, e, e2)
    infix def triangleDown[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(bigTriangleDown)`, e, e2)
    infix def triangleLeft[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(triangleLeft)`, e, e2)
    infix def triangleRight[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(triangleRight)`, e, e2)
    infix def △[E2: RegnellExp](e2: E2) = e triangleUp e2
    infix def ▽[E2: RegnellExp](e2: E2) = e triangleDown e2 
    infix def ◁[E2: RegnellExp](e2: E2) = e triangleLeft e2
    infix def ▷[E2: RegnellExp](e2: E2) = e triangleRight e2

    infix def bigCircle[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(bigCircle)`, e, e2)
    infix def ○[E2: RegnellExp](e2: E2) = e bigCircle e2
    infix def bullet[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(bullet)`, e, e2)
    infix def ∙[E2: RegnellExp](e2: E2) = e bullet e2
    
    infix def circlePlus[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(circlePlus)`, e, e2)
    infix def ⊕[E2: RegnellExp](e2: E2) = e circlePlus e2
    infix def oPlus[E2: RegnellExp](e2: E2) = e ⊕ e2
    infix def circleMinus[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(circleMinus)`, e, e2)
    infix def ⊖[E2: RegnellExp](e2: E2) = e circleMinus e2
    infix def oMinus[E2: RegnellExp](e2: E2) = e ⊖ e2
    infix def circleTimes[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(circleTimes)`, e, e2)
    infix def ⊗[E2: RegnellExp](e2: E2) = e circleTimes e2
    infix def oTimes[E2: RegnellExp](e2: E2) = e ⊗ e2
    infix def circleSlash[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(circleSlash)`, e, e2)
    infix def ⊘[E2: RegnellExp](e2: E2) = e circleSlash e2
    infix def oSlash[E2: RegnellExp](e2: E2) = e ⊘ e2
    infix def circleDot[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(circleDot)`, e, e2)
    infix def ⊙[E2: RegnellExp](e2: E2) = e circleDot e2
    infix def oDot[E2: RegnellExp](e2: E2) = e ⊙ e2

    infix def circle[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(smallCircle)`, e, e2)
    infix def ∘[E2: RegnellExp](e2: E2) = e circle e2
    infix def \[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(setDifference)`, e, e2)
    infix def setMinus[E2: RegnellExp](e2: E2) = e \ e2
    infix def amalg[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(amalgamation)`, e, e2)
    infix def ∐[E2: RegnellExp](e2: E2) = e amalg e2

    infix def implies[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(rightArrowLong)`, e, e2)
    infix def ==>[E2: RegnellExp](e2: E2) = e implies e2
    infix def rightArrowLong[E2: RegnellExp](e2: E2) = e ==> e2
    infix def longRightArrow[E2: RegnellExp](e2: E2) = e ==> e2
    infix def rightArrow[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(rightArrow)`, e, e2)
    
    infix def leftArrowLong[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(leftArrowLong)`, e, e2)
    infix def <==[E2: RegnellExp](e2: E2) = e leftArrowLong e2
    infix def longLeftArrow[E2: RegnellExp](e2: E2) = e leftArrowLong e2
    infix def leftArrow[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(leftArrow)`, e, e2)

    infix def iff[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(leftRightArrowLong)`, e, e2)
    infix def <==>[E2: RegnellExp](e2: E2) = e iff e2
    infix def leftRightArrowLong[E2: RegnellExp](e2: E2) = e iff e2
    infix def leftRightArrow[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(leftRightArrow)`, e, e2)
    infix def <=>[E2: RegnellExp](e2: E2) = e leftRightArrow e2

    infix def ->[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(->)`, e, e2)
    infix def rightSingleArrow[E2: RegnellExp](e2: E2) = e -> e2
    infix def →[E2: RegnellExp](e2: E2) = e -> e2
    infix def -->[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(-->)`, e, e2)
    infix def rightSingleArrowLong[E2: RegnellExp](e2: E2) = e --> e2
    infix def |->[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|->)`, e, e2)
    infix def ↦[E2: RegnellExp](e2: E2) = e |-> e2
    infix def rightBarSingleArrow[E2: RegnellExp](e2: E2) = e |-> e2
    infix def mapsTo[E2: RegnellExp](e2: E2) = e |-> e2
    infix def |-->[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(|-->)`, e, e2)
    infix def rightBarSingleArrowLong[E2: RegnellExp](e2: E2) = e |--> e2
    infix def leftSingleArrow[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(<-)`, e, e2)
    infix def `<-`[E2: RegnellExp](e2: E2) = e leftSingleArrow e2
    infix def <--[E2: RegnellExp](e2: E2) = BinaryOpExpression(`(<--)`, e, e2)
    infix def leftSingleArrowLong[E2: RegnellExp](e2: E2) = e <-- e2

    infix def over[E2: RegnellExp](e2: E2) = BinaryOpExpression(+"\\over", e, e2, false)

    infix def ^[E2: RegnellExp](e2: E2) = SuperAndSubscriptedExpression(e, e2, EmptyExpression())
    infix def __[E2: RegnellExp](e2: E2) = SuperAndSubscriptedExpression(e, EmptyExpression(), e2)
    infix def __^[E2: RegnellExp, E3: RegnellExp](e2: E2, e3: E3) = SuperAndSubscriptedExpression(e, e3, e2)

object TexPredefinedSymbols:
  extension (s: String)
    def unary_+ = SymbolExpression(s)
  extension (s: SymbolExpression)
    def unary_! = [E: RegnellExp] => (e: E) => UnaryOpExpression(s, e)
  extension (n: Number)
    def unary_! = NumberExpression(n)

  extension[A: RegnellExp](a: A)
    def unary_- = UnaryOpExpression(+"-", a)
    def apply[B: RegnellExp](b: B) = UnaryOpExpression(a, b)

  val alpha = +"α"
  // val Alpha = +"Α"
  val beta = +"β"
  // val Beta = +"Β"
  val gamma = +"γ"
  val Gamma = +"Γ"
  val delta = +"δ"
  val Delta = +"Δ"
  val epsilon = +"ε"
  // val Epsilon = +"Ε"
  val epsilon2 = +"ϵ"
  val zeta = +"ζ"
  // val Zeta = +"Ζ"
  val eta = +"η"
  // val Eta = +"Η"
  val theta = +"θ"
  val Theta = +"Θ"
  val theta2 = +"ϑ"
  val iota = +"ι"
  // val Iota = +"Ι"
  val kappa = +"κ"
  // val Kappa = +"Κ"
  val kappa2 = +"ϰ"
  val lambda = +"λ"
  val Lambda = +"Λ"
  val mu = +"μ"
  // val Mu = +"Μ"
  val nu = +"ν"
  // val Nu = +"Ν"
  val xi = +"ξ"
  val Xi = +"Ξ"
  // val omicron = +"ο"
  // val Omicron = +"Ο"
  val pi = +"π"
  val Pi = +"Π"
  val pi2 = +"ϖ"
  val rho = +"ρ"
  // val Rho = +"Ρ"
  val rho2 = +"ϱ"
  val sigma = +"σ"
  val Sigma = +"Σ"
  val sigma2 = +"ς"
  val tau = +"τ"
  // val Tau = +"Τ"
  val upsilon = +"υ"
  val Upsilon = +"Υ"
  val phi = +"ϕ"
  val Phi = +"Φ"
  val phi2 = +"φ"
  val chi = +"χ"
  // val Chi = +"Χ"
  val psi = +"ψ"
  val Psi = +"Ψ"
  val omega = +"ω"
  val Omega = +"Ω"

  val digamma = +"ϝ"
  val Digamma = +"Ϝ"

  val α = alpha
  val Α = A
  val β = beta
  val Β = beta
  val γ = gamma
  val Γ = Gamma
  val δ = delta
  val Δ = delta
  val ε = epsilon
  val ϵ = epsilon2
  val Ε = E
  val ζ = zeta
  val Ζ = Z
  val η = eta
  val Η = H
  val θ = theta
  val Θ = Theta
  val ϑ = theta2
  val ι = iota
  val Ι = I
  val κ = kappa
  val Κ = K
  val ϰ = kappa2
  val λ = lambda
  val Λ = Lambda
  val μ = mu
  val Μ = M
  val ν = nu
  val Ν = N
  val ξ = xi
  val Ξ = Xi
  val ο = o
  val Ο = O
  val π = pi
  val Π = Pi
  val ϖ = pi2
  val ρ = rho
  val Ρ = P
  val ϱ = rho2
  val σ = sigma
  val Σ = Sigma
  val ς = sigma2
  val τ = tau
  val Τ = T
  val υ = upsilon
  val Υ = Upsilon
  val ϕ = phi
  val Φ = Phi
  val φ = phi2
  val χ = chi
  val Χ = X
  val ψ = psi
  val Ψ = Psi
  val ω = omega
  val Ω = Omega

  val a = +"a"
  val b = +"b"
  val c = +"c"
  val d = +"d"
  val e = +"e"
  val f = +"f"
  val g = +"g"
  val h = +"h"
  val i = +"i"
  val j = +"j"
  val k = +"k"
  val l = +"l"
  val m = +"m"
  val n = +"n"
  val o = +"o"
  val p = +"p"
  val q = +"q"
  val r = +"r"
  val s = +"s"
  val t = +"t"
  val u = +"u"
  val v = +"v"
  val w = +"w"
  val x = +"x"
  val y = +"y"
  val z = +"z"
  val A = +"A"
  val B = +"B"
  val C = +"C"
  val D = +"D"
  val E = +"E"
  val F = +"F"
  val G = +"G"
  val H = +"H"
  val I = +"I"
  val J = +"J"
  val K = +"K"
  val L = +"L"
  val M = +"M"
  val N = +"N"
  val O = +"O"
  val P = +"P"
  val Q = +"Q"
  val R = +"R"
  val S = +"S"
  val T = +"T"
  val U = +"U"
  val V = +"V"
  val W = +"W"
  val X = +"X"
  val Y = +"Y"
  val Z = +"Z"

  val emptySet = +"∅"
  // val setNatural = +"ℕ"
  // val setIntegers = +"ℤ"
  // val setRational = +"ℚ"
  // val setreal = +"ℝ"
  // val setComplex = +"ℂ"
  val partialDerivative = +"𝜕"
  val l2 = +"ℓ"
  val del = +"∇"
  val infinity = +"∞"

  val `(+)` = +"+"
  val `(-)` = +"-"

  val `(¬)` = +"¬"
  val `(!)` = +"!"

  val positive = !(`(+)`)
  val negative = !(`(-)`)
  val not = !(`(¬)`)
  val ¬ = not
  val `#` = +"#"
  val primorial = `#`

  val `(<)` = +"<"
  val `(</)` = +"</"
  val `(<=)` = +"<="
  val `(lte2)` = +"\\<"
  val `(<=/)` = +"<=/"
  val `(nlte2)` = +"\\<=/"
  val `(>)` = +">"
  val `(>/)` = +">/"
  val `(>=)` = +">="
  val `(gte2)` = +"/>"
  val `(>=/)` = +">=/"
  val `(ngte2)` = +"\\>=/"

  val `(precedes)` = +"≺"
  val `(succeeds)` = +"≻" 
  val `(notPrecedes)` = +"⊀"
  val `(notSucceeds)` = +"⊁"
  val `(precedesEq)` = +"≼"
  val `(succeedsEq)` = +"≽"
  val `(notPrecedesEq)` = +"⋠"
  val `(notSucceedsEq)` = +"⋡"

  val `(<<)` = +"≪"
  val `(<<<)` = +"⋘"
  val `(>>)` = +"≫"
  val `(>>>)` = +"⋙"
  
  val `(properSubset)` = +"⊂"
  val `(notProperSubset)` = +"⊄"
  val `(subset)` = +"⊆"
  val `(notSubset)` = +"⊈"
  val `(properSuperset)` = +"⊃"
  val `(notProperSuperset)` = +"⊅"
  val `(superset)` = +"⊇"
  val `(notSuperset)` = +"⊉"

  val `(squareSub)` = +"⊏"
  val `(squareSubEq)` = +"⊑"
  val `(squareSuper)` = +"⊐"
  val `(squareSuperEq)` = +"⊒"
  
  val `(=)` = +"="
  val `(=dot)` = +"≐"
  val `(===)` = +"≡"
  val `(approximately)` = +"≈"
  val `(congruent)` = +"≅"
  val `(similarEq)` = +"≃"
  val `(similar)` = +"~"
  val `(proportional)` = +"∝"
  val `(α=)` = `(proportional)`
  val `(!=)` = +"≠"
  
  val `(||)` = +"∥"
  val `(asymp)` = +"≍"
  val `(|-)` = +"⊢"
  val `(in)` = +"∈"
  val `(smile)` = +"⌣"
  val `(|=)` = +"⊨"
  val `(_|_)` = +"_|_"
  val `(||/)` = +"∦"
  val `(|><|)` = +"⋈"
  val `(-|)` = +"⊣"
  val `(owns)` = +"∋"
  val `(frown)` = +"⌢"
  val `(!in)` = +"∉"
  val `(|)` = +"|"

  val `(+-)` = +"±"
  val `(-+)` = +"∓"
  val `(x)` = +"×"
  val `(/)` = +"÷"
  val `(*)` = +"*"
  val `(star)` = +"★"
  val `(dagger)` = +"†"
  val `(doubleDagger)` = +"‡"
  val `(intersection)` = +"∩"
  val `(union)` = +"∪"
  val `(unionPlus)` = +"⊎"
  val `(squareCap)` = +"⊓"
  val `(squareCup)` = +"⊔"
  val `(\\/)` = +"∨"
  val `(/\\)` = +"∧"
  val `(dot)` = +"·"

  val `(diamond)` = +"♢"
  val `(bigTriangleUp)` = +"△"
  val `(bigTriangleDown)` = +"▽"
  val `(triangleLeft)` = +"◁"
  val `(triangleRight)` = +"▷"
  val `(bigCircle)` = +"○"
  val `(bullet)` = +"∙"
  val `(circlePlus)` = +"⊕"
  val `(circleMinus)` = +"⊖"
  val `(circleTimes)` = +"⊗"
  val `(circleSlash)` = +"⊘"
  val `(circleDot)` = +"⊙"
  val `(smallCircle)` = +"∘"
  val `(setDifference)` = +"\\"
  val `(amalgamation)` = +"∐"

  val `(exists)` = +"∃"
  val `(!exists)` = +"∄"
  val `(forall)` = +"∀"
  val `(rightArrowLong)` = +"=⇒"
  val `(==>)` = `(rightArrowLong)`
  val `(rightArrow)` = +"⇒"
  val `(=>)` = `(rightArrow)`
  val `(leftArrowLong)` = +"⇐="
  val `(<==)` = `(leftArrowLong)`
  val `(leftArrow)` = +"⇐"
  val `(leftRightArrowLong)` = +"⇐=⇒"
  val `(<===>)` = `(leftRightArrowLong)`
  val `(leftRightArrow)` = +"⇔"
  val `(<=>)` = `(leftRightArrow)`
  val `(top)` = +"⊤"
  val `(bottom)` = +"⊥"
  val `(notTurnstile)` = +"⊬"
  val `(notDoubleTurnstile)` = +"⊭"
  val `(.)` = +"."

  val `(->)` = +"→"
  val `(-->)` = +"-→"
  val `(mapsTo)` = +"↦"
  val `(|->)` = `(mapsTo)`
  val `(<-)` = +"←"
  val `(<--)` = +"←-"
  val `(|-->)` = +"-↦"

  val exists = [E1: RegnellExp] => (e1: E1) => [E2: RegnellExp] => (e2: E2) => 
    BinaryOpExpression(`(.)`, UnaryOpExpression(`(exists)`, e1), e2)
  val notExists = [E1: RegnellExp] => (e1: E1) => [E2: RegnellExp] => (e2: E2) => 
    BinaryOpExpression(`(.)`, UnaryOpExpression(`(!exists)`, e1), e2)
  val forall = [E1: RegnellExp] => (e1: E1) => [E2: RegnellExp] => (e2: E2) => 
    BinaryOpExpression(`(.)`, UnaryOpExpression(`(forall)`, e1), e2)

  val real = BinaryOpExpression(`(.)`, `(leftArrow)`, `(rightArrow)`)

  val `(sum)` = +"sumΣ"
  val `(integral)` = +"∫"
  val `(prod)` = +"prodΠ"
  val `(bigIntersection)` = +"big∩"
  val `(bigUnion)` = +"big∪"

  val sum = BigPreceedingOperator(`(sum)`, EmptyExpression(), EmptyExpression(), false)
  val integral = BigPreceedingOperator(`(integral)`, EmptyExpression(), EmptyExpression(), true)
  val product = BigPreceedingOperator(`(prod)`, EmptyExpression(), EmptyExpression(), false)
  val bigIntersection = BigPreceedingOperator(`(bigIntersection)`, EmptyExpression(), EmptyExpression(), false)
  val bigUnion = BigPreceedingOperator(`(bigUnion)`, EmptyExpression(), EmptyExpression(), false)
  def sqrt[E: RegnellExp](e: E) = RootExpression(EmptyExpression(), e)
  val root = (n: Int) => [E: RegnellExp] => (e: E) => RootExpression((NumberExpression(n)), e)

  val `(arcsin)` = +"\\arcsin"
  val `(arccos)` = +"\\arccos"
  val `(arctan)` = +"\\arctan"
  val `(cos)` = +"\\cos"
  val `(cosh)` = +"\\cosh"
  val `(cot)` = +"\\cot"
  val `(coth)` = +"\\coth"
  val `(arg)` = +"\\arg"
  val `(csc)` = +"\\csc"
  val `(deg)` = +"\\deg"
  val `(det)` = +"\\det"
  val `(dim)` = +"\\dim"
  val `(exp)` = +"\\exp"
  val `(gcd)` = +"\\gcd"
  val `(hom)` = +"\\hom"
  val `(inf)` = +"\\inf"
  val `(ker)` = +"\\ker"
  val `(lg)` = +"\\lg"
  val `(lim)` = +"\\lim"
  val `(liminf)` = +"\\liminf"
  val `(limsup)` = +"\\limsup"
  val `(ln)` = +"\\ln"
  val `(log)` = +"\\log"
  val `(max)` = +"\\max"
  val `(min)` = +"\\min"
  val `(Pr)` = +"\\Pr"
  val `(sec)` = +"\\sec"
  val `(sin)` = +"\\sin"
  val `(sinh)` = +"\\sinh"
  val `(sup)` = +"\\sup"
  val `(tan)` = +"\\tan"
  val `(tanh)` = +"\\tanh"

  val arcsin = BigPreceedingOperator(`(arcsin)`, EmptyExpression(), EmptyExpression(), false)
  val arccos = BigPreceedingOperator(`(arccos)`, EmptyExpression(), EmptyExpression(), false)
  val arctan = BigPreceedingOperator(`(arctan)`, EmptyExpression(), EmptyExpression(), false)
  val cos = BigPreceedingOperator(`(cos)`, EmptyExpression(), EmptyExpression(), false)
  val cosh = BigPreceedingOperator(`(cosh)`, EmptyExpression(), EmptyExpression(), false)
  val cot = BigPreceedingOperator(`(cot)`, EmptyExpression(), EmptyExpression(), false)
  val coth = BigPreceedingOperator(`(coth)`, EmptyExpression(), EmptyExpression(), false)
  val arg = BigPreceedingOperator(`(arg)`, EmptyExpression(), EmptyExpression(), false)
  val csc = BigPreceedingOperator(`(csc)`, EmptyExpression(), EmptyExpression(), false)
  val deg = BigPreceedingOperator(`(deg)`, EmptyExpression(), EmptyExpression(), false)
  val det = BigPreceedingOperator(`(det)`, EmptyExpression(), EmptyExpression(), false)
  val dim = BigPreceedingOperator(`(dim)`, EmptyExpression(), EmptyExpression(), false)
  val exp = BigPreceedingOperator(`(exp)`, EmptyExpression(), EmptyExpression(), false)
  val gcd = BigPreceedingOperator(`(gcd)`, EmptyExpression(), EmptyExpression(), false)
  val hom = BigPreceedingOperator(`(hom)`, EmptyExpression(), EmptyExpression(), false)
  val inf = BigPreceedingOperator(`(inf)`, EmptyExpression(), EmptyExpression(), false)
  val ker = BigPreceedingOperator(`(ker)`, EmptyExpression(), EmptyExpression(), false)
  val lg = BigPreceedingOperator(`(lg)`, EmptyExpression(), EmptyExpression(), false)
  val lim = BigPreceedingOperator(`(lim)`, EmptyExpression(), EmptyExpression(), false)
  val liminf = BigPreceedingOperator(`(liminf)`, EmptyExpression(), EmptyExpression(), false)
  val limsup = BigPreceedingOperator(`(limsup)`, EmptyExpression(), EmptyExpression(), false)
  val ln = BigPreceedingOperator(`(ln)`, EmptyExpression(), EmptyExpression(), false)
  val log = BigPreceedingOperator(`(log)`, EmptyExpression(), EmptyExpression(), false)
  val max = BigPreceedingOperator(`(max)`, EmptyExpression(), EmptyExpression(), false)
  val min = BigPreceedingOperator(`(min)`, EmptyExpression(), EmptyExpression(), false)
  val Pr = BigPreceedingOperator(`(Pr)`, EmptyExpression(), EmptyExpression(), false)
  val sec = BigPreceedingOperator(`(sec)`, EmptyExpression(), EmptyExpression(), false)
  val sin = BigPreceedingOperator(`(sin)`, EmptyExpression(), EmptyExpression(), false)
  val sinh = BigPreceedingOperator(`(sinh)`, EmptyExpression(), EmptyExpression(), false)
  val sup = BigPreceedingOperator(`(sup)`, EmptyExpression(), EmptyExpression(), false)
  val tan = BigPreceedingOperator(`(tan)`, EmptyExpression(), EmptyExpression(), false)
  val tanh = BigPreceedingOperator(`(tanh)`, EmptyExpression(), EmptyExpression(), false)

  val roman = (s: String) => RomanNameExpression(s)

  val `(lParentheses)` = +"("
  val `(rParentheses)` = +")"
  val `(lBracket)` = +"["
  val `(rBracket)` = +"]"
  val `(lBrace)` = +"{"
  val `(rBrace)` = +"}"
  val `(singleLine)` = +"singleline|"
  val `(doubleLine)` = +"||"

  val parentheses = [E: RegnellExp] => (e: E) => BracketedExpression(`(lParentheses)`, e, `(rParentheses)`)
  val squareBrackets = [E: RegnellExp] => (e: E) => BracketedExpression(`(lBracket)`, e, `(rBracket)`)
  val braces = [E: RegnellExp] => (e: E) => BracketedExpression(`(lBrace)`, e, `(rBrace)`)
  val lineAround = [E: RegnellExp] => (e: E) => BracketedExpression(`(singleLine)`, e, `(singleLine)`)
  val doubleLineAround = [E: RegnellExp] => (e: E) => BracketedExpression(`(doubleLine)`, e, `(doubleLine)`)