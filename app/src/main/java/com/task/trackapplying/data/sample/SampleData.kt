package com.task.trackapplying.data.sample

import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.JobApplication
import java.time.LocalDate

/**
 * Realistic dummy data used ONLY by previews and unit tests.
 * The running app never loads it: real data comes from the Room database.
 * All dates are offsets from "today", so deadlines always look current.
 */
object SampleData {

    fun cvVersions(today: LocalDate = LocalDate.now()) = listOf(
        CvVersion(1, "CV Software v2", "Tailored for software roles", today.minusDays(14)),
        CvVersion(2, "CV Data Analyst v1", "Highlights data projects", today.minusDays(25)),
        CvVersion(3, "General Resume", "Works for most applications", today.minusDays(40))
    )

    fun applications(today: LocalDate = LocalDate.now()): List<JobApplication> {
        // Small helper: builds one application from day offsets.
        fun app(
            id: Long, company: String, role: String, dueInDays: Long, appliedDaysAgo: Long,
            status: ApplicationStatus, cvId: Long?, notes: String = ""
        ) = JobApplication(
            id = id, company = company, role = role,
            deadline = today.plusDays(dueInDays),
            dateApplied = today.minusDays(appliedDaysAgo),
            status = status, cvVersionId = cvId, remindDaysBefore = 3, notes = notes
        )

        return listOf(
            app(1, "Acme Corp", "Software Intern", 2, 7, ApplicationStatus.APPLIED, 1, "Referred by career office"),
            app(2, "Nova Tech", "Data Analyst Intern", 9, 5, ApplicationStatus.APPLIED, 2, "Portfolio link required"),
            app(3, "Bright Labs", "QA Intern", 14, 10, ApplicationStatus.INTERVIEW, 3, "Interview with the hiring manager"),
            app(4, "Orbit Soft", "Mobile Intern", 21, 3, ApplicationStatus.APPLIED, 1),
            app(5, "Pixel Studio", "UI Developer Intern", 27, 2, ApplicationStatus.APPLIED, 1),
            app(6, "Cloudly", "Cloud Support Intern", 33, 4, ApplicationStatus.APPLIED, 3),
            app(7, "Datawise", "Analytics Intern", 18, 12, ApplicationStatus.INTERVIEW, 2, "Prepare SQL examples"),
            app(8, "Helio Apps", "Android Intern", 5, 0, ApplicationStatus.SAVED, 1),
            app(9, "Greenfield Systems", "Backend Intern", 7, 0, ApplicationStatus.SAVED, 3),
            app(10, "Kite Robotics", "Embedded Intern", 40, 0, ApplicationStatus.SAVED, 3),
            app(11, "Northwind Labs", "Web Intern", 12, 20, ApplicationStatus.OFFER, 3, "Offer expires soon"),
            app(12, "Summit Bank", "IT Intern", 25, 30, ApplicationStatus.REJECTED, null)
        )
    }
}