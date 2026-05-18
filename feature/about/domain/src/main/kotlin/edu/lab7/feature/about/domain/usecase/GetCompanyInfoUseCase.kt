package edu.lab7.feature.about.domain.usecase

import edu.lab7.feature.about.domain.model.CompanyInfo
import edu.lab7.feature.about.domain.repository.AboutRepository

class GetCompanyInfoUseCase(private val repository: AboutRepository) {
    operator fun invoke(): CompanyInfo = repository.getCompanyInfo()
}
