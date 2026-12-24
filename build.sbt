import sbt.librarymanagement.ConflictWarning

val scala_2_13             = "2.13.18"
val scala_3                = "3.9.0"
val mainScalaVersion       = scala_3
val supportedScalaVersions = Seq(scala_2_13, scala_3)

ThisBuild / crossScalaVersions := supportedScalaVersions
ThisBuild / scalaVersion       := mainScalaVersion
ThisBuild / conflictWarning    := ConflictWarning.disable
ThisBuild / versionScheme      := Some("early-semver")
Test / scalafmtOnCompile       := true
ThisBuild / scalafmtOnCompile  := true
ThisBuild / publishTo          := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if (isSnapshot.value) Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}

ThisBuild / tlBaseVersion                       := "3.0"
ThisBuild / tlCiHeaderCheck                     := false
ThisBuild / githubWorkflowJavaVersions          := Seq(JavaSpec.temurin("17"), JavaSpec.temurin("21"))
// Scala Native 0.5.14+ links with clang 15+; ubuntu-22.04 has clang 14
ThisBuild / githubWorkflowOSes                  := Seq("ubuntu-24.04")
ThisBuild / githubWorkflowPublishTargetBranches := Seq(RefPredicate.StartsWith(Ref.Tag("v")), RefPredicate.Equals(Ref.Branch("master")))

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
  (List("coverage", """set opaque.jvm / coverageEnabled := (opaque.jvm / scalaVersion).value.startsWith("3")""") ++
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
  steps = githubWorkflowJobSetup.value.toList :+ WorkflowStep.Sbt(List("docs/mdoc"), name = Some("Compile the examples")),
  scalas = List("3"),
  javas = List(JavaSpec.temurin("17")),
  oses = githubWorkflowOSes.value.toList
)

lazy val baseSettings = Seq(
  organization         := "pl.iterators",
  organizationName     := "Iterators",
  organizationHomepage := Some(url("https://iterato.rs")),
  homepage             := Some(url("https://github.com/theiterators/kebs")),
  scalacOptions ++= Seq(
    "-deprecation",
    "-unchecked",
    "-feature",
    "-encoding",
    "utf8"
  ) ++ (if (scalaVersion.value.startsWith("3"))
          Seq("-Xmax-inlines", "64", "-Yretain-trees")
        else Seq("-Xsource:3", "-Wconf:cat=scala3-migration:s"))
)

lazy val commonMacroSettings = baseSettings ++ Seq(
  libraryDependencies ++= (if (scalaVersion.value.startsWith("3")) Nil
                           else
                             Seq(
                               "org.scala-lang" % "scala-compiler" % scalaVersion.value % "provided",
                               "org.scala-lang" % "scala-reflect"  % scalaVersion.value
                             ))
)

lazy val metaSettings = commonSettings ++ Seq(
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val crossBuildSettings = Seq(crossScalaVersions := supportedScalaVersions)

lazy val publishSettings = Seq(
  pomIncludeRepository := const(true),
  licenses             := Seq("MIT License" -> url("http://opensource.org/licenses/MIT")),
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
) ++ crossBuildSettings

lazy val noPublishSettings =
  Seq(
    publishArtifact := false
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

def optional(dependency: ModuleID) = dependency % "provided"

def paradiseFlag(scalaVersion: String): Seq[String] =
  if (scalaVersion == scala_3)
    Seq.empty
  else
    Seq("-Ymacro-annotations")

val hearthV = "0.4.7"

val scalaTest  = Def.setting("org.scalatest" %%% "scalatest" % "3.2.20")
val scalaCheck = Def.setting("org.scalacheck" %%% "scalacheck" % "1.19.0")

val baklava       = "pl.iterators"        %% "baklava-core"    % "2.4.0"
val slick         = "com.typesafe.slick"  %% "slick"           % "3.6.1"
val optionalSlick = optional(slick)
val playJson      = Def.setting("org.playframework" %%% "play-json" % "3.0.6")
val slickPg       = "com.github.tminglei" %% "slick-pg"        % "0.23.1"
val doobie        = "org.typelevel"       %% "doobie-core"     % "1.0.0-RC14"
val h2            = "com.h2database"       % "h2"              % "2.5.252"
val doobiePg      = "org.typelevel"       %% "doobie-postgres" % "1.0.0-RC14"
val sprayJson     = "io.spray"            %% "spray-json"      % "1.3.6"
val circeV        = "0.14.17"
val circe         = Def.setting("io.circe" %%% "circe-core" % circeV)
val circeParser   = Def.setting("io.circe" %%% "circe-parser" % circeV)

val jsoniterV      = "2.43.0"
val jsoniter       = Def.setting("com.github.plokhotnyuk.jsoniter-scala" %%% "jsoniter-scala-core" % jsoniterV)
val jsoniterMacros = Def.setting("com.github.plokhotnyuk.jsoniter-scala" %%% "jsoniter-scala-macros" % jsoniterV)

val jsonschema = "com.github.andyglow" %% "scala-jsonschema" % "0.7.11"

val enumeratumVersion  = "1.9.9"
val enumeratum         = Def.setting("com.beachape" %%% "enumeratum" % enumeratumVersion)
val optionalEnumeratum = Def.setting("com.beachape" %%% "enumeratum" % enumeratumVersion % "provided")
val enumeratumInTest   = Def.setting("com.beachape" %%% "enumeratum" % enumeratumVersion % "test")

val pekkoVersion       = "2.0.0"
val pekkoHttpVersion   = "2.0.1"
val pekkoHttpJsonV     = "2.0.0"
val pekkoStream        = "org.apache.pekko"     %% "pekko-stream"              % pekkoVersion
val pekkoStreamTestkit = "org.apache.pekko"     %% "pekko-stream-testkit"      % pekkoVersion
val pekkoHttp          = "org.apache.pekko"     %% "pekko-http"                % pekkoHttpVersion
val pekkoHttpTestkit   = "org.apache.pekko"     %% "pekko-http-testkit"        % pekkoHttpVersion
val pekkoHttpSprayJson = "org.apache.pekko"     %% "pekko-http-spray-json"     % pekkoHttpVersion
val pekkoHttpCirce     = "com.github.pjfanning" %% "pekko-http-circe"          % pekkoHttpJsonV
val pekkoHttpJsoniter  = "com.github.pjfanning" %% "pekko-http-jsoniter-scala" % pekkoHttpJsonV

val http4sVersion = "0.23.39"
val http4s        = Def.setting("org.http4s" %%% "http4s-dsl" % http4sVersion)

val http4sStirVersion = "0.7.1"
val http4sStir        = Def.setting("pl.iterators" %%% "http4s-stir" % http4sStirVersion)
val http4sStirTestkit = Def.setting("pl.iterators" %%% "http4s-stir-testkit" % http4sStirVersion)

val pureConfigVersion       = "0.17.12"
val pureConfig              = "com.github.pureconfig" %% "pureconfig-core"           % pureConfigVersion
val pureConfigGeneric       = "com.github.pureconfig" %% "pureconfig-generic"        % pureConfigVersion
val pureConfigGenericScala3 = "com.github.pureconfig" %% "pureconfig-generic-scala3" % pureConfigVersion

val scalaJavaTime = Def.setting("io.github.cquiroz" %%% "scala-java-time" % "2.11.0")

lazy val commonSettings = baseSettings ++ Seq(
  scalacOptions ++=
    (if (scalaVersion.value.startsWith("3"))
       Seq("-language:implicitConversions", "-Xkind-projector", "-Xignore-scala2-macros")
     else Seq("-language:implicitConversions", "-language:experimental.macros")),
//  (scalacOptions in Test) ++= Seq("-Ymacro-debug-lite" /*, "-Xlog-implicits"*/ ),
  libraryDependencies += scalaTest.value % "test"
)

lazy val baklavaSettings = commonSettings ++ Seq(
  libraryDependencies += baklava,
  libraryDependencies += (enumeratumInTest.value)
)

lazy val slickSettings = commonSettings ++ Seq(
  libraryDependencies += slick,
  libraryDependencies += (slickPg % "test"),
  libraryDependencies += (enumeratumInTest.value)
)

lazy val doobieSettings = commonSettings ++ Seq(
  libraryDependencies += doobie,
  libraryDependencies += (h2       % "test"),
  libraryDependencies += (doobiePg % "test"),
  libraryDependencies += (enumeratumInTest.value)
)

lazy val hearthMacroSettings = Seq(
  libraryDependencies += "com.kubuszok" %%% "hearth" % hearthV,
  libraryDependencies ++= (if (scalaVersion.value.startsWith("3"))
                             Seq(compilerPlugin("com.kubuszok" % "hearth-cross-quotes_3" % hearthV))
                           else Nil),
  // harmless on hearth's path-dependent Method/Type ADTs
  scalacOptions ++= (if (scalaVersion.value.startsWith("3")) Nil
                     else Seq("-Wconf:msg=The outer reference in this type test cannot be checked at run time:s"))
)

// users may turn these on, and generated code has to pass
lazy val generatedCodeTestSettings = Seq(
  Test / scalacOptions ++= (if (scalaVersion.value.startsWith("3")) Seq("-Xcheck-macros", "-Wconf:msg=cannot be checked at runtime:e")
                            else Seq("-Xlint:implicit-recursion", "-Wconf:msg=Implicit resolves to enclosing:e"))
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
  libraryDependencies += scalaTest.value  % "test",
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val enumeratumSettings = commonMacroSettings ++ hearthMacroSettings ++ Seq(
  libraryDependencies += scalaCheck.value % "test",
  libraryDependencies += scalaTest.value  % "test",
  libraryDependencies += optionalEnumeratum.value,
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val sprayJsonSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += sprayJson,
  libraryDependencies += optionalEnumeratum.value,
  libraryDependencies += pekkoStream        % "test",
  libraryDependencies += pekkoHttpSprayJson % "test"
)

lazy val playJsonSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  Test / scalacOptions -= "-Xcheck-macros", // play's Json.format does not pass
  libraryDependencies += playJson.value,
  libraryDependencies += (enumeratumInTest.value)
)

lazy val circeSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += circe.value,
  libraryDependencies += optionalEnumeratum.value,
  libraryDependencies += (circeParser.value % "test")
)

lazy val pekkoHttpSettings = commonSettings ++ Seq(
  libraryDependencies += pekkoHttp,
  libraryDependencies += pekkoStream,
  libraryDependencies += pekkoStreamTestkit % "test",
  libraryDependencies += pekkoHttpTestkit   % "test",
  libraryDependencies += enumeratumInTest.value,
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val http4sSettings = commonSettings ++ Seq(
  libraryDependencies += http4s.value,
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val http4sStirSettings = commonSettings ++ Seq(
  libraryDependencies += http4s.value,
  libraryDependencies += http4sStir.value,
  libraryDependencies += enumeratumInTest.value,
  scalacOptions ++= paradiseFlag(scalaVersion.value)
)

lazy val jsonschemaSettings = commonSettings ++ Seq(
  libraryDependencies ++= { if (scalaVersion.value.startsWith("3")) Nil else Seq(jsonschema) },
  // the module is deprecated as a whole; the warnings are for its users
  Compile / scalacOptions += "-Wconf:cat=deprecation:s"
)

lazy val scalacheckSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += scalaCheck.value,
  libraryDependencies += (enumeratumInTest.value)
)

lazy val taggedSettings = commonSettings ++ Seq(
  libraryDependencies += optionalSlick,
  libraryDependencies += optional(circe.value)
)

lazy val opaqueSettings = commonSettings

lazy val taggedMetaSettings = metaSettings ++ Seq(
  libraryDependencies += optional(sprayJson),
  libraryDependencies += optional(circe.value)
)

lazy val instancesSettings = commonSettings

lazy val pureConfigSettings = commonSettings ++ Seq(
  libraryDependencies += pureConfig,
  libraryDependencies += (if (scalaVersion.value.startsWith("3")) pureConfigGenericScala3 else pureConfigGeneric) % "test"
)

lazy val core = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("core"))
  .settings(coreSettings *)
  .settings(publishSettings *)
  .settings(
    name        := "core",
    description := "Macros and utils supporting Kebs library",
    moduleName  := "kebs-core"
  )

lazy val baklavaSupport = project
  .in(file("baklava"))
  .dependsOn(core.jvm, enumeratumSupport.jvm, instances.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(baklavaSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "baklava",
    description        := "Library to eliminate the boilerplate code that comes with the use of baklava",
    moduleName         := "kebs-baklava",
    crossScalaVersions := supportedScalaVersions
  )

lazy val slickSupport = project
  .in(file("slick"))
  .dependsOn(core.jvm, enumeratumSupport.jvm, instances.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(slickSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "slick",
    description        := "Library to eliminate the boilerplate code that comes with the use of Slick",
    moduleName         := "kebs-slick",
    crossScalaVersions := supportedScalaVersions
  )

lazy val doobieSupport = project
  .in(file("doobie"))
  .dependsOn(instances.jvm, enumeratumSupport.jvm, enumSupport.jvm, opaque.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(doobieSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "doobie",
    description        := "Library to eliminate the boilerplate code that comes with the use of Doobie",
    moduleName         := "kebs-doobie",
    crossScalaVersions := supportedScalaVersions
  )

lazy val sprayJsonSupport = project
  .in(file("spray-json"))
  .dependsOn(enumeratumSupport.jvm, instances.jvm % "test -> test", testkit.jvm % "test -> compile")
  .settings(sprayJsonSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "spray-json",
    description        := "Automatic generation of Spray json formats for case-classes",
    moduleName         := "kebs-spray-json",
    crossScalaVersions := supportedScalaVersions
  )

lazy val playJsonSupport = crossProject(JSPlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("play-json"))
  .dependsOn(core, enumSupport, enumeratumSupport % "test -> test", instances % "test -> test", testkit % "test -> compile")
  .settings(playJsonSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "play-json",
    description        := "Automatic generation of Play json formats for case-classes",
    moduleName         := "kebs-play-json",
    crossScalaVersions := supportedScalaVersions
  )

lazy val circeSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("circe"))
  .dependsOn(core, enumSupport, enumeratumSupport % "test -> test", instances % "test -> test", testkit % "test -> compile")
  .settings(circeSettings *)
  .settings(crossBuildSettings *)
  .settings(publishSettings *)
  .settings(
    name        := "circe",
    description := "Automatic generation of circe formats for case-classes",
    moduleName  := "kebs-circe"
  )
  .jvmSettings(
    libraryDependencies += pekkoStream    % "test",
    libraryDependencies += pekkoHttp      % "test",
    libraryDependencies += pekkoHttpCirce % "test",
    // a test compiles snippets to see kebs' warnings
    libraryDependencies ++= (if (scalaVersion.value.startsWith("3"))
                               Seq("org.scala-lang" %% "scala3-compiler" % scalaVersion.value % "test")
                             else Nil),
    Test / resourceGenerators += Def.task {
      val file = (Test / resourceManaged).value / "kebs-test-classpath.txt"
      IO.write(file, (Test / dependencyClasspath).value.files.mkString(java.io.File.pathSeparator))
      Seq(file)
    }
  )

lazy val jsoniterSettings = commonSettings ++ hearthMacroSettings ++ generatedCodeTestSettings ++ Seq(
  libraryDependencies += jsoniter.value,
  libraryDependencies += optionalEnumeratum.value,
  libraryDependencies += (circeParser.value % "test")
)
lazy val jsoniterSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("jsoniter"))
  .dependsOn(
    core,
    enumSupport,
    enumeratumSupport % "test -> test",
    instances         % "test -> test",
    opaque            % "test -> test",
    tagged            % "test -> compile",
    testkit           % "test -> compile",
    circeSupport      % "test -> compile"
  )
  .settings(jsoniterSettings *)
  .settings(crossBuildSettings *)
  .settings(publishSettings *)
  .settings(
    name        := "jsoniter",
    description := "Automatic generation of jsoniter-scala codecs for case classes, sealed hierarchies, value classes and enums",
    moduleName  := "kebs-jsoniter"
  )
  .jvmSettings(
    libraryDependencies += jsoniterMacros.value % "test",
    libraryDependencies += pekkoStream          % "test",
    libraryDependencies += pekkoHttp            % "test",
    libraryDependencies += pekkoHttpJsoniter    % "test"
  )

lazy val pekkoHttpSupport = project
  .in(file("pekko-http"))
  .dependsOn(
    core.jvm,
    enumeratumSupport.jvm,
    enumSupport.jvm,
    instances.jvm  % "test -> test",
    tagged.jvm     % "test -> test",
    taggedMeta.jvm % "test -> test",
    testkit.jvm    % "test -> compile"
  )
  .settings(pekkoHttpSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "pekko-http",
    description        := "Automatic generation of pekko-http deserializers for 1-element case classes",
    moduleName         := "kebs-pekko-http",
    crossScalaVersions := supportedScalaVersions
  )
  .settings(deprecatedModulesTestSettings *)

lazy val http4sSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("http4s"))
  .dependsOn(
    core,
    instances,
    enumSupport % "test -> test",
    opaque      % "test -> test",
    tagged      % "test -> test",
    taggedMeta  % "test -> test",
    testkit     % "test -> compile"
  )
  .settings(http4sSettings *)
  .nativeSettings(
    tlVersionIntroduced := List("2.13", "3").map(_ -> "2.2.0").toMap
  )
  .settings(publishSettings *)
  .settings(
    name               := "http4s",
    description        := "Automatic generation of http4s deserializers for 1-element case classes, opaque and tagged types",
    moduleName         := "kebs-http4s",
    crossScalaVersions := supportedScalaVersions
  )
  .settings(deprecatedModulesTestSettings *)

lazy val http4sStirSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("http4s-stir"))
  .dependsOn(
    core,
    instances,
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
  .nativeSettings(
    tlVersionIntroduced := List("2.13", "3").map(_ -> "2.2.0").toMap
  )
  .settings(publishSettings *)
  .settings(
    name               := "http4s-stir",
    description        := "Automatic generation of http4s-stir deserializers for 1-element case classes, opaque and tagged types",
    moduleName         := "kebs-http4s-stir",
    crossScalaVersions := supportedScalaVersions
  )
  .settings(deprecatedModulesTestSettings *)

lazy val jsonschemaSupport = project
  .in(file("jsonschema"))
  .dependsOn(core.jvm)
  .settings(jsonschemaSettings *)
  .settings(publishSettings *)
  .settings(disableScala(List("3")))
  .settings(
    name               := "jsonschema",
    description        := "Automatic generation of JSON Schemas for case classes",
    moduleName         := "kebs-jsonschema",
    crossScalaVersions := supportedScalaVersions
  )
  .settings(deprecatedModulesTestSettings *)

lazy val scalacheckSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("scalacheck"))
  .dependsOn(
    core,
    enumSupport,
    enumeratumSupport % "test -> compile",
    opaque            % "test -> test",
    testkit           % "test -> compile"
  )
  .settings(scalacheckSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "scalacheck",
    description        := "Automatic generation of scalacheck generators for case classes",
    moduleName         := "kebs-scalacheck",
    crossScalaVersions := supportedScalaVersions
  )
  .jvmSettings(
    // the snippets' compiler runs in the tests' JVM; next to other compilations in sbt's, it saw jars closed under it
    Test / fork := true,
    // for the tests that compile snippets to see the errors
    libraryDependencies += (if (scalaVersion.value.startsWith("3")) "org.scala-lang" %% "scala3-compiler" % scalaVersion.value % "test"
                            else "org.scala-lang"                                     % "scala-compiler"  % scalaVersion.value % "test"),
    Test / resourceGenerators += Def.task {
      val file = (Test / resourceManaged).value / "kebs-test-classpath.txt"
      IO.write(file, (Test / dependencyClasspath).value.files.mkString(java.io.File.pathSeparator))
      Seq(file)
    }
  )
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
    name               := "tagged",
    description        := "Representation of tagged types",
    moduleName         := "kebs-tagged",
    crossScalaVersions := supportedScalaVersions
  )

lazy val opaque = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("opaque"))
  .dependsOn(core)
  .settings(opaqueSettings *)
  .settings(publishSettings *)
  .settings(
    name               := "opaque",
    description        := "Representation of opaque types",
    moduleName         := "kebs-opaque",
    crossScalaVersions := supportedScalaVersions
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
    name               := "tagged-meta",
    description        := "Representation of tagged types - code generation based on scala-meta",
    moduleName         := "kebs-tagged-meta",
    crossScalaVersions := supportedScalaVersions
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
    name        := "instances",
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
    name       := "enum",
    moduleName := "kebs-enum"
  )

lazy val enumeratumSupport = crossProject(JSPlatform, NativePlatform, JVMPlatform)
  .withoutSuffixFor(JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("enumeratum"))
  .dependsOn(core)
  .settings(enumeratumSettings *)
  .settings(publishSettings *)
  .settings(
    name       := "enumeratum",
    moduleName := "kebs-enumeratum"
  )

lazy val pureConfigSupport = project
  .in(file("pureconfig"))
  .dependsOn(core.jvm, enumeratumSupport.jvm % "test -> compile", instances.jvm % "test -> compile", testkit.jvm % "test -> compile")
  .settings(pureConfigSettings *)
  .settings(publishSettings *)
  .settings(
    name       := "pureconfig",
    moduleName := "kebs-pureconfig"
  )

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
  .enablePlugins(MdocPlugin, DocusaurusPlugin)
  .settings(noPublishSettings *)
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
  .settings(commonSettings *)
  .settings(noPublishSettings *)
  .settings(
    name               := "testkit",
    description        := "Shared test models and contract suites (not published)",
    moduleName         := "kebs-testkit",
    crossScalaVersions := supportedScalaVersions,
    libraryDependencies += enumeratum.value
  )

lazy val kebs = project
  .in(file("."))
  .aggregate(
    tagged.jvm,
    tagged.js,
    tagged.native,
    opaque.jvm,
    opaque.js,
    opaque.native,
    core.jvm,
    core.js,
    core.native,
    testkit.jvm,
    testkit.js,
    testkit.native,
    baklavaSupport,
    slickSupport,
    doobieSupport,
    sprayJsonSupport,
    playJsonSupport.jvm,
    playJsonSupport.js,
    circeSupport.jvm,
    circeSupport.js,
    circeSupport.native,
    jsoniterSupport.jvm,
    jsoniterSupport.js,
    jsoniterSupport.native,
    jsonschemaSupport,
    scalacheckSupport.jvm,
    scalacheckSupport.js,
    scalacheckSupport.native,
    pekkoHttpSupport,
    http4sSupport.jvm,
    http4sSupport.js,
    http4sSupport.native,
    http4sStirSupport.jvm,
    http4sStirSupport.js,
    http4sStirSupport.native,
    taggedMeta.jvm,
    taggedMeta.js,
    taggedMeta.native,
    instances.jvm,
    instances.js,
    instances.native,
    enumSupport.jvm,
    enumSupport.js,
    enumSupport.native,
    enumeratumSupport.jvm,
    enumeratumSupport.js,
    enumeratumSupport.native,
    pureConfigSupport
  )
  .settings(baseSettings *)
  .settings(noPublishSettings)
  .settings(
    name        := "kebs",
    description := "Library to eliminate the boilerplate code"
  )
