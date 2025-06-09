val scala3Version = "3.6.4"

lazy val root = project
  .in(file("."))
  .settings(
    name := "druckeryn",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scala3Version,
    libraryDependencies += "org.scalameta" %% "munit" % "1.0.0" % Test,
    libraryDependencies += "com.github.librepdf" % "openpdf" % "2.0.1",
    libraryDependencies += "com.github.weisj" % "jsvg" % "2.0.0",
    libraryDependencies += "org.apache.xmlgraphics" % "fop" % "2.9" % "provided",
    libraryDependencies += "org.apache.xmlgraphics" % "xmlgraphics-commons" % "2.9",
    libraryDependencies += "org.jbibtex" % "jbibtex" % "1.0.20",
    libraryDependencies += "org.scalactic" %% "scalactic" % "3.2.19",
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % "test",
    libraryDependencies += "dev.zio" %% "izumi-reflect" % "3.0.2",
    libraryDependencies += "com.lihaoyi" %% "scalatags" % "0.13.1",
    assembly / assemblyJarName := "druckeryn.jar",
    libraryDependencies += "com.github.j-mie6" %% "parsley" % "4.6.0"
  )
