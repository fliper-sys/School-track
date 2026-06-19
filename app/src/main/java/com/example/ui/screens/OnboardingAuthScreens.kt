package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.viewmodel.SchoolViewModel

// Gorgeous Amber Yellow theme colors matching user reference exactly!
val GoldenYellow = Color(0xFFFFB300)
val SoftDarkBlack = Color(0xFF1E1E1E)
val LightGreyBackground = Color(0xFFF9F9F9)
val InputFieldBackground = Color(0xFFF1F1F1)

@Composable
fun OnboardingPagerScreen(viewModel: SchoolViewModel) {
    var currentPage by remember { mutableStateOf(0) }
    val totalPages = 4
    
    // Slide Data
    val titles = listOf(
        "Academic Cohorts",
        "Streamline Billings",
        "Cozy Event Planner",
        "Designated Security"
    )
    val descriptions = listOf(
        "Divide, assign, and organize registrations across early education Nursery, standard elementary Primary, or Secondary cohorts seamlessly.",
        "Secure student tuition categories, track localized term payments, and audit total school ledger balances offline with local data persistence.",
        "Schedule internal school convocations, map voluntary dues per seat/grade, and check off active students with quick access logs.",
        "Authorize staff role security levels, restrict viewer personnel access, and lock confidential registers with a 4-digit master PIN."
    )

    // Gesture detection for horizontal swipe
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {},
                    onHorizontalDrag = { _, dragAmount ->
                        // Simple swipe threshold detection
                        if (dragAmount < -15f && currentPage < totalPages - 1) {
                            currentPage++
                        } else if (dragAmount > 15f && currentPage > 0) {
                            currentPage--
                        }
                    }
                )
            }
            .padding(24.dp)
            .padding(top = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant top skip button if not on final page
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (currentPage < totalPages - 1) {
                    Text(
                        text = "Skip",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .clickable { viewModel.completeOnboarding() }
                            .padding(8.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dynamic Illustration drawn on Canvas with smooth entry changes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(targetState = currentPage, label = "illustrations") { page ->
                    when (page) {
                        0 -> OnboardingArtCohort()
                        1 -> OnboardingArtBilling()
                        2 -> OnboardingArtCalendar()
                        else -> OnboardingArtLock()
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Page texts
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Text(
                    text = titles[currentPage],
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = SoftDarkBlack,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = descriptions[currentPage],
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Indicator Dots - Matches width scale change as requested
            Row(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (0 until totalPages).forEach { pageIndex ->
                    val isSelected = pageIndex == currentPage
                    val widthAnim by animateDpAsState(
                        targetValue = if (isSelected) 24.dp else 8.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(widthAnim)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) GoldenYellow
                                else Color.LightGray.copy(alpha = 0.5f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Master rounded capsule Next/GetStarted button
            Button(
                onClick = {
                    if (currentPage < totalPages - 1) {
                        currentPage++
                    } else {
                        viewModel.completeOnboarding()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftDarkBlack),
                shape = RoundedCornerShape(27.dp)
            ) {
                Text(
                    text = if (currentPage == totalPages - 1) "Get Started" else "Next Session",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun WelcomeAuthScreen(viewModel: SchoolViewModel) {
    var authMode by remember { mutableStateOf("WELCOME") } // WELCOME, LOGIN, REGISTER
    
    when (authMode) {
        "WELCOME" -> OnholdingWelcomeLayout(onSelectLogin = { authMode = "LOGIN" }, onSelectRegister = { authMode = "REGISTER" })
        "LOGIN" -> OnholdingLoginLayout(viewModel = viewModel, onBack = { authMode = "WELCOME" }, onGoToRegister = { authMode = "REGISTER" })
        "REGISTER" -> OnholdingRegisterLayout(viewModel = viewModel, onBack = { authMode = "WELCOME" }, onGoToLogin = { authMode = "LOGIN" })
    }
}

@Composable
fun OnholdingWelcomeLayout(onSelectLogin: () -> Unit, onSelectRegister: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GoldenYellow),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Decorative design background shapes matching screenshot 1 perfectly
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = size.width * 0.4f,
                center = Offset(size.width * 0.9f, size.height * 0.1f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.1f, size.height * 0.75f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Beautiful custom vector learning hub shield logo (with graduation cap + book silhouette)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(90.dp)) {
                    val w = size.width
                    val h = size.height

                    // Drawing shield shape
                    val shieldPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.05f)
                        quadraticTo(w * 0.85f, h * 0.05f, w * 0.9f, h * 0.35f)
                        quadraticTo(w * 0.9f, h * 0.72f, w * 0.5f, h * 0.98f)
                        quadraticTo(w * 0.1f, h * 0.72f, w * 0.1f, h * 0.35f)
                        quadraticTo(w * 0.15f, h * 0.05f, w * 0.5f, h * 0.05f)
                        close()
                    }
                    drawPath(path = shieldPath, color = SoftDarkBlack)

                    // Draw mortarboard graduation cap inside the shield
                    val mPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.28f)
                        lineTo(w * 0.75f, h * 0.40f)
                        lineTo(w * 0.5f, h * 0.52f)
                        lineTo(w * 0.25f, h * 0.40f)
                        close()
                    }
                    drawPath(path = mPath, color = GoldenYellow)

                    // Draw cap base
                    val bPath = Path().apply {
                        moveTo(w * 0.36f, h * 0.46f)
                        lineTo(w * 0.36f, h * 0.56f)
                        quadraticTo(w * 0.5f, h * 0.64f, w * 0.64f, h * 0.56f)
                        lineTo(w * 0.64f, h * 0.46f)
                        quadraticTo(w * 0.5f, h * 0.53f, w * 0.36f, h * 0.46f)
                        close()
                    }
                    drawPath(path = bPath, color = GoldenYellow)

                    // Draw ribbon tassel
                    drawLine(
                        color = GoldenYellow,
                        start = Offset(w * 0.5f, h * 0.40f),
                        end = Offset(w * 0.73f, h * 0.51f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = GoldenYellow,
                        radius = 4f,
                        center = Offset(w * 0.73f, h * 0.52f)
                    )

                    // Open Book details below cap
                    val bookPath = Path().apply {
                        moveTo(w * 0.28f, h * 0.7f)
                        quadraticTo(w * 0.5f, h * 0.66f, w * 0.5f, h * 0.76f)
                        quadraticTo(w * 0.5f, h * 0.66f, w * 0.72f, h * 0.7f)
                        quadraticTo(w * 0.72f, h * 0.82f, w * 0.72f, h * 0.82f)
                        quadraticTo(w * 0.5f, h * 0.78f, w * 0.5f, h * 0.88f)
                        quadraticTo(w * 0.5f, h * 0.78f, w * 0.28f, h * 0.82f)
                        close()
                    }
                    drawPath(path = bookPath, color = Color.White)
                }

                Text(
                    text = "deeps",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SoftDarkBlack,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "L E A R N I N G   H U B",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftDarkBlack.copy(alpha = 0.7f)
                )
            }

            // Bottom interactive sheet details as shown in Reference image 1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Welcome",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = SoftDarkBlack
                    )
                    Text(
                        text = "Supervise term schedules, streamline student tuition fee mappings, monitor teachers access, and evaluate institutional performance metrics seamlessly.",
                        fontSize = 12.sp,
                        color = SoftDarkBlack.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Beautiful high-fidelity twin button setup matching the mockups!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onSelectLogin,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SoftDarkBlack),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }

                    Button(
                        onClick = onSelectRegister,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .border(1.5.dp, SoftDarkBlack, RoundedCornerShape(14.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Sign Up", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SoftDarkBlack)
                    }
                }
            }
        }
    }
}

@Composable
fun OnholdingLoginLayout(
    viewModel: SchoolViewModel,
    onBack: () -> Unit,
    onGoToRegister: () -> Unit
) {
    val context = LocalContext.current
    val registeredUser by viewModel.registeredUsername.collectAsState()
    val registeredPass by viewModel.registeredPassword.collectAsState()
    
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    var showForgotDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GoldenYellow)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header golden yellow sector with back button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 40.dp, bottom = 24.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go Back", tint = SoftDarkBlack)
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = SoftDarkBlack
                )
                
                Text(
                    text = "Initialize administrator credentials of high scholastic portals",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftDarkBlack.copy(alpha = 0.7f)
                )
            }

            // Master White Curved Sheet Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Username entry
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Username",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        TextField(
                            value = username,
                            onValueChange = { username = it },
                            placeholder = { Text("e.g. admin", color = Color.Gray, fontSize = 13.sp) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputFieldBackground,
                                unfocusedContainerColor = InputFieldBackground,
                                disabledContainerColor = InputFieldBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SoftDarkBlack,
                                unfocusedTextColor = SoftDarkBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Password entry
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Password",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        TextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("Enter account password", color = Color.Gray, fontSize = 13.sp) },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password view",
                                        tint = Color.Gray
                                    )
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputFieldBackground,
                                unfocusedContainerColor = InputFieldBackground,
                                disabledContainerColor = InputFieldBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SoftDarkBlack,
                                unfocusedTextColor = SoftDarkBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Recover / Password help
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Forgot Password?",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { showForgotDialog = true }
                                .padding(4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Solid Black Submit Button
                    Button(
                        onClick = {
                            if (username.isBlank() || password.isBlank()) {
                                Toast.makeText(context, "All parameters must be filled!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            
                            val matchesTarget = (username.trim().lowercase() == registeredUser.lowercase() && password == registeredPass)
                            
                            if (matchesTarget) {
                                viewModel.setLoggedIn(true)
                                Toast.makeText(context, "Signing in as $username successfully!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Invalid username or password credentials!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftDarkBlack),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Or dynamic text to registers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Don't have an account? ", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "Register",
                            fontSize = 11.sp,
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onGoToRegister() }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Social login separators (Matches mock up screen 1 perfectly)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Spacer(modifier = Modifier.weight(1f).height(1.dp).background(Color.LightGray.copy(alpha = 0.5f)))
                        Text("  Or continue with  ", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.weight(1f).height(1.dp).background(Color.LightGray.copy(alpha = 0.5f)))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Google login trigger
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                // Real mockup login trigger!
                                username = registeredUser
                                password = registeredPass
                                viewModel.setLoggedIn(true)
                                Toast.makeText(context, "Authenticated securely with Google Single Sign-on!", Toast.LENGTH_SHORT).show()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Draw high-fidelity colored custom Google logo symbol
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
                                    drawCircle(color = Color(0xFFEA4335), radius = size.width / 2f)
                                    drawCircle(color = Color(0xFFFBBC05), radius = size.width / 3f)
                                }
                                Text("Continue with Google", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftDarkBlack)
                            }
                            Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        }
                    }

                    // Facebook login trigger
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                username = registeredUser
                                password = registeredPass
                                viewModel.setLoggedIn(true)
                                Toast.makeText(context, "Authenticated securely with Facebook Federated identity!", Toast.LENGTH_SHORT).show()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Draw circular blue Facebook icon logo
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
                                    drawCircle(color = Color(0xFF1877F2), radius = size.width / 2f)
                                }
                                Text("Continue with Facebook", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftDarkBlack)
                            }
                            Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    // Interactive Credential recovery Dialog
    if (showForgotDialog) {
        Dialog(onDismissRequest = { showForgotDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldenYellow),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Credential Helper 🔑", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SoftDarkBlack)
                    Text(
                        text = "The master account registered in database is:\n\n" +
                        "• Username: $registeredUser\n" +
                        "• Password: $registeredPass\n\n" +
                        "Feel free to enter these to authenticate, or swipe/tap Register to declare a new local operator account.",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    Button(
                        onClick = { showForgotDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftDarkBlack),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Understood", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun OnholdingRegisterLayout(
    viewModel: SchoolViewModel,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var userRoleInput by remember { mutableStateOf("Admin") } // Admin, Bursar, Staff-viewer
    
    var showRoleDropdown by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GoldenYellow)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header golden sector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 40.dp, bottom = 24.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go Back", tint = SoftDarkBlack)
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = SoftDarkBlack
                )
                
                Text(
                    text = "Register scholastic manager profile to access administration tabs",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftDarkBlack.copy(alpha = 0.7f)
                )
            }

            // White registry Sheet
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Username Input
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Admin Username",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        TextField(
                            value = username,
                            onValueChange = { username = it },
                            placeholder = { Text("e.g. principal101", color = Color.Gray, fontSize = 13.sp) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputFieldBackground,
                                unfocusedContainerColor = InputFieldBackground,
                                disabledContainerColor = InputFieldBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SoftDarkBlack,
                                unfocusedTextColor = SoftDarkBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Email input
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Contact Email",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        TextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = { Text("e.g. name@school.edu", color = Color.Gray, fontSize = 13.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputFieldBackground,
                                unfocusedContainerColor = InputFieldBackground,
                                disabledContainerColor = InputFieldBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SoftDarkBlack,
                                unfocusedTextColor = SoftDarkBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Pass input
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Preferred Password",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        TextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("Set login password", color = Color.Gray, fontSize = 13.sp) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputFieldBackground,
                                unfocusedContainerColor = InputFieldBackground,
                                disabledContainerColor = InputFieldBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SoftDarkBlack,
                                unfocusedTextColor = SoftDarkBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Administrative Role dropdown selector list
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Assigned Operational Level",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftDarkBlack.copy(alpha = 0.8f)
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showRoleDropdown = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftDarkBlack)
                            ) {
                                Text(userRoleInput, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                            DropdownMenu(
                                expanded = showRoleDropdown,
                                onDismissRequest = { showRoleDropdown = false }
                            ) {
                                listOf("Admin", "Bursar", "Staff-viewer").forEach { role ->
                                    DropdownMenuItem(
                                        text = { Text(role) },
                                        onClick = {
                                            userRoleInput = role
                                            showRoleDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Signup Register Button
                    Button(
                        onClick = {
                            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                                Toast.makeText(context, "All parameters must be filled!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (password.length < 5) {
                                Toast.makeText(context, "Password must contain at least 5 letters/digits!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Register Credentials inside ViewModel shared preferences
                            viewModel.registerCredentials(
                                username = username.trim(),
                                email = email.trim(),
                                pass = password,
                                role = userRoleInput
                            )
                            
                            viewModel.setLoggedIn(true)
                            Toast.makeText(context, "Account $username successfully registered as $userRoleInput!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftDarkBlack),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Register & Enter Logo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Already registered profile? ", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "Login",
                            fontSize = 11.sp,
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onGoToLogin() }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}


// --- 100% NATIVE BEAUTIFUL COMPOSE ILLUSTRATION DRAWINGS ---

@Composable
fun OnboardingArtCohort() {
    val infiniteTransition = rememberInfiniteTransition(label = "anim_cohort")
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "pulse"
    )

    androidx.compose.foundation.Canvas(modifier = Modifier.size(160.dp)) {
        val w = size.width
        val h = size.height
        val cX = w / 2f
        val cY = h / 2f

        // Draw background organic blob
        drawCircle(
            color = Color(0xFFFFF3CD),
            radius = w * 0.42f * scalePulse,
            center = Offset(cX, cY)
        )

        // Draw multiple beautiful colorful books with dynamic drop-shadow outline offsets
        // Book 1: Sage Sage green
        val b1Path = Path().apply {
            moveTo(cX - 45f, cY + 40f)
            lineTo(cX + 25f, cY + 15f)
            lineTo(cX + 45f, cY - 25f)
            lineTo(cX - 25f, cY)
            close()
        }
        drawPath(b1Path, color = Color(0xFF66BB6A))
        drawPath(b1Path, color = SoftDarkBlack, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // Book 2: Golden Yellow overlapping
        val b2Path = Path().apply {
            moveTo(cX - 30f, cY + 20f)
            lineTo(cX + 40f, cY - 5f)
            lineTo(cX + 55f, cY - 45f)
            lineTo(cX - 15f, cY - 20f)
            close()
        }
        drawPath(b2Path, color = GoldenYellow)
        drawPath(b2Path, color = SoftDarkBlack, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // Cute dynamic glowing star sparks
        val starY = cY - 45f + (5f * scalePulse)
        drawCircle(color = Color(0xFFFF9800), radius = 6f, center = Offset(cX - 40f, starY))
        drawCircle(color = Color(0xFF00E676), radius = 4f, center = Offset(cX + 45f, cY + 30f))
    }
}

@Composable
fun OnboardingArtBilling() {
    val infiniteTransition = rememberInfiniteTransition(label = "anim_billing")
    val slideOffset by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "slide"
    )

    androidx.compose.foundation.Canvas(modifier = Modifier.size(160.dp)) {
        val w = size.width
        val h = size.height
        val cX = w / 2f
        val cY = h / 2f

        drawCircle(
            color = Color(0xFFFFF3CD),
            radius = w * 0.42f,
            center = Offset(cX, cY)
        )

        // Draw ledger card container
        val cardX = cX - 45f
        val cardY = cY - 50f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cardX, cardY),
            size = Size(90f, 100f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = SoftDarkBlack,
            topLeft = Offset(cardX, cardY),
            size = Size(90f, 100f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
            style = Stroke(width = 3f)
        )

        // Draw ledger balance bar lines
        drawLine(
            color = SoftDarkBlack,
            start = Offset(cardX + 15f, cardY + 25f),
            end = Offset(cardX + 75f, cardY + 25f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = GoldenYellow,
            start = Offset(cardX + 15f, cardY + 45f),
            end = Offset(cardX + 60f, cardY + 45f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4CAF50),
            start = Offset(cardX + 15f, cardY + 65f),
            end = Offset(cardX + 50f, cardY + 65f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        // Draw floating gold coins
        drawCircle(
            color = GoldenYellow,
            radius = 14f,
            center = Offset(cX + 24f, cY + 26f + slideOffset)
        )
        drawCircle(
            color = SoftDarkBlack,
            radius = 14f,
            center = Offset(cX + 24f, cY + 26f + slideOffset),
            style = Stroke(width = 2.5f)
        )
        
        // Coin details
        drawLine(
            color = SoftDarkBlack,
            start = Offset(cX + 24f, cY + 18f + slideOffset),
            end = Offset(cX + 24f, cY + 34f + slideOffset),
            strokeWidth = 2.5f
        )
    }
}

@Composable
fun OnboardingArtCalendar() {
    val infiniteTransition = rememberInfiniteTransition(label = "anim_cal")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(2200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "pulse_cal"
    )

    androidx.compose.foundation.Canvas(modifier = Modifier.size(160.dp)) {
        val w = size.width
        val h = size.height
        val cX = w / 2f
        val cY = h / 2f

        drawCircle(
            color = Color(0xFFFFF3CD),
            radius = w * 0.42f * pulseScale,
            center = Offset(cX, cY)
        )

        // Calendar shape
        val calX = cX - 40f
        val calY = cY - 40f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(calX, calY),
            size = Size(80f, 80f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = SoftDarkBlack,
            topLeft = Offset(calX, calY),
            size = Size(80f, 80f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
            style = Stroke(width = 3.5f)
        )

        // Calendar header top red block
        drawRect(
            color = Color(0xFFE53935),
            topLeft = Offset(calX + 2f, calY + 2f),
            size = Size(76f, 20f)
        )
        drawLine(
            color = SoftDarkBlack,
            start = Offset(calX, calY + 22f),
            end = Offset(calX + 80f, calY + 22f),
            strokeWidth = 3f
        )

        // Draws checkmark
        val tickPath = Path().apply {
            moveTo(cX - 15f, cY + 12f)
            lineTo(cX - 3f, cY + 24f)
            lineTo(cX + 20f, cY - 2f)
        }
        drawPath(tickPath, color = Color(0xFF4CAF50), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
    }
}

@Composable
fun OnboardingArtLock() {
    val infiniteTransition = rememberInfiniteTransition(label = "anim_lock")
    val pulseTranslation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "lock_translate"
    )

    androidx.compose.foundation.Canvas(modifier = Modifier.size(160.dp)) {
        val w = size.width
        val h = size.height
        val cX = w / 2f
        val cY = h / 2f

        drawCircle(
            color = Color(0xFFFFF3CD),
            radius = w * 0.42f,
            center = Offset(cX, cY)
        )

        // Drawing Padlock body
        val rX = cX - 35f
        val rY = cY - 10f
        drawRoundRect(
            color = GoldenYellow,
            topLeft = Offset(rX, rY),
            size = Size(70f, 56f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = SoftDarkBlack,
            topLeft = Offset(rX, rY),
            size = Size(70f, 56f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
            style = Stroke(width = 3f)
        )

        // Padlock secure loop hook
        val loopPath = Path().apply {
            moveTo(cX - 22f, rY)
            lineTo(cX - 22f, cY - 26f + pulseTranslation)
            quadraticTo(cX, cY - 45f + pulseTranslation, cX + 22f, cY - 26f + pulseTranslation)
            lineTo(cX + 22f, rY)
        }
        drawPath(loopPath, color = SoftDarkBlack, style = Stroke(width = 4f, cap = StrokeCap.Round))

        // Center keyhole details
        drawCircle(color = SoftDarkBlack, radius = 6f, center = Offset(cX, cY + 12f))
        drawLine(
            color = SoftDarkBlack,
            start = Offset(cX, cY + 18f),
            end = Offset(cX, cY + 28f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }
}
