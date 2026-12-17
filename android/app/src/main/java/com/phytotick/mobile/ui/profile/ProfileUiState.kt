package com.phytotick.mobile.ui.profile

import com.phytotick.mobile.domain.model.UserProfile

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val isSavingName: Boolean = false,
    val nameError: String? = null,
    val errorMessage: String? = null,
    val nameSaved: Boolean = false,
)
