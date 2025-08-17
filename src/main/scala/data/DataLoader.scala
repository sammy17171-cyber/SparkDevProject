package data

import org.apache.spark.sql.{SparkSession, Dataset, SaveMode}
import model.Vacancy
import scala.util.Try

object DataLoader {
  def loadGeneratedData(spark: SparkSession, count: Int): Dataset[Vacancy] = {
    import spark.implicits._
    DataGenerator.generateVacancies(count).toDS()
  }

  def saveToParquet(ds: Dataset[_], path: String): Try[Unit] = Try {
    ds.write.mode(SaveMode.Overwrite).parquet(path)
  }

  def loadFromParquet(spark: SparkSession, path: String): Try[Dataset[Vacancy]] = Try {
    import spark.implicits._
    spark.read.parquet(path).as[Vacancy]
  }
}