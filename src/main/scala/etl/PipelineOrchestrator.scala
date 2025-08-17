package etl

import org.apache.spark.sql.{Dataset, SaveMode, SparkSession}
import model.Vacancy
import data.{DataGenerator, DataLoader}
import visualization.{DashboardGenerator, ReportGenerator}

object PipelineOrchestrator {

  def runPipeline(spark: SparkSession, dataSize: Int, outputPath: String): Unit = {
    import spark.implicits._

    println("Генерация и загрузка данных")
    val vacancies = DataLoader.loadGeneratedData(spark, dataSize)

    println("Сохранение сырых данных")
    DataLoader.saveToParquet(vacancies, s"$outputPath/raw_vacancies")

    println("Преобразование данных")
    val transformedData = DataTransformer.transformVacancies(spark, vacancies)

    println("Сохранение результатов")
    transformedData.write.mode(SaveMode.Overwrite).parquet(s"$outputPath/transformed_data")

    println("Генерация отчетов")
    ReportGenerator.generateReports(spark, transformedData, s"$outputPath/reports")

    println("Генерация дашборда")
    DashboardGenerator.generateDashboard(spark, transformedData, s"$outputPath/dashboard")

    println("Готово!!!")
  }
}