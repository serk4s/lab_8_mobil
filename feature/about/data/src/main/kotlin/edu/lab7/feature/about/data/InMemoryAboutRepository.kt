package edu.lab7.feature.about.data

import edu.lab7.feature.about.domain.model.CompanyInfo
import edu.lab7.feature.about.domain.model.Office
import edu.lab7.feature.about.domain.repository.AboutRepository

class InMemoryAboutRepository : AboutRepository {
    override fun getCompanyInfo(): CompanyInfo = CompanyInfo(
        name = "TaskFlow Studio",
        description = "A small fictional team that builds task-planning tools for student projects.",
        office = Office(
            title = "TaskFlow Studio Office",
            address = "Moscow, Tverskaya Street, 7",
            latitude = 55.759864,
            longitude = 37.610537,
        ),
    )
}
