package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BioDataScreen(
  profile: PortfolioProfile,
  onPrintBioData: () -> Unit,
  onEditDetails: () -> Unit,
  onBackHome: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader(
      kicker = "Formal Profile Sheet",
      title = "Student Bio-Data",
      subtitle = "Structured A4 Bio-Data with photo, editable particulars, declaration, and PDF printing.",
      onBackHome = onBackHome,
    )

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Button(
        onClick = onPrintBioData,
        modifier = Modifier.testTag("print_biodata_button"),
      ) {
        Icon(Icons.Default.Print, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Print Bio-Data")
      }
      OutlinedButton(
        onClick = onPrintBioData,
        modifier = Modifier.testTag("download_biodata_pdf_button"),
      ) {
        Text("Download PDF")
      }
      OutlinedButton(
        onClick = onEditDetails,
        modifier = Modifier.testTag("edit_biodata_button"),
      ) {
        Icon(Icons.Default.Edit, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Fill Details")
      }
    }

    // Formal Bio-Data Header Card
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.linearGradient(
              listOf(Color(0xD80A1329), Color(0xCC0F2744), Color(0xC81C1B42))
            )
          )
          .border(1.dp, Color(0x4460A5FA), RoundedCornerShape(18.dp))
          .padding(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(end = 12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color(0x2C2DD4BF),
            border = BorderStroke(1.dp, Color(0x772DD4BF)),
          ) {
            Text(
              text = "BIO-DATA",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFF99F6E4),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
            )
          }
          Spacer(Modifier.height(2.dp))
          Text(
            text = profile.displayName(),
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFFF8FAFC),
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${profile.displayBranch()} • ${profile.displaySemester()}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF93C5FD),
          )
          Text(
            text = profile.displayCollege(),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
          )
        }
        ProfileAvatar(profile = profile, sizeDp = 84)
      }
    }

    // Personal Particulars Table
    val personalRows = buildList {
      add("Full Name" to profile.displayName())
      add("Father's Name" to profile.displayFathersName())
      add("Mother's Name" to profile.displayMothersName())
      add("Date of Birth" to profile.displayDob())
      if (profile.gender.isNotBlank()) add("Gender" to profile.gender)
      add("Blood Group" to profile.displayBloodGroup())
      add("Nationality" to profile.displayNationality())
      add("Marital Status" to profile.displayMaritalStatus())
      add("Languages Known" to profile.displayLanguages())
      if (profile.religionOrCategory.isNotBlank()) add("Religion / Category" to profile.religionOrCategory)
    }
    BioDataSectionCard(
      title = "Personal Particulars",
      rows = personalRows,
    )

    // Academic & Contact Details Table
    BioDataSectionCard(
      title = "Academic & Contact Details",
      rows = listOf(
        "College" to profile.displayCollege(),
        "Department" to profile.displayBranch(),
        "Semester & CGPA" to "${profile.displaySemester()} (${profile.displayCgpa()} CGPA)",
        "USN" to profile.displayUsn(),
        "PUC (2024)" to "Ananth PU College, Arsikere • 92.6%",
        "SSLC (2022)" to "Govt. High School, Ranebennur • 93.96%",
        "Email Address" to profile.displayEmail(),
        "Mobile Number" to profile.displayPhone(),
        "Permanent Address" to profile.displayAddress(),
        "Technical Skills" to "C, Python, SQL, HTML, CSS, JavaScript, jQuery, MS Excel",
        "Hobbies" to profile.displayHobbies(),
        "Interest" to profile.displayInterests(),
        "Strengths" to "Communication, Problem Solving, Teamwork",
      ),
    )

    // Declaration & Signature Block
    GlassCard {
      Text(
        text = "Declaration",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "I hereby declare that the information furnished above is true, complete, and correct to the best of my knowledge and belief.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontStyle = FontStyle.Italic,
      )
      Spacer(Modifier.height(18.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Place: Ranebennur, Haveri", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text("Date: [Add Date]", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text("____________________", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            text = profile.displayName(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
          )
        }
      }
    }
  }
}

@Composable
private fun BioDataSectionCard(
  title: String,
  rows: List<Pair<String, String>>,
) {
  GlassCard {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    rows.forEachIndexed { idx, (label, value) ->
      val isPlaceholder = value.startsWith("[") && value.endsWith("]")
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              if (idx % 2 == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
              else Color.Transparent,
              RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.weight(0.42f),
        )
        Text(
          text = value,
          style = MaterialTheme.typography.bodyMedium,
          color = if (isPlaceholder) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface,
          fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.SemiBold,
          fontStyle = if (isPlaceholder) FontStyle.Italic else FontStyle.Normal,
          textAlign = TextAlign.End,
          modifier = Modifier.weight(0.58f),
        )
      }
      if (idx < rows.lastIndex) {
        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
      }
    }
  }
}
