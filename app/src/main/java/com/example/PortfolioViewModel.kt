package com.example

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PortfolioPage(val title: String, val navLabel: String) {
  HOME("Home", "Home"),
  BIODATA("Bio-Data", "Bio-Data"),
  RESUME("Resume", "Resume"),
  EDUCATION("Education", "Education"),
  SKILLS("Skills", "Skills"),
  PROJECTS("Projects", "Projects"),
  ACHIEVEMENTS("Achievements", "Achievements"),
  PERSONAL("Personal Details", "Personal"),
  CONTACT("Contact", "Contact"),
}

data class PortfolioProfile(
  val fullName: String = "Darshan Rajiv Hulihalli",
  val college: String = "Rajeev Institute of Technology",
  val branch: String = "Computer Science and Engineering",
  val semester: String = "5th Semester",
  val usn: String = "4RA24CS023",
  val cgpa: String = "8.2",
  val fathersName: String = "Rajivraddi",
  val mothersName: String = "Savita",
  val gender: String = "",
  val bloodGroup: String = "O+",
  val maritalStatus: String = "Unmarried",
  val religionOrCategory: String = "",
  val email: String = "darshanhulihalli@gmail.com",
  val phone: String = "8217855768",
  val address: String = "Antaravalli, Ranebennur, Haveri – 581110",
  val dob: String = "17 July 2006",
  val nationality: String = "Indian",
  val languages: String = "Kannada, Hindi, English",
  val hobbies: String = "Football, Cricket",
  val interests: String = "Space Exploration",
  val avatarBitmap: ImageBitmap? = null,
) {
  fun displayName() = fullName.ifBlank { "Darshan Rajiv Hulihalli" }
  fun displayCollege() = college.ifBlank { "Rajeev Institute of Technology" }
  fun displayBranch() = branch.ifBlank { "Computer Science and Engineering" }
  fun displaySemester() = semester.ifBlank { "5th Semester" }
  fun displayUsn() = usn.ifBlank { "[Add USN]" }
  fun displayCgpa() = cgpa.ifBlank { "8.2" }
  fun displayFathersName() = fathersName.ifBlank { "[Add Father's Name]" }
  fun displayMothersName() = mothersName.ifBlank { "[Add Mother's Name]" }
  fun displayGender() = gender.ifBlank { "[Optional]" }
  fun displayBloodGroup() = bloodGroup.ifBlank { "[Add Blood Group]" }
  fun displayMaritalStatus() = maritalStatus.ifBlank { "[Add Marital Status]" }
  fun displayReligionOrCategory() = religionOrCategory.ifBlank { "[Optional]" }
  fun displayEmail() = email.ifBlank { "[Add Email Address]" }
  fun displayPhone() = phone.ifBlank { "[Add Phone Number]" }
  fun displayAddress() = address.ifBlank { "[Add Permanent Address, City, State, PIN]" }
  fun displayDob() = dob.ifBlank { "[Add Date of Birth]" }
  fun displayNationality() = nationality.ifBlank { "[Add Nationality]" }
  fun displayLanguages() = languages.ifBlank { "[Add Languages Known]" }
  fun displayHobbies() = hobbies.ifBlank { "[Add Your Hobbies]" }
  fun displayInterests() = interests.ifBlank { "[Add Your Interests]" }
}

data class PortfolioUiState(
  val profile: PortfolioProfile = PortfolioProfile(),
  val currentPage: PortfolioPage = PortfolioPage.HOME,
  val backStack: List<PortfolioPage> = emptyList(),
  val isPersonalizeOpen: Boolean = false,
  val isDarkTheme: Boolean = true,
) {
  val canGoBack: Boolean get() = backStack.isNotEmpty() || currentPage != PortfolioPage.HOME
}

class PortfolioViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(PortfolioUiState())
  val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

  fun navigateTo(page: PortfolioPage) {
    _uiState.update { state ->
      if (state.currentPage == page) state
      else state.copy(
        currentPage = page,
        backStack = state.backStack + state.currentPage,
      )
    }
  }

  fun navigateBack() {
    _uiState.update { state ->
      if (state.backStack.isNotEmpty()) {
        val prev = state.backStack.last()
        state.copy(currentPage = prev, backStack = state.backStack.dropLast(1))
      } else {
        state.copy(currentPage = PortfolioPage.HOME)
      }
    }
  }

  fun toggleTheme() {
    _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
  }

  fun setPersonalizeOpen(open: Boolean) {
    _uiState.update { it.copy(isPersonalizeOpen = open) }
  }

  fun updateProfile(profile: PortfolioProfile) {
    _uiState.update { it.copy(profile = profile) }
  }

  fun updateAvatar(bitmap: ImageBitmap) {
    _uiState.update {
      it.copy(profile = it.profile.copy(avatarBitmap = bitmap))
    }
  }

  fun resetProfile() {
    _uiState.update { it.copy(profile = PortfolioProfile()) }
  }
}
