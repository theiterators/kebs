package pl.iterators.kebs.scalacheck

import org.scalacheck.Arbitrary

import java.net.URL

private[scalacheck] trait PlatformArbitraries {
  implicit val arbUrl: Arbitrary[URL] = Arbitrary(UriGen.uris.map(_.toURL))
}
