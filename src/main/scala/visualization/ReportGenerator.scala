package visualization

import org.apache.spark.sql.{SparkSession, DataFrame, Row}
import org.apache.spark.sql.functions.col
import java.io.PrintWriter

object ReportGenerator {

  def generateReports(spark: SparkSession, data: DataFrame, outputPath: String): Unit = {
    generateSkillsReport(data.filter(col("statsType") === "skills"), s"$outputPath/skills_report.html")
    generateCompanyReport(data.filter(col("statsType") === "companies"), s"$outputPath/companies_report.html")
  }

  private def generateSkillsReport(df: DataFrame, path: String): Unit = {
    val data = df.limit(15).collect()

    val html = s"""
    <html>
      <head>
        <title>Skills Demand Report</title>
        <style>
          table { border-collapse: collapse; width: 100%; }
          th, td { border: 1px solid #ddd; padding: 8px; }
          th { background-color: #f2f2f2; }
        </style>
      </head>
      <body>
        <h1>Top IT Skills by Demand</h1>
        <table>
          <tr><th>Skill</th><th>Demand</th><th>Avg Salary</th></tr>
          ${data.map(row => formatSkillsRow(row)).mkString("\n")}
        </table>
      </body>
    </html>
    """

    new PrintWriter(path) { write(html); close() }
  }

  private def formatSkillsRow(row: Row): String = {
    val name = row.getString(1) // name column
    val count = row.get(2) match { // count column
      case l: Long => l.toString
      case i: Int => i.toString
      case _ => "0"
    }
    val avgSalary = row.get(3) match { // avgSalary column
      case d: Double => f"$$${d}%.2f"
      case f: Float => f"$$${f}%.2f"
      case _ => "N/A"
    }

    s"""<tr>
      <td>$name</td>
      <td>$count</td>
      <td>$avgSalary</td>
    </tr>"""
  }

  private def generateCompanyReport(df: DataFrame, path: String): Unit = {
    val data = df.limit(10).collect()

    val html = s"""
    <html>
      <head>
        <title>Companies Report</title>
        <style>
          table { border-collapse: collapse; width: 100%; }
          th, td { border: 1px solid #ddd; padding: 8px; }
          th { background-color: #f2f2f2; }
        </style>
      </head>
      <body>
        <h1>Top Companies by Vacancies</h1>
        <table>
          <tr><th>Company</th><th>Vacancies</th><th>Avg Salary</th></tr>
          ${data.map(row => formatCompanyRow(row)).mkString("\n")}
        </table>
      </body>
    </html>
    """

    new PrintWriter(path) { write(html); close() }
  }

  private def formatCompanyRow(row: Row): String = {
    val name = row.getString(1) // name column
    val count = row.get(2) match { // count column
      case l: Long => l.toString
      case i: Int => i.toString
      case _ => "0"
    }
    val avgSalary = row.get(3) match { // avgSalary column
      case d: Double => f"$$${d}%.2f"
      case f: Float => f"$$${f}%.2f"
      case _ => "N/A"
    }

    s"""<tr>
      <td>$name</td>
      <td>$count</td>
      <td>$avgSalary</td>
    </tr>"""
  }
}