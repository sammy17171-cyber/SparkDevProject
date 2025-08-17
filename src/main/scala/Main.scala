import org.apache.spark.sql.SparkSession
import etl.PipelineOrchestrator

object Main {
  def main(args: Array[String]): Unit = {
    // Создаем Spark сессию
    val spark = SparkSession.builder()
      .appName("ITVacanciesAnalytics")
      .master("local[*]")
      .getOrCreate()

    // Настройки
    val dataSize = 1000  // Количество генерируемых вакансий
    val outputPath = "data/output"  // Путь для сохранения результатов

    // Запускаем ETL-пайплайн
    PipelineOrchestrator.runPipeline(spark, dataSize, outputPath)

    // Останавливаем Spark
    spark.stop()
  }
}