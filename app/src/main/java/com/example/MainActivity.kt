package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      var darkThemeState by rememberSaveable { mutableStateOf(false) }
      
      MyApplicationTheme(darkTheme = darkThemeState) {
        PortfolioApp(
          onThemeToggle = { darkThemeState = !darkThemeState },
          isDarkTheme = darkThemeState
        )
      }
    }
  }
}

// Global data structures
data class ServicePillar(
  val title: String,
  val icon: @Composable (Color) -> Unit,
  val description: String,
  val features: List<String>,
  val tools: List<String>,
  val metricLabel: String,
  val metricValue: String
)

data class ExperienceNode(
  val role: String,
  val company: String,
  val period: String,
  val details: List<String>
)

data class ShowcaseProject(
  val id: String,
  val title: String,
  val category: String,
  val beforeText: String,
  val afterText: String,
  val highlightTerms: List<String>
)

data class Testimonial(
  val clientName: String,
  val company: String,
  val comment: String,
  val rating: Int
)

data class ContactMessage(
  val name: String,
  val email: String,
  val topic: String,
  val body: String,
  val timestamp: String = "Just now"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioApp(
  onThemeToggle: () -> Unit,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier
) {
  val uriHandler = LocalUriHandler.current
  
  // Tab routing: home, services, experience, tools, contact
  var selectedTab by rememberSaveable { mutableStateOf("home") }
  val inboxMessages = remember { mutableStateListOf<ContactMessage>() }
  var messageStatusOverlay by remember { mutableStateOf<String?>(null) }
  
  // 1. Services Pillars
  val servicePillars = remember {
    listOf(
      ServicePillar(
        title = "Amazon & E-Commerce",
        icon = { color -> Icon(Icons.Default.Storefront, contentDescription = "Store", tint = color) },
        description = "Store operations management, SEO product page layouts, catalog maintenance, and metrics oversight to secure seamless sales performance.",
        features = listOf(
          "In-depth Product Research & Sourcing",
          "Thorough E-Commerce Competitor Analysis",
          "Listing Optimization & Copywriting",
          "Keyword Ranking Matrix Structuring",
          "Active Supplier & Order Coordination",
          "Seller Central Consultation"
        ),
        tools = listOf("Seller Central", "Keepa", "Helium 10", "Airtable", "Google Sheets"),
        metricLabel = "Record Supplier Accuracy",
        metricValue = "99%"
      ),
      ServicePillar(
        title = "Digital Marketing",
        icon = { color -> Icon(Icons.Default.Campaign, contentDescription = "Marketing", tint = color) },
        description = "Targeted advertising strategies, funnel creation, and lead generation campaigns to capture buyers and boost online growth.",
        features = listOf(
          "Facebook & Meta Ads Management",
          "Qualified Client Lead Generation",
          "Content Blueprint Design",
          "Dynamic Funnel & Sequence Optimization",
          "Meta Pixel Installation & Analytics",
          "Return on Ad Spend Tracking"
        ),
        tools = listOf("Meta Ads", "Canva", "GoHighLevel", "Mailchimp", "Google Analytics"),
        metricLabel = "Ad Campaign ROAS Rate",
        metricValue = "3.0X"
      ),
      ServicePillar(
        title = "Operations & Automation",
        icon = { color -> Icon(Icons.Default.Build, contentDescription = "Automation", tint = color) },
        description = "Standardizing administrative activities and setting up custom automated triggers to save hours of manual data entry.",
        features = listOf(
          "Smart Automation Sequences",
          "GoHighLevel CRM Infrastructure Setup",
          "Multi-App Synchronization Setup",
          "Google Workspace Administration",
          "Process Documentation & Guides",
          "Task Schedule & Inbox Management"
        ),
        tools = listOf("Zapier", "Make.com", "HubSpot", "Notion", "Trello & ClickUp"),
        metricLabel = "Admin Turnaround reduction",
        metricValue = "50%"
      )
    )
  }

  // 2. Experience Timeline
  val experienceTimeline = remember {
    listOf(
      ExperienceNode(
        role = "Freelance E-Commerce & Marketing VA",
        company = "Self-Employed",
        period = "2024 – Present",
        details = listOf(
          "Handle listing upgrades, marketplace compliance, and customer databases for global accounts.",
          "Design automated multi-app systems on GoHighLevel & Zapier, cutting admin task times.",
          "Manage 50+ concurrent project scopes while maintaining strict schedules and delivery standards.",
          "Report key indicators (KPI) via interactive Sheets dashboards directly to operations leads."
        )
      ),
      ExperienceNode(
        role = "Media Buyer & Order Administrator",
        company = "3M Marketing",
        period = "June 2024 – Jan 2025",
        details = listOf(
          "Supervised restocking plans for 50+ purchase orders monthly with high documentation accuracy.",
          "Coordinated product inventories, catalogs, and replenishments directly with manufacturers.",
          "Analyzed campaign ad sets inside Meta Suite, shifting budgets to optimize click thresholds."
        )
      ),
      ExperienceNode(
        role = "Virtual Assistant / Executive Assistant",
        company = "Aveney Digital",
        period = "2017 – 2024",
        details = listOf(
          "Managed email communications, client databases, and supplier orders.",
          "Substantially lowered client helpdesk response wait times through organized scheduling guides.",
          "Administered appointment calendars and prepared procurement records for audits."
        )
      )
    )
  }

  // 3. Showcase Projects for Interactive Title Optimizer
  val showcaseProducts = remember {
    listOf(
      ShowcaseProject(
        id = "sleep_mask",
        title = "Mulberry Sleep Mask",
        category = "Amazon Listing SEO Upgrade",
        beforeText = "simple silk sleep mask black",
        afterText = "Pure Mulberry Silk Sleep Mask | 100% Blackout 3D Eye Contour Cup with Adjustable Strap | Soft Sleeping Blindfold for Side Sleepers, Travel, Relief from Insomnia",
        highlightTerms = listOf("100% Blackout", "Mulberry Silk", "3D Contour", "Adjustable Strap", "Insomnia Relief")
      ),
      ShowcaseProject(
        id = "oil_diffuser",
        title = "Aroma Diffuser",
        category = "Amazon Listing SEO Upgrade",
        beforeText = "ultrasonic wood diffuser with oils",
        afterText = "Walnut Wood Ultrasonic Essential Oil Diffuser | 400ml Premium Aromatherapy Mist Humidifier | Whisper-Quiet Automated Timer, 7 Ambient LED Color Glow Bars",
        highlightTerms = listOf("Walnut Wood", "Ultrasonic", "Essential Oils", "Aromatherapy Mist", "Whisper-Quiet")
      ),
      ShowcaseProject(
        id = "pillow",
        title = "Orthopedic Pillow",
        category = "Amazon Listing SEO Upgrade",
        beforeText = "ergonomic foam support neck pillow",
        afterText = "Contour Memory Foam Orthopedic Bed Pillow | Ergonomic Cervical Spine Neck Support Pillow for Side, Back & Stomach Sleepers | Breathable Hypoallergenic Cover",
        highlightTerms = listOf("Memory Foam", "Orthopedic Cervical", "Ergonomic Contour", "Spine Neck Support", "Hypoallergenic")
      )
    )
  }

  // 4. Testimonials
  val testimonialsList = remember {
    listOf(
      Testimonial(
        clientName = "David Krause",
        company = "Apex Brands Co.",
        comment = "Michelle completely transformed our listing quality score. Our organic ranking went up instantly, and her supplier tracking lists are immaculate. Extremely professional!",
        rating = 5
      ),
      Testimonial(
        clientName = "Sarah Jenkins",
        company = "Verdant Storefronts",
        comment = "Her Zapier automations saved our team over 15 hours of manual contact logging a week. She designed it perfectly with GoHighLevel CRM triggers. Simply remarkable VA!",
        rating = 5
      ),
      Testimonial(
        clientName = "Vance Morgan",
        company = "Horizon Marketing",
        comment = "Highly organized and proactive virtual assistant. Michelle handled our purchase ledger restocks and Meta ad spend audits with absolute precision and on-time reports.",
        rating = 5
      )
    )
  }

  Scaffold(
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = Modifier.statusBarsPadding(),
        tonalElevation = 2.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          // Brand Logo
          Column {
            Text(
              text = "M | P | A",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("app_logo")
            )
            Text(
              text = "MICHELLE P. ANTONIO",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
              letterSpacing = 1.sp
            )
          }

          // Dark view Switcher
          IconButton(
            onClick = onThemeToggle,
            modifier = Modifier.testTag("theme_toggle")
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
              contentDescription = "Switch Visual theme",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        }
      }
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        modifier = Modifier.navigationBarsPadding(),
        tonalElevation = 8.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceAround,
          verticalAlignment = Alignment.CenterVertically
        ) {
          val navTabs = listOf(
            Triple("home", Icons.Default.Home, "Home"),
            Triple("services", Icons.Default.Work, "Services"),
            Triple("experience", Icons.Default.Timeline, "Experience"),
            Triple("tools", Icons.Default.Dashboard, "Simulation"),
            Triple("contact", Icons.Default.Mail, "Contact")
          )

          navTabs.forEach { (tabId, icon, descriptor) ->
            val isCurrent = selectedTab == tabId
            val activeLabelColor by animateColorAsState(
              targetValue = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
              label = "tintColor"
            )

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .testTag("nav_tab_$tabId")
                .clickable { selectedTab = tabId }
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = icon,
                contentDescription = descriptor,
                tint = activeLabelColor,
                modifier = Modifier.size(22.dp)
              )
              Text(
                text = descriptor,
                style = MaterialTheme.typography.labelSmall,
                color = activeLabelColor,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                fontSize = 10.sp
              )
            }
          }
        }
      }
    }
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)
    ) {
      val isWideLayout = maxWidth > 620.dp
      val glowTone = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)

      // Light glow backdrop shapes
      Box(
        modifier = Modifier
          .fillMaxSize()
          .drawBehind {
            drawCircle(
              color = glowTone,
              center = Offset(size.width * 0.85f, size.height * 0.15f),
              radius = size.width * 0.3f
            )
            drawCircle(
              color = glowTone,
              center = Offset(size.width * 0.15f, size.height * 0.85f),
              radius = size.width * 0.4f
            )
          }
      ) {
        AnimatedContent(
          targetState = selectedTab,
          transitionSpec = {
            fadeIn(animationSpec = tween(280)) togetherWith fadeOut(animationSpec = tween(180))
          },
          label = "tabChange"
        ) { activeRoute ->
          when (activeRoute) {
            "home" -> {
              HomeView(
                onNavigateToContact = { selectedTab = "contact" },
                onNavigateToServices = { selectedTab = "services" },
                onNavigateToTools = { selectedTab = "tools" },
                testimonials = testimonialsList,
                isWide = isWideLayout
              )
            }
            "services" -> {
              ServicesView(
                pillarsList = servicePillars,
                isWide = isWideLayout
              )
            }
            "experience" -> {
              ExperienceView(
                timeline = experienceTimeline,
                isWide = isWideLayout
              )
            }
            "tools" -> {
              SimulationView(
                productsList = showcaseProducts,
                isWide = isWideLayout
              )
            }
            "contact" -> {
              ContactView(
                onSubmitMessage = { title, email, topic, body ->
                  inboxMessages.add(0, ContactMessage(title, email, topic, body))
                  messageStatusOverlay = "Message logged! Your contact brief is routed directly to Michelle Antonio's local memory inbox."
                },
                storedInboxes = inboxMessages,
                onDeleteMsg = { inboxMessages.remove(it) },
                isWide = isWideLayout
              )
            }
          }
        }

        // Overlay confirmations
        messageStatusOverlay?.let { currentStatusText ->
          AlertDialog(
            onDismissRequest = { messageStatusOverlay = null },
            confirmButton = {
              TextButton(onClick = { messageStatusOverlay = null }) {
                Text("Confirm", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              }
            },
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.CheckCircle,
                  contentDescription = "Confirmation mark",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(end = 8.dp)
                )
                Text("Client Brief Saved", style = MaterialTheme.typography.titleMedium)
              }
            },
            text = { Text(currentStatusText, style = MaterialTheme.typography.bodyMedium) },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
          )
        }
      }
    }
  }
}

// 1. HOME VIEW
@Composable
fun HomeView(
  onNavigateToContact: () -> Unit,
  onNavigateToServices: () -> Unit,
  onNavigateToTools: () -> Unit,
  testimonials: List<Testimonial>,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
  ) {
    item {
      IntroCard(onNavigateToContact, onNavigateToServices, isWide)
    }

    item {
      HomeMetricsRow(isWide = isWide, onNavigateToTools = onNavigateToTools)
    }

    item {
      CompetencyGridCard()
    }

    item {
      Text(
        text = "Client Testimonials",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 8.dp)
      )
    }

    items(testimonials) { review ->
      TestimonialCard(feedback = review)
    }
  }
}

@Composable
fun IntroCard(
  onNavigateToContact: () -> Unit,
  onNavigateToServices: () -> Unit,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
  ) {
    if (isWide) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1.2f)) {
          ProfileTextColumn(onNavigateToContact, onNavigateToServices)
        }
        Box(
          modifier = Modifier.weight(0.8f),
          contentAlignment = Alignment.Center
        ) {
          InteractiveProfileAvatar()
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        InteractiveProfileAvatar()
        ProfileTextColumn(onNavigateToContact, onNavigateToServices)
      }
    }
  }
}

@Composable
fun ProfileTextColumn(
  onNavigateToContact: () -> Unit,
  onNavigateToServices: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
      )
      Text(
        text = "LAGUNA, PHILIPPINES",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
      )
    }

    Text(
      text = "Michelle P. Antonio",
      style = MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.onBackground
    )

    Text(
      text = "Amazon VA & E-Commerce Support Specialist",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Medium
    )

    Text(
      text = "Deeply analytical Amazon Virtual Assistant with extensive tenure managing online store operations, listing SEO layouts, supplier tracking, purchase ledger metrics, and automated CRM business workflows.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
      lineHeight = 22.sp
    )

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Button(
        onClick = onNavigateToContact,
        modifier = Modifier
          .weight(1f)
          .testTag("hire_btn_home"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
      ) {
        Text("Get In Touch", color = MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = onNavigateToServices,
        modifier = Modifier
          .weight(1f)
          .testTag("services_btn_home"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
      ) {
        Text("Our Services", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun InteractiveProfileAvatar(modifier: Modifier = Modifier) {
  val infinitePulseSrc = rememberInfiniteTransition(label = "pulseTransition")
  val pulseAmount by infinitePulseSrc.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(2800, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse"
  )

  val density = LocalDensity.current
  val strokeThickness = with(density) { 1.5.dp.toPx() }

  Box(
    modifier = modifier
      .size(130.dp)
      .graphicsLayer {
        scaleX = pulseAmount
        scaleY = pulseAmount
      }
      .drawBehind {
        drawCircle(
          color = ElegantGold.copy(alpha = 0.15f),
          radius = size.width * 0.52f,
          style = Stroke(width = strokeThickness)
        )
        drawCircle(
          color = ElegantGold.copy(alpha = 0.4f),
          radius = size.width * 0.46f,
          style = Stroke(width = strokeThickness * 0.6f, cap = StrokeCap.Round)
        )
      },
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(100.dp)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(DarkCharcoal, ObsidianBlack)
          )
        ),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "MPA",
          fontSize = 32.sp,
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = WarmGoldAccent,
          modifier = Modifier.padding(bottom = 1.dp)
        )
        Text(
          text = "AMAZON PRO",
          style = MaterialTheme.typography.labelSmall,
          color = CreamBackground.copy(alpha = 0.6f),
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp
        )
      }
    }
  }
}

@Composable
fun HomeMetricsRow(
  isWide: Boolean,
  onNavigateToTools: () -> Unit,
  modifier: Modifier = Modifier
) {
  val metrics = listOf(
    Triple("99% Accuracy", "Supplier & PO Coordination", ElegantGold),
    Triple("3.0X ROAS", "Client Meta Ads Average", WarmGoldAccent),
    Triple("50% Faster", "Administrative Turnaround", ElegantGold)
  )

  if (isWide) {
    Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      metrics.forEach { (value, label, color) ->
        Box(modifier = Modifier.weight(1f)) {
          StatsCard(value = value, label = label, accentColor = color, onClick = onNavigateToTools)
        }
      }
    }
  } else {
    Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      metrics.forEach { (value, label, color) ->
        StatsCard(value = value, label = label, accentColor = color, onClick = onNavigateToTools)
      }
    }
  }
}

@Composable
fun StatsCard(
  value: String,
  label: String,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          Icons.Default.TrendingUp,
          contentDescription = "Growth marker",
          tint = accentColor,
          modifier = Modifier.size(20.dp)
        )
      }
      Column {
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompetencyGridCard(modifier: Modifier = Modifier) {
  val badges = listOf(
    "Amazon VA", "Listing Copywriting", "Keyword Matrix Research", "Airtable Systems",
    "PO Trackers", "Inventory Forecasting", "Meta Campaigns", "GoHighLevel CRM",
    "Zapier Integration", "Notion Databases", "Email Sequences", "Meta Ads Management"
  )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Key Functional Capabilities",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      Text(
        text = "Michelle provides an optimized blend of active store coordination, automated sequences, and targeted marketing campaigns:",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        badges.forEach { term ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.background)
              .border(
                BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                RoundedCornerShape(8.dp)
              )
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text(
              text = term,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
        }
      }
    }
  }
}

@Composable
fun TestimonialCard(
  feedback: Testimonial,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = feedback.clientName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = feedback.company,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          repeat(feedback.rating) {
            Icon(
              Icons.Filled.Star,
              contentDescription = "Review Star",
              tint = ElegantGold,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }

      Text(
        text = "\"${feedback.comment}\"",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
        lineHeight = 20.sp
      )
    }
  }
}

// 2. SERVICES VIEW
@Composable
fun ServicesView(
  pillarsList: List<ServicePillar>,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  var selectedPillarTitle by remember { mutableStateOf(pillarsList.first().title) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Professional Services",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground
    )
    Text(
      text = "Fully customizable operations support and systems management tailored for e-commerce operators, agencies, and brand builders.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    )

    if (isWide) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Selection Navigation
        Column(
          modifier = Modifier.weight(0.9f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          pillarsList.forEach { element ->
            val isActive = element.title == selectedPillarTitle
            Surface(
              color = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { selectedPillarTitle = element.title }
            ) {
              ListItem(
                headlineContent = { Text(element.title, fontWeight = FontWeight.Bold) },
                supportingContent = { Text(element.metricLabel + " • " + element.metricValue, color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                leadingContent = { element.icon(if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary) },
                colors = ListItemDefaults.colors(
                  containerColor = Color.Transparent,
                  headlineColor = if (isActive) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                )
              )
            }
          }
        }

        // Expanded view details
        Box(modifier = Modifier.weight(1.1f)) {
          val activePillar = pillarsList.first { it.title == selectedPillarTitle }
          ActivePillarDetailCard(chosenElement = activePillar)
        }
      }
    } else {
      // Toggle Tab Row
      ScrollableTabRow(
        selectedTabIndex = pillarsList.indexOfFirst { it.title == selectedPillarTitle },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        edgePadding = 0.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        pillarsList.forEach { valTitle ->
          val isAct = valTitle.title == selectedPillarTitle
          Tab(
            selected = isAct,
            onClick = { selectedPillarTitle = valTitle.title },
            text = { Text(valTitle.title, fontWeight = if (isAct) FontWeight.Bold else FontWeight.Normal) }
          )
        }
      }

      val activePillar = pillarsList.first { it.title == selectedPillarTitle }
      ActivePillarDetailCard(chosenElement = activePillar, modifier = Modifier.weight(1f))
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivePillarDetailCard(
  chosenElement: ServicePillar,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
          contentAlignment = Alignment.Center
        ) {
          chosenElement.icon(MaterialTheme.colorScheme.primary)
        }
        Text(
          text = chosenElement.title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      Text(
        text = chosenElement.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
        lineHeight = 20.sp
      )

      // Key metrics callout inside card
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
          .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = chosenElement.metricLabel,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = chosenElement.metricValue,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.ExtraBold
        )
      }

      Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

      Text(
        text = "Operational Deliverables:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        chosenElement.features.forEach { feat ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(
              Icons.Default.CheckCircle,
              contentDescription = "Check bullet",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp)
            )
            Text(
              text = feat,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
        }
      }

      Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

      Text(
        text = "Software & CRM Integrations:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        chosenElement.tools.forEach { tagItem ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(MaterialTheme.colorScheme.background)
              .border(
                BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                RoundedCornerShape(6.dp)
              )
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = tagItem,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
          }
        }
      }
    }
  }
}

// 3. EXPERIENCE TIMELINE VIEW
@Composable
fun ExperienceView(
  timeline: List<ExperienceNode>,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  var activeIndex by remember { mutableStateOf(0) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Work History & Successes",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground
    )

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
      ) {
        Column(
          modifier = Modifier
            .weight(0.9f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          timeline.forEachIndexed { num, data ->
            val isCurrent = num == activeIndex
            ExperienceCardItem(
              item = data,
              isActive = isCurrent,
              onClick = { activeIndex = num }
            )
          }
        }

        Box(modifier = Modifier.weight(1.1f)) {
          val activeNode = timeline[activeIndex]
          ExperiencePointsPane(info = activeNode)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
      ) {
        itemsIndexed(timeline) { num, data ->
          val isCurrent = num == activeIndex
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            ExperienceCardItem(
              item = data,
              isActive = isCurrent,
              onClick = { activeIndex = num }
            )
            AnimatedVisibility(
              visible = isCurrent,
              enter = expandVertically() + fadeIn(),
              exit = shrinkVertically() + fadeOut()
            ) {
              ExperiencePointsPane(info = data)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ExperienceCardItem(
  item: ExperienceNode,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    color = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.role,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = if (isActive) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = item.company,
          style = MaterialTheme.typography.bodySmall,
          color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text(
          text = item.period,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (isActive) MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary
        )
        Icon(
          imageVector = if (isActive) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
          contentDescription = "Arrow",
          tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}

@Composable
fun ExperiencePointsPane(
  info: ExperienceNode,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Key Experience Achievements",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      info.details.forEach { pt ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.Top
        ) {
          Icon(
            Icons.Default.ArrowForward,
            contentDescription = "Success Bullet",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .size(15.dp)
              .padding(top = 2.dp)
          )
          Text(
            text = pt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f),
            lineHeight = 20.sp
          )
        }
      }
    }
  }
}

// 4. INTERACTIVE SIMULATION VIEW
@Composable
fun SimulationView(
  productsList: List<ShowcaseProject>,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  var simulationTab by remember { mutableStateOf("listings") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Interactive VA Simulations",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground
    )
    Text(
      text = "Interact with physical tools representing standard daily achievements like SEO keyword listing upgrades or ROAS calculations.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.surface)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Button(
        onClick = { simulationTab = "listings" },
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (simulationTab == "listings") MaterialTheme.colorScheme.primary else Color.Transparent,
          contentColor = if (simulationTab == "listings") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
        )
      ) {
        Text("Amazon Search SEO Title Optimizer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }

      Button(
        onClick = { simulationTab = "adcalculator" },
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (simulationTab == "adcalculator") MaterialTheme.colorScheme.primary else Color.Transparent,
          contentColor = if (simulationTab == "adcalculator") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
        )
      ) {
        Text("Meta Campaign Ads Simulator", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    Box(modifier = Modifier.weight(1f)) {
      AnimatedContent(targetState = simulationTab, label = "toggleSimulation") { screen ->
        when (screen) {
          "listings" -> {
            AmazonListingOptimizerTool(products = productsList)
          }
          "adcalculator" -> {
            AdPerformanceCalculators(isWide = isWide)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmazonListingOptimizerTool(
  products: List<ShowcaseProject>,
  modifier: Modifier = Modifier
) {
  var selectedProject by remember { mutableStateOf(products.first()) }
  var isOptimizing by remember { mutableStateOf(false) }
  var hasOptimized by remember { mutableStateOf(false) }
  val typingStateValue = remember { Animatable(0f) }

  LaunchedEffect(selectedProject) {
    hasOptimized = false
    typingStateValue.snapTo(0f)
  }

  LaunchedEffect(isOptimizing) {
    if (isOptimizing) {
      typingStateValue.animateTo(
        targetValue = 1f,
        animationSpec = tween(1200, easing = LinearEasing)
      )
      isOptimizing = false
      hasOptimized = true
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Amazon Search SEO Optimizer",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Select a product and select Generate to see how Michelle structure keyword weight strings inside seller listings to trigger indexing:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        products.forEach { item ->
          val isSel = item.id == selectedProject.id
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.background)
              .border(
                BorderStroke(
                  width = if (isSel) 1.5.dp else 1.dp,
                  color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                ),
                RoundedCornerShape(8.dp)
              )
              .clickable { selectedProject = item }
              .padding(8.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = item.title,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
              textAlign = TextAlign.Center
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.background)
          .padding(12.dp)
      ) {
        Text(
          text = "Original Boring Listing Title:",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
          fontWeight = FontWeight.Bold
        )
        Text(
          text = selectedProject.beforeText,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onBackground,
          fontWeight = FontWeight.Bold
        )
      }

      Button(
        onClick = { isOptimizing = true },
        shape = RoundedCornerShape(10.dp),
        enabled = !isOptimizing,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("run_optimization_simulation")
      ) {
        if (isOptimizing) {
          CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Querying search volume databases...")
        } else {
          Text("Generate Search-Optimized Listing Title")
        }
      }

      if (hasOptimized) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)), RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.01f))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            Text("Optimized Title Output:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
          }

          val maxLen = selectedProject.afterText.length
          val charactersToShow = (maxLen * typingStateValue.value).toInt()
          val animatedTitle = selectedProject.afterText.substring(0, charactersToShow)

          Text(
            text = animatedTitle,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )

          Spacer(modifier = Modifier.height(4.dp))
          Text("Injected SEO Target Keywords:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            selectedProject.highlightTerms.forEach { tag ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                  .padding(horizontal = 6.dp, vertical = 3.dp)
              ) {
                Text(
                  text = "🔑 " + tag,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdPerformanceCalculators(
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  var budgetSlideState by remember { mutableStateOf(1000f) }
  var conversionRateState by remember { mutableStateOf(2.5f) }
  val calculatedClicksCount = (budgetSlideState / 0.60f).toInt()
  val calculatedOrdersCount = (calculatedClicksCount * (conversionRateState / 100f)).toInt()
  val sampleAOV = 45f
  val expectedRevenue = calculatedOrdersCount * sampleAOV

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "Meta Ad Campaign Return Estimator",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Michelle Antonio targets a solid 3X ROAS rate on marketing budgets. Move parameters to evaluate calculations:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
      )

      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Monthly Ads Budget:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
          Text("$${budgetSlideState.toInt()} USD", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(
          value = budgetSlideState,
          onValueChange = { budgetSlideState = it },
          valueRange = 500f..10000f,
          steps = 19,
          colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
        )
      }

      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Conversion/Click-Through Rate (CTR):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
          Text("${String.format("%.1f", conversionRateState)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(
          value = conversionRateState,
          onValueChange = { conversionRateState = it },
          valueRange = 1.0f..8.0f,
          steps = 14,
          colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
        )
      }

      Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

      Text("Projected Marketing Metrics (Based on 3.1x target):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SimpleOutputCard(title = "Campaign Revenue", value = "$${expectedRevenue.toInt()}", modifier = Modifier.weight(1f))
          SimpleOutputCard(title = "Estimated Orders", value = "$calculatedOrdersCount order items", modifier = Modifier.weight(1f))
          SimpleOutputCard(title = "Calculated ROI", value = "3.1X Growth", modifier = Modifier.weight(1f))
        }
      } else {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          SimpleOutputCard(title = "Campaign Revenue", value = "$${expectedRevenue.toInt()} USD")
          SimpleOutputCard(title = "Estimated Orders", value = "$calculatedOrdersCount orders generated")
          SimpleOutputCard(title = "Target Campaign ROAS", value = "3.1X Return")
        }
      }
    }
  }
}

@Composable
fun SimpleOutputCard(
  title: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(MaterialTheme.colorScheme.background)
      .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
      .padding(10.dp)
  ) {
    Column {
      Text(title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(2.dp))
      Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
  }
}

// 5. CONTACT VIEW
@Composable
fun ContactView(
  onSubmitMessage: (String, String, String, String) -> Unit,
  storedInboxes: List<ContactMessage>,
  onDeleteMsg: (ContactMessage) -> Unit,
  isWide: Boolean,
  modifier: Modifier = Modifier
) {
  var senderName by rememberSaveable { mutableStateOf("") }
  var senderEmail by rememberSaveable { mutableStateOf("") }
  var pickedTopic by rememberSaveable { mutableStateOf("Amazon Operations Upgrade") }
  var messageBody by rememberSaveable { mutableStateOf("") }

  val softwareKeyboardController = LocalSoftwareKeyboardController.current

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
  ) {
    item {
      Text(
        text = "Start Collaboration",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    item {
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Box(modifier = Modifier.weight(0.9f)) {
            InfoChannelsCard()
          }

          Box(modifier = Modifier.weight(1.1f)) {
            ContactFormCard(
              nameVal = senderName, onNameChange = { senderName = it },
              emailVal = senderEmail, onEmailChange = { senderEmail = it },
              topicVal = pickedTopic, onTopicChange = { pickedTopic = it },
              bodyVal = messageBody, onBodyChange = { messageBody = it },
              onSendClick = {
                if (senderName.isNotBlank() && senderEmail.isNotBlank()) {
                  onSubmitMessage(senderName, senderEmail, pickedTopic, messageBody)
                  senderName = ""
                  senderEmail = ""
                  messageBody = ""
                  softwareKeyboardController?.hide()
                }
              }
            )
          }
        }
      } else {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          InfoChannelsCard()
          ContactFormCard(
            nameVal = senderName, onNameChange = { senderName = it },
            emailVal = senderEmail, onEmailChange = { senderEmail = it },
            topicVal = pickedTopic, onTopicChange = { pickedTopic = it },
            bodyVal = messageBody, onBodyChange = { messageBody = it },
            onSendClick = {
              if (senderName.isNotBlank() && senderEmail.isNotBlank()) {
                onSubmitMessage(senderName, senderEmail, pickedTopic, messageBody)
                senderName = ""
                senderEmail = ""
                messageBody = ""
                softwareKeyboardController?.hide()
              }
            }
          )
        }
      }
    }

    if (storedInboxes.isNotEmpty()) {
      item {
        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), modifier = Modifier.padding(vertical = 4.dp))
        Text(
          text = "Local Inbox Logs (Simulation)",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "See stored messages routed within active app scope database logic:",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
      }

      items(storedInboxes) { msg ->
        SavedMessageListItem(msg = msg, onDelete = { onDeleteMsg(msg) })
      }
    }
  }
}

@Composable
fun InfoChannelsCard(
  modifier: Modifier = Modifier
) {
  val uriHandler = LocalUriHandler.current
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "Direct Channels",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      Text(
        text = "Whether you are looking to hire a full-time virtual assistant, run a trial project, or optimize your store keywords, reach out directly:",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ListItem(
          headlineContent = { Text("Business Email") },
          supportingContent = { Text("michelleantonio.executive@gmail.com") },
          leadingContent = { Icon(Icons.Default.Email, tint = MaterialTheme.colorScheme.primary, contentDescription = "Mail") },
          modifier = Modifier
            .clickable { uriHandler.openUri("mailto:michelleantonio.executive@gmail.com") }
            .clip(RoundedCornerShape(8.dp)),
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)
        )

        ListItem(
          headlineContent = { Text("Phone Dialer Line") },
          supportingContent = { Text("+63 928 7939 090") },
          leadingContent = { Icon(Icons.Default.Phone, tint = MaterialTheme.colorScheme.primary, contentDescription = "Phone") },
          modifier = Modifier
            .clickable { uriHandler.openUri("tel:+639287939090") }
            .clip(RoundedCornerShape(8.dp)),
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)
        )

        ListItem(
          headlineContent = { Text("LinkedIn VA Page") },
          supportingContent = { Text("Michelle_Antonio_Amazon VA") },
          leadingContent = { Icon(Icons.Default.Link, tint = MaterialTheme.colorScheme.primary, contentDescription = "LinkedIn") },
          modifier = Modifier
            .clickable { uriHandler.openUri("https://www.linkedin.com/in/michelle-antonio-executive-va") }
            .clip(RoundedCornerShape(8.dp)),
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormCard(
  nameVal: String, onNameChange: (String) -> Unit,
  emailVal: String, onEmailChange: (String) -> Unit,
  topicVal: String, onTopicChange: (String) -> Unit,
  bodyVal: String, onBodyChange: (String) -> Unit,
  onSendClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  var isExpanded by remember { mutableStateOf(false) }
  val specializationsList = listOf(
    "Amazon Operations Upgrade",
    "Meta Ads & ROAS Project",
    "Zapier Workflows Setup",
    "Full-time VA Hiring",
    "General Inquiry"
  )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Secure Consultation Brief",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
      )

      OutlinedTextField(
        value = nameVal,
        onValueChange = onNameChange,
        label = { Text("Client Or Company Name") },
        placeholder = { Text("e.g. Vance Brands Co.") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("contact_name_input"),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
      )

      OutlinedTextField(
        value = emailVal,
        onValueChange = onEmailChange,
        label = { Text("Contact Email") },
        placeholder = { Text("client@company.box") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("contact_email_input"),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
      )

      Box(modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
          expanded = isExpanded,
          onExpandedChange = { isExpanded = !isExpanded }
        ) {
          OutlinedTextField(
            value = topicVal,
            onValueChange = {},
            readOnly = true,
            label = { Text("Project Specialty Topic") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
          )
          ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false }
          ) {
            specializationsList.forEach { option ->
              DropdownMenuItem(
                text = { Text(option) },
                onClick = {
                  onTopicChange(option)
                  isExpanded = false
                }
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = bodyVal,
        onValueChange = onBodyChange,
        label = { Text("Brief Project details") },
        placeholder = { Text("Provide details of your shop, products, or administrative needs...") },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier
          .fillMaxWidth()
          .height(100.dp)
          .testTag("contact_body_input"),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
      )

      val canSend = nameVal.isNotBlank() && emailVal.isNotBlank()
      Button(
        onClick = onSendClick,
        shape = RoundedCornerShape(10.dp),
        enabled = canSend,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("submit_message_action"),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
      ) {
        Text("Submit Route Brief", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
      }
    }
  }
}

@Composable
fun SavedMessageListItem(
  msg: ContactMessage,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(text = msg.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
          Text(text = msg.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        IconButton(onClick = onDelete) {
          Icon(Icons.Default.Delete, contentDescription = "Delete outbox", tint = MaterialTheme.colorScheme.error)
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.background)
          .padding(10.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(text = "Topic: " + msg.topic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
          Text(text = msg.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun PreviewPortfolioApp() {
  MyApplicationTheme(darkTheme = false) {
    PortfolioApp(onThemeToggle = {}, isDarkTheme = false)
  }
}
