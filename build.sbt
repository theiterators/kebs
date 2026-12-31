val scala_2_13             = "2.13.18"
val scala_3                = "3.9.0"
val mainScalaVersion       = scala_3
val supportedScalaVersions = Seq(scala_2_13, scala_3)

ThisBuild / crossScalaVersions := supportedScalaVersions
ThisBuild / scalaVersion       := mainScalaVersion
ThisBuild / versionScheme      := Some("early-semver")
Test / scalafmtOnCompile       := true
ThisBuild / scalafmtOnCompile  := true
ThisBuild / publishTo          := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if (isSnapshot.value) Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}

ThisBuild / tlBaseVersion              := "3.0"
ThisBuild / tlCiHeaderCheck            := false
ThisBuild / tlCiScalafmtCheck          := true
ThisBuild / githubWorkflowJavaVersions := Seq(JavaSpec.temurin("17"), JavaSpec.temurin("21"))
// Scala Native 0.5.14+ links with clang 15+; ubuntu-22.04 has clang 14
ThisBuild / githubWorkflowOSes                  := Seq("ubuntu-24.04")
ThisBuild / githubWorkflowPublishTargetBranches := Seq(RefPredicate.StartsWith(Ref.Tag("v")), RefPredicate.Equals(Ref.Branch("master")))

// `test` links too, and it skips the modules that disableScala turns off, which do not link
ThisBuild / githubWorkflowBuild ~= { _.filterNot(_.name.exists(Set("scalaJSLink", "nativeLink"))) }

// coverage needs sbt-scoverage, which only this job loads, so that published classes are never instrumented:
// sbt --addPluginSbtFile=project/coverage/plugins.sbt "++3" testCoverage
// Macros are measured while the tests compile, so start from a clean build.
val coveredModules = List(
  "core",
  "instances",
  "enumSupport",
  "enumeratumSupport",
  "opaque",
  "tagged",
  "slickSupport",
  "doobieSupport",
  "sprayJsonSupport",
  "playJsonSupport",
  "circeSupport",
  "jsoniterSupport",
  "pekkoHttpSupport",
  "http4sSupport",
  "http4sStirSupport",
  "scalacheckSupport",
  "pureConfigSupport",
  "baklavaSupport"
)
addCommandAlias(
  "testCoverage",
  (List("coverage", """set opaque.jvm / coverageEnabled := (opaque.jvm / tlIsScala3).value""") ++
    coveredModules.map(_ + "/test") ++ coveredModules.map(_ + "/coverageReport")).mkString(";", ";", "")
)

ThisBuild / githubWorkflowAddedJobs += WorkflowJob(
  id = "coverage",
  name = "Coverage",
  steps = githubWorkflowJobSetup.value.toList ++ List(
    WorkflowStep.Run(
      List(
        "sbt --addPluginSbtFile=project/coverage/plugins.sbt '++ ${{ matrix.scala }}' testCoverage",
        "sh project/coverage/summary.sh >> $GITHUB_STEP_SUMMARY"
      ),
      name = Some("Measure coverage")
    )
  ),
  scalas = List("2.13", "3"),
  javas = List(JavaSpec.temurin("17")),
  oses = githubWorkflowOSes.value.toList
)

ThisBuild / githubWorkflowAddedJobs += WorkflowJob(
  id = "docs",
  name = "Docs",
  steps = githubWorkflowJobSetup.value.toList ++ List(
    WorkflowStep.Sbt(List("docs/mdoc"), name = Some("Compile the examples")),
    WorkflowStep.Use(UseRef.Public("actions", "setup-node", "v4"), name = Some("Setup Node"), params = Map("node-version" -> "22")),
    WorkflowStep.Run(
      List("yarn install --frozen-lockfile", "yarn build"),
      name = Some("Build the website"),
      workingDirectory = Some("website")
    )
  ),
  scalas = List("3"),
  javas = List(JavaSpec.temurin("17")),
  oses = githubWorkflowOSes.value.toList
)

lazy val baseSettings = Seq(
  organization         := "pl.iterators",
  organizationName     := "Iterators",
  organizationHomepage := Some(url("https://www.iteratorshq.com")),
  homepage             := Some(url("https://github.com/theiterators/kebs")),
  scalacOptions ++= Seq(
    "-deprecation",
    "-unchecked",
    "-feature",
    "-encoding",
    "utf8",
    "-release",
    "17"
  ) ++ (if (tlIsScala3.value)
          // sources shared with Scala 2 cannot say `using`
          Seq("-Xmax-inlines", "64", "-Yretain-trees", "-Wconf:msg=Implicit parameters should be provided with a `using` clause:s")
        else Seq("-Xsource:3", "-Wconf:cat=scala3-migration:s")),
  // the tests use the ready-made objects, the presets, the enum support traits of kebs 2 and slick's KebsEnumImplicits too: these work until kebs 4
  Test / scalacOptions += "-Wconf:msg=([Tt]he (ready-made objects|preset traits|preset methods|support traits of kebs 2|old names) are|KebsEnumImplicits is) removed in kebs 4:s"
)

lazy val commonMacroSettings = baseSettings ++ Seq(
  libraryDependencies ++= (if (tlIsScala3.value) Nil
                           else
                             Seq(
                               "org.scala-lang" % "scala-compiler" % scalaVersion.value % "provided",
                               "org.scala-lang" % "scala-reflect"  % scalaVersion.value
                             ))
)

lazy val publishSettings = Seq(
  name                 := moduleName.value,
  pomIncludeRepository := const(false),
  licenses             := Seq("MIT License" -> url("https://opensource.org/licenses/MIT")),
  developers           := List(
    Developer(id = "luksow", name = "Łukasz Sowa", email = "lsowa@iteratorshq.com", url = url("https://github.com/luksow")),
    Developer(
      id = "pkiersznowski",
      name = "Paweł Kiersznowski",
      email = "pkiersznowski@iteratorshq.com",
      url = url("https://github.com/pk044")
    )
  ),
  scmInfo := Some(
    ScmInfo(browseUrl = url("https://github.com/theiterators/kebs"), connection = "scm:git:https://github.com/theiterators/kebs.git")
  )
)

def disableScala(v: List[String]) =
  Def.settings(
    libraryDependencies := {
      if (v.contains(scalaBinaryVersion.value)) {
        Nil
      } else {
        libraryDependencies.value
      }
    },
    Seq(Compile, Test).map { x =>
      (x / sources) := {
        if (v.contains(scalaBinaryVersion.value)) {
          Nil
        } else {
          (x / sources).value
        }
      }
    },
    Test / test := {
      if (v.contains(scalaBinaryVersion.value)) {
        ()
      } else {
        (Test / test).value
      }
    },
    publish / skip        := (v.contains(scalaBinaryVersion.value)),
    mimaPreviousArtifacts := {
      if (v.contains(scalaBinaryVersion.value)) Set.empty
      else mimaPreviousArtifacts.value
    }
  )

val macroAnnotationsFlag = Def.setting(if (tlIsScala3.value) Nil else Seq("-Ymacro-annotations"))

val hearthV = "0.4.7"

val scalaTest  = Def.setting("org.scalatest" %%% "scalatest" % "3.2.20")
val scalaCheck = Def.setting("org.scalacheck" %%% "scalacheck" % "1.19.0")

val baklava     = "pl.iterators"        %% "baklava-core"    % "2.4.0"
val slick       = "com.typesafe.slick"  %% "slick"           % "3.6.1"
val playJson    = Def.setting("org.playframework" %%% "play-json" % "3.0.6")
val slickPg     = "com.github.tminglei" %% "slick-pg"        % "0.23.1"
val doobie      = "org.typelevel"       %% "doobie-core"     % "1.0.0-RC14"
val h2          = "com.h2database"       % "h2"              % "2.6.260"
val doobiePg    = "org.typelevel"       %% "doobie-postgres" % "1.0.0-RC14"
val sprayJson   = "io.spray"            %% "spray-json"      % "1.3.6"
val circeV      = "0.14.17"
val circe       = Def.setting("io.circe" %%% "circe-core" % circeV)
val circeParser = Def.setting("io.circe" %%% "circe-parser" % circeV)

val jsoniterV      = "2.45.0"
val jsoniter       = Def.setting("com.github.plokhotnyuk.jsoniter-scala" %%% "jsoniter-scala-core" % jsoniterV)
val jsoniterMacros = Def.setting("com.github.plokhotnyuk.jsoniter-scala" %%% "jsoniter-scala-macros" % jsoniterV)

val jsonschema = "com.github.andyglow" %% "scala-jsonschema" % "0.7.11"

val enumeratum = Def.setting("com.beachape" %%% "enumeratum" % "1.9.9")

val pekkoVersion       = "2.1.0"
val pekkoHttpVersion   = "2.0.1"
val pekkoHttpJsonV     = "4.1.0"
val pekkoStream        = "org.apache.pekko"     %% "pekko-stream"              % pekkoVersion
val pekkoStreamTestkit = "org.apache.pekko"     %% "pekko-stream-testkit"      % pekkoVersion
val pekkoHttp          = "org.apache.pekko"     %% "pekko-http"                % pekkoHttpVersion
val pekkoHttpTestkit   = "org.apache.pekko"     %% "pekko-http-testkit"        % pekkoHttpVersion
val pekkoHttpSprayJson = "org.apache.pekko"     %% "pekko-http-spray-json"     % pekkoHttpVersion
val pekkoHttpCirce     = "com.github.pjfanning" %% "pekko-http-circe"          % pekkoHttpJsonV
val pekkoHttpJsoniter  = "com.github.pjfanning" %% "pekko-http-jsoniter-scala" % pekkoHttpJsonV

val http4sVersion = "0.23.39"
val http4s        = Def.setting("org.http4s" %%% "http4s-dsl" % http4sVersion)

val http4sStirVersion = "0.7.2"
val http4sStir        = Def.setting("pl.iterators" %%% "http4s-stir" % http4sStirVersion)
val http4sStirTestkit = Def.setting("pl.iterators" %%% "http4s-stir-testkit" % http4sStirVersion)

val pureConfigVersion       = "0.17.12"
val pureConfig              = "com.github.pureconfig" %% "pureconfig-core"           % pureConfigVersion
val pureConfigGeneric       = "com.github.pureconfig" %% "pureconfig-generic"        % pureConfigVersion
val pureConfigGenericScala3 = "com.github.pureconfig" %% "pureconfig-generic-scala3" % pureConfigVersion
val pureConfigEnumeratum    = "com.github.pureconfig" %% "pureconfig-enumeratum"     % pureConfigVersion

val scalaJavaTime = Def.setting("io.github.cquiroz" %%% "scala-java-time" % "2.11.0")

lazy val commonSettings = baseSettings ++ Seq(
  scalacOptions ++=
    (if (tlIsScala3.value)
       Seq("-language:implicitConversions", "-Xkind-projector", "-Xignore-scala2-macros")
     else Seq("-language:implicitConversions", "-language:experimental.macros")),
  libraryDependencies += scalaTest.value % "test"
)

lazy val baklavaSettings = commonSettings ++ Seq(
  libraryDependencies += baklava,
  libraryDependencies += (enumeratum.value % "test")
)

lazy val slickSettings = commonSettings ++ Seq(
  libraryDependencies += slick,
  libraryDependencies += (slickPg          % "test"),
  libraryDependencies += (enumeratum.value % "test")
)

lazy val doobieSettings = commonSettings ++ Seq(
  libraryDependencies += doobie,
  libraryDependencies += (h2               % "test"),
  libraryDependencies += (doobiePg         % "test"),
  libraryDependencies += (enumeratum.value % "test")
)

lazy val hearthMacroSettings = Seq(
  libraryDependencies += "com.kubuszok" %%% "hearth" % hearthV,
  libraryDependencies ++= (if (tlIsScala3.value)
                             Seq(compilerPlugin("com.kubuszok" % "hearth-cross-quotes_3" % hearthV))
                           else Nil),
  // harmless on hearth's path-dependent Method/Type ADTs
  scalacOptions ++= (if (tlIsScala3.value) Nil
                     else Seq("-Wconf:msg=The outer reference in this type test cannot be checked at run time:s"))
)

// users may turn these on, and generated code has to pass
lazy val generatedCodeTestSettings = Seq(
  Test / scalacOptions ++= (if (tlIsScala3.value) Seq("-Xcheck-macros", "-Wconf:msg=cannot be checked at runtime:e")
                            else Seq("-Xlint:implicit-recursion", "-Wconf:msg=Implicit resolves to enclosing:e"))
)

// For the tests that compile snippets to see kebs' warnings and errors, with testkit's SnippetCompiler. The compiler runs
// in the tests' JVM; next to other compilations in sbt's, it saw jars closed under it.
lazy val snippetCompilerSettings = Seq(
  Test / fork := true,
  libraryDependencies += (if (tlIsScala3.value) "org.scala-lang" %% "scala3-compiler" % scalaVersion.value % "test"
                          else "org.scala-lang"                   % "scala-compiler"  % scalaVersion.value % "test"),
  Test / unmanagedSourceDirectories += (LocalRootProject / baseDirectory).value / "testkit" / "snippet-compiler" /
    (if (tlIsScala3.value) "scala-3" else "scala-2"),
  Test / resourceGenerators += Def.task {
    val file = (Test / resourceManaged).value / "kebs-test-classpath.txt"
    IO.write(file, (Test / dependencyClasspath).value.files.mkString(java.io.File.pathSeparator))
    Seq(file)
  }
)

// for the deprecated modules' own tests and tests that use them
lazy val deprecatedModulesTestSettings = Seq(
  Test / scalacOptions += "-Wconf:msg=kebs-(tagged-meta|jsonschema) is deprecated:s"
)

lazy val coreSettings = commonMacroSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += (scalaCheck.value % "test"),
  libraryDependencies += (scalaTest.value  % "test")
)

lazy val enumSettings = commonMacroSettings ++ hearthMacroSettings ++ Seq(
  libraryDependencies += scalaCheck.value % "test",
  libraryDependencies += scalaTest.value  % "test"
)

lazy val enumeratumSettings = commonMacroSettings ++ hearthMacroSettings ++ Seq(
  libraryDependencies += scalaCheck.value % "test",
  libraryDependencies += scalaTest.value  % "test",
  libraryDependencies += enumeratum.value % "provided"
)

lazy val sprayJsonSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += sprayJson,
  libraryDependencies += enumeratum.value   % "test",
  libraryDependencies += pekkoStream        % "test",
  libraryDependencies += pekkoHttpSprayJson % "test"
)

lazy val playJsonSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  Test / scalacOptions -= "-Xcheck-macros", // play's Json.format does not pass
  libraryDependencies += playJson.value,
  libraryDependencies += (enumeratum.value % "test")
)

lazy val circeSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += circe.value,
  libraryDependencies += enumeratum.value % "test",
  libraryDependencies += (circeParser.value % "test")
)

lazy val pekkoHttpSettings = commonSettings ++ Seq(
  libraryDependencies += pekkoHttp,
  libraryDependencies += pekkoStream,
  libraryDependencies += pekkoStreamTestkit % "test",
  libraryDependencies += pekkoHttpTestkit   % "test",
  libraryDependencies += enumeratum.value   % "test",
  Test / scalacOptions ++= macroAnnotationsFlag.value
)

lazy val http4sSettings = commonSettings ++ Seq(
  libraryDependencies += http4s.value,
  Test / scalacOptions ++= macroAnnotationsFlag.value
)

lazy val http4sStirSettings = commonSettings ++ Seq(
  libraryDependencies += http4s.value,
  libraryDependencies += http4sStir.value,
  libraryDependencies += enumeratum.value % "test",
  Test / scalacOptions ++= macroAnnotationsFlag.value
)

lazy val jsonschemaSettings = commonSettings ++ Seq(
  libraryDependencies ++= { if (tlIsScala3.value) Nil else Seq(jsonschema) },
  // the module is deprecated as a whole; the warnings are for its users
  Compile / scalacOptions += "-Wconf:cat=deprecation:s"
)

lazy val scalacheckSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += scalaCheck.value,
  libraryDependencies += (enumeratum.value % "test")
)

lazy val taggedSettings = commonSettings ++ Seq(
  libraryDependencies += slick       % "provided",
  libraryDependencies += circe.value % "provided"
)

lazy val opaqueSettings = commonSettings

lazy val taggedMetaSettings = commonSettings ++ Seq(
  scalacOptions ++= macroAnnotationsFlag.value,
  libraryDependencies += sprayJson   % "provided",
  libraryDependencies += circe.value % "provided"
)

lazy val instancesSettings = commonSettings

lazy val pureConfigSettings = commonSettings ++ Seq(
  libraryDependencies += pureConfig,
  libraryDependencies += (if (tlIsScala3.value) pureConfigGenericScala3 else pureConfigGeneric) % "test",
  libraryDependencies += pureConfigEnumeratum                                                   % "test"
)

lazy val core = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("core"))
  .settings(coreSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Macros and utils supporting Kebs library",
    moduleName  := "kebs-core"
  )

lazy val baklavaSupport = project
  .in(file("baklava"))
  .dependsOn(core.jvm, enumeratumSupport.jvm % "test -> compile", instances.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(baklavaSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Library to eliminate the boilerplate code that comes with the use of baklava",
    moduleName  := "kebs-baklava"
  )

lazy val slickSupport = project
  .in(file("slick"))
  .dependsOn(
    core.jvm,
    enumSupport.jvm       % "test -> compile",
    enumeratumSupport.jvm % "test -> compile",
    instances.jvm         % "test -> test",
    testkit.jvm           % "test -> compile"
  )
  .settings(slickSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Library to eliminate the boilerplate code that comes with the use of Slick",
    moduleName  := "kebs-slick"
  )

lazy val doobieSupport = project
  .in(file("doobie"))
  .dependsOn(
    core.jvm,
    instances.jvm         % "test -> compile",
    enumeratumSupport.jvm % "test -> compile",
    enumSupport.jvm       % "test -> compile",
    opaque.jvm            % "test -> test",
    testkit.jvm           % "test -> compile"
  )
  .settings(doobieSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Library to eliminate the boilerplate code that comes with the use of Doobie",
    moduleName  := "kebs-doobie"
  )

lazy val sprayJsonSupport = project
  .in(file("spray-json"))
  .dependsOn(core.jvm, enumeratumSupport.jvm % "test -> compile", instances.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(sprayJsonSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of Spray json formats for case-classes",
    moduleName  := "kebs-spray-json"
  )
  .settings(snippetCompilerSettings *)

lazy val playJsonSupport = crossProject(JSPlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("play-json"))
  .dependsOn(
    core,
    enumSupport       % "test -> compile",
    enumeratumSupport % "test -> test",
    instances         % "test -> test",
    testkit           % "test -> compile"
  )
  .settings(playJsonSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of Play json formats for case-classes",
    moduleName  := "kebs-play-json"
  )
  .jvmSettings(snippetCompilerSettings *)

lazy val circeSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("circe"))
  .dependsOn(
    core,
    enumSupport       % "test -> compile",
    enumeratumSupport % "test -> test",
    instances         % "test -> test",
    testkit           % "test -> compile"
  )
  .settings(circeSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of circe formats for case-classes",
    moduleName  := "kebs-circe"
  )
  .jvmSettings(
    libraryDependencies += pekkoStream    % "test",
    libraryDependencies += pekkoHttp      % "test",
    libraryDependencies += pekkoHttpCirce % "test",
    libraryDependencies += "io.circe"    %% "circe-generic" % circeV % "test"
  )
  .jvmSettings(snippetCompilerSettings *)

lazy val jsoniterSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += jsoniter.value,
  libraryDependencies += enumeratum.value % "test",
  libraryDependencies += (circeParser.value % "test")
)
lazy val jsoniterSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("jsoniter"))
  .dependsOn(
    core,
    enumSupport       % "test -> compile",
    enumeratumSupport % "test -> test",
    instances         % "test -> test",
    opaque            % "test -> test",
    tagged            % "test -> compile",
    testkit           % "test -> compile",
    circeSupport      % "test -> compile"
  )
  .settings(jsoniterSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of jsoniter-scala codecs for case classes, sealed hierarchies, value classes and enums",
    moduleName  := "kebs-jsoniter"
  )
  .jvmSettings(
    libraryDependencies += jsoniterMacros.value % "test",
    libraryDependencies += pekkoStream          % "test",
    libraryDependencies += pekkoHttp            % "test",
    libraryDependencies += pekkoHttpJsoniter    % "test"
  )
  .jvmSettings(snippetCompilerSettings *)

lazy val pekkoHttpSupport = project
  .in(file("pekko-http"))
  .dependsOn(
    core.jvm,
    enumeratumSupport.jvm % "test -> compile",
    enumSupport.jvm       % "test -> compile",
    instances.jvm         % "test -> test",
    tagged.jvm            % "test -> test",
    taggedMeta.jvm        % "test -> test",
    testkit.jvm           % "test -> compile"
  )
  .settings(pekkoHttpSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of pekko-http deserializers for 1-element case classes",
    moduleName  := "kebs-pekko-http"
  )
  .settings(deprecatedModulesTestSettings *)
  .settings(snippetCompilerSettings *)

lazy val http4sSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("http4s"))
  .dependsOn(
    core,
    instances   % "test -> compile",
    enumSupport % "test -> test",
    opaque      % "test -> test",
    tagged      % "test -> test",
    taggedMeta  % "test -> test",
    testkit     % "test -> compile"
  )
  .settings(http4sSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of http4s deserializers for 1-element case classes, opaque and tagged types",
    moduleName  := "kebs-http4s"
  )
  .settings(deprecatedModulesTestSettings *)

lazy val http4sStirSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("http4s-stir"))
  .dependsOn(
    core,
    instances    % "test -> compile",
    enumSupport  % "test -> test",
    circeSupport % "test -> test",
    opaque       % "test -> test",
    tagged       % "test -> test",
    taggedMeta   % "test -> test",
    testkit      % "test -> compile"
  )
  .settings(http4sStirSettings *)
  .jvmSettings(
    libraryDependencies += http4sStirTestkit.value % "test"
  )
  .jvmSettings(snippetCompilerSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of http4s-stir deserializers for 1-element case classes, opaque and tagged types",
    moduleName  := "kebs-http4s-stir"
  )
  .settings(deprecatedModulesTestSettings *)

lazy val jsonschemaSupport = project
  .in(file("jsonschema"))
  .dependsOn(core.jvm)
  .settings(jsonschemaSettings *)
  .settings(publishSettings *)
  .settings(disableScala(List("3")))
  .settings(
    description := "Automatic generation of JSON Schemas for case classes",
    moduleName  := "kebs-jsonschema"
  )
  .settings(deprecatedModulesTestSettings *)

lazy val scalacheckSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("scalacheck"))
  .dependsOn(
    core,
    enumSupport       % "test -> compile",
    enumeratumSupport % "test -> compile",
    opaque            % "test -> test",
    testkit           % "test -> compile"
  )
  .settings(scalacheckSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Automatic generation of scalacheck generators for case classes",
    moduleName  := "kebs-scalacheck"
  )
  .jvmSettings(snippetCompilerSettings *)
  .platformsSettings(JSPlatform, NativePlatform)(
    libraryDependencies += scalaJavaTime.value,
    Compile / unmanagedSourceDirectories += baseDirectory.value.getParentFile / "js-native" / "src" / "main" / "scala"
  )

lazy val tagged = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("tagged"))
  .dependsOn(core)
  .settings(taggedSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Representation of tagged types",
    moduleName  := "kebs-tagged"
  )

lazy val opaque = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("opaque"))
  .dependsOn(core)
  .settings(opaqueSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Representation of opaque types",
    moduleName  := "kebs-opaque"
  )
  .settings(disableScala(List("2.13")))

lazy val taggedMeta = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("tagged-meta"))
  .dependsOn(
    core,
    tagged
  )
  .jvmConfigure(
    _.dependsOn(
      sprayJsonSupport      % "test -> test",
      circeSupport.jvm      % "test -> test",
      jsonschemaSupport     % "test -> test",
      scalacheckSupport.jvm % "test -> test"
    )
  )
  .settings(taggedMetaSettings *)
  .settings(publishSettings *)
  .settings(disableScala(List("3")))
  .settings(
    description := "@tagged code generation for tagged types (deprecated)",
    moduleName  := "kebs-tagged-meta"
  )
  .settings(deprecatedModulesTestSettings *)

lazy val instances = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("instances"))
  .dependsOn(core)
  .settings(instancesSettings *)
  .jsSettings(
    libraryDependencies += scalaJavaTime.value
  )
  .nativeSettings(
    libraryDependencies += scalaJavaTime.value
  )
  .settings(publishSettings *)
  .settings(
    description := "Standard type mappings",
    moduleName  := "kebs-instances"
  )

lazy val enumSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("enum"))
  .dependsOn(core, testkit % "test -> compile")
  .settings(enumSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Support for scala.Enumeration and Scala 3 enums",
    moduleName  := "kebs-enum"
  )

lazy val enumeratumSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("enumeratum"))
  .dependsOn(core)
  .settings(enumeratumSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Support for Enumeratum enums",
    moduleName  := "kebs-enumeratum"
  )

lazy val pureConfigSupport = project
  .in(file("pureconfig"))
  .dependsOn(core.jvm, enumeratumSupport.jvm % "test -> compile", instances.jvm % "test -> compile", testkit.jvm % "test -> compile")
  .settings(pureConfigSettings *)
  .settings(publishSettings *)
  .settings(
    description := "Library to eliminate the boilerplate code that comes with the use of PureConfig",
    moduleName  := "kebs-pureconfig"
  )
  .settings(snippetCompilerSettings *)

// the examples in docs/ are compiled by mdoc, on Scala 3
lazy val docs = project
  .in(file("kebs-docs"))
  .dependsOn(
    core.jvm,
    enumSupport.jvm,
    enumeratumSupport.jvm,
    instances.jvm,
    opaque.jvm,
    tagged.jvm,
    circeSupport.jvm,
    sprayJsonSupport,
    playJsonSupport.jvm,
    jsoniterSupport.jvm,
    pekkoHttpSupport,
    http4sSupport.jvm,
    http4sStirSupport.jvm,
    doobieSupport,
    slickSupport,
    pureConfigSupport,
    baklavaSupport,
    scalacheckSupport.jvm
  )
  .enablePlugins(MdocPlugin, DocusaurusPlugin, NoPublishPlugin)
  .settings(
    name               := "docs",
    description        := "Kebs documentation",
    moduleName         := "kebs-docs",
    scalaVersion       := scala_3,
    crossScalaVersions := Seq(scala_3),
    // Enumeratum's value enums need it on Scala 3, as the enums page says
    scalacOptions += "-Yretain-trees",
    libraryDependencies ++= Seq(
      enumeratum.value,
      circeParser.value,
      jsoniterMacros.value,
      pekkoHttp,
      pekkoStream,
      pekkoHttpJsoniter,
      slickPg
    ),
    // pekko-http-jsoniter-scala 2.0.0 is built against pekko-http 1.0 and works with 2.0 (kebs-jsoniter's tests use both)
    libraryDependencySchemes += "org.apache.pekko" %% "pekko-http" % VersionScheme.Always
  )
  .settings(
    mdocVariables := Map(
      "VERSION" -> version.value
    )
  )

lazy val testkit = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("testkit"))
  .dependsOn(core)
  .enablePlugins(NoPublishPlugin)
  .settings(commonSettings *)
  .settings(
    name        := "testkit",
    description := "Shared test models and contract suites (not published)",
    moduleName  := "kebs-testkit",
    libraryDependencies ++= Seq(enumeratum.value, scalaTest.value)
  )

lazy val kebs = tlCrossRootProject
  .aggregate(
    core,
    testkit,
    instances,
    opaque,
    tagged,
    taggedMeta,
    enumSupport,
    enumeratumSupport,
    circeSupport,
    sprayJsonSupport,
    playJsonSupport,
    jsoniterSupport,
    slickSupport,
    doobieSupport,
    pekkoHttpSupport,
    http4sSupport,
    http4sStirSupport,
    pureConfigSupport,
    baklavaSupport,
    scalacheckSupport,
    jsonschemaSupport
  )
  .settings(baseSettings *)
