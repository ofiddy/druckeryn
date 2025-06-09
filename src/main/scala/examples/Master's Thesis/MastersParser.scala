package druckeryn.examples.mastersThesis

import parsley.Parsley
import parsley.syntax.character.stringLift
import parsley.combinator.sepBy
import druckeryn.examples.mastersThesis.mastersExample.CodeContext

object MastersParser:
  object ast:
    sealed trait JsonValue
    final case class JsonString(str: String) extends JsonValue
    final case class JsonNumber(n: Number) extends JsonValue
    final case class JsonBool(b: Boolean) extends JsonValue
    final case class JsonNull() extends JsonValue
    final case class JsonObject(fields: Map[String, JsonValue])
        extends JsonValue
    final case class JsonArray(vals: List[JsonValue]) extends JsonValue

  object lexer:
    import parsley.token.Lexer
    import parsley.token.predicate.Basic
    import parsley.token.descriptions.{LexicalDesc, NameDesc, SymbolDesc}
    import parsley.syntax.character.{charLift, stringLift}

    private val desc = LexicalDesc.plain.copy(
      nameDesc = NameDesc.plain.copy(
        // Unicode is also possible instead of Basic
        identifierStart = Basic(_.isLetter),
        identifierLetter = Basic(_.isLetter)
      ),
      symbolDesc = SymbolDesc.plain.copy(
        hardKeywords = Set("true", "false", "null")
      )
    )

    private val lexer = new Lexer(desc)

    val number = lexer.lexeme.natural.decimal
    val string = lexer.lexeme.string.fullUtf16
    val COMMA = lexer.lexeme(",")
    val COLON = lexer.lexeme(":")
    val OBJ_OPEN = lexer.lexeme("{")
    val OBJ_CLOSE = lexer.lexeme("}")
    val ARRAY_OPEN = lexer.lexeme("[")
    val ARRAY_CLOSE = lexer.lexeme("]")

    def fully[A](p: Parsley[A]) = lexer.fully(p)
    val implicits = lexer.lexeme.symbol.implicits

  object parser:
    import ast.*
    import lexer.*

    val bool: Parsley[JsonBool] =
      ("true" <|> "false").map(s => JsonBool(s.toBoolean))

    val number = lexer.number.map(JsonNumber(_))
    val litString = lexer.string.map(JsonString(_))
    val nul = "null" as JsonNull()

    val value: Parsley[JsonValue] =
      bool <|> number <|> litString <|> array <|> nul <|> obj

    lazy val array: Parsley[JsonArray] =
      (ARRAY_OPEN ~> sepBy(value, COMMA) <~ ARRAY_CLOSE).map(JsonArray(_))

    lazy val field: Parsley[(String, JsonValue)] =
      (lexer.string <~ COLON) <~> value

    lazy val obj: Parsley[JsonObject] =
      (OBJ_OPEN ~> sepBy(field, COMMA) <~ OBJ_CLOSE).map(fs =>
        JsonObject(fs.toMap)
      )

    val parser = (s: String) => (_: CodeContext) ?=> fully(obj).parse(s)
