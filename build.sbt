name := "it-vacancies-analytics"
version := "1.0"
scalaVersion := "2.13.16"

lazy val sparkVersion = "3.5.5"

libraryDependencies ++= Seq(
  "org.apache.spark" %% "spark-core" % sparkVersion,
  "org.apache.spark" %% "spark-sql" % sparkVersion,
  "org.apache.spark" %% "spark-mllib" % sparkVersion,
  "com.typesafe" % "config" % "1.4.2",
  "org.plotly-scala" %% "plotly-core" % "0.8.4",
  "org.plotly-scala" %% "plotly-render" % "0.8.4",
  "org.scalatest" %% "scalatest" % "3.2.15" % Test
)
