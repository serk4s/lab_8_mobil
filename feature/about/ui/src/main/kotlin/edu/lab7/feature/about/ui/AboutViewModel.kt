package edu.lab7.feature.about.ui

import androidx.lifecycle.ViewModel
import edu.lab7.feature.about.domain.model.CompanyInfo
import edu.lab7.feature.about.domain.usecase.GetCompanyInfoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AboutViewModel(
    private val getCompanyInfoUseCase: GetCompanyInfoUseCase,
) : ViewModel() {

    private val _infoState = MutableStateFlow<CompanyInfo>(getCompanyInfoUseCase())
    val infoState: StateFlow<CompanyInfo> = _infoState.asStateFlow()

    fun mapUri(): String {
        val office = infoState.value.office
        return "geo:${office.latitude},${office.longitude}?q=${office.latitude},${office.longitude}(${office.title})"
    }

    fun routeUri(): String {
        val office = infoState.value.office
        return "google.navigation:q=${office.latitude},${office.longitude}"
    }

    fun render(): String {
        val info = infoState.value
        return "Company: ${info.name}\n- version=1.0.0\n- coordinates=${info.office.latitude}, ${info.office.longitude}"
    }
}
