# Contributing to kebs

You need JDK 17 or newer and [sbt](https://www.scala-sbt.org/). The classes are compiled for Java 17 whichever JDK
builds them (`-release 17`). Scala.js tests also need Node.js, and Scala Native needs clang 15 or newer to link.

## Building and testing

Each module is an sbt project: `core`, `instances`, `opaque`, `tagged`, and `<name>Support` for the rest, such as
`circeSupport` or `slickSupport` (`sbt projects` lists them all). The Scala.js and Scala Native variants have the
suffixes `JS` and `Native`.

```bash
sbt circeSupport/test                                    # one module on the JVM
sbt circeSupportJS/test                                  # the same module on Scala.js
sbt circeSupportNative/test                              # and on Scala Native
sbt "circeSupport/testOnly *CirceJsonConfigTests"        # one suite
sbt kebsJVM/test                                         # one platform; also kebsJS and kebsNative
```

The default is Scala 3. Prefix a command with `++2.13` to run it on Scala 2.13:

```bash
sbt "++2.13" circeSupport/test
```

Some sources exist per Scala version (`src/main/scala-2`, `src/main/scala-3`, the same under `src/test`), so test a
change on both.

## Formatting

Compiling formats the sources with scalafmt (`scalafmtOnCompile`). Compile main and test code on both Scala versions
before you commit. `sbt scalafmtSbt` formats the build files.

CI fails on a file that is not formatted. To check without compiling:

```bash
sbt scalafmtCheckAll scalafmtSbtCheck
```

## Documentation and website

The Scala examples in `docs/*.md` are compiled by [mdoc](https://scalameta.org/mdoc/), on Scala 3:

```bash
sbt docs/mdoc
```

mdoc writes the pages to `kebs-docs/target/mdoc`, without the hidden (`mdoc:invisible`) blocks. The website is built
from that folder, not from `docs/`, so run mdoc first. It needs Node.js 22 and yarn 1:

```bash
cd website
yarn install
yarn start    # or yarn build
```

Commit `yarn.lock` when you change the site's dependencies. The site is deployed from `v*` tags, or by running the
Website workflow by hand.

## CI

`.github/workflows/ci.yml` is generated from `build.sbt` by
[sbt-typelevel](https://typelevel.org/sbt-typelevel/). Do not edit it: change the build, then run

```bash
sbt githubWorkflowGenerate
```

CI fails when the file is out of date. `.mergify.yml` lists the jobs a Scala Steward pull request waits for, so update
it when the names of the jobs change.

CI runs the JVM modules on JDK 17 and 21, and Scala.js and Scala Native on JDK 17, each on both Scala versions.
