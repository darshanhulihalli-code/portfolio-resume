package com.example

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizeSheet(
  initialProfile: PortfolioProfile,
  onPickPhoto: () -> Unit,
  onSave: (PortfolioProfile) -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var fullName by remember(initialProfile) { mutableStateOf(initialProfile.fullName) }
  var college by remember(initialProfile) { mutableStateOf(initialProfile.college) }
  var branch by remember(initialProfile) { mutableStateOf(initialProfile.branch) }
  var semester by remember(initialProfile) { mutableStateOf(initialProfile.semester) }
  var usn by remember(initialProfile) { mutableStateOf(initialProfile.usn) }
  var fathersName by remember(initialProfile) { mutableStateOf(initialProfile.fathersName) }
  var mothersName by remember(initialProfile) { mutableStateOf(initialProfile.mothersName) }
  var gender by remember(initialProfile) { mutableStateOf(initialProfile.gender) }
  var bloodGroup by remember(initialProfile) { mutableStateOf(initialProfile.bloodGroup) }
  var maritalStatus by remember(initialProfile) { mutableStateOf(initialProfile.maritalStatus) }
  var religionOrCategory by remember(initialProfile) { mutableStateOf(initialProfile.religionOrCategory) }
  var email by remember(initialProfile) { mutableStateOf(initialProfile.email) }
  var phone by remember(initialProfile) { mutableStateOf(initialProfile.phone) }
  var address by remember(initialProfile) { mutableStateOf(initialProfile.address) }
  var dob by remember(initialProfile) { mutableStateOf(initialProfile.dob) }
  var nationality by remember(initialProfile) { mutableStateOf(initialProfile.nationality) }
  var languages by remember(initialProfile) { mutableStateOf(initialProfile.languages) }
  var hobbies by remember(initialProfile) { mutableStateOf(initialProfile.hobbies) }
  var interests by remember(initialProfile) { mutableStateOf(initialProfile.interests) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Edit Student Details",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Fill in optional placeholders or pick your profile photo for the preview.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedButton(
        onClick = onPickPhoto,
        modifier = Modifier.fillMaxWidth().testTag("pick_photo_button"),
      ) {
        Icon(Icons.Default.PhotoCamera, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
          if (initialProfile.avatarBitmap != null) "Photo Selected — Change Photo"
          else "Choose Profile Photo"
        )
      }

      OutlinedTextField(
        value = fullName,
        onValueChange = { fullName = it },
        label = { Text("Student Name") },
        modifier = Modifier.fillMaxWidth().testTag("input_full_name"),
        singleLine = true,
      )
      OutlinedTextField(
        value = college,
        onValueChange = { college = it },
        label = { Text("College") },
        modifier = Modifier.fillMaxWidth().testTag("input_college"),
        singleLine = true,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = branch,
          onValueChange = { branch = it },
          label = { Text("Department") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        OutlinedTextField(
          value = semester,
          onValueChange = { semester = it },
          label = { Text("Semester") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
      OutlinedTextField(
        value = usn,
        onValueChange = { usn = it },
        label = { Text("USN (University Seat Number)") },
        modifier = Modifier.fillMaxWidth().testTag("input_usn"),
        singleLine = true,
      )
      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address (Optional)") },
        modifier = Modifier.fillMaxWidth().testTag("input_email"),
        singleLine = true,
      )
      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone Number (Optional)") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )
      OutlinedTextField(
        value = address,
        onValueChange = { address = it },
        label = { Text("Permanent Address (City, State, PIN)") },
        modifier = Modifier.fillMaxWidth().testTag("input_address"),
        minLines = 2,
      )

      Text(
        text = "Bio-Data Particulars",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = fathersName,
          onValueChange = { fathersName = it },
          label = { Text("Father's Name") },
          modifier = Modifier.weight(1f).testTag("input_fathers_name"),
          singleLine = true,
        )
        OutlinedTextField(
          value = mothersName,
          onValueChange = { mothersName = it },
          label = { Text("Mother's Name") },
          modifier = Modifier.weight(1f).testTag("input_mothers_name"),
          singleLine = true,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = dob,
          onValueChange = { dob = it },
          label = { Text("Date of Birth") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        OutlinedTextField(
          value = gender,
          onValueChange = { gender = it },
          label = { Text("Gender") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = bloodGroup,
          onValueChange = { bloodGroup = it },
          label = { Text("Blood Group") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        OutlinedTextField(
          value = maritalStatus,
          onValueChange = { maritalStatus = it },
          label = { Text("Marital Status") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = nationality,
          onValueChange = { nationality = it },
          label = { Text("Nationality") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        OutlinedTextField(
          value = religionOrCategory,
          onValueChange = { religionOrCategory = it },
          label = { Text("Religion / Category") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
      OutlinedTextField(
        value = languages,
        onValueChange = { languages = it },
        label = { Text("Languages Known") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )
      OutlinedTextField(
        value = hobbies,
        onValueChange = { hobbies = it },
        label = { Text("Hobbies") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )
      OutlinedTextField(
        value = interests,
        onValueChange = { interests = it },
        label = { Text("Interests") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onReset,
          modifier = Modifier.weight(1f).testTag("reset_profile_button"),
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Reset")
        }
        Button(
          onClick = {
            onSave(
              initialProfile.copy(
                fullName = fullName,
                college = college,
                branch = branch,
                semester = semester,
                usn = usn,
                fathersName = fathersName,
                mothersName = mothersName,
                gender = gender,
                bloodGroup = bloodGroup,
                maritalStatus = maritalStatus,
                religionOrCategory = religionOrCategory,
                email = email,
                phone = phone,
                address = address,
                dob = dob,
                nationality = nationality,
                languages = languages,
                hobbies = hobbies,
                interests = interests,
              )
            )
          },
          modifier = Modifier.weight(1.4f).testTag("save_profile_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Apply")
        }
      }

      Spacer(Modifier.height(20.dp))
    }
  }
}
