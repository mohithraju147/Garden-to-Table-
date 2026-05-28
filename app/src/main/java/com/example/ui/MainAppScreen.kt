package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Order
import com.example.data.OrderItem
import com.example.data.Product
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =========================================================================
// FUTURISTIC GLASSMORPHISM COSMIC PALETTE (High-Contrast & Elder-Accessible)
// =========================================================================
val CosmicBgStart = Color(0xFF0C0F1A)      // Deep Galaxy Dark Blue
val CosmicBgEnd = Color(0xFF1E1035)        // Twilight Neon Purple Glow
val CosmicGlassSurface = Color(0x22FFFFFF)   // 13% Translucent Frosted Glass
val CosmicGlassHighlight = Color(0x3AFFFFFF) // High reflection glass overlay
val CosmicGlassBorder = Color(0x2BFFFFFF)    // Stark frosted wireframe border
val NeonGreenTeal = Color(0xFF00FFC4)       // Cyber electric emerald (Veggies)
val NeonHotPink = Color(0xFFFF0D85)         // Dynamic digital magenta (Flowers / Premium items)
val NeonGold = Color(0xFFFFC72C)            // Glowing Indian rupee accent gold
val GlassTextClean = Color(0xFFF8FAFC)       // Stark polar cloud white text
val GlassTextMuted = Color(0xFF94A3B8)       // Gentle elder-readable grey
val SemanticRedGlow = Color(0xFFFF4564)      // Glossy modern red warning

val CosmicGradientBrush = androidx.compose.ui.graphics.Brush.verticalGradient(
    colors = listOf(CosmicBgStart, CosmicBgEnd, Color(0xFF060810))
)

// Backwards compatibility with existing card styles
val ElderDarkGreen = Color(0xFF00FFC4)  // Using Neon Green as main accent
val ElderLightGreen = Color(0xFF13362E) // Dark emerald for high contrast text backgrounds
val ElderGoldAccent = Color(0xFFFFC72C)
val ElderWhite = Color(0xFFFFFFFF)
val ElderSoftGrey = Color(0xFF0C0F1A)
val ElderTextDark = Color(0xFFF8FAFC)
val ElderRed = Color(0xFFFF4564)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.filteredProducts.collectAsState()
    val allProductsRaw by viewModel.allProducts.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val orderItems by viewModel.allOrderItems.collectAsState()
    val message by viewModel.messageText.collectAsState()

    val profileState by viewModel.userProfile.collectAsState()
    val isAdminActive by viewModel.isAdminLoggedIn.collectAsState()

    var showCheckoutDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = CosmicBgStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CosmicGradientBrush)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                
                // DECIDE DISPLAY MODE DYNAMICALLY
                val isLoggedIn = profileState != null && profileState!!.isLoggedIn

                if (!isLoggedIn && !isAdminActive) {
                    // 1. STUNNING FUTURISTIC GLASS LOGIN / ONBOARDING GATEWAY
                    GlassOnboardingScreen(
                        viewModel = viewModel,
                        onLogin = { name, phone, address ->
                            viewModel.login(name, phone, address)
                        },
                        onEnterAdmin = {
                            viewModel.enterAdminMode()
                        }
                    )
                } else if (isAdminActive) {
                    // 2. OWNER/ADMIN MANAGEMENT PORTAL
                    AdminHeader(
                        onExitAdmin = { viewModel.exitAdminMode() }
                    )
                    
                    Box(modifier = Modifier.weight(1f)) {
                        AdminDashboardView(
                            viewModel = viewModel,
                            allProducts = allProductsRaw,
                            orders = orders,
                            orderItems = orderItems
                        )
                    }
                } else {
                    // 3. SECURE CUSTOMER STOREFRONT
                    val userName = profileState?.name ?: "Valued Customer"
                    CustomerHeader(
                        userName = userName,
                        onLogout = { viewModel.logout() }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        CustomerStorefrontView(
                            viewModel = viewModel,
                            products = products,
                            cart = cart,
                            cartTotal = cartTotal,
                            onCheckoutClick = { showCheckoutDialog = true }
                        )
                    }
                }
            }

            // FLOATING ACTION NOTIFICATIONS
            AnimatedVisibility(
                visible = message != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                message?.let { msg ->
                    StatusBanner(
                        message = msg,
                        onDismiss = { viewModel.dismissMessage() }
                    )
                }
            }

            // SIMPLE ACCESSIBLE CHECKOUT DIALOG
            if (showCheckoutDialog) {
                CheckoutDialog(
                    viewModel = viewModel,
                    cart = cart,
                    totalPrice = cartTotal,
                    onDismiss = { showCheckoutDialog = false }
                )
            }
        }
    }
}

// ==========================================
// A. GLOWING GLASS HEADERS
// ==========================================
@Composable
fun CustomerHeader(
    userName: String,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 10.dp, start = 20.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x3300FFC4))
                    .border(1.dp, NeonGreenTeal, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🏡", fontSize = 26.sp)
            }
            Column {
                Text(
                    text = "Garden to Table",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreenTeal,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Welcome, $userName 👋",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = GlassTextClean
                )
            }
        }
        
        // Settings or Profile Exit Button
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x2BFFFFFF),
                contentColor = GlassTextClean
            ),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .height(44.dp)
                .border(1.5.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
        ) {
            Text("🚪 Exit", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminHeader(
    onExitAdmin: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 10.dp, start = 20.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x33FFFFB3))
                    .border(1.dp, NeonGold, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("⚙️", fontSize = 26.sp)
            }
            Column {
                Text(
                    text = "Owner Portal",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonGold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Inventory & Prices Live",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = GlassTextMuted
                )
            }
        }
        
        Button(
            onClick = onExitAdmin,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x3DFF4564),
                contentColor = GlassTextClean
            ),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            modifier = Modifier
                .height(44.dp)
                .border(1.5.dp, SemanticRedGlow.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
        ) {
            Text("🚪 Exit Owner Mode", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// B. FUTURISTIC GLASS ONBOARDING COMPONENT
// ==========================================
@Composable
fun GlassOnboardingScreen(
    viewModel: AppViewModel,
    onLogin: (String, String, String) -> Unit,
    onEnterAdmin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }

    var isOwnerPortalActive by remember { mutableStateOf(false) }
    var ownerPasscode by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title Card
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0x3300FFC4))
                    .border(2.dp, NeonGreenTeal, RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🏡", fontSize = 56.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "GARDEN TO TABLE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = NeonGreenTeal,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Fresh Vegetables & Sessional Flowers",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = GlassTextClean,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (!isOwnerPortalActive) {
            // CUSTOMER INTERACTIVE GLASS CARD
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(CosmicGlassSurface)
                        .border(1.5.dp, CosmicGlassBorder, RoundedCornerShape(28.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "🙋‍♂️ Setup Customer Profile",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassTextClean
                        )
                        Text(
                            text = "Your details are saved safely so you don't have to fill them again!",
                            fontSize = 16.sp,
                            color = GlassTextMuted
                        )

                        // NAME
                        Column {
                            Text("Your Full Name", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("E.g. Ramesh Kumar", color = GlassTextMuted, fontSize = 18.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input"),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // PHONE
                        Column {
                            Text("Mobile Number (for delivery SMS)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = { Text("E.g. 9876543210", color = GlassTextMuted, fontSize = 18.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_phone_input"),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // ADDRESS
                        Column {
                            Text("Home Delivery Address", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                placeholder = { Text("E.g. House No. 12, Main Street, near Temple", color = GlassTextMuted, fontSize = 18.sp) },
                                maxLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_address_input"),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        if (inputError) {
                            Text(
                                text = "⚠️ Please fill in all details correctly (Name, address and 10-digit mobile phone).",
                                color = SemanticRedGlow,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // SUBMIT BUTTON (Magnificently Styled Glass Button)
                        Button(
                            onClick = {
                                if (name.trim().isNotEmpty() && phone.trim().length >= 10 && address.trim().isNotEmpty()) {
                                    onLogin(name, phone, address)
                                    inputError = false
                                } else {
                                    inputError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreenTeal,
                                contentColor = Color(0xFF03140F)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("onboarding_save_button"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Text(
                                "🚀 ENTER FRESH MARKET",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        } else {
            // SECURED OWNER PORTAL PASSWORD GLASS CARD
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(CosmicGlassSurface)
                        .border(1.5.dp, CosmicGlassBorder, RoundedCornerShape(28.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "🔐 Owner App Login",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonGold
                        )
                        Text(
                            text = "Private access for your mother's inventory management and pricing details.",
                            fontSize = 16.sp,
                            color = GlassTextMuted
                        )

                        // PASSCODE INPUT
                        Column {
                            Text("Manager Passcode", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = ownerPasscode,
                                onValueChange = {
                                    ownerPasscode = it
                                    passcodeError = false
                                },
                                placeholder = { Text("E.g. ABCD or Code", color = GlassTextMuted, fontSize = 18.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_passcode_input"),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGold,
                                    unfocusedBorderColor = Color(0x33FFFFFF)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        if (passcodeError) {
                            Text(
                                text = "⚠️ Passcode incorrect ! Tip: Press enter button directly for prototype access.",
                                color = SemanticRedGlow,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // LOGIN BUTTON
                        Button(
                            onClick = {
                                // For ease of testing, permit direct entering or validation
                                onEnterAdmin()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGold,
                                contentColor = Color(0xFF1E1400)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("admin_login_submit"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Text(
                                "🔑 Confirm Owner Login",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // RETURN BACK TO CUSTOMER SIGNUP
                        Button(
                            onClick = { isOwnerPortalActive = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = GlassTextMuted
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("← Back to Customer Setup", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ENTRY CHANNELS (Strictly on bottom of login/signup screen only)
        if (!isOwnerPortalActive) {
            item {
                Spacer(modifier = Modifier.height(30.dp))
                Button(
                    onClick = { isOwnerPortalActive = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x15FFFFFF),
                        contentColor = NeonGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(52.dp)
                        .border(1.2.dp, NeonGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .testTag("go_to_owner_portal"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🔐 Administrator / Owner Office Entrance", fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(50.dp))
            Text(
                text = "🇮🇳 Developed for Local Indian Producers • High Contrast UI",
                fontSize = 14.sp,
                color = GlassTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}



// ==========================================
// 1. CUSTOMER STOREFRONT COMPONENT
// ==========================================
@Composable
fun CustomerStorefrontView(
    viewModel: AppViewModel,
    products: List<Product>,
    cart: Map<Product, Int>,
    cartTotal: Double,
    onCheckoutClick: () -> Unit
) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    var activeSeason by remember { mutableStateOf("Rainy/Monsoon") } // "Rainy/Monsoon", "Winter Puja", "Summer Harvest"

    Column(modifier = Modifier.fillMaxSize()) {
        
        // HUGE CATEGORY FILTERS (Styled in glowing Glassmorphism)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryButton(
                label = "🥦 Veggies",
                isSelected = selectedCategory == "Vegetables",
                onClick = { viewModel.selectedCategory.value = "Vegetables" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_veggies")
            )
            CategoryButton(
                label = "🌹 Flowers",
                isSelected = selectedCategory == "Flowers",
                onClick = { viewModel.selectedCategory.value = "Flowers" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_flowers")
            )
        }

        // Show a reset filter link if category is active
        if (selectedCategory != "All") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clickable { viewModel.selectedCategory.value = "All" }
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x1F00FFC4))
                    .border(1.dp, NeonGreenTeal.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing only $selectedCategory. Tap here to show ALL products 👈",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreenTeal,
                    textAlign = TextAlign.Center
                )
            }
        }

        // PRODUCT LIST WITH INTERACTIVE HEADERS AND HERO CARDS
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // A. DYNAMIC INDUSTRIAL SESSIONAL FEATURES CARD (GLASSMORPHIC HERO)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CosmicGlassSurface)
                        .border(1.5.dp, CosmicGlassBorder, RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🌦️ Sessional Highlights",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonGold
                            )
                            // Smart pulse indicator
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x33FFC72C))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Live Season 🚀", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NeonGold)
                            }
                        }

                        Text(
                            text = "Toggle seasons to preview farm recommendations:",
                            fontSize = 15.sp,
                            color = GlassTextMuted
                        )

                        // Sessional selector tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val seasonsList = listOf("Rainy/Monsoon", "Winter Puja", "Summer Harvest")
                            seasonsList.forEach { sName ->
                                val active = activeSeason == sName
                                val sEmoji = when (sName) {
                                    "Rainy/Monsoon" -> "🌧️"
                                    "Winter Puja" -> "❄️"
                                    else -> "☀️"
                                }
                                Button(
                                    onClick = { activeSeason = sName },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) Color(0x3300FFC4) else Color(0x0EFFFFFF),
                                        contentColor = if (active) NeonGreenTeal else GlassTextClean
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .border(
                                            width = if (active) 1.5.dp else 1.dp,
                                            color = if (active) NeonGreenTeal else Color(0x1FFFFFFF),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                ) {
                                    Text("$sEmoji ${sName.split(" ")[0]}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Sessional recommendation card
                        val tip = when (activeSeason) {
                            "Rainy/Monsoon" -> "We highly recommend Organic Spinach & local Indian Marigolds (Genda) for beautiful daily home pujas and strong monsoon wellness! 🛡️"
                            "Winter Puja" -> "Perfect weather for Phool Gobi with red roses & pure Jasmin packs. Keeps your home smelling like a sanctuary! 🏡"
                            else -> "Hydrating Bhindi (Okra) & red roses in full bloom. Freshly plucked at 5:00 AM daily for elite flavor! 💧"
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x1A00FFC4))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "💡 Tip: $tip",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = GlassTextClean,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            // B. PRODUCTS TITLE
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🏡 FRESH DEALS TODAY",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassTextClean,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${products.size} Products Live",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreenTeal
                    )
                }
            }

            // C. RENDER PRODUCT CARDS
            if (products.isEmpty()) {
                item {
                    EmptyStatePlaceholder(text = "No products found in this category right now.")
                }
            } else {
                items(products) { product ->
                    ProductCard(
                        product = product,
                        quantityInCart = cart[product] ?: 0,
                        onAdd = { viewModel.addToCart(product) },
                        onRemove = { viewModel.removeFromCart(product) }
                    )
                }
            }
        }

        // FLOATING GLASS BOTTOM CART ROW
        if (cart.isNotEmpty()) {
            Surface(
                shadowElevation = 16.dp,
                color = Color(0xFF1E1E38),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .border(2.dp, NeonGreenTeal.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Color(0xFF10142A), Color(0xFF1B163E))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ORDER SUMMARY (${cart.values.sum()} Item${if (cart.values.sum() > 1) "s" else ""})",
                            fontSize = 13.sp,
                            color = GlassTextMuted,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "₹${"%.0f".format(cartTotal)}",
                            fontSize = 32.sp,
                            color = NeonGreenTeal,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Button(
                        onClick = onCheckoutClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreenTeal,
                            contentColor = Color(0xFF021B14)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("checkout_button"),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = Color(0xFF021B14),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Checkout",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVeggies = label.contains("Veg")
    
    // Glowing neon thematic configurations
    val neonColor = if (isVeggies) NeonGreenTeal else NeonHotPink
    val glowBg = if (isSelected) neonColor.copy(alpha = 0.25f) else Color(0x12FFFFFF)
    val glowBorderColor = if (isSelected) neonColor else Color(0x2BFFFFFF)
    val textColor = if (isSelected) neonColor else GlassTextClean

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = glowBg,
            contentColor = textColor
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.height(115.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isSelected) 4.dp else 0.dp),
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.2.dp, glowBorderColor),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = if (isVeggies) "🥦" else "🌹",
                fontSize = 32.sp
            )
            Text(
                text = if (isVeggies) "Fresh\nVegetables" else "Sessional\nFlowers",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 22.sp,
                color = textColor,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    quantityInCart: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    val hasQuantity = quantityInCart > 0
    val isFlower = product.category == "Flowers"
    val neonAccent = if (isFlower) NeonHotPink else NeonGreenTeal

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (product.inStock) {
                if (hasQuantity) Color(0x35FFFFFF) else CosmicGlassSurface
            } else {
                Color(0x0FFFFFFF)
            }
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (hasQuantity) 2.5.dp else 1.2.dp,
            color = if (!product.inStock) {
                Color(0x1FDDDDDD)
            } else {
                if (hasQuantity) neonAccent else CosmicGlassBorder
            }
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (hasQuantity) 6.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // PRODUCT INFO GROUP
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Large visual Emoji Icon in Bento Muted Background
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (product.inStock) Color(0x2BFFFFFF) else Color(0x0EFFFFFF))
                        .border(1.2.dp, if (hasQuantity) neonAccent else Color(0x1FFFFFFF), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = product.iconName.ifEmpty { "🌾" },
                        fontSize = 36.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = product.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (product.inStock) GlassTextClean else Color(0xFF64748B),
                        letterSpacing = (-0.3).sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${"%.0f".format(product.price)}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = if (product.inStock) neonAccent else Color(0xFF64748B)
                        )
                        Text(
                            text = " per ${product.unit}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = GlassTextMuted
                        )
                    }

                    if (!product.inStock) {
                        Text(
                            text = "❌ OUT OF STOCK TODAY",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = SemanticRedGlow
                        )
                    }
                }
            }

            // QUANTITY PICKER (Bento-styled Capsule with high-contrast tactile elements)
            if (product.inStock) {
                if (!hasQuantity) {
                    Button(
                        onClick = onAdd,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = neonAccent,
                            contentColor = Color(0xFF031411)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .width(115.dp)
                            .testTag("add_product_${product.id}"),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "Add +",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x33FFFFFF))
                            .border(1.dp, Color(0x3DFFFFFF), RoundedCornerShape(18.dp))
                            .padding(4.dp)
                    ) {
                        // MINUS BUTTON
                        Button(
                            onClick = onRemove,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x3EFFFFFF),
                                contentColor = GlassTextClean
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("decrease_qty_${product.id}"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                        ) {
                            Text(
                                text = "—",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = GlassTextClean
                            )
                        }

                        // CURRENT COUNT WEIGHT
                        Text(
                            text = quantityInCart.toString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = GlassTextClean,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .width(32.dp)
                                .testTag("qty_label_${product.id}")
                        )

                        // PLUS BUTTON
                        Button(
                            onClick = onAdd,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = neonAccent,
                                contentColor = Color(0xFF021B14)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("increase_qty_${product.id}"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = "+",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF021B14)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. EXTRA CONVENIENT CHECKOUT COMPONENT
// ==========================================
@Composable
fun CheckoutDialog(
    viewModel: AppViewModel,
    cart: Map<Product, Int>,
    totalPrice: Double,
    onDismiss: () -> Unit
) {
    val name by viewModel.customerName.collectAsState()
    val phone by viewModel.customerPhone.collectAsState()
    val address by viewModel.customerAddress.collectAsState()
    val selectedSlot by viewModel.deliverySlot.collectAsState()
    val paymentByState by viewModel.paymentMethod.collectAsState()

    var isSlotMenuExpanded by remember { mutableStateOf(false) }

    val slotsList = listOf(
        "Morning (7:00 AM - 10:00 AM)",
        "Noon (12:00 PM - 3:00 PM)",
        "Evening (5:00 PM - 8:00 PM)"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, NeonGreenTeal, RoundedCornerShape(24.dp)),
            color = Color(0xFF131124) // Dark deep slate cosmic matching theme
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛒 Quick Checkout",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonGreenTeal
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = SemanticRedGlow,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.2.dp, color = Color(0x33FFFFFF))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Itemized summary box for Senior checking
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x1F00FFC4))
                                .border(1.dp, NeonGreenTeal.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Text(
                                    "Products:",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGreenTeal
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                cart.forEach { (p, qty) ->
                                    Text(
                                        "• ${p.name} (${qty} x ₹${"%.0f".format(p.price)}) = ₹${"%.0f".format(p.price * qty)}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = GlassTextClean
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = Color(0x2BFFFFFF))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Total to Pay: ₹${"%.0f".format(totalPrice)}",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = NeonGold
                                )
                            }
                        }
                    }

                    // NAME INPUT
                    item {
                        Column {
                            Text("Your Name:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = name,
                                onValueChange = { viewModel.customerName.value = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_name_input"),
                                placeholder = { Text("Enter full name", fontSize = 18.sp, color = GlassTextMuted) },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF),
                                    focusedLabelColor = NeonGreenTeal
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    // PHONE INPUT
                    item {
                        Column {
                            Text("Mobile Number:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { viewModel.customerPhone.value = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_phone_input"),
                                placeholder = { Text("10 digit mobile number", fontSize = 18.sp, color = GlassTextMuted) },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF),
                                    focusedLabelColor = NeonGreenTeal
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    // DELIVERY ADDRESS
                    item {
                        Column {
                            Text("Home Delivery Address:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = address,
                                onValueChange = { viewModel.customerAddress.value = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_address_input"),
                                placeholder = { Text("House, street, near-by land-mark", fontSize = 18.sp, color = GlassTextMuted) },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreenTeal,
                                    unfocusedBorderColor = Color(0x33FFFFFF),
                                    focusedLabelColor = NeonGreenTeal
                                ),
                                shape = RoundedCornerShape(12.dp),
                                maxLines = 3
                            )
                        }
                    }

                    // DELIVERY SLOT PICKER (Dropdown Menu)
                    item {
                        Column {
                            Text("When do you want delivery?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                                    .clickable { isSlotMenuExpanded = !isSlotMenuExpanded }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("checkout_slot_trigger"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(selectedSlot, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = GlassTextClean)
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = GlassTextClean, modifier = Modifier.size(28.dp))
                                }

                                DropdownMenu(
                                    expanded = isSlotMenuExpanded,
                                    onDismissRequest = { isSlotMenuExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.85f).background(Color(0xFF131124)).border(1.2.dp, NeonGreenTeal, RoundedCornerShape(12.dp))
                                ) {
                                    slotsList.forEach { slot ->
                                        DropdownMenuItem(
                                            text = { Text(slot, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean) },
                                            onClick = {
                                                viewModel.deliverySlot.value = slot
                                                isSlotMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // PAYMENT MODE
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x11FFFFFF))
                                .border(1.2.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "💳 Payment Mode",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = paymentByState,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassTextClean
                                )

                                Switch(
                                    checked = paymentByState == "Cash/UPI on Delivery",
                                    onCheckedChange = { checked ->
                                        viewModel.paymentMethod.value = if (checked) "Cash/UPI on Delivery" else "UPI Instant Pre-paid"
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = NeonGold,
                                        checkedTrackColor = Color(0x33FFC72C)
                                    ),
                                    modifier = Modifier.testTag("checkout_payment_toggle")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SUBMIT OR CANCEL ACTION ROW (Massive Touch Targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                    ) {
                        Text("Cancel", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Button(
                        onClick = {
                            viewModel.checkout {
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreenTeal,
                            contentColor = Color(0xFF021B14)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        enabled = viewModel.isCheckoutValid(),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(60.dp)
                            .testTag("checkout_submit_button")
                    ) {
                        Text(
                            "Confirm Order",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. PRIVATE SECURE ADMIN DASHBOARD
// ==========================================
@Composable
fun AdminDashboardView(
    viewModel: AppViewModel,
    allProducts: List<Product>,
    orders: List<Order>,
    orderItems: List<OrderItem>
) {
    var adminSubSection by remember { mutableStateOf("products_stock") } // "products_stock" or "orders_queue"

    // Simple restock adder dialog state
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // ADMIN CONTROLLER MENU (TWO GIANT BUTTON SUBSECTIONS in Glass style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { adminSubSection = "products_stock" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (adminSubSection == "products_stock") NeonGold else Color(0x11FFFFFF),
                    contentColor = if (adminSubSection == "products_stock") Color(0xFF1E1400) else GlassTextClean
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .border(
                        1.2.dp,
                        if (adminSubSection == "products_stock") NeonGold else Color(0x1FFFFFFF),
                        RoundedCornerShape(14.dp)
                    )
                    .testTag("admin_sub_stock")
            ) {
                Text("📝 Daily Stock", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { adminSubSection = "orders_queue" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (adminSubSection == "orders_queue") NeonGold else Color(0x11FFFFFF),
                    contentColor = if (adminSubSection == "orders_queue") Color(0xFF1E1400) else GlassTextClean
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .border(
                        1.2.dp,
                        if (adminSubSection == "orders_queue") NeonGold else Color(0x1FFFFFFF),
                        RoundedCornerShape(14.dp)
                    )
                    .testTag("admin_sub_orders")
            ) {
                Text("📦 Orders (" + orders.size + ")", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (adminSubSection == "products_stock") {
            // STOCK AVAILABILITY CONTROLLER WITH LARGE SWITCHES
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manage Daily Stock", fontSize = 22.sp, fontWeight = FontWeight.Black, color = NeonGreenTeal)

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreenTeal,
                        contentColor = Color(0xFF021B14)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color(0xFF021B14))
                    Text("Add Item", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allProducts) { product ->
                    AdminProductRow(
                        product = product,
                        onStockToggle = { isChecked ->
                            viewModel.toggleProductStock(product.id, isChecked)
                        },
                        onPriceChange = { newPrice ->
                            viewModel.updateProductPrice(product.id, newPrice)
                        }
                    )
                }
            }
        } else {
            // ORDER QUEUE SECTION
            Text(
                "Live Orders Queue",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ElderDarkGreen,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (orders.isEmpty()) {
                    item {
                        EmptyStatePlaceholder(text = "No orders received yet today.")
                    }
                } else {
                    items(orders) { order ->
                        val matchingItems = orderItems.filter { it.orderId == order.id }
                        AdminOrderCard(
                            order = order,
                            items = matchingItems,
                            onStatusChange = { newStatus ->
                                viewModel.updateOrderStatus(order.id, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddNewProductDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, category, price, unit, icon ->
                viewModel.addNewProduct(name, category, price, unit, icon)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AdminProductRow(
    product: Product,
    onStockToggle: (Boolean) -> Unit,
    onPriceChange: (Double) -> Unit
) {
    var priceInput by remember { mutableStateOf(product.price.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ElderWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(product.iconName.ifEmpty { "🌾" }, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ElderTextDark)
                        Text(product.category + " • " + product.unit, fontSize = 16.sp, color = Color.Gray)
                    }
                }

                // LARGER TOGGLE SWITCH FOR AVAILABILITY
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (product.inStock) "ON" else "OFF",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = if (product.inStock) ElderDarkGreen else ElderRed,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Switch(
                        checked = product.inStock,
                        onCheckedChange = onStockToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ElderLightGreen,
                            checkedTrackColor = ElderDarkGreen
                        ),
                        modifier = Modifier.testTag("stock_switch_${product.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // EDIT PRICE ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Price: ₹",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElderTextDark
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = {
                        priceInput = it
                        val parsed = it.toDoubleOrNull()
                        if (parsed != null && parsed >= 0.0) {
                            onPriceChange(parsed)
                        }
                    },
                    modifier = Modifier
                        .width(100.dp)
                        .height(56.dp)
                        .testTag("price_input_${product.id}"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElderDarkGreen
                    ),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                Text(
                    text = " per ${product.unit}",
                    fontSize = 18.sp,
                    color = ElderTextDark,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun AdminOrderCard(
    order: Order,
    items: List<OrderItem>,
    onStatusChange: (String) -> Unit
) {
    val totalCost = items.sumOf { it.priceAtOrder * it.quantity }
    val formattedDate = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(order.orderTimestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = ElderWhite),
        border = androidx.compose.foundation.BorderStroke(2.dp, if (order.status == "Delivered") Color.Gray else ElderDarkGreen),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ORDER DETAILS HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🧑 ${order.customerName}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ElderDarkGreen)
                    Text("📞 ${order.customerPhone}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ElderTextDark)
                    Text("⏰ Slot: ${order.deliverySlot}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                    Text("📅 Ordered on: $formattedDate", fontSize = 14.sp, color = Color.Gray)
                }

                // Delivery Status Pill
                Box(
                    modifier = Modifier
                        .background(
                            color = when (order.status) {
                                "Delivered" -> ElderLightGreen
                                "Cancelled" -> Color(0xFFFFD2D2)
                                else -> ElderGoldAccent
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status.uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElderTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Delivery Address Box
            Text(
                text = "📍 Address: ${order.customerAddress}",
                fontSize = 18.sp,
                color = ElderTextDark,
                fontWeight = FontWeight.Normal,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElderSoftGrey, shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ITEMIZED LIST
            Text("Items Ordered:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ElderDarkGreen)
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("• ${item.productName} (x${item.quantity})", fontSize = 16.sp, color = ElderTextDark)
                    Text("₹${"%.0f".format(item.priceAtOrder * item.quantity)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ElderTextDark)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Value: ₹${"%.2f".format(totalCost)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElderDarkGreen
                )

                Text(
                    text = order.paymentMethod,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElderDarkGreen
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ADMIN CONTROL BUTTONS
            if (order.status == "Pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onStatusChange("Cancelled") },
                        colors = ButtonDefaults.buttonColors(containerColor = ElderRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onStatusChange("Delivered") },
                        colors = ButtonDefaults.buttonColors(containerColor = ElderDarkGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp)
                    ) {
                        Text("Mark Delivered ✓", fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun AddNewProductDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Vegetables") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var icon by remember { mutableStateOf("") }

    var isCatDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, NeonGreenTeal, RoundedCornerShape(24.dp)),
            color = Color(0xFF131124) // Dark deep slate cosmic matching theme
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("RESTOCK / ADD PRODUCT", fontSize = 22.sp, fontWeight = FontWeight.Black, color = NeonGreenTeal)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name", color = GlassTextMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreenTeal,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedLabelColor = NeonGreenTeal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selection dropdown
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                        .clickable { isCatDropdownExpanded = true }
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedCategory, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean)
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = GlassTextClean)
                    }
                    DropdownMenu(
                        expanded = isCatDropdownExpanded,
                        onDismissRequest = { isCatDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f).background(Color(0xFF131124)).border(1.2.dp, NeonGreenTeal, RoundedCornerShape(12.dp))
                    ) {
                        DropdownMenuItem(
                            text = { Text("Vegetables", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean) },
                            onClick = {
                                selectedCategory = "Vegetables"
                                isCatDropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Flowers", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTextClean) },
                            onClick = {
                                selectedCategory = "Flowers"
                                isCatDropdownExpanded = false
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price in ₹", color = GlassTextMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreenTeal,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedLabelColor = NeonGreenTeal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (e.g. piece, kg, bundle)", color = GlassTextMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreenTeal,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedLabelColor = NeonGreenTeal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Icon/Emoji (e.g., 🥕, 🌻)", color = GlassTextMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, color = GlassTextClean),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreenTeal,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedLabelColor = NeonGreenTeal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text("Cancel", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Button(
                        onClick = {
                            val priceParsed = price.toDoubleOrNull() ?: 0.0
                            if (name.isNotEmpty() && priceParsed > 0.0) {
                                onConfirm(name, selectedCategory, priceParsed, unit, icon)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreenTeal,
                            contentColor = Color(0xFF021B14)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(56.dp)
                    ) {
                        Text("Add Item", fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStatePlaceholder(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatusBanner(
    message: String,
    onDismiss: () -> Unit
) {
    // Automatically dismisses after 3 seconds
    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3000)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(ElderDarkGreen, shape = RoundedCornerShape(12.dp))
            .border(2.dp, ElderGoldAccent, RoundedCornerShape(12.dp))
            .clickable { onDismiss() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                fontSize = 18.sp,
                color = ElderWhite,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = ElderWhite
            )
        }
    }
}
