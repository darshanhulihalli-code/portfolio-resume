package com.example

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      content()
    }
  }
}

@Composable
fun PageHeader(
  kicker: String,
  title: String,
  subtitle: String,
  onBackHome: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(
          Brush.linearGradient(
            listOf(Color(0xC80B142C), Color(0xBC0F223D), Color(0xB81D1A3E))
          )
        )
        .border(1.dp, Color(0x3393C5FD), RoundedCornerShape(20.dp))
        .padding(22.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(kicker.uppercase(), style = MaterialTheme.typography.labelLarge, color = Color(0xFF93C5FD))
      Text(title, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFF8FAFC), fontWeight = FontWeight.Bold)
      Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
      Spacer(Modifier.height(4.dp))
      OutlinedButton(
        onClick = onBackHome,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, Color(0x66BFDBFE)),
        modifier = Modifier.testTag("back_to_home_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFFF8FAFC))
        Spacer(Modifier.width(6.dp))
        Text("Back to Home", color = Color(0xFFF8FAFC))
      }
    }
  }
}

@Composable
fun ProfileAvatar(
  profile: PortfolioProfile,
  sizeDp: Int = 148,
  showOrbits: Boolean = false,
) {
  val frameShape = CircleShape
  val infiniteTransition = rememberInfiniteTransition(label = "haloPulse")
  val haloAlpha by infiniteTransition.animateFloat(
    initialValue = 0.65f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Reverse),
    label = "haloAlpha",
  )

  val outerPad = if (showOrbits) 14 else 6
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size((sizeDp + outerPad).dp),
  ) {
    if (showOrbits) {
      Canvas(modifier = Modifier.size((sizeDp + outerPad).dp)) {
        drawCircle(
          brush = Brush.sweepGradient(
            listOf(
              Color(0xFF3B82F6).copy(alpha = haloAlpha),
              Color(0xFF2DD4BF).copy(alpha = haloAlpha),
              Color(0xFFA78BFA).copy(alpha = haloAlpha),
              Color(0xFF3B82F6).copy(alpha = haloAlpha),
            )
          ),
          radius = size.minDimension / 2f - 2f,
          style = Stroke(width = 6f),
        )
      }
    } else {
      Box(
        modifier =
          Modifier
            .size((sizeDp + 6).dp)
            .clip(frameShape)
            .background(
              Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2DD4BF), Color(0xFFA78BFA)))
            )
      )
    }

    val bitmap = profile.avatarBitmap
    if (bitmap != null) {
      Image(
        bitmap = bitmap,
        contentDescription = "Profile photo of ${profile.displayName()}",
        modifier =
          Modifier
            .size(sizeDp.dp)
            .clip(frameShape)
            .border(3.dp, MaterialTheme.colorScheme.background, frameShape),
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
      )
    } else {
      Image(
        painter = painterResource(id = R.drawable.img_darshan_photo),
        contentDescription = "Profile photo of ${profile.displayName()}",
        modifier =
          Modifier
            .size(sizeDp.dp)
            .clip(frameShape)
            .border(3.dp, MaterialTheme.colorScheme.background, frameShape),
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  profile: PortfolioProfile,
  onNavigate: (PortfolioPage) -> Unit,
  onPrintResume: () -> Unit,
  onDownloadZip: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Simple, Open Minimalist Hero letting the 3D Flowing Aurora Wave shine through
    Column(
      modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 18.dp, start = 8.dp, end = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ProfileAvatar(profile = profile, sizeDp = 132, showOrbits = true)

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
      ) {
        Text(
          text = "Hello, Welcome to my Portfolio",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
        )
      }

      Text(
        text = profile.displayName(),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )

      Text(
        text = "${profile.displaySemester()} CSE • ${profile.displayCollege()}",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )

      Text(
        text = "I build clean web apps, explore AI & cybersecurity, and follow space exploration.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )

      Spacer(Modifier.height(2.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = { onNavigate(PortfolioPage.PROJECTS) },
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.testTag("explore_projects_hero_button"),
        ) {
          Text("Explore Projects")
          Spacer(Modifier.width(6.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
        OutlinedButton(
          onClick = { onNavigate(PortfolioPage.BIODATA) },
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.28f)),
          modifier = Modifier.testTag("view_biodata_hero_button"),
        ) {
          Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
          Spacer(Modifier.width(6.dp))
          Text("View Bio-Data", color = MaterialTheme.colorScheme.onBackground)
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        TextButton(
          onClick = onDownloadZip,
          modifier = Modifier.testTag("download_zip_hero_button"),
        ) {
          Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Download ZIP")
        }
        TextButton(
          onClick = onPrintResume,
          modifier = Modifier.testTag("download_resume_button"),
        ) {
          Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Resume PDF")
        }
      }
    }

    // Minimal Frosted Stat Row
    val stats = listOf(
      "8.2" to "CGPA",
      "92.6%" to "PUC",
      "93.96%" to "SSLC",
      "8" to "Projects",
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      stats.forEach { (value, label) ->
        Card(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.58f),
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = value,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    Text(
      "Explore Sections",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
      fontWeight = FontWeight.SemiBold,
    )

    val quickCards = listOf(
      Triple(PortfolioPage.BIODATA, "Formal A4 Bio-Data & Declaration", Icons.Default.Badge),
      Triple(PortfolioPage.RESUME, "Structured CV & 8 Projects PDF", Icons.Default.Description),
      Triple(PortfolioPage.EDUCATION, "College, PU & School Timeline", Icons.Default.School),
      Triple(PortfolioPage.SKILLS, "Technical & Soft Skills", Icons.Default.Code),
      Triple(PortfolioPage.PROJECTS, "8 Filterable CSE Projects", Icons.Default.FolderSpecial),
      Triple(PortfolioPage.ACHIEVEMENTS, "Academic & Sports Milestones", Icons.Default.EmojiEvents),
      Triple(PortfolioPage.PERSONAL, "Football, Cricket & Space Exploration", Icons.Default.Person),
      Triple(PortfolioPage.CONTACT, "Direct Info & Validated Form", Icons.Default.ContactMail),
    )

    quickCards.forEach { (page, subtitle, icon) ->
      GlassCard(onClick = { onNavigate(page) }) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier =
                Modifier
                  .size(42.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column {
              Text(page.title, style = MaterialTheme.typography.titleMedium)
              Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open ${page.title}", tint = MaterialTheme.colorScheme.primary)
        }
      }
    }
  }
}

@Composable
private fun HeroPill(label: String) {
  Surface(shape = RoundedCornerShape(8.dp), color = Color(0x24FFFFFF)) {
    Text(
      text = label,
      color = Color.White,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun ResumeScreen(
  profile: PortfolioProfile,
  onPrintResume: () -> Unit,
  onOpenBioData: () -> Unit,
  onBackHome: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Curriculum Vitae", "Resume", "Print-ready A4 resume with Print and Download as PDF support.", onBackHome)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      Button(onClick = onPrintResume, modifier = Modifier.weight(1f).testTag("print_resume_button")) {
        Icon(Icons.Default.Print, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Print PDF")
      }
      OutlinedButton(onClick = onOpenBioData, modifier = Modifier.weight(1f).testTag("resume_open_biodata_button")) {
        Icon(Icons.Default.Badge, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Bio-Data")
      }
    }

    GlassCard {
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatar(profile = profile, sizeDp = 76)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(profile.displayName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("${profile.displayBranch()} • ${profile.displaySemester()}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
          Text("${profile.displayCollege()} • USN: ${profile.displayUsn()}", style = MaterialTheme.typography.bodySmall)
          Text("Email: ${profile.displayEmail()}", style = MaterialTheme.typography.bodySmall)
          Text("Phone: ${profile.displayPhone()}", style = MaterialTheme.typography.bodySmall)
        }
      }
    }

    GlassCard {
      Text("Career Objective", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      Text(
        "Dedicated 5th-semester Computer Science and Engineering student at Rajeev Institute of Technology seeking opportunities to apply programming, web technology, SQL, and problem-solving skills.",
        style = MaterialTheme.typography.bodyLarge,
      )
    }

    GlassCard {
      Text("Programming & Technical Skills", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      Text("• Programming: C Programming, Python, SQL, JavaScript\n• Web & Tools: HTML, CSS, jQuery, MS Excel\n• Strengths: Communication, Problem Solving, Teamwork", style = MaterialTheme.typography.bodyLarge)
    }

    GlassCard {
      Text("Academic Highlights & 8 Projects", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      Text("• AI Software Bug Explainer and Fix Verification System\n• Hybrid Cryptography using AES and RSA\n• 3D Student Portfolio & Bio-Data Website (9 Pages)\n• Online Registration System\n• Smart Library Management System\n• Solar System & Space Mission Explorer\n• Student Expense & Budget Analytics Dashboard\n• Attendance & CGPA Calculator Suite\n• Scores: SSLC 93.96% (2022) • PUC 92.6% (2024) • 8.2 CGPA", style = MaterialTheme.typography.bodyLarge)
    }
  }
}

@Composable
fun EducationScreen(profile: PortfolioProfile, onBackHome: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Academic Background", "Education Details", "Timeline of college, pre-university, and school education.", onBackHome)
    val items = listOf(
      Triple("College • ${profile.displaySemester()} (${profile.displayCgpa()} CGPA)", "B.E. in ${profile.displayBranch()}", "${profile.displayCollege()} — USN: ${profile.displayUsn()}"),
      Triple("Pre-University (PUC) • 2024 • 92.6%", "Class XII / Senior Secondary", "Ananth PU College, Arsikere — Completed in 2024 with 92.6%."),
      Triple("School (SSLC) • 2022 • 93.96%", "Class X / Secondary School", "Govt. High School, Ranebennur — Completed in 2022 with 93.96%."),
    )
    items.forEach { (badge, title, desc) ->
      GlassCard {
        Text(badge, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(desc, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsScreen(onBackHome: () -> Unit) {
  val categories = listOf("All", "Programming", "Web", "Tools", "Soft Skills")
  var selected by remember { mutableStateOf("All") }

  val groups = listOf(
    "Programming" to listOf("C Programming" to 0.80f, "Python" to 0.78f, "SQL" to 0.75f),
    "Web" to listOf("HTML" to 0.88f, "CSS" to 0.82f, "JavaScript" to 0.74f, "jQuery" to 0.72f),
    "Tools" to listOf("MS Excel" to 0.76f),
    "Soft Skills" to listOf("Communication" to 0.82f, "Problem Solving" to 0.84f, "Teamwork" to 0.86f),
  )

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Technical & Soft Skills", "Skills", "Progress bars are editable placeholders representing core study areas.", onBackHome)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      categories.forEach { cat ->
        FilterChip(selected = selected == cat, onClick = { selected = cat }, label = { Text(cat) })
      }
    }
    groups
      .filter { selected == "All" || it.first == selected }
      .forEach { (group, skills) ->
        GlassCard {
          Text(group, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
          Spacer(Modifier.height(10.dp))
          skills.forEach { (name, level) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text("Editable", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(5.dp))
            LinearProgressIndicator(
              progress = { level },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            )
            Spacer(Modifier.height(10.dp))
          }
        }
      }
  }
}

private data class ProjectItem(
  val title: String,
  val tag: String,
  val category: String,
  val summary: String,
  val tech: String,
  val features: List<String>,
  val openHomeLink: Boolean = false,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectsScreen(onNavigate: (PortfolioPage) -> Unit, onBackHome: () -> Unit) {
  val projects = remember {
    listOf(
      ProjectItem(
        "AI Software Bug Explainer and Fix Verification System",
        "AI & Developer Tools",
        "AI & Security",
        "Helps developers diagnose software defects with clear bug explanations and structured fix verification.",
        "Python • HTML • CSS • JavaScript",
        listOf("Plain-language error explanation", "Guided bug-fix suggestions", "Fix verification workflow"),
      ),
      ProjectItem(
        "Hybrid Cryptography using AES and RSA",
        "Cybersecurity",
        "AI & Security",
        "Combines fast AES symmetric encryption for data confidentiality with RSA asymmetric encryption for secure key exchange.",
        "AES • RSA • Python • Security Concepts",
        listOf("AES payload encryption", "RSA session key protection", "End-to-end encrypt/decrypt flow"),
      ),
      ProjectItem(
        "3D Student Portfolio & Bio-Data Website",
        "Live Project • Web",
        "Web Apps",
        "Complete 9-page responsive 3D Student Portfolio & Bio-Data site built strictly with HTML5, CSS3, Canvas 3D, JavaScript, and jQuery.",
        "HTML5 • CSS3 • JavaScript • jQuery",
        listOf("9 separate HTML pages incl. Bio-Data", "Interactive 3D starfield background", "A4 PDF resume & validated form"),
        openHomeLink = true,
      ),
      ProjectItem(
        "Online Registration System",
        "Web Form System",
        "Web Apps",
        "Structured registration interface with clean input fields, client-side validation, and confirmation alerts.",
        "HTML5 • CSS3 • JavaScript • SQL",
        listOf("Multi-field registration form", "Client-side validation rules", "Instant confirmation feedback"),
      ),
      ProjectItem(
        "Smart Library Management System",
        "Database & Web",
        "Database & Tools",
        "Database-backed library catalog for tracking books, student issue/return records, and due dates.",
        "Python • SQL • HTML5 • CSS3 • JavaScript",
        listOf("SQL book & student schema", "Fast search & category filter", "Issue, return & overdue tracking"),
      ),
      ProjectItem(
        "Solar System & Space Mission Explorer",
        "Passion Project • Space",
        "Web Apps",
        "Interactive web explorer celebrating space exploration with animated orbits, planet facts, and key mission highlights.",
        "HTML5 • CSS3 • Canvas API • JavaScript",
        listOf("Planetary comparison cards", "ISRO & global mission timeline", "Smooth Canvas orbital animation"),
      ),
      ProjectItem(
        "Student Expense & Budget Analytics Dashboard",
        "Data & Productivity",
        "Database & Tools",
        "Lightweight expense tracker that organizes monthly student spending into categories with Excel-friendly summaries.",
        "MS Excel • SQL • Python • JavaScript",
        listOf("Category spending breakdown", "Monthly budget limit alerts", "CSV / MS Excel export support"),
      ),
      ProjectItem(
        "Attendance & CGPA Calculator Suite",
        "Academic Utility",
        "Web Apps",
        "Offline mobile-friendly utility to calculate semester SGPA/CGPA and check the 75% attendance target.",
        "C • JavaScript • jQuery • HTML/CSS",
        listOf("Credit-weighted SGPA/CGPA math", "75% attendance recovery estimator", "Zero-login browser utility"),
      ),
    )
  }

  val categories = listOf("All (8)", "AI & Security", "Web Apps", "Database & Tools")
  var filter by remember { mutableStateOf("All (8)") }
  var selected by remember { mutableStateOf<ProjectItem?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Academic & Personal Showcase", "8 Featured Projects", "Filter projects spanning AI, security, space exploration, databases, and web tech.", onBackHome)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      categories.forEach { cat ->
        FilterChip(selected = filter == cat, onClick = { filter = cat }, label = { Text(cat) })
      }
    }
    projects
      .filter { filter == "All (8)" || it.category == filter }
      .forEach { proj ->
        GlassCard(onClick = { selected = proj }) {
          Text(proj.tag, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
          Text(proj.title, style = MaterialTheme.typography.titleMedium)
          Spacer(Modifier.height(4.dp))
          Text(proj.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(Modifier.height(8.dp))
          Text(proj.tech, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (proj.openHomeLink) {
              Button(onClick = { onNavigate(PortfolioPage.HOME) }) {
                Text("View Project")
              }
            }
            OutlinedButton(onClick = { selected = proj }) {
              Text("View Details")
            }
          }
        }
      }
  }

  selected?.let { proj ->
    AlertDialog(
      onDismissRequest = { selected = null },
      title = { Text(proj.title) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(proj.summary)
          Text("Key Features:", fontWeight = FontWeight.SemiBold)
          proj.features.forEach { Text("• $it") }
          Text("Technologies: ${proj.tech}", color = MaterialTheme.colorScheme.primary)
        }
      },
      confirmButton = {
        TextButton(onClick = { selected = null }) { Text("Close") }
      },
    )
  }
}

@Composable
fun AchievementsScreen(onBackHome: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Highlights & Milestones", "Achievements & Milestones", "Academic scores, 8 CSE projects, core stack self-learning, and sports balance.", onBackHome)
    val items = listOf(
      "SSLC Distinction (2022)" to "Scored 93.96% in Class X at Govt. High School, Ranebennur.",
      "Pre-University (2024)" to "Scored 92.6% in Class XII (PUC) at Ananth PU College, Arsikere.",
      "B.E. CSE (5th Semester)" to "Maintaining 8.2 CGPA at Rajeev Institute of Technology (USN: 4RA24CS023).",
      "8 Academic Projects" to "Built AI Bug Explainer, AES+RSA Hybrid Crypto, 3D 9-page Portfolio, Space Explorer, Library SQL, Budget Dashboard & more.",
      "Core Stack & Security" to "Hands-on coursework in C, Python, SQL, HTML5, CSS3, JavaScript, jQuery, MS Excel & hybrid encryption.",
      "Sports & Space Passion" to "Balances engineering with Football & Cricket teamwork and curiosity in Space Exploration.",
      "Optional Slot" to "[Add Official Certificate / Hackathon Win] Replace whenever you earn verified external certificates.",
    )
    items.forEach { (title, desc) ->
      GlassCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(desc, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }
  }
}

@Composable
fun PersonalDetailsScreen(
  profile: PortfolioProfile,
  onOpenBioData: () -> Unit,
  onBackHome: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Personal Profile", "Personal Details", "Verified personal, family, and interest details.", onBackHome)
    Button(
      onClick = onOpenBioData,
      modifier = Modifier.fillMaxWidth().testTag("personal_open_biodata_button"),
    ) {
      Icon(Icons.Default.Badge, contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text("Open Full Formal Bio-Data")
    }
    GlassCard {
      val rows = listOf(
        "Student Name" to profile.displayName(),
        "Father's Name" to profile.displayFathersName(),
        "Mother's Name" to profile.displayMothersName(),
        "USN" to profile.displayUsn(),
        "Date of Birth" to profile.displayDob(),
        "Blood Group" to profile.displayBloodGroup(),
        "Nationality" to profile.displayNationality(),
        "Marital Status" to profile.displayMaritalStatus(),
        "Languages Known" to profile.displayLanguages(),
        "Hobbies" to profile.displayHobbies(),
        "Interest" to profile.displayInterests(),
        "Address" to profile.displayAddress(),
      )
      rows.forEachIndexed { idx, (label, value) ->
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
          Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.6f))
        }
        if (idx < rows.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
      }
    }
  }
}

@Composable
fun ContactScreen(profile: PortfolioProfile, onBackHome: () -> Unit) {
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var subject by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    PageHeader("Get In Touch", "Contact Information", "Direct details and client-side validated form (demo only).", onBackHome)

    GlassCard {
      Text("Contact & College Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      Text("Email: ${profile.displayEmail()}")
      Text("Phone: ${profile.displayPhone()}")
      Text("USN: ${profile.displayUsn()}")
      Text("College: ${profile.displayCollege()}")
      Text("${profile.displayBranch()} • ${profile.displaySemester()} (${profile.displayCgpa()} CGPA)")
      Text("Address: ${profile.displayAddress()}")
    }

    GlassCard {
      Text("Send a Message (Demo Validation)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(10.dp))
      OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth().testTag("contact_name_input"), singleLine = true)
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth().testTag("contact_email_input"), singleLine = true)
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth().testTag("contact_subject_input"), singleLine = true)
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth().testTag("contact_message_input"), minLines = 3)
      Spacer(Modifier.height(12.dp))
      Button(
        onClick = {
          val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
          if (name.trim().length < 2 || !emailValid || subject.trim().length < 3 || message.trim().length < 10) {
            isError = true
            feedback = "Please enter a valid name, email, subject (3+ chars), and message (10+ chars)."
          } else {
            isError = false
            feedback = "Validation Successful! Thank you, ${name.trim()}. (Demo only — no backend email server is connected.)"
            name = ""
            email = ""
            subject = ""
            message = ""
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("contact_submit_button"),
      ) {
        Text("Validate & Submit Message")
      }
      feedback?.let { msg ->
        Spacer(Modifier.height(10.dp))
        Text(
          text = msg,
          style = MaterialTheme.typography.bodyMedium,
          color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
