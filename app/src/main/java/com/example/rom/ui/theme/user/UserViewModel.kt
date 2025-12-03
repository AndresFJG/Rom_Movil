package com.example.rom.ui.theme.user


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rom.data.local.UserEntity
import com.example.rom.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(UserFormState())
    val formState: StateFlow<UserFormState> = _formState.asStateFlow()

    val users: StateFlow<List<UserEntity>> = userRepository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onNameChange(newName: String) {
        _formState.update { it.copy(name = newName, errorMessage = null, successMessage = null) }
    }

    fun onAgeChange(newAge: String) {
        _formState.update { it.copy(age = newAge, errorMessage = null, successMessage = null) }
    }

    fun onEmailChange(newEmail: String) {
        _formState.update { it.copy(email = newEmail, errorMessage = null, successMessage = null) }
    }

    fun saveUser() {
        val current = _formState.value
        if (current.name.isBlank() || current.age.isBlank() || current.email.isBlank()) {
            _formState.update { it.copy(errorMessage = "Todos los campos son obligatorios") }
            return
        }

        val ageInt = current.age.toIntOrNull()
        if (ageInt == null || ageInt <= 0) {
            _formState.update { it.copy(errorMessage = "Edad inválida") }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true) }
            try {
                userRepository.insertUser(UserEntity(name = current.name, age = ageInt, email = current.email))
                _formState.value = UserFormState(successMessage = "Usuario guardado")
            } catch (e: Exception) {
                _formState.update { it.copy(errorMessage = e.message, isSaving = false) }
            }
        }
    }
}
