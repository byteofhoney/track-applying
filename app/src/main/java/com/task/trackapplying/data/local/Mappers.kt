package com.task.trackapplying.data.local

import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.model.JobApplication

fun ApplicationEntity.toModel() = JobApplication(
    id = id, company = company, role = role, deadline = deadline, dateApplied = dateApplied,
    status = status, cvVersionId = cvVersionId, remindDaysBefore = remindDaysBefore, notes = notes
)

fun JobApplication.toEntity() = ApplicationEntity(
    id = id, company = company, role = role, deadline = deadline, dateApplied = dateApplied,
    status = status, cvVersionId = cvVersionId, remindDaysBefore = remindDaysBefore, notes = notes
)

fun CvVersionEntity.toModel() = CvVersion(id = id, name = name, note = note, updatedAt = updatedAt)

fun CvVersion.toEntity() = CvVersionEntity(id = id, name = name, note = note, updatedAt = updatedAt)

fun CvVersionWithUsageRow.toModel() = CvVersionWithUsage(cv = cv.toModel(), usageCount = usageCount)