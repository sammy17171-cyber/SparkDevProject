package data

import model.Vacancy
import java.sql.Date
import java.time.LocalDate
import scala.util.Random

object DataGenerator {
  private val random = new Random
  private val currentDate = Date.valueOf(LocalDate.now())

  private val jobTitles = Seq(
    "Software Engineer", "Data Scientist", "DevOps Engineer",
    "Frontend Developer", "Backend Developer", "Full Stack Developer",
    "Data Engineer", "Machine Learning Engineer", "QA Engineer"
  )

  private val companies = Seq(
    "Google", "Amazon", "Microsoft", "Apple", "Facebook",
    "Netflix", "Tesla", "IBM", "Oracle", "Yandex"
  )

  private val skills = Seq(
    "Scala", "Java", "Python", "SQL", "Spark",
    "Hadoop", "Kafka", "Docker", "Kubernetes", "AWS"
  )

  private val locations = Seq(
    "Moscow", "Saint Petersburg", "New York",
    "London", "Berlin", "Remote"
  )

  private val experienceLevels = Seq("Junior", "Middle", "Senior", "Lead")

  private val sources = Seq("hh.ru", "linkedin.com", "glassdoor.com", "career.habr.com")

  def generateVacancies(count: Int): Seq[Vacancy] = {
    (1 to count).map { id =>
      val title = jobTitles(random.nextInt(jobTitles.length))
      val company = companies(random.nextInt(companies.length))
      val salary = if (random.nextBoolean()) Some((30000 + random.nextInt(200000)).toDouble) else None
      val salaryCurrency = if (salary.isDefined) Some("USD") else None
      val numSkills = 3 + random.nextInt(5)
      val vacancySkills = random.shuffle(skills).take(numSkills)
      val experience = experienceLevels(random.nextInt(experienceLevels.length))
      val location = locations(random.nextInt(locations.length))
      val remote = location == "Remote" || random.nextBoolean()
      val daysAgo = random.nextInt(60)
      val postedDate = Date.valueOf(LocalDate.now().minusDays(daysAgo))
      val source = sources(random.nextInt(sources.length))

      Vacancy(
        id = s"vacancy_$id",
        title = title,
        company = company,
        salary = salary,
        salaryCurrency = salaryCurrency,
        skills = vacancySkills,
        experienceLevel = experience,
        location = location,
        remote = remote,
        postedDate = postedDate,
        source = source,
        description = s"$title position at $company requiring skills in ${vacancySkills.mkString(", ")}"
      )
    }
  }
}