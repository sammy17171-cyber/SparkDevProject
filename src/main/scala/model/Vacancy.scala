package model

import java.sql.Date

case class Vacancy(
                    id: String,
                    title: String,
                    company: String,
                    salary: Option[Double],
                    salaryCurrency: Option[String],
                    skills: Seq[String],
                    experienceLevel: String,
                    location: String,
                    remote: Boolean,
                    postedDate: Date,
                    source: String,
                    description: String
                  )