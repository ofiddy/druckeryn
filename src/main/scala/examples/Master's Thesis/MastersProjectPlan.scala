package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType

object MastersProjectPlan:
  def ProjectPlan(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

    > {
      Chapter("Project Plan: ", Druckeryn)
      P {
        NoIndent
        set"""The plan is to create an internal DSL in Scala to aid with typesetting documents with appealing typography. By being hosted within Scala, it will provide powerful programming constructs without requiring them to be created from scratch, providing the greatest benefits of digital content creation. The task of greatest interest is to use Scala's type system to provide protections and a powerful syntax while allowing the typesetting and semantic constructs to be extended."""
      }
      P {
        set"""To be a successful typesetting system, it should automate enough tasks to allow ease of creation, while allowing enough room for manual specification to be truly powerful. The proposed project is currently called $Druckeryn. There are various features which are vital to complete, and others which are desirable but optional, and these are described here."""
      }

      Section("Typesetting Model")
      P {
        NoIndent
        set"""Typst's typesetting model (source file → show rules → set rules) offers advantages over the procedural languages’ approaches, separating concerns and removing ambiguity. I currently plan to follow a similar approach. There were several inconsistencies in Typst’s approach, which $Druckeryn will attempt to avoid."""
      }
      P {
        set"""Document generation will follow three stages:"""
        StartList {
          lb {
            set"""Source ${em(
                "Composition"
              )}: the DSL is interpreted and composed into a single source text represented as an AST. An author composes the majority of their work interfacing here."""
          };
          lb {
            set"""Content ${em(
                "Generation"
              )}: the AST of semantically significant content is expanded to an AST with less semantically significant information and/or more markup information. At this stage, for instance, chapter numbers will be inserted, while emphasis will be replaced with italic or bold fonts depending on the rules applied."""
          };
          lb {
            set"""${em(
                "Setting"
              )}: the AST of some semantic and some markup information is converted to a proposed layout of the content ${em(
                "for a given output medium"
              )}. Authors concerned with layout will do that work here."""
          };
        }
      }
      P {
        set"""This approach will place $Druckeryn’s syntax firmly into the realm of descriptive markup languages. Generation will be fluid between steps 2 and 3, as certain content is dependent on where it is set (for instance, the numbers in a table of contents depend on the chosen layout), and so each step may need to be repeated several times. This fluidity will necessitate an AST that combines content and markup. Scala’s type system can be used to ensure that no elements which require additional markup are present at the final stage."""
      }
      P {
        set"""Different ‘depths’ of DSL, along the spectrum described earlier, will be appropriate for each stage. The working assumption is that Composition will require a deep DSL, and Generation and Setting are more suited to a more shallow, API-like DSL."""
      }
      P {
        set"""Once these stages have been completed, an AST of typesetting instructions can be ‘compiled’ to a target output format, such as a ${Monospace(
            "pdf"
          )} file or a combination of HTML and CSS. The Setting stage will require knowledge of the target medium. Therefore, each target medium will require a function or object for the setting stage, and a function for compilation/output creation. The typesetting system will compose these functions with the other stages, or user-overriden versions of those stages, to grant full control of the text generation pipeline."""
      }
      P {
        set"""${SmallCaps(
            "pdf"
          )}s (of arbitrary size) are the primary target for output, being the primary form of digital document distribution. While this format can be difficult to generate, the OpenPDF JVM library should provide sufficient control over glyphs and their placement that this difficulty should not impede progress. Ideally, HTML and CSS output would also be targeted to prove the extensibility of the approach, but this is not as key."""
      }
      P {
        set"""The controls over page layout range in importance. Being able to define margins and seperation between elements in critical. SILE's frame system is a simple and powerful method of describing page layouts, and a system like it would be good to implement, although not vital. The particular case of multicolumn layout is more important, being a common typographical style. Other layout features such as grids are similarly desirable but not essential."""
      }

      Section("Non-textual Elements")
      P {
        NoIndent
        set"""Images are often included alongside textual elements. Support for inserting these is important to introduce, as well as the ability to refer to automatically-generated figure numbers (a feature of $LaTeX and Typst). Images are, more or less, just another kind of content, and so this should not pose significant difficulty."""
      }
      P {
        set"""Mathematics typesetting is often touted as a key benefit of $TeX and derivatives. Even SILE, which started without mathematics typesetting, decided to add in the feature later. However, it is also likely to be more complex than the above problem of image setting, as each ‘block’ of mathematical equations comprises smaller equations which will need to be set. In addition, a syntax for mathematics typesetting will need to be created, and this may be separate in style to the main syntax, requiring more time. Mathematics typesetting is seen as an important feature, but in the event that time is pressing, it could be reduced in scope or removed altogether, without ridding $Druckeryn of purpose."""
      }
      P {
        set""" The ability to draw arbitrary vector shapes, such as circles and lines, are not as essential. However, in terms of difficulty, it would likely lie between image and mathematics setting."""
      }

      Section("Implementation Plan")
      P {
        NoIndent
        set"""The three-stage content generation pipeline will be the first thing implented, with minimal typography logic. The connection between these stages in terms of Scala constructs must be determined here: determining an appropriately strong and extensible system will be key, and future changes will be time consuming. Next, rudimentary ${SmallCaps(
            "pdf"
          )} output will be attempted, and ignored in favour of another option (such as compiling to a ${SmallCaps(
            "tex"
          )} file) if the difficulty is too great: it is key to establish this at an early stage. Once this is done, a temporary outline of the Composition DSL will be created and implemented: it does not need to be fully modular or theoretically sound, but only complete enough for further work to be possible."""
      }
      P {
        set"""The next step will be typesetting controls for the user. The first stage will be implementing Knuth's three typesetting algorithms and concepts (box-and-glue, hyphenation, linebreaking). This will largely be work on the Generation and Setting steps. Then, a shallow DSL will be created for the Setting stage."""
      }
      P {
        set"""After this, the full DSL for the Content stage will be created. A (minimal) part of it will be native to $Druckeryn, while some features (e.g. chapters, footnotes, citations) will come from a ‘package’, such as one created for writing books or theses like this. All options provided must be made with care as to how the provided options can be extended or overridden. As part of this stage, controls for mathematics typesetting must be made: the investment required will determine if it will be given features equivalent to $TeX, partially implemented, or skipped entirely."""
      }
      P {
        set"""Next, the principles of modularity must be proven. The best way to do so will be to implement another output medium, of which HTML/CSS appears to be the most important. This will affect the Setting stage, as well as require a new compiler stage. This will be the last of the ‘core’ features to be attempted, as it may uncover assumptions that are difficult to work out of the system in the name of modularity. Even if it is uncompleted, useful conclusions can still be drawn from the attempt if the previous work is completed."""
      }
      P {
        set"""Once these are completed and refined, the heart of $Druckeryn is complete, and other desired features can be completed. A SILE-like layout system will be attempted, followed by image setting and vector creation."""
      }
    }
