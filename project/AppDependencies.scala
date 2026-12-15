import sbt.*

object AppDependencies {

  private val bootstrapPlayVersion    = "10.10.0"
  private val hmrcPlayFrontendVersion = "13.19.0"
  private val hmrcMongoVersion        = "2.15.0"
  private val playSuffix              = "-play-30"

  val compile: Seq[ModuleID] = Seq(
    "uk.gov.hmrc" %% s"bootstrap-frontend$playSuffix" % bootstrapPlayVersion,
    "uk.gov.hmrc" %% s"play-frontend-hmrc$playSuffix" % hmrcPlayFrontendVersion
  )

  val test: Seq[ModuleID] = Seq(
    "uk.gov.hmrc"       %% s"bootstrap-test$playSuffix"  % bootstrapPlayVersion,
    "uk.gov.hmrc.mongo" %% s"hmrc-mongo-test$playSuffix" % hmrcMongoVersion,
    "org.scalamock"     %% "scalamock"                   % "7.5.5",
    "org.jsoup"          % "jsoup"                       % "1.24.1"
  ).map(_ % Test)
}
