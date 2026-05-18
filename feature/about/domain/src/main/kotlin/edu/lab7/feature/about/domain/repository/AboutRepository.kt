package edu.lab7.feature.about.domain.repository

import edu.lab7.feature.about.domain.model.CompanyInfo

interface AboutRepository {
    fun getCompanyInfo(): CompanyInfo
}
