package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Codex.withFolio
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.util.ListUtilities.mixFlatten
import druckeryn.documentStructure.BookElements.Row
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.interlineDistance
import java.awt.Color
import druckeryn.documentStructure.BookManuscript.BasicBook
import druckeryn.documentStructure.BookElements.WithBackground
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.Codex.GraphicsFunc
import java.awt.BasicStroke
import druckeryn.documentStructure.UnextendedBookToCodex
import druckeryn.util.TypeTestHelpers.UnionTypeable
import druckeryn.documentStructure.PlainTextSource.Elements

object HouseOfComplexLayout:
  def generate(path: String) =
    val manuscript = BasicBook()
    import manuscript._

    def SuperScript(is: MixedInline*) = WithFormatting(rsf =>
      rsf.copy(
        yPointOffset = -rsf.font.pointSize * 0.25f
      ) -> (f => f changeSizeBy -(f.pointSize * 0.3f))
    )(mixFlatten(is).toList)

    val text = manuscript write {
      P {
        -WithBackground(Color(240, 240, 240), (-4, 0, 5, 0))
        set"For one thing, Hollywood films rely on sets, actors, expensive film stock, and lush effects to produce a story. "
        set"Production value coupled with the cultural saturation of trade gossip help ensure a modicum of disbelief, thus reaffirming for the audience that no matter how moving, riveting, or terrifying a film may be, it is still only entertainment. "
        set"Documentaries, however, rely on interviews, inferior equipment, and virtually no effects to document real events.${SuperScript("181")} "
        set"Audiences are not allowed the safety net of disbelief and so must turn to more challenging mechanisms of interpretation which, as is sometimes the case, may lead to denial and aversion.${SuperScript("182")}"
      }

      ChangeFont(_ changeSizeBy -2)
      P {
        -ParagraphStyleSetter(_.copy(interParagraphSkip = 20))
        P {
          NoIndent
          set"${SuperScript("181")}"
          set"Consider Stephen Mamber's definition of cinema vérité which seems an almost exact description of how Navidson made his film:"
        }
        P {
          NoIndent
          -ParagraphStyleSetter(_.copy(marginLeft = 60, marginRight = 60))
          TextAlignment.CentreAligned
          set"Cinema vérité is a strict discipline only because it is in many ways so simple, so “direct.” "
          set"The filmmmaker attempts to eliminate as much as possible the barriers between subject and audience. "
          set"These barriers are technical (large crews, studio sets, tripod-mounted equipment, special lights, costumes and makeup), "
          set"procedural (scripting, acting, directing), "
          set"and structural (standard editing devices, traditional forms of melodrama, suspense, etc.) "
          set"Cinema vérité is a practical working method based upon a faith of unmanipulated reality, a refusal to tamper with life as it presents itself. "
          set"Any kind of cinema is a process of selection, but there is (or should be) all the difference in the world between the cinema-vérité aesthetic and the methods of fictional and traditional documentary film."
        }
        P {
          set"Stephen Mamber, ${em("Cinema Vérité in America: Studies in Uncontrolled Documentary")} (Cambridge, Massachusetts: The MIT Press, 1974), p. 4."
        }
      }
      ChangeFont(_ changeSizeBy 2)

      P {
        NoIndent
        ChangeFont(f =>
          f.copy(face = f.face.copy(size12InterlineDistance = 16)) withSize 7
        )
        -ParagraphStyleSetter(
          _.copy(
            preventOrphans = false,
            preventWidows = false
          )
        )
        set"${SuperScript("182")}"
        set"Obviously, the tradition of documentary filmmaking is a long and valuable one, especially when considering those contributions made by "
        -"Robert Flaherty, Herbert Kline, Ernest B. Schoedsack, Paul Rotha, Mary Lampson, Stuart Legg, D. W. Griffith, Henri Storck, John Ernest, Burton Benjamin, "
        -"Jean Epstein, Jan Kucera, Heinz Seilman, Alberto Cavalcanti, Merian Cooper, Jerome Hill, Walter Heynowski, Leo Seltzer, Bonnie Sherr Klein, "
        -"Egard Morin, Boris Barnet, Leacock, Skanata, Rouch, Paul Strand, Jill Godmillow, Jerzy Hoffman, Ion Bostan, Tadeusz Jaworski, Carol Reed, "
        -"Micahel Rubbo, Humphrey Jennings, Shirley Clark, Iya Trauberg, Marianne Szemes, Pat Jackson, Alan Winton King, Arthur Barron, Jacques-Yves Cousteau, "
        -"Krsto Skanata, Mikhail Slutsky, Agoston Kollanyi, Barbara Kopple, Marvin Lichtner, Erwin Leiser, Julia Reichert, Graeme Ferguson, "
        -"James Klein, Edward R. Murrow, Noel Coward, Nevena Toshava, Basil Wright, Adrian Brunel, Willard Van Dyke, Joris Ivens, Anatole Litvak, "
        -"Ben Maddow, Walt Disney, Livia Gyaramanthy, Henri-George Clouzot, Brian Desmond Hurst, Pursia Djordjevic, Jan Lomnicki, Esther Shub, "
        -"Warren Wallace, Edmund Bert Gerrard, Tom Haydon, David Lean, Eric Nussbaum, Jerry Bruck Jr., Savel Stiopul, William Wyler, Bruce Herschensohn, "
        -"Ante Babaja, Ellen Hovde, David Loeb Weiss, Thorold Dickinson, Ilya Kopalin, Robert Drew, Henri Cartier-Bersson, Max Fleischer, Luis Bruñel, "
        -"Cesare Zavattini, Arthur Elton, Yuli Raizman, Shuker, Jerzy Bossak, Barron, Keith Merrill, Philippe Mora, George M. Williamson, Eugene Jones, "
        -"Robin Spry, Kirsten Johnson, Kroitor, Haskell Wexler, Jersey, John Ferno, Dick Robinson, Hans Bertram, D. A. Pennebaker, Angelo Spaveni, "
        -"Dr. Fritz Hippler, Jean Vigo, Gregori Kozinstev, Rouman Grigorov, Michael Latham, Nicholas Webster, Sergei Yutkevitch, Walter Ruttmann, "
        -"Frederick Wiseman, Perrault, Elmar Klos, David Elstein, Kazimierz Karabasz, Istvan Timar, Sid Knigtsen, Jürgen Böttcher, Leni Riefenstahl, "
        -"Leonid Varlamov, Takahiko Ismura, Walon Green, Roman Karmen, Joseph Krumgold, Douglas Leiterman, Hristo, "
        -"Ingar Svenson, Otto Bierhals, Cairo Alvoures, Callie surname,"
      }
      P {
        NoIndent
        ChangeFont(_ withSize 10)
        -ParagraphStyleSetter(
          _.copy(preventOrphans = false, preventWidows = false)
        )
        set"ticums, peristylums, vestibules, arcades, apses, naves, naos, pronaos, opishtodomos, nymphaeum, internal crepidoma, courtyards, "
        -"paradegrounds, bailey, demilune, caponiere, tenaille, flank, postern, rampart, face, bastion, embrasure, curtain, keep, brattice, merlon, "
        -"or battlement; nor—obviously—pilasters, pillars, friezes, entablatures, architraves, facades, pediments, stylobates, triglyphs, "
        -"soctia, torus, fillets, finials, and flutes, capitals, whether Ionic, Doric, or Corinthian, with volutes, abacuses, rosettes, acanthus leaf, "
        -"or metopes, guttas, mutules, acroterions, dentils,"
        -" or nautili, spacewaster"
      }
      Range(0, 100)
        .foreach(i => P { -i.toString() })
    }

    def inchesToPoints(i: Float) = i * 72
    val size = (inchesToPoints(7.25), inchesToPoints(9.5))

    val page = A4SingleColumnPageWithNumbers[CombinedElements].copy(
      size = size,
      contentAreas = List(
        ContentTemplate((40, 60), (100, 358), 0.04f),
        ContentTemplate((20, 440), (400, 200), 0),
        ContentTemplate((150, 360), (150, 60), Math.PI.toFloat * 1.5f),
        ContentTemplate((206, 360), (70, 170), Math.PI.toFloat * 1.5f),
        ContentTemplate((375, 360), (150, 60), Math.PI.toFloat * 1.5f),
        ContentTemplate((150, 205), (150, 60), Math.PI.toFloat * 1.5f),
        ContentTemplate((206, 130), (75, 170), Math.PI.toFloat * 1.5f),
        ContentTemplate((375, 205), (150, 60), Math.PI.toFloat * 1.5f),
        ContentTemplate((10000, 10000), (60, 10), 0),
        ContentTemplate((208, 120), (170, 167))
      ),
      pageContentFunc = (ps: List[Page[CombinedElements]]) =>
        (p: Page[CombinedElements]) =>
          PositionedHBox(
            (0, 0),
            A4Portrait._1,
            ContainerHBox(
              List(
                PrimitiveHBox(
                  170,
                  160,
                  0,
                  GraphicsFunc((g2d) =>
                    g2d.setColor(Color(100, 100, 100))
                    g2d.setStroke(BasicStroke(0.3))
                    g2d.drawLine(155, 207, 205, 207)
                    g2d.drawLine(380, 207, 430, 207)
                    g2d.setColor(Color(20, 20, 20))
                    g2d.setStroke(BasicStroke(0.6))
                    g2d.drawLine(20, 440, 170, 440)
                    g2d.setStroke(BasicStroke(1.4))
                    g2d.setColor(Color(0, 0, 255))
                    g2d.drawLine(208, 132, 378, 132)
                    g2d.drawLine(208, 132, 208, 288)
                    g2d.drawLine(208, 288, 378, 288)
                    g2d.drawLine(378, 132, 378, 288)
                  )
                )
              )
            ),
            None
          ) +: A4SingleColumnPageWithNumbers[CombinedElements].pageContentFunc(
            ps
          )(p)
    )
    paginatedToPdf(
      UnextendedBookToCodex()
        .toCodex(manuscript, CodexStyle(pageTemplate = page)),
      path
    )
