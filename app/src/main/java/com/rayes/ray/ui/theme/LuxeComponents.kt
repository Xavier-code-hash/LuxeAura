package com.rayes.ray.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rayes.ray.navigation.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun LuxeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LuxePrimaryCTA,
    contentColor: Color = Color.White,
    text: String,
    shape: Shape = RoundedCornerShape(32.dp), 
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp), 
        shape = shape,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = LuxeDivider,
            disabledContentColor = LuxeSecondaryText
        ),
        contentPadding = PaddingValues(horizontal = 24.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp) 
    ) {
        Text(
            text = text.uppercase(),
            style = Typography.labelMedium,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

@Composable
fun LuxeGoldButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    shape: Shape = RoundedCornerShape(32.dp), 
    enabled: Boolean = true
) {
    LuxeButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = LuxePrimaryCTA,
        contentColor = Color.White,
        text = text,
        shape = shape,
        enabled = enabled
    )
}

@Composable
fun LuxeOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(1.dp, LuxePrimaryText),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = LuxePrimaryText
        ),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = Typography.labelMedium,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuxeInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = Typography.labelSmall,
            color = LuxeSecondaryText,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(icon, contentDescription = null, tint = LuxeSecondaryText, modifier = Modifier.size(20.dp)) },
            trailingIcon = if (isPassword) {
                {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = onPasswordToggle) {
                        Icon(imageVector = image, contentDescription = null, tint = LuxeSecondaryText, modifier = Modifier.size(20.dp))
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LuxePrimaryCTA,
                unfocusedBorderColor = LuxeDivider,
                focusedContainerColor = LuxeSurface,
                unfocusedContainerColor = LuxeSurface,
                cursorColor = LuxePrimaryCTA,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = LuxePrimaryCTA,
                unfocusedLabelColor = LuxeSecondaryText
            ),
            keyboardOptions = keyboardOptions,
            singleLine = true,
            textStyle = Typography.bodyLarge
        )
    }
}

@Composable
fun LuxeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LuxeCardBackground,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, LuxeCardBorder),
        content = content
    )
}

@Composable
fun LuxeDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = LuxeDivider.copy(alpha = 0.5f)
    )
}

@Composable
fun LuxeBottomNavBar(currentRoute: String, onNavigate: (String) -> Unit) {
    Surface(
        color = LuxeSurface,
        border = BorderStroke(1.dp, LuxeDivider.copy(alpha = 0.5f))
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            data class NavItem(val icon: ImageVector, val label: String, val route: String)
            
            val items = listOf(
                NavItem(Icons.Default.Home, "HOME", Routes_Home),
                NavItem(Icons.Default.Search, "SEARCH", Routes_Search),
                NavItem(Icons.Default.FavoriteBorder, "WISHLIST", Routes_Wishlist),
                NavItem(Icons.Outlined.ShoppingBag, "BAG", Routes_Cart),
                NavItem(Icons.Default.Person, "PROFILE", Routes_Profile)
            )
            
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (currentRoute != item.route) {
                            onNavigate(item.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) LuxeAccent else LuxeSecondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = Typography.labelSmall,
                            fontSize = 9.sp,
                            color = if (isSelected) LuxeAccent else LuxeSecondaryText,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
