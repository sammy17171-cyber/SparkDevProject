package visualization

import org.apache.spark.sql.{SparkSession, DataFrame, Row}
import org.apache.spark.sql.functions.col
import java.io.PrintWriter

object DashboardGenerator {

  def generateDashboard(spark: SparkSession, data: DataFrame, outputPath: String): Unit = {
    val skillsData = data.filter(col("statsType") === "skills").limit(10).collect()
    val companiesData = data.filter(col("statsType") === "companies").limit(10).collect()

    val html = s"""
    <html>
      <head>
        <title>IT Vacancies Analytics Dashboard</title>
        <style>
          body { font-family: Arial, sans-serif; margin: 20px; }
          h1 { color: #333; }
          .chart { margin-bottom: 40px; }
          table { border-collapse: collapse; width: 100%; }
          th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
          th { background-color: #f2f2f2; }
          .bar { height: 20px; background-color: #4CAF50; display: inline-block; }
        </style>
      </head>
      <body>
        <h1>IT Vacancies Analytics Dashboard</h1>

        <div class="chart">
          <h2>Top Skills by Demand</h2>
          <table>
            <tr><th>Skill</th><th>Demand</th><th>Avg Salary</th><th>Chart</th></tr>
            ${skillsData.map(row => formatSkillsRow(row)).mkString("\n")}
          </table>
        </div>

        <div class="chart">
          <h2>Top Companies by Vacancies</h2>
          <table>
            <tr><th>Company</th><th>Vacancies</th><th>Avg Salary</th></tr>
            ${companiesData.map(row => formatCompanyRow(row)).mkString("\n")}
          </table>
        </div>
      </body>
    </html>
    """

    new PrintWriter(s"$outputPath/dashboard.html") { write(html); close() }
  }

  private def formatSkillsRow(row: Row): String = {
    val name = row.getString(1)
    val count = row.get(2) match {
      case l: Long => l
      case i: Int => i.toLong
      case _ => 0L
    }
    val avgSalary = row.get(3) match {
      case d: Double => f"$$${d}%.2f"
      case f: Float => f"$$${f}%.2f"
      case _ => "N/A"
    }

    s"""<tr>
      <td>$name</td>
      <td>$count</td>
      <td>$avgSalary</td>
      <td><div class="bar" style="width: ${count / 2}px"></div></td>
    </tr>"""
  }

  private def formatCompanyRow(row: Row): String = {
    val name = row.getString(1)
    val count = row.get(2) match {
      case l: Long => l.toString
      case i: Int => i.toString
      case _ => "0"
    }
    val avgSalary = row.get(3) match {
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