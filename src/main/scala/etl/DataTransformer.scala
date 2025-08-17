package etl

import org.apache.spark.sql.{SparkSession, DataFrame, Dataset}
import org.apache.spark.sql.functions._
import model.Vacancy

object DataTransformer {

  def transformVacancies(spark: SparkSession, vacancies: Dataset[Vacancy]): DataFrame = {
    import spark.implicits._

    // Общие колонки для всех витрин
    val commonColumns = Seq(
      col("statsType"),
      col("name"),
      col("count"),
      col("avgSalary"),
      col("additionalMetric1"),
      col("additionalMetric2"),
      col("additionalMetric3")
    )

    // 1. Статистика по навыкам
    val skillsExploded = vacancies
      .withColumn("skill", explode($"skills"))
      .select($"id", $"skill", $"experienceLevel", $"salary", $"location", $"remote", $"postedDate")

    val skillsStats = skillsExploded
      .groupBy("skill")
      .agg(
        count("*").as("count"),
        avg("salary").as("avgSalary"),
        count(when($"experienceLevel" === "Junior", 1)).as("additionalMetric1"),
        count(when($"experienceLevel" === "Middle", 1)).as("additionalMetric2"),
        count(when($"experienceLevel" === "Senior", 1)).as("additionalMetric3")
      )
      .withColumn("statsType", lit("skills"))
      .withColumn("name", col("skill"))
      .select(commonColumns: _*)

    // 2. Статистика по компаниям
    val companyStats = vacancies
      .groupBy("company")
      .agg(
        count("*").as("count"),
        avg("salary").as("avgSalary"),
        count(when($"remote" === true, 1)).as("additionalMetric1"),
        lit(null).cast("long").as("additionalMetric2"),
        lit(null).cast("long").as("additionalMetric3")
      )
      .withColumn("statsType", lit("companies"))
      .withColumn("name", col("company"))
      .select(commonColumns: _*)

    // 3. Статистика по уровню опыта
    val experienceStats = vacancies
      .groupBy("experienceLevel")
      .agg(
        count("*").as("count"),
        avg("salary").as("avgSalary"),
        count(when($"remote" === true, 1)).as("additionalMetric1"),
        lit(null).cast("long").as("additionalMetric2"),
        lit(null).cast("long").as("additionalMetric3")
      )
      .withColumn("statsType", lit("experience"))
      .withColumn("name", col("experienceLevel"))
      .select(commonColumns: _*)

    // 4. Статистика по местоположению
    val locationStats = vacancies
      .groupBy("location")
      .agg(
        count("*").as("count"),
        avg("salary").as("avgSalary"),
        lit(null).cast("long").as("additionalMetric1"),
        lit(null).cast("long").as("additionalMetric2"),
        lit(null).cast("long").as("additionalMetric3")
      )
      .withColumn("statsType", lit("location"))
      .withColumn("name", col("location"))
      .select(commonColumns: _*)

    // 5. Временные тренды
    val trendsStats = vacancies
      .withColumn("postedWeek", date_trunc("week", $"postedDate"))
      .groupBy("postedWeek")
      .agg(
        count("*").as("count"),
        lit(null).cast("double").as("avgSalary"),
        lit(null).cast("long").as("additionalMetric1"),
        lit(null).cast("long").as("additionalMetric2"),
        lit(null).cast("long").as("additionalMetric3")
      )
      .withColumn("statsType", lit("trends"))
      .withColumn("name", col("postedWeek").cast("string"))
      .select(commonColumns: _*)

    // Объединяем все витрины
    skillsStats
      .union(companyStats)
      .union(experienceStats)
      .union(locationStats)
      .union(trendsStats)
  }
}