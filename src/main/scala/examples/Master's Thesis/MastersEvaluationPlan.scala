package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType

object MastersEvaluationPlan:
  def EvaluationPlan(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

    > {
      Chapter(Druckeryn, " Evaluation Plan")
      P {
        NoIndent
        set"""The first and most visible criteria of success is that the final report should be written in $Druckeryn, similar to the concept of a ‘self-hosting’ language."""
      }
      P {
        set"""In the more general case, $Druckeryn will need a package or module to allow for the writing of books and papers, providing similar markup to the titles, chapters, folios, and sections that $LaTeX or SILE provide. If that default can be modularly provided, then the principle of an extensible typesetting language can be proven."""
      }
      P {
        set"""In the previous chapter, various features were sorted into must-haves and nice-to-haves. To iterate a concrete list of must-have features, $Druckeryn must feature a three-step typesetting model; it must produce ${Monospace(
            "pdf"
          )} output either directly or indirectly through a modular compilation; it must feature the three typesetting algorithms of $TeX that SILE and Typst also followed; it must allow manual specification of elements once the output medium is known; and it must include $LaTeX–like semantic consistency and folios. If $Druckeryn can produce all of these, it should be judged a success. The other planned features would only improve its utility."""
      }

      Section("Artefacts")
      P {
        NoIndent
        set"""A typesetting system's capability can be judged on its outputs. The eventual report will be one. Two others that, if reproduced, would demonstrate both features and utility could be:"""
        StartList {
          lb {
            set"""${em(
                "Player’s Handbook"
              )}: As mentioned, the publications for tabletop games such as the ${em(
                "Player’s Handbook"
              )} is an interesting use case of typesetting software, generating two formats with very different typography from the same source of data. Reproducing the same section in both digital and ${Monospace(
                "pdf"
              )} format would show the modularity of $Druckeryn."""
          };
          lb {
            set"""${em(
                "House of Leaves"
              )}: Some examples of typography used for semantic purpose in fiction have been mentioned already. Memorable pages from the book ${em(
                "House of Leaves"
              )} take this principle to an extreme, using text colours, fonts, footnotes, complicated page layout, and paragraph rotation to evoke emotion in its readers. In at least one instance, all of these tricks are used on the same page. Being able to reproduce this book's content would show the raw capability of the engine and syntax."""
          }
        }
      }

      Section("Subjective Criteria")
      P {
        set"""For $Druckeryn to be succcessful, it also needs to provide a simple (or at least simpler) user interface. ${Bolded(
            "Legibility"
          )} is a key aim. Specifically, this refers to the ability for a non-technical user to understand and edit the syntax of a source text. This will be closely linked with the simplicity of the syntax."""
      }
      P {
        set"""${Bolded(
            "Extensibility"
          )} is another priority: the technical ability of the language to be extended. This is in two parts: the first is the ability of an author to define new semantic content constructs (sitting alongside presumably-provided constructs such as sections and chapters). These constructs may interact with all three stages of the output process, and therefore all three will need to be designed extensibly. The second is the ease of defining new compilation targets and formats. The easiest way to prove this second point will be providing more than one, but a single export method will be sufficient to prove this is met if it can be shown to be modularly designed. The type system and structure of the engine will need to be designed to be extensible in both of these axis without presenting unneeded complexity to an author. It is by extensibility without sacrificing legibility that $Druckeryn should be chiefly judged."""
      }
    }
